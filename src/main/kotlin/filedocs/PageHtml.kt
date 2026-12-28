package filedocs

// Turns DevDocs pages into the page the tool window shows. Strings only, so that a plain unit test can run it on saved pages.

/** Fake origin for links between DevDocs pages; the panel intercepts them. Never requested over the network. */
const val INTERNAL_URL = "https://filedocs.invalid/"

/** Prefix of links that are commands. No DevDocs slug starts with "!". */
private const val ACTION_URL = "$INTERNAL_URL!"
const val INSERT_URL = "${ACTION_URL}insert/"
const val COPY_URL = "${ACTION_URL}copy/" // + index into DocBody.codes
const val TRANSLATE_URL = "${ACTION_URL}translate"
const val VIETNAMESE_URL = "${ACTION_URL}vietnamese"
const val ENGLISH_URL = "${ACTION_URL}english"
const val REFERENCE_URL = "${ACTION_URL}reference"
const val THEORY_URL = "${ACTION_URL}theory"

enum class Tone { PLAIN, GOOD, WARNING }

class Badge(val text: String, val tone: Tone = Tone.PLAIN, val hint: String = "")

class TocEntry(val id: String, val title: String)

class DocBody(
    val html: String,
    /** Text of the page or section heading, e.g. `Array.prototype.map()`. */
    val title: String,
    val badges: List<Badge>,
    /** Text of each code block, for the copy links. */
    val codes: List<String>,
    /** The page this one was made from, e.g. on developer.mozilla.org. */
    val sourceUrl: String?,
)

/**
 * @param source where the docs come from, e.g. `React 18.3.1 › Hooks`
 * @param wholePage link to the page when only a section of it is shown
 */
class PageHeader(val name: String, val source: String, val badges: List<Badge>, val usages: Int = 0, val wholePage: String? = null)

private val DOTALL = RegexOption.DOT_MATCHES_ALL
private val TAG = Regex("<[^>]*>")
private val ATTRIBUTION = Regex("""<div class="_attribution">.*""", DOTALL)
private val SOURCE_URL = Regex("""<a href="([^"]*)" class="_attribution-link">""")
private val HEADING_ANCHOR = Regex("""\s*<a href="#[^"]*" aria-label="[^"]*"[^>]*>\s*<svg.*?</svg>\s*</a>""", DOTALL)
private val HEADING_LINKS = Regex("""<div class="_heading-links">.*?</div>""", DOTALL)
/** Only on pages taken from developer.mozilla.org itself: the language label above a code block, and previous/next links. */
private val MDN_CHROME = Regex("""<div class="example-header">.*?</div>|<ul class="prev-next">.*?</ul>""", DOTALL)
private val FIRST_HEADING = Regex("""^\s*(?:<div>\s*)?<h([1-6])\b[^>]*>(.*?)</h\1>""", DOTALL)
private val MDN_TITLE = Regex("""^(?:([\w.]+): )?(.+?) (CSS property|CSS function|CSS type|static method|static property|method|property|event|constructor|interface)$""")
private val BASELINE = Regex("""<details class="baseline-indicator (\w+)">.*?<div class="status-title">(.*?)</div>.*?<div class="extra">(.*?)</div>\s*</details>""", DOTALL)
private val PAGE_CONTENTS = Regex("""<ul>\s*<li>\s*<a href="#[^"]*">.*?</ul>\s*<hr>""", DOTALL)
private val LODASH_SINCE = Regex("""<h4>Since</h4>\s*<p>([^<]*)</p>""")
private val NODE_METADATA = Regex("""<div class="api_metadata">\s*(?:<span>[^<]*</span>\s*)*(?:<details class="changelog">.*?</details>\s*)?</div>""", DOTALL)
private val ADDED_IN = Regex("""Added in: (v[\d.]+)""")
private val DEPRECATED_IN = Regex("""Deprecated in: (v[\d.]+)""")
private val HISTORY_TABLE = Regex("""<table>.*</table>""", DOTALL)
/** Node lists the parameters first and says what the function does after them. */
private val NODE_SUMMARY = Regex("""^((?:\s*<pre\b[^>]*>.*?</pre>)?\s*(?:<div class="api_stability.*?</div>)?\s*)(<ul>.*?</ul>)\s*(<p>.*?</p>)""", DOTALL)
private val HEADING_TAG = Regex("""(</?h)([1-6])\b""")
private val STABILITY = Regex("""<div class="api_stability api_stability_(\d)">\s*<a\b[^>]*>[^<]*</a>\s*(?:- )?(.*?)</div>""", DOTALL)
/** MDN status notices are long boilerplate, and DevDocs may repeat them. */
private val REPEATED_NOTICE = Regex("""(<div class="notecard \w+">.*?</div>)\s*\1""", DOTALL)
private val STATUS_NOTICE = Regex("""<div class="notecard (deprecated|nonstandard)">\s*<p>(<strong>[^<]*</strong>[^.<]*\.)\s+(.*?)</p>\s*</div>""", DOTALL)
private val FOLDED_SECTION = Regex("""<h2 id="(specifications|browser_compatibility)">(.*?)</h2>(.*?)(?=<h2\b|$)""", DOTALL)
private val CHALLENGES = Regex("""<div class="note">\s*<h4>(Try out some challenges)</h4>(.*)</div>\s*$""", DOTALL)
private val PARAMETER = Regex("""<li>\s*(<code\b[^>]*>[^<]+</code>|(?:Returns|Type|Extends)(?=:))(:?)(?:((?:\s*\|?\s*<a\b[^>]*>(?:<code>)?&lt;[^<]*(?:</code>)?</a>)+)|\s*<em>\(([^<]*)\)</em>:?)?\s*""")
private val NODE_TYPE = Regex("""(<a\b[^>]*>(?:<code>)?)&lt;([^<]*?)&gt;""")
private val CODE_BLOCK = Regex("""<pre\b([^>]*)>(.*?)</pre>""", DOTALL)
private val CODE_LANGUAGE = Regex("""data-language="(\w+)"|brush: (\w+)""")
private val NODE_COPY_LABEL = Regex("""(?:\n[a-z]*| )copy\s*$""")
private val TRAILING_SPACE = Regex("""[ \t]+(?=\n)""")
private val BLANK_LINES = Regex("""\n{3,}""")
private val IMAGE = Regex("""(<img\b[^>]*\bsrc=")([^"]*)/([^"/]*)(?=")""")
private val HEADING = Regex("""<h([2-6])\b[^>]*\bid="([^"]+)"[^>]*>(.*?)</h\1>""", DOTALL)

