package filedocs

import java.text.Normalizer

/** A piece of code to use right away. @param note plain text; only `code` in it is special */
class Snippet(
    val topic: String, val title: String, val note: String, val language: String, val code: String,
    private val own: Set<String>, private val plain: Set<String>, private val shared: Set<String>,
) {
    /** The lower, the better: a word of its own and of its topic, then of one of them, then one without its accents, then the start of one. Null unless every word of the query is there. */
    fun rank(query: List<String>): Int? = query.sumOf { word ->
        when {
            word in own && word in shared -> 0
            word in own || word in shared -> 1
            word in plain -> 2
            own.any { it.startsWith(word) } || plain.any { it.startsWith(word) } -> 3
            shared.any { it.startsWith(word) } -> 4
            else -> return null
        }
    }

    /** Its own words, without those of its topic. */
    val words = own + plain

    /** A piece of JSX, which only fits into other JSX. */
    val isMarkup = (language == "jsx" || language == "tsx") && (code.startsWith("<") || code.startsWith("{"))

    /** What the only line assigns: `new Date()` for `const now = new Date(); // …`. */
    val value: String? = VALUE.matchEntire(code)?.groupValues?.get(1)

    private companion object {
        val VALUE = Regex("""const \w+ = (.*?);(?: +//.*)?""")
    }
}

/** The snippets that come with the plugin, from the files in snippets/. They need no network. */
object Snippets {
    private const val MAX_HITS = 20
    private val SNIPPET = Regex("""(.*?) \| (.*)\n([\s\S]*?)```(\w+)\n([\s\S]*?)\n```\s*""")

    /** Among equally good results, those of the earlier file come first. */
    private val FILES = listOf("basics", "values", "collections", "code", "react", "browser", "css", "html", "server", "tools")

    val all: List<Snippet> by lazy { FILES.flatMap { parse(Snippets::class.java.getResource("/filedocs/snippets/$it.md")!!.readText().replace("\r\n", "\n")) } }

    fun search(query: String): List<Snippet> {
        val words = words(query)
        if (query.length < 2 || words.isEmpty()) return emptyList()
        return all.mapNotNull { snippet -> (if (words(snippet.title) == words) -1 else snippet.rank(words))?.let { it to snippet } }.sortedBy { it.first }.take(MAX_HITS).map { it.second }
    }

    /** For a word that is being typed. The topic does not count: it would offer everything about arrays for `arr`. */
    fun suggest(prefix: String): List<Snippet> {
        val word = words(prefix).singleOrNull() ?: return emptyList()
        return all.filter { snippet -> snippet.words.any { it.startsWith(word) } }.sortedBy { it.rank(listOf(word)) }
    }

    /** All snippets of the topic, so that a similar one is at hand. The id of each heading is the position of the snippet. */
    fun view(topic: String): DocView {
        val html = all.filter { it.topic == topic }.withIndex().joinToString("") { (i, snippet) ->
            val note = escape(snippet.note).replace(Regex("`([^`]+)`"), "<code>$1</code>")
            """<h2 id="${anchor(i)}">${escape(snippet.title)}</h2>""" + (if (note.isEmpty()) "" else "<p>$note</p>") + """<pre data-language="${snippet.language}">${escape(snippet.code)}</pre>"""
        }
        val body = docBody(html, theory = true)
        return DocView(PageHeader(topic, "Mẫu code", emptyList()), body.html, body.codes)
    }

    fun anchor(snippet: Snippet) = anchor(all.filter { it.topic == snippet.topic }.indexOf(snippet))

    private fun anchor(position: Int) = "snippet-$position"

    private fun parse(text: String): List<Snippet> {
        var topic = ""
        var shared = emptySet<String>()
        return text.split(Regex("(?m)^(?=#{1,2} )")).filter(String::isNotBlank).mapNotNull { part ->
            if (!part.startsWith("## ")) {
                topic = part.substringAfter("# ").substringBefore(" | ")
                shared = words(part).toSet() + plain(part)
                return@mapNotNull null
            }
            val (title, keywords, note, language, code) = requireNotNull(SNIPPET.matchEntire(part.removePrefix("## "))) { part }.destructured
            Snippet(topic, title, note.trim(), language, code, words("$title $keywords").toSet(), plain("$title $keywords"), shared)
        }
    }

    private fun words(text: String): List<String> =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFC).split(Regex("[^\\p{L}\\d]+")).filter(String::isNotEmpty)

    /** Without accents: "tien" finds "tiền" and "tiếng", but "tiền" only itself. */
    private fun plain(text: String): Set<String> =
        words(text).map { Normalizer.normalize(it, Normalizer.Form.NFD).replace(Regex("\\p{M}"), "").replace('đ', 'd') }.toSet()
}
