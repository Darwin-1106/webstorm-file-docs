package filedocs

import com.google.gson.JsonParser
import com.intellij.openapi.diagnostic.logger
import filedocs.Origin.DevDocs
import java.io.IOException
import java.net.URI
import java.net.URLEncoder
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.time.Duration
import java.time.Instant
import java.util.concurrent.Callable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.io.path.exists
import kotlin.io.path.getLastModifiedTime
import kotlin.io.path.readText
import kotlin.io.path.writeText

/** @param mtime when DevDocs last built the set, in epoch seconds */
data class DocSet(val slug: String, val name: String, val release: String, val attribution: String, val mtime: Long)

/**
 * @param path includes the `#anchor` of the section to show
 * @param guide location of the article about its concept, when the page itself does not tell
 */
data class DocPage(val set: DocSet, val path: String, val html: String, val guide: String? = null) {
    val location get() = "${set.slug}/$path"
}

/** Docs to search, in the version of the project. */
data class WantedSet(val slug: String, val major: Int? = null, val minMajor: Int = 0)

/** A page found by name. */
data class SearchHit(val name: String, val source: String, val location: String)

/** DevDocs data, downloaded on demand and kept on disk so that visited pages work offline. */
class DocsStore(private val dir: Path, private val fetch: (String) -> String) {
    private val indexes = ConcurrentHashMap<DocSet, DocsIndex>()

    @Volatile
    private var sets: Pair<Instant, List<DocSet>>? = null

    /** Returns null when DevDocs has no entry for [symbol]. */
    @Throws(IOException::class)
    fun find(symbol: ApiSymbol): DocPage? {
        val origin = symbol.origin
        if (origin is Origin.Package) return Library.of(origin.name)?.let { find(symbol, it) }
        val set = chooseSet(sets(), (origin as? DevDocs ?: return null).slug, symbol.major) ?: return null
        val path = index(set).find(symbol)?.path ?: return null
        // Node has a line or two about `fetch` and the other globals it shares with browsers.
        if (path.startsWith("globals#")) find(symbol.copy(origin = DevDocs.DOM, module = null))?.let { return it }
        return page(set, path)
    }

    private fun find(symbol: ApiSymbol, library: Library): DocPage? {
        val set = chooseSet(sets(), library.slug, symbol.major, library.minMajor ?: 0) ?: return null
        val index = index(set)
        val path = library.find(symbol, index) { page(set, it).html } ?: return null
        val guide = library.guide(symbol.name, index)?.takeIf { it != path.substringBefore('#') }
        return page(set, path).copy(guide = guide?.let { "${set.slug}/$it" })
    }

    /** @param location `slug/path#anchor`; the slug `mdn` stands for the articles DevDocs lacks */
    @Throws(IOException::class)
    fun page(location: String): DocPage? {
        val slug = location.substringBefore('/')
        val path = location.substringAfter('/')
        return if (slug == MDN) article(path) else sets().find { it.slug == slug }?.let { page(it, path) }
    }

    /** Location of the page behind an MDN [url], or null when only a browser can show it. */
    @Throws(IOException::class)
    fun locate(url: String): String? = mdnLocations(url).find { location ->
        val slug = location.substringBefore('/')
        slug == MDN || sets().find { it.slug == slug }?.let { location.substringAfter('/').substringBefore('#') in index(it).paths } == true
    }

    @Throws(IOException::class)
    fun theory(reference: DocPage): Theory? = if (reference.set.slug == MDN) null else TheoryFinder(::page).find(reference, index(reference.set))

    /** Entry of a page in the DevDocs index, for its title and group. */
    @Throws(IOException::class)
    fun entry(location: String): Entry? =
        sets().find { it.slug == location.substringBefore('/') }?.let { index(it)[location.substringAfter('/')] }

    /**
     * Pages by name in all of [wanted], best match first. A set that cannot be loaded is left out.
     * @throws IOException when none can
     */
    @Throws(IOException::class)
    fun search(query: String, wanted: List<WantedSet>): List<SearchHit> {
        val sets = wanted.mapNotNull { chooseSet(sets(), it.slug, it.major, it.minMajor) }.distinct()
        // The first search downloads every index, so all at once.
        val loaded = Executors.newVirtualThreadPerTaskExecutor().use { threads -> sets.map { threads.submit(Callable { runCatching { index(it) } }) }.map { it.get() } }
        var failure: IOException? = null
        val found = sets.flatMapIndexed { order, set ->
            try {
                loaded[order].getOrThrow().search(query).take(MAX_HITS).map { (score, entry) -> Triple(score, order, SearchHit(entry.name, set.name, "${set.slug}/${entry.path}")) }
            } catch (e: IOException) {
                failure = e
                emptyList()
            }
        }
        if (found.isEmpty()) failure?.let { throw it }
        return found.sortedWith(compareBy({ it.first }, { it.second })).map { it.third }.distinctBy { it.location }.take(MAX_HITS)
    }