/** Longer blocks show their first lines and a "show all" bar. Must match `--fold` in page.css. */
private const val FOLD_LINES = 24

/**
 * @param section [html] is one section of [page], so its heading is the signature
 * @param theory [html] is an article: its heading stays
 * @param name what the index calls the page. A first heading that is not the title and says something else belongs to the text
 * @param codes collects the text of each code block, for the copy links
 */
fun docBody(
    html: String, node: Boolean = false, section: Boolean = false, theory: Boolean = false, page: String = html,
    codes: MutableList<String> = mutableListOf(), contents: Boolean = true, name: String? = null,
): DocBody {
    val badges = mutableListOf<Badge>()
    val folded = StringBuilder()
    var body = html.replace(ATTRIBUTION, "").replace(HEADING_ANCHOR, "").replace(HEADING_LINKS, "").replace(MDN_CHROME, "").replace(" tabindex=\"-1\"", "")

    var title = ""
    if (!theory) body = body.replace(FIRST_HEADING) {
        title = text(it.groupValues[2])
        if (!section && it.groupValues[1] != "1" && name != null && title != name) {
            title = name
            return@replace it.value
        }
        if (section && '(' in title) """<pre data-language="ts" class="signature">${it.groupValues[2].replace(TAG, "")}</pre>""" else ""
    }

    var baseline = ""
    body = body.replace(BASELINE) {
        val (level, status, details) = it.destructured
        val limited = level == "not"
        baseline = details
        val label = text(status).removePrefix("Baseline ")
        badges += if (limited) Badge(label, Tone.WARNING, text(details)) else Badge("Baseline: ${label.lowercase()}", Tone.GOOD, text(details))
        ""
    }
    body = body.replaceFirst(PAGE_CONTENTS, "").replace("<hr>", "")
    if (section) body = body.replace(LODASH_SINCE) { badges += Badge("since ${it.groupValues[1]}"); "" }
    if (section) NODE_METADATA.find(body)?.let {
        ADDED_IN.find(it.value)?.let { added -> badges += Badge("since ${added.groupValues[1]}") }
        DEPRECATED_IN.find(it.value)?.let { since -> badges += Badge("deprecated since ${since.groupValues[1]}", Tone.WARNING) }
        HISTORY_TABLE.find(it.value)?.let { table -> folded.append(fold("History", table.value)) }
        body = body.removeRange(it.range)
    }
    if (section && node) body = body.replace(NODE_SUMMARY) {
        val (before, parameters, summary) = it.destructured
        // The next paragraph can belong to another section.
        if ("<h" in parameters) it.value else before + summary + parameters
    }
    val top = HEADING_TAG.findAll(body).minOfOrNull { it.groupValues[2].toInt() } ?: 2
    if (top > 2) body = body.replace(HEADING_TAG) { it.groupValues[1] + (it.groupValues[2].toInt() - top + 2) }
    body = body.replace(STABILITY) {
        val (level, note) = it.destructured
        when (level) {
            "0" -> """<div class="notecard deprecated"><p><strong>Deprecated</strong>${note.removePrefix("Deprecated")}</p></div>"""
            "1" -> """<div class="notecard experimental"><p><strong>Experimental</strong> ${note.removePrefix("Experimental")}</p></div>"""
            "3" -> """<div class="notecard note"><p><strong>Legacy</strong>${note.removePrefix("Legacy")}</p></div>"""
            else -> "" // stable is the normal case
        }
    }
    body = body.replace(REPEATED_NOTICE, "$1").replace(STATUS_NOTICE, """<details class="notecard $1"><summary>$2</summary>$3</details>""")
    body = body.replace(FOLDED_SECTION) { fold(it.groupValues[2], (if (it.groupValues[1] == "browser_compatibility") baseline else "") + it.groupValues[3], it.groupValues[1]) }
    body = body.replace(CHALLENGES) { fold(it.groupValues[1], it.groupValues[2]) }

    body = body.replace(PARAMETER) {
        val (name, colon, types, plainType) = it.destructured
        if (colon.isEmpty() && types.isEmpty() && plainType.isEmpty()) return@replace it.value
        val type = types.replace(NODE_TYPE, "$1$2").ifEmpty { plainType }.trim()
        """<li class="param"><div class="sig">$name${if (type.isEmpty()) "" else " <span class=\"type\">$type</span>"}</div>"""
    }

    val sourceUrl = SOURCE_URL.find(page)?.groupValues?.get(1)
    // DevDocs resolves MDN's relative image links against the parent page, which answers 404.
    if (sourceUrl != null) body = body.replace(IMAGE) {
        val (start, folder, file) = it.destructured
        if (folder == sourceUrl.substringBeforeLast('/')) "$start$sourceUrl/$file" else it.value
    }

    if (contents) body = withContents(body)
    body = body.replace(CODE_BLOCK) {
        val (attributes, content) = it.destructured
        val language = CODE_LANGUAGE.find(attributes)?.groupValues?.drop(1)?.first(String::isNotEmpty).orEmpty()
        var code = unescape(content.replace(TAG, ""))
        if (node) code = code.replace(NODE_COPY_LABEL, "")
        // lodash: every space is a no-break space, a blank line holds one, and an empty line is only a line end.
        if ('\u00a0' in code) code = code.replace("\n\n", "\n").replace('\u00a0', ' ')
        codeBlock(code.replace(TRAILING_SPACE, "").replace(BLANK_LINES, "\n\n").trim('\n').trimEnd(), language, "class=\"signature\"" in attributes, codes)
    }
    return DocBody(body + folded, title, badges, codes, sourceUrl)
}

