package filedocs

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.net.URI

/**
 * The explanation behind an API.
 *
 * @param guide location of the article about the concept, see [DocsStore.page]
 * @param overviews loads what the docs say about the class or module around the API
 */
class Theory(val guide: String?, val overviews: () -> List<DocPage>)

/** Finds the [Theory] of a reference page. [page] loads another page by location, or returns null when there is none. */
class TheoryFinder(private val page: (String) -> DocPage?) {
    fun find(reference: DocPage, index: DocsIndex): Theory? {
        val base = reference.set.slug.substringBefore('~')
        val guide = reference.guide ?: guide(base, reference, index)?.let { inSameVersion(it, reference, index) }
        val overviews: () -> List<DocPage> = when (base) {
            "node" -> nodeOverviews(reference, index).takeIf { it.isNotEmpty() }?.let { parts -> { parts } }
            "javascript" -> ROOTS[reference.path]?.let { roots -> { roots.mapNotNull(::root) } }
                ?: owner(reference.path, index)?.let { owner -> { listOfNotNull(description(reference, owner)) } }
            else -> null
        } ?: { emptyList() }
        if (guide != null) return Theory(guide, overviews)
        return overviews().takeIf { it.isNotEmpty() }?.let { found -> Theory(null) { found } }
    }

    private fun guide(base: String, reference: DocPage, index: DocsIndex): String? {
        val path = reference.path
        val html = reference.html
        GUIDES["$base/$path"]?.let { return it }
        return when (base) {
            "node" -> GUIDES["node/${path.substringBefore('#')}"]
            "javascript" -> JS_GUIDE.find(seeAlso(html))?.let { "mdn/" + it.groupValues[1] } ?: owner(path, index)?.let { GUIDES["javascript/$it"] }
            "dom" -> domGuide(path, html, index)
            else -> null
        }
    }

    private fun domGuide(path: String, html: String, index: DocsIndex): String? {
        DOM_GUIDE.findAll(seeAlso(html)).find { it.groupValues[2].isNotEmpty() }?.let { return "dom/" + it.groupValues[1] + it.groupValues[2] }
        if (ELEMENT_EVENT.matches(path)) return "mdn/Learn_web_development/Core/Scripting/Events"
        val owner = owner(path, index)
        if (owner != null) {
            DOM_API.find(lead(html))?.let { return "dom/" + it.groupValues[1] }
            GUIDES["dom/$owner"]?.let { return it }
        }
        // The page of the interface says which API it belongs to: "The Storage interface of the Web Storage API".
        val interfacePath = owner?.takeIf { it != "window" } ?: path
        val interfaceHtml = if (interfacePath == path) html else page("dom/$interfacePath")?.html ?: return null
        val links = DOM_GUIDE.findAll(seeAlso(interfaceHtml)).toList()
        val api = DOM_API.find(lead(interfaceHtml))?.groupValues?.get(1)
            ?: index.paths.find { '/' !in it && it.endsWith("_api") && it.removeSuffix("_api").replace("_", "") == interfacePath }
            ?: links.firstOrNull()?.groupValues?.get(1)
            ?: return null
        return "dom/" + api + links.find { it.groupValues[1] == api && it.groupValues[2].isNotEmpty() }?.groupValues?.get(2).orEmpty()
    }

    /** The table names sets without a version; the article must come from the set of the reference page. */
    private fun inSameVersion(guide: String, reference: DocPage, index: DocsIndex): String? {
        val set = reference.set.slug
        if (guide.substringBefore('/') != set.substringBefore('~')) return guide
        val path = guide.substringAfter('/')
        return if (path.substringBefore('#') in index.paths) "$set/$path" else null
    }

    private fun owner(path: String, index: DocsIndex) = path.substringBeforeLast('/', "").takeIf { it in index.paths }

    private fun root(location: String): DocPage? = page(location)?.let { found ->
        found.copy(html = location.substringAfter('#', "").ifEmpty { null }?.let { sectionOf(found.html, it) } ?: found.html)
    }

    /** How arrays work, for `Array.map`. */
    private fun description(reference: DocPage, owner: String): DocPage? {
        val overview = page("${reference.set.slug}/$owner") ?: return null
        val name = Regex("<h1>(.*?)</h1>").find(overview.html)?.groupValues?.get(1) ?: return null
        val text = sectionOf(overview.html, "description") ?: return null
        return overview.copy(html = text.replaceFirst(Regex("""<h2\b.*?</h2>""", RegexOption.DOT_MATCHES_ALL), """<h2 id="filedocs-about">About $name</h2>"""))
    }

