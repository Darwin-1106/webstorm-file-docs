package filedocs

import com.intellij.openapi.util.text.StringUtil
import java.util.concurrent.atomic.AtomicInteger

/**
 * One page in the docs view.
 *
 * @param location `slug/path` that links on the page are relative to, or null when it is not a DevDocs or MDN page
 * @param webUrl the page on the web
 * @param key the row of the list it belongs to
 */
class DocView(
    val header: PageHeader?,
    private val body: String,
    val codes: List<String> = emptyList(),
    private val footer: String = "",
    val location: String? = null,
    val webUrl: String? = null,
    val key: DocItem.Key? = null,
    /** The page behind the Reference tab, when this is its theory. */
    val reference: DocView? = null,
) {
    /** Identifies the page in the back/forward history, where it keeps its scroll position. */
    val id = lastId.incrementAndGet()

    /** Known a moment after the reference page is on screen. */
    @Volatile
    var theory: Theory? = null

    /** Locations of the articles the page links to. Kept instead of the page, which can take a megabyte. */
    @Volatile
    var related = emptyList<String>()

    @Volatile
    var theoryView: DocView? = null

    /** Whether only the section for one symbol is shown. */
    val isSection get() = header?.wholePage != null

    fun contains(id: String) = "id=\"$id\"" in body

    /** Only public docs are sent to a translator, never the user's own code. */
    val text by lazy { if (location == null) null else PageText(body) }

    /** Vietnamese by English sentence. */
    @Volatile
    var translations = emptyMap<String, String>()

    @Volatile
    var isTranslating = false

    @Volatile
    var translationProblem: String? = null

    val untranslated get() = text?.sentences.orEmpty().filter { it !in translations }

    fun html(vietnamese: Boolean = false): String {
        val tab = if (reference != null) true else if (theory != null) false else null
        val translated = vietnamese && translations.isNotEmpty()
        return pageHtml(header, tab, if (translated) text!!.render(translations) else body, if (translated) "$footer<br>$MACHINE_TRANSLATED" else footer, languageControl(vietnamese))
    }

    private fun languageControl(vietnamese: Boolean): String {
        val all = text?.sentences?.size ?: return ""
        if (all == 0) return ""
        fun link(url: String, name: String) = """<a href="$url">$name</a>"""
        return when {
            isTranslating -> "<span>Đang dịch… ${100 * translations.size / all}%</span>"
            translations.isEmpty() -> link(TRANSLATE_URL, "Dịch tiếng Việt")
            !vietnamese -> link(VIETNAMESE_URL, "Tiếng Việt")
            // A few sentences can come back damaged and stay English; that is not worth another request.
            untranslated.size > all / 20 -> link(TRANSLATE_URL, "Dịch tiếp") + link(ENGLISH_URL, "English")
            else -> link(ENGLISH_URL, "English")
        } + translationProblem?.let { "<span class=\"problem\">${escape(it)}</span>" }.orEmpty()
    }

    private companion object {
        val lastId = AtomicInteger()
    }
}

/**
 * The section headed by [id], up to the next heading of the same or a higher level.
 * Node documents a whole module on one page, so a function needs its section only.
 */
fun sectionOf(html: String, id: String, isSection: (String) -> Boolean = { false }): String? {
    val heading = Regex("""<h([1-6])\b[^>]*\bid="${Regex.escape(id)}"[^>]*>.*?</h\1>""", RegexOption.DOT_MATCHES_ALL).find(html) ?: return otherSectionOf(html, id, isSection)
    val headings = Regex("""<h[1-${heading.groupValues[1]}]\b""")
    val start = heading.range.first
    val end = headings.find(html, heading.range.last)?.range?.first ?: html.length
    // Node lists the overloads of a function under each other and describes them after the last one.
    if (html.substring(heading.range.last + 1, end).replace(Regex("<[^>]*>"), "").isBlank() && end < html.length)
        return html.substring(start, headings.find(html, end + 1)?.range?.first ?: html.length)
    return html.substring(start, end)
}