/** `Element: closest() method` becomes `Element.closest()` and `method`. */
fun nameAndKind(title: String): Pair<String, String?> {
    MDN_TITLE.find(title)?.let {
        val (owner, name, kind) = it.destructured
        if (owner == "Window") return name to if (kind == "method") "function" else kind
        return (if (owner.isEmpty() || name.startsWith(owner)) name else "$owner.$name") to kind
    }
    for (kind in listOf("Class", "Event")) if (title.startsWith("$kind: ")) return title.substringAfter(": ").trim('\'') to kind.lowercase()
    val name = title.substringBefore('(').replace(TYPE_PARAMETERS, "").removePrefix("new ") + if ('(' in title) "()" else ""
    val kind = when {
        title.startsWith("new ") -> "constructor"
        Regex("""use[A-Z]\w*""").matches(title) -> "Hook"
        ".prototype." in title -> if ('(' in title) "method" else "property"
        '(' in title && ' ' !in name -> "function"
        else -> null
    }
    return (if (' ' in name) title else name) to kind
}

private val TYPE_PARAMETERS = Regex("""(?<=\w)<.*""")

private fun fold(title: String, content: String, id: String? = null) =
    """<details class="fold"><summary><h2${id?.let { " id=\"$it\"" }.orEmpty()}>$title</h2></summary>$content</details>"""