    /** Node explains concepts at the top of a module, in the sections around a function, and at the class it returns. */
    private fun nodeOverviews(reference: DocPage, index: DocsIndex): List<DocPage> {
        val html = reference.html
        val file = reference.path.substringBefore('#')
        val anchor = reference.path.substringAfter('#', "")
        val headings = NODE_HEADING.findAll(html).toList()
        val symbol = headings.indexOfFirst { it.groupValues[2] == anchor }
        if (symbol < 0) return emptyList()
        fun until(i: Int) = headings.getOrNull(i)?.range?.first ?: html.length
        fun textOf(i: Int) = html.substring(headings[i].range.first, until(i + 1))

        val parts = mutableListOf<String>()
        val firstApi = headings.indexOfFirst { it !== headings[0] && "$file#${it.groupValues[2]}" in index }
        parts += html.substring(headings[0].range.first, until(if (firstApi < 0) headings.size else firstApi)).replaceFirst(NODE_SOURCE, "")
        val around = mutableListOf<Int>()
        for (i in symbol - 1 downTo 1) if (headings[i].groupValues[1] < headings[around.lastOrNull() ?: symbol].groupValues[1]) around += i
        around.reversed().filter { firstApi < 0 || it >= firstApi }.mapTo(parts, ::textOf)
        val returned = Regex("""href="(?:$file)?#(class-[^"]+)"""").findAll(html.substring(headings[symbol].range.first, until(symbol + 1)))
            .map { link -> headings.indexOfFirst { it.groupValues[2] == link.groupValues[1] } }.firstOrNull { it > 0 && it !in around && it != symbol }
        if (returned != null) parts += textOf(returned)
        val useful = parts.filter { textLength(it) > MIN_OVERVIEW }
        return useful.map { reference.copy(path = file, html = it) }
    }

    companion object {
        /** Shorter overviews only repeat what the reference page says. */
        private const val MIN_OVERVIEW = 400

        private val DOTALL = RegexOption.DOT_MATCHES_ALL
        private const val API = """[a-z0-9_-]+_(?:api|apis|extensions)|document_object_model|css_object_model|web_components|(?:pointer|touch|server-sent)_events"""

        /** Groups: 1 the API, 2 its guide when the link goes to one. */
        private val DOM_GUIDE = Regex("""<a href="(?:\.\./)*($API)(/(?:using|working_with|writing)_[a-z0-9_-]+|/guide|/[a-z]+_guide)?(?:#[^"]*)?"""")
        private val DOM_API = Regex("""\b(?:of|by|in|with|the) (?:the )?<a href="(?:\.\./)*($API)"""")
        private val JS_GUIDE = Regex("""<a href="https://developer\.mozilla\.org/en-US/docs/(Web/JavaScript/Guide/[^"]+)"""")
        private val ELEMENT_EVENT = Regex("""(element|document|window|html\w*)/\w+_event""")

        /** On half of the DOM pages, and always about workers. */
        private val WORKER_NOTE = Regex("""<p>\s*<strong>Note:</strong> This feature is (?:only )?available in .*?</p>""", DOTALL)
        private val NODE_HEADING = Regex("""<h([1-6])\b[^>]*?\bid="([^"]*)"[^>]*>.*?</h\1>""", DOTALL)
        private val NODE_SOURCE = Regex("""\s*<p>\s*<strong>Source Code:</strong>.*?</p>""", DOTALL)

        /** What the language does underneath, for syntax: the article after the guide. */
        private val ROOTS: Map<String, List<String>> = buildMap {
            fun root(vararg paths: String, to: List<String>) = paths.forEach { put(it, to) }
            val jobs = listOf("javascript/execution_model")
            root("statements/async_function", "operators/await", to = jobs)
            root("statements/async_function*", "statements/for-await...of", "operators/yield", "operators/yield*", "statements/function*", "statements/for...of", "operators/spread_syntax", "operators/destructuring", to = listOf("javascript/iteration_protocols"))
            root("operators/new", "operators/super", "classes/extends", "statements/class", "operators/this", to = listOf("mdn/Web/JavaScript/Guide/Inheritance_and_the_prototype_chain"))
            root("statements/let", "statements/const", "statements/var", "functions/arrow_functions", "statements/function", "operators/function", to = jobs)
        }

        /** Reference page to guide, both as `slug/path#anchor`. For pages whose links do not lead to the right article. */
        private val GUIDES: Map<String, String> by lazy {
            TheoryFinder::class.java.getResourceAsStream("/filedocs/guides.tsv")!!.bufferedReader().useLines { lines ->
                lines.associate { it.substringBefore('\t') to it.substringAfter('\t') }
            }
        }

        private fun seeAlso(html: String) = html.substringAfter("<h2 id=\"see_also\"", "").substringBefore("<div class=\"_attribution\"")
        private fun lead(html: String) = html.substringBefore("<h2").replace(WORKER_NOTE, "")
        private fun textLength(html: String) = html.replace(Regex("<[^>]*>"), "").length
    }
}

internal const val MDN_DOCS = "https://developer.mozilla.org/en-US/docs/"
private val HREF = Regex("""\bhref="([^"]+)"""")
private val ARTICLE = Regex("""^(?:react(?:~\d+)?/learn/.+|dom/.+/(?:(?:using|working_with|writing)_[^/]+|(?:\w+_)?guide|\w*concepts\w*)|mdn/(?:Web/JavaScript/Guide|Learn_web_development|Web/\w+/Guides)/.+)$""")

/** Location of the articles a reference page links to, most often linked first. */
fun relatedGuides(reference: DocPage): List<String> {
    val base = URI(INTERNAL_URL + reference.set.slug + "/" + reference.path.substringBefore('#'))
    return HREF.findAll(reference.html)
        .mapNotNull { link -> runCatching { base.resolve(link.groupValues[1]).toString() }.getOrNull() }
        .map { it.substringBefore('#').removePrefix(INTERNAL_URL).replace(MDN_DOCS, "mdn/") }
        .filter(ARTICLE::matches)
        .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key }
}

/** The page of an MDN `index.json`, with the markup DevDocs uses. */
fun mdnHtml(json: String, url: String): String {
    val doc = JsonParser.parseString(json).asJsonObject.getAsJsonObject("doc")
    fun text(o: JsonObject, key: String) = o[key]?.takeIf { it.isJsonPrimitive }?.asString
    val body = doc.getAsJsonArray("body").map { it.asJsonObject }.filter { text(it, "type") == "prose" }.joinToString("") {
        val part = it.getAsJsonObject("value")
        val level = if (text(part, "isH3") == "true") 3 else 2
        val title = text(part, "title")
        (if (title.isNullOrEmpty()) "" else """<h$level id="${text(part, "id")}">$title</h$level>""") + text(part, "content").orEmpty()
    }
    val cleaned = MDN_CLEANUP.fold(body) { html, (pattern, replacement) -> html.replace(pattern, replacement) }
    return """<h1>${text(doc, "titleHTML") ?: text(doc, "title")}</h1>$cleaned<div class="_attribution"><a href="$url" class="_attribution-link">$url</a></div>"""
}

/** Buttons, hidden code and live samples, which need scripts. */
private val MDN_CLEANUP = listOf(
    """<ul class="prev-next">.*?</ul>""" to "",
    """<div class="example-header">.*?</div>""" to "",
    """<div class="code-example"><pre class="[^"]*\bhidden\b[^"]*">.*?</pre></div>""" to "",
    """<iframe\b.*?</iframe>""" to "",
    """<div class="code-example">\s*</div>""" to "",
    """</?interactive-example\b[^>]*>""" to "",
    """<pre class="brush: (\w+)[^"]*">""" to """<pre data-language="$1">""",
    """ (src|href)="/""" to """ $1="https://developer.mozilla.org/""",
).map { (pattern, replacement) -> Regex(pattern, RegexOption.DOT_MATCHES_ALL) to replacement }

private val MDN_REFERENCE = Regex("""^https://developer\.mozilla\.org(?:/en-US)?/docs/Web/(JavaScript/Reference|API)/([^?#]+)(#.*)?$""")
private val MDN_ARTICLE = Regex("""^https://developer\.mozilla\.org(?:/en-US)?/docs/((?:Web/JavaScript/Guide|Learn_web_development|Web/\w+/Guides)/[^?]+)$""")

/** Where the plugin itself can show an MDN [url], best guess first. */
fun mdnLocations(url: String): List<String> {
    MDN_ARTICLE.find(url)?.let { return listOf("mdn/" + it.groupValues[1]) }
    val (area, path, anchor) = MDN_REFERENCE.find(url)?.destructured ?: return emptyList()
    val page = path.trimEnd('/').lowercase()
    return if (area == "API") listOf("dom/$page$anchor", "dom/window/$page$anchor") else listOf("javascript/$page$anchor", "javascript/global_objects/$page$anchor")
}