    /** Whether an anchor of [page] is an entry of its own. */
    @Throws(IOException::class)
    fun sections(page: DocPage): (String) -> Boolean {
        if (page.set.slug == MDN) return { false }
        val index = index(page.set)
        val file = page.path.substringBefore('#')
        return { "$file#$it" in index }
    }

    private fun index(set: DocSet) = indexes[set] ?: loadIndex(set).also { indexes[set] = it }

    private fun article(path: String): DocPage {
        val url = MDN_DOCS + path.substringBefore('#')
        val monthAgo = Instant.now() - Duration.ofDays(30)
        val html = cached("$MDN/${path.substringBefore('#')}.json", "$url/index.json", monthAgo) { mdnHtml(it, url) }
        return DocPage(MDN_SET, path, html)
    }

    private fun page(set: DocSet, path: String): DocPage {
        val file = path.substringBefore('#')
        val url = URI("https", "documents.devdocs.io", "/${set.slug}/$file.html", null).toASCIIString()
        val html = cached("${set.slug}/$file.html", url, set.builtAt()) {
            // Pages are fragments. A whole document is a proxy or sign-in page.
            require(it.isNotBlank() && !it.trimStart().startsWith("<!doctype", ignoreCase = true) && !it.trimStart().startsWith("<html", ignoreCase = true))
            it
        }
        return DocPage(set, path, html)
    }

    private fun sets(): List<DocSet> {
        val dayAgo = Instant.now() - Duration.ofDays(1)
        sets?.let { (loaded, value) -> if (loaded > dayAgo) return value }
        return cached("docs.json", "https://devdocs.io/docs.json", dayAgo) { json ->
            JsonParser.parseString(json).asJsonArray.map {
                val o = it.asJsonObject
                fun text(key: String) = o[key]?.takeIf { v -> v.isJsonPrimitive }?.asString.orEmpty()
                DocSet(text("slug"), text("name"), text("release"), text("attribution"), text("mtime").toLongOrNull() ?: 0)
            }
        }.also { sets = Instant.now() to it }
    }

    private fun loadIndex(set: DocSet): DocsIndex =
        cached("${set.slug}/index.json", "https://documents.devdocs.io/${set.slug}/index.json", set.builtAt()) { json ->
            DocsIndex(JsonParser.parseString(json).asJsonObject.getAsJsonArray("entries").map { it.asJsonObject }.map { Entry(it["name"].asString, it["path"].asString, it["type"]?.takeIf { type -> type.isJsonPrimitive }?.asString.orEmpty()) })
        }

    /** Index and pages expire together when DevDocs rebuilds the set, because index anchors must match the pages. */
    private fun DocSet.builtAt() = Instant.ofEpochSecond(mtime)

    /** Parses the copy on disk if it is newer than [validAfter], else downloads it. An outdated copy is better than none. */
    private fun <T> cached(key: String, url: String, validAfter: Instant, parse: (String) -> T): T {
        // '*' appears in page names ("async_function*") and is illegal in Windows file names.
        val file = dir.resolve(URLEncoder.encode(key, Charsets.UTF_8).replace("*", "%2A"))
        val onDisk = runCatching { if (file.exists()) parse(file.readText()) else null }.getOrNull()
        if (onDisk != null && file.getLastModifiedTime().toInstant() > validAfter) return onDisk
        val text: String
        val value: T
        try {
            text = fetch(url)
            value = try {
                parse(text)
            } catch (e: RuntimeException) {
                throw IOException("unexpected response from ${URI(url).host}", e)
            }
        } catch (e: IOException) {
            return onDisk ?: throw e
        }
        save(file, text)
        return value
    }

    private fun save(file: Path, text: String) {
        try {
            Files.createDirectories(dir)
            val temp = Files.createTempFile(dir, "download", null)
            try {
                temp.writeText(text)
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING)
            } finally {
                Files.deleteIfExists(temp)
            }
        } catch (e: IOException) {
            logger<DocsStore>().warn("Cannot cache $file", e)
        }
    }

    companion object {
        private const val MDN = "mdn"
        private const val MAX_HITS = 50
        private val MDN_SET = DocSet(
            MDN, "MDN Guide", "",
            """By <a href="https://developer.mozilla.org/en-US/docs/MDN/Community">Mozilla Contributors</a>, licensed under <a href="https://creativecommons.org/licenses/by-sa/2.5/">CC-BY-SA 2.5</a> or later. Shortened: navigation and live samples are left out.""",
            mtime = 0,
        )

        /** Docs for the project's major version when DevDocs has them (`react~18`), otherwise the latest. */
        fun chooseSet(sets: List<DocSet>, base: String, major: Int?, minMajor: Int = 0): DocSet? {
            val versions = sets.filter { it.slug == base || it.slug.startsWith("$base~") } // newest first
            return versions.find { major != null && it.release.substringBefore('.') == major.toString() }
                ?: if (major != null && major < minMajor) null else versions.find { it.slug == base } ?: versions.firstOrNull()
        }
    }
}