/** Lists the two highest heading levels before the first heading. Long lists of examples are only counted. */
private fun withContents(body: String): String {
    val headings = HEADING.findAll(body).toList()
    val top = headings.minOfOrNull { it.level } ?: return body
    val entries = mutableListOf<TocEntry>()
    var i = 0
    while (i < headings.size) {
        val heading = headings[i++]
        val children = headings.drop(i).takeWhile { it.level > heading.level }
        i += children.size
        val nested = children.filter { it.level == top + 1 }
        val few = heading.level > top || nested.size <= MAX_NESTED
        entries += heading.entry(if (few) "" else " (${nested.size})")
        if (few) nested.mapTo(entries) { it.entry() }
    }
    val distinct = entries.distinctBy { it.id }
    if (distinct.size < 3) return body
    val list = distinct.joinToString("") { """<li><a href="#${escape(it.id)}">${escape(it.title)}</a></li>""" }
    return StringBuilder(body).insert(headings.first().range.first, """<details class="toc"><summary>On this page</summary><ul>$list</ul></details>""").toString()
}

private const val MAX_NESTED = 3
private val MatchResult.level get() = groupValues[1].toInt()
private fun MatchResult.entry(suffix: String = "") = TocEntry(groupValues[2], text(groupValues[3]) + suffix)

private fun text(html: String) = unescape(html.replace(TAG, "")).replace(Regex("""\s+"""), " ").trim()

private val ENTITY = Regex("""&(?:#(\d+)|#x([\da-fA-F]+)|(lt|gt|amp|quot|apos|nbsp));""")
private val NAMED = mapOf("lt" to "<", "gt" to ">", "amp" to "&", "quot" to "\"", "apos" to "'", "nbsp" to " ")

fun unescape(html: String) = html.replace(ENTITY) {
    val (decimal, hex, name) = it.destructured
    val code = if (hex.isNotEmpty()) hex.toIntOrNull(16) else decimal.toIntOrNull()
    NAMED[name] ?: if (code != null && Character.isValidCodePoint(code)) Character.toString(code) else it.value
}

fun escape(text: String) = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

// ---- code blocks

private const val KEYWORDS = "abstract|as|async|await|break|case|catch|class|const|continue|debugger|declare|default|delete|do|else|enum|export|extends|" +
    "false|finally|for|from|function|if|implements|import|in|instanceof|interface|keyof|let|new|null|of|private|protected|public|readonly|return|" +
    "satisfies|static|super|switch|this|throw|true|try|type|typeof|undefined|var|void|while|yield"
// Unrolled and possessive loops: Java matches the others recursively and would overflow the stack on a long string.
private const val STRINGS = """"[^"\\\n]*(?:\\.[^"\\\n]*)*+"|'[^'\\\n]*(?:\\.[^'\\\n]*)*+'"""
private const val NUMBERS = """(?<![\w$])(?:0[xXbBoO][\da-fA-F_]+|\d[\d_]*(?:\.\d+)?(?:[eE][+-]?\d+)?)n?\b"""

// Groups: 1 comment, 2 string, 3 number, 4 keyword, 5 call, 6 tag.
private const val SCRIPT = """(//[^\n]*|/\*[\s\S]*?\*/)|($STRINGS|`[^`\\]*(?:\\[\s\S][^`\\]*)*+`)|($NUMBERS)|(?<![\w$.])($KEYWORDS)(?![\w$]|\s*:)|(?<![\w$])([A-Za-z_$][\w$]*)(?=\()"""
private val TOKENS: Map<String, Regex> = buildMap {
    val script = Regex("$SCRIPT|(?!)()")
    for (language in listOf("js", "javascript", "ts", "typescript", "mjs", "cjs", "json")) put(language, script)
    val markup = Regex("""$SCRIPT|(?<![\w$)])(</?[A-Za-z][\w.:-]*|</?>|/>)""")
    for (language in listOf("jsx", "tsx")) put(language, markup)
    put("html", Regex("""(<!--[\s\S]*?-->)|($STRINGS)|(?!)()|(?!)()|(?!)()|(</?[A-Za-z][\w:-]*|/?>)"""))
    put("css", Regex("""(/\*[\s\S]*?\*/)|($STRINGS)|((?<![\w-])\d[\d.]*(?:[a-z]+|%)?)|(@[\w-]+)|([\w-]+)(?=\()|(?!)()"""))
}
private val TOKEN_CLASSES = listOf("c", "s", "n", "k", "f", "t")