private const val MACHINE_TRANSLATED = "Machine-translated into Vietnamese from the original, under the same licence."

/** Some sets put the ids on paragraphs, boxes or table rows. */
private fun otherSectionOf(html: String, id: String, isSection: (String) -> Boolean): String? {
    if (!isSection(id)) return null
    val start = Regex("""<(\w+)\b[^>]*\bid="${Regex.escape(id)}"""").find(html) ?: return null
    val next = Regex("""<\w+\b[^>]*\bid="([^"]+)"""").findAll(html, start.range.last).find { isSection(it.groupValues[1]) }
    val section = html.substring(start.range.first, next?.range?.first ?: html.length)
    return if (start.groupValues[1] == "tr") "<table>$section</table>" else section
}

/**
 * @param entry the page in the DevDocs index
 * @param isSection whether the index lists an anchor of the page
 */
fun referenceView(page: DocPage, entry: Entry?, item: DocItem?, isSection: (String) -> Boolean = { false }): DocView {
    val set = page.set
    // Only what the index lists is a section of its own. Other anchors are places on the page.
    val section = if (entry != null) page.section(isSection) else null
    val body = docBody(section ?: page.html, node = set.slug.startsWith("node"), section = section != null, page = page.html, name = entry?.name)
    // Some sections are headed `get` and listed as `axios.get()`.
    val listed = entry?.name?.takeIf { body.title.substringBefore('(').isBlank() || it != body.title && DocsIndex.libraryName(it).endsWith("." + body.title) }
    val (name, kind) = nameAndKind(listed ?: body.title.ifEmpty { set.name })
    val group = entry?.type?.substringAfter(": ")?.takeUnless { it == "Miscellaneous" }.orEmpty()
    val source = listOf("${set.name} ${set.release}".trim(), group).filter(String::isNotEmpty).joinToString(" › ")
    val file = "${set.slug}/${page.path.substringBefore('#')}"
    val header = PageHeader(name, source, listOfNotNull(kind?.let(::Badge)) + body.badges, item?.usages?.size ?: 0, if (section != null) INTERNAL_URL + file else null)
    return DocView(header, body.html, body.codes, footer(set, body.sourceUrl), file, webUrl(page, body), item?.key)
}

/** @param related titles and locations of further articles */
fun theoryView(reference: DocView, guide: DocPage?, overviews: List<DocPage>, related: List<Pair<String, String>>, problem: String?): DocView {
    val codes = mutableListOf<String>()
    val html = StringBuilder()
    val footers = LinkedHashSet<String>()
    var webUrl: String? = null
    if (problem != null) html.append("<p>${escape(problem)}</p>")
    if (guide != null) {
        val section = guide.section()
        val body = docBody(section ?: guide.html, section = false, theory = true, page = guide.html, codes = codes)
        val links = related.map { (title, location) -> """<a href="$INTERNAL_URL${escape(location)}">${escape(title)}</a>""" }.toMutableList()
        if (section != null) links.add(0, """<a href="$INTERNAL_URL${escape(guide.location.substringBefore('#'))}">Whole guide</a>""")
        val more = if (links.isEmpty()) "" else """<p class="guides">See also: ${links.joinToString(" · ")}</p>"""
        // The title comes first, then the way to further articles.
        val titleEnd = Regex("</h[12]>").find(body.html)?.range?.last?.plus(1) ?: 0
        html.append(body.html, 0, titleEnd).append(more).append(body.html, titleEnd, body.html.length)
        footers += footer(guide.set, body.sourceUrl)
        webUrl = webUrl(guide, body)
    }
    for (overview in overviews) {
        val body = docBody(overview.html, node = overview.set.slug.startsWith("node"), theory = true, page = overview.html, codes = codes, contents = false)
        // Its links are relative to its own page.
        html.append(if (guide == null) body.html else absoluteLinks(body.html, overview))
        footers += footer(overview.set, body.sourceUrl)
        if (webUrl == null) webUrl = webUrl(overview, body)
    }
    val main = guide ?: overviews.firstOrNull()
    val location = main?.let { "${it.set.slug}/${it.path.substringBefore('#')}" }
    return DocView(reference.header, html.toString(), codes, footers.joinToString("<br><br>"), location, webUrl, reference.key, reference)
}

private fun DocPage.section(isSection: (String) -> Boolean = { false }) = path.substringAfter('#', "").ifEmpty { null }?.let { sectionOf(html, it, isSection) }

private fun webUrl(page: DocPage, body: DocBody) = if (page.set.slug == "mdn") body.sourceUrl else "https://devdocs.io/${page.location}"

private fun footer(set: DocSet, sourceUrl: String?): String {
    val source = sourceUrl?.let { """<br><a href="${escape(it)}">${escape(it.substringAfter("//").substringBefore('/'))}</a>${if (set.slug == "mdn") "" else ", via DevDocs"}""" }
    return set.attribution + (source ?: "<br>Via DevDocs")
}

private val RELATIVE_LINK = Regex("""(<a\b[^>]*\bhref=")(?!https?:)([^"]*)"""")

private fun absoluteLinks(html: String, page: DocPage): String {
    val base = java.net.URI(INTERNAL_URL + page.location.substringBefore('#'))
    return html.replace(RELATIVE_LINK) { link ->
        val (start, href) = link.destructured
        start + (runCatching { base.resolve(href).toString() }.getOrNull() ?: href) + "\""
    }
}

/** @param jsDoc HTML of the declaration's own docs
 *  @param readme HTML of the README of its package */
fun localView(item: DocItem, jsDoc: String?, readme: String?): DocView {
    val symbol = item.symbol
    val source = listOfNotNull(symbol.origin.label, item.context?.takeIf { it != symbol.origin.label }).joinToString(" › ")
    val body = readme?.let { docBody(it, theory = true) }
    val html = listOfNotNull(jsDoc?.let { """<div class="jsdoc">$it</div>""" }, body?.let { "<h2>README</h2>" + it.html }).joinToString("")
    return DocView(PageHeader(symbol.label, source, emptyList(), item.usages.size), html, body?.codes.orEmpty(), key = item.key)
}

fun messageView(text: String) = DocView(null, "<p>${StringUtil.escapeXmlEntities(text)}</p>")

private val PSI_LINK = Regex("""<a\b[^>]*href="psi_element:[^>]*>(.*?)</a>""", RegexOption.DOT_MATCHES_ALL)
private val README_HEADING = Regex("""<h([1-6])>(.*?)</h\1>""", RegexOption.DOT_MATCHES_ALL)
private val REMOTE_CONTENT = Regex("""<(?:img|image|source|video|audio|input|link|style|object|embed|iframe)\b(?![^>]*\bsrc="data:)[^>]*>|\sstyle\s*=\s*(?:"[^"]*url\([^"]*"|'[^']*url\([^']*')""", RegexOption.IGNORE_CASE)

/** Type links in generated JSDoc only work in the IDE's own popup. */
fun withoutPsiLinks(html: String) = html.replace(PSI_LINK, "$1")

/** Opening a package must not contact whatever servers its README names. */
fun withoutRemoteContent(html: String) = html.replace(REMOTE_CONTENT, "")

/** Gives README headings the ids GitHub does, so that a table of contents works. */
fun withHeadingIds(html: String) = html.replace(README_HEADING) {
    val (level, title) = it.destructured
    val id = title.replace(Regex("<[^>]*>"), "").trim().lowercase().replace(Regex("""[^\p{L}\p{N}\s_-]"""), "").replace(' ', '-')
    """<h$level id="$id">$title</h$level>"""
}
