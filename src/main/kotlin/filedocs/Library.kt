package filedocs

import com.google.gson.Gson

/**
 * How DevDocs documents an npm package. `libraries.json` lists them.
 *
 * A key names an entry of the DevDocs index: `template`, or `regex|template` when the path of the entry must match too.
 * Templates can contain {n} name, {o} owner, {d} decapitalised owner, {k} owner in kebab-case, {m} enclosing namespace,
 * {p} package with the declaration and {f} folder of the declaring file.
 *
 * @property npm packages it covers. The first one names it; the others only hold its declarations
 * @property prefix further packages, e.g. `d3-` for `d3-scale`
 * @property minMajor older versions of the package differ too much from the docs
 * @property owners keys by owner; "" stands for none, "*" for any other
 * @property names keys by `Owner.name` or `name` where the rule would find nothing or the wrong entry; null means no docs
 * @property files keys by regex for the declaring file, for names that two entry points share
 * @property notFile declarations that behave differently from the documented ones of the same name
 * @property members whether the page of an owner describes its members under headings the index does not list
 * @property pages key of that page where it is not named like the owner
 * @property modulePages whether there is a page per module, with the names as headings
 * @property guides pages that explain a concept, with the names they are for; "*" for all other names
 */
class Library(
    val npm: List<String>,
    val slug: String,
    private val prefix: String?,
    val minMajor: Int?,
    private val owners: Map<String, List<String>>,
    private val names: Map<String, String?>?,
    private val files: List<FileKeys>?,
    private val notFile: String?,
    private val members: Boolean,
    private val pages: Map<String, String>?,
    private val modulePages: Boolean,
    private val ownerSuffix: String?,
    private val guides: Map<String, String>?,
) {
    class FileKeys(val file: String, val keys: List<String>)

    /** @param html loads a page of the set by path */
    fun find(symbol: ApiSymbol, index: DocsIndex, html: (String) -> String): String? {
        val file = symbol.file.orEmpty()
        if (symbol.name.isEmpty() || notFile != null && Regex(notFile).containsMatchIn(file)) return null
        val name = symbol.name.replace(BUNDLER_SUFFIX, "")
        val owner = symbol.owner?.removeSuffix("Constructor")?.let { if (ownerSuffix != null && it !in owners) it.removeSuffix(ownerSuffix) else it }
        val special = if (symbol.owner == null) name else "${symbol.owner.removeSuffix("Constructor")}.$name"
        if (names != null && special in names) return names[special]?.let { index.match(it) }
        if (modulePages && symbol.module != null && owner == null && !name.startsWith("$")) {
            val page = if (symbol.module.startsWith("$")) symbol.module else symbol.module.replace('/', '-')
            return if (page in index.paths) heading(html(page), setOf(name, "${symbol.module}.$name"))?.let { "$page#$it" } else null
        }
        val keys = files?.find { Regex(it.file).containsMatchIn(file) }?.keys ?: owners[owner.orEmpty()] ?: owners["*"].takeIf { owner != null }.orEmpty()
        for (candidate in setOf(name, name.removeSuffix("_"))) for (key in keys) {
            if ("{m}" in key && symbol.module == null) continue
            index.match(fill(key, candidate, owner.orEmpty(), symbol.module.orEmpty(), file))?.let { return it }
        }
        if (owner == null || !members && pages?.containsKey(owner) != true) return null
        val page = (pages?.get(owner)?.let { index.match(it) } ?: find(symbol.copy(owner = null, name = owner), index, html))?.takeIf { '#' !in it } ?: return null
        return heading(html(page), setOf(name))?.let { "$page#$it" }
    }

    /** Path of the page that explains the concept behind [name]. */
    fun guide(name: String, index: DocsIndex): String? {
        val pages = guides?.entries?.run { find { name in it.value.split(' ') } ?: find { it.value == "*" } }?.key ?: return null
        return pages.split('|').find { it in index.paths }
    }

    private fun fill(key: String, name: String, owner: String, module: String, file: String) = PLACEHOLDER.replace(key) {
        when (it.value) {
            "{n}" -> name
            "{o}" -> owner
            "{d}" -> DocsIndex.decapitalize(owner)
            "{k}" -> owner.replace(Regex("([a-z])([A-Z])"), "$1-$2").lowercase()
            "{m}" -> module
            "{p}" -> packageName("/node_modules/$file").orEmpty()
            else -> file.substringBeforeLast('/').substringAfterLast('/')
        }
    }

    private fun DocsIndex.match(key: String): String? {
        val path = key.substringBeforeLast('|', "").ifEmpty { null }?.let(::Regex)
        return named(key.substringAfterLast('|')).find { path == null || path.containsMatchIn(it.path) }?.path
    }

    private fun heading(html: String, names: Set<String>): String? =
        HEADING.findAll(html).find { DocsIndex.libraryName(unescape(it.groupValues[3].replace(TAG, ""))).substringBefore('<').removeSuffix("?") in names }?.groupValues?.get(2)

    companion object {
        private val PLACEHOLDER = Regex("""\{[nodkmpf]}""")
        private val HEADING = Regex("""<h([2-4])[^>]*\sid="([^"]+)"[^>]*>(.*?)</h\1>""", RegexOption.DOT_MATCHES_ALL)
        private val TAG = Regex("<[^>]+>")

        /** Bundled typings rename exports that clash: `useLink$1`. */
        private val BUNDLER_SUFFIX = Regex("""\$\d+$""")

        private val all: List<Library> by lazy {
            Library::class.java.getResourceAsStream("/filedocs/libraries.json")!!.reader().use { Gson().fromJson(it, Array<Library>::class.java) }.toList()
        }

        fun of(npm: String): Library? = all.find { npm in it.npm || it.prefix != null && npm.startsWith(it.prefix) }
    }
}