private fun codeBlock(code: String, language: String, signature: Boolean, codes: MutableList<String>): String {
    val tokens = TOKENS[language]
    val content = if (tokens == null) escape(code) else lines(code, tokens)
    if (signature) return """<pre class="signature"><code>$content</code></pre>"""
    codes += code
    val count = code.count { it == '\n' } + 1
    val long = count > FOLD_LINES * 4 / 3
    return """<div class="code${if (long) " long" else ""}${if (tokens == null) " plain" else ""}"><pre><code>$content</code></pre>""" +
        (if (long) """<details class="more"><summary><span>Show all $count lines</span><span>Show less</span></summary></details>""" else "") +
        """<a class="copy" href="$COPY_URL${codes.lastIndex}" aria-label="Copy code">Copy</a><a class="copy insert" href="$INSERT_URL${codes.lastIndex}" aria-label="Insert code at the caret">Insert</a></div>"""
}

/** One element per line: a line that wraps in the narrow tool window continues under its own indentation (`--i`). */
private fun lines(code: String, tokens: Regex): String {
    val html = StringBuilder()
    var end = 0
    // A token that spans lines (block comment, template) is closed and reopened, because every line is an element of its own.
    fun add(text: String, css: String?) {
        text.split('\n').forEachIndexed { i, part ->
            if (i > 0) html.append('\n')
            if (part.isNotEmpty()) html.append(if (css == null) escape(part) else """<i class="$css">${escape(part)}</i>""")
        }
    }
    for (token in tokens.findAll(code)) {
        add(code.substring(end, token.range.first), null)
        add(token.value, TOKEN_CLASSES[(1..6).first { token.groups[it] != null } - 1])
        end = token.range.last + 1
    }
    add(code.substring(end), null)
    return html.split('\n').zip(code.split('\n')).joinToString("") { (line, source) ->
        val indent = source.length - source.trimStart().length
        """<span class="l"${if (indent == 0) "" else " style=\"--i:$indent\""}>$line${"\n"}</span>"""
    }
}

// ---- page

private fun headerHtml(header: PageHeader, theory: Boolean?, language: String): String {
    val badges = header.badges.joinToString("") {
        val hint = if (it.hint.isEmpty()) "" else " title=\"${escape(it.hint)}\""
        """<span class="badge ${it.tone.name.lowercase()}"$hint>${escape(it.text)}</span>"""
    }
    val usages = if (header.usages == 0) "" else "<span>Used ${header.usages}× in this file</span>"
    val wholePage = header.wholePage?.let { """<a href="${escape(it)}">Full page</a>""" }.orEmpty()
    fun tab(name: String, url: String, current: Boolean) = """<a href="$url"${if (current) " aria-current=\"page\"" else ""}>$name</a>"""
    val tabs = theory?.let { """<nav class="tabs" aria-label="View">${tab("Reference", REFERENCE_URL, !it)}${tab("Theory", THEORY_URL, it)}</nav>""" }.orEmpty()
    return """<div class="top"><div class="crumb"><span>${escape(header.source)}</span><span class="links">$wholePage$language</span></div><h1${if (' ' in header.name) " class=\"words\"" else ""}>${escape(header.name)}</h1>""" +
        """<div class="chips">$badges$usages</div></div>$tabs"""
}

/**
 * @param theory which tab is open; null hides the tabs
 * @param language HTML of the control for the translation
 */
fun pageHtml(header: PageHeader?, theory: Boolean?, body: String, footer: String, language: String = "") =
    header?.let { headerHtml(it, theory, language) }.orEmpty() + "<main>$body</main>" + if (footer.isEmpty()) "" else "<footer>$footer</footer>"
