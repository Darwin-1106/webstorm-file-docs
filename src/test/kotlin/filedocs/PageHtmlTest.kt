package filedocs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The snippets are cut from real DevDocs pages. */
class PageHtmlTest {
    @Test
    fun `copy label of Node code blocks is not code`() {
        fun code(end: String) = docBody("<pre data-language=\"js\">read();$end</pre>", node = true).codes.single()
        for (end in listOf(" copy", "\nmjscopy", "\ncopy", "")) assertEquals("read();", code(end))
        assertEquals("await copy", docBody("<pre data-language=\"js\">await copy</pre>").codes.single())
    }

    @Test
    fun `lodash code has real spaces and line ends`() {
        val code = docBody("<pre data-language=\"javascript\">var\u00a0a\u00a0=\u00a01;\n\nb();\n\u00a0\nc();</pre>").codes.single()
        assertEquals("var a = 1;\nb();\n\nc();", code)
    }

    @Test
    fun `parameter with types`() {
        val html = docBody("<ul><li>\n<code>path</code> <a href=\"s\" class=\"type\">&lt;string&gt;</a> | <a href=\"u\" class=\"type\">&lt;URL&gt;</a> filename</li></ul>").html
        assertTrue(html, "<li class=\"param\"><div class=\"sig\"><code>path</code> <span class=\"type\"><a href=\"s\" class=\"type\">string</a> | <a href=\"u\" class=\"type\">URL</a></span></div>filename</li>" in html)
        val sentence = "<li><code>useState</code> is a Hook</li>"
        assertTrue(sentence in docBody(sentence).html)
    }

    @Test
    fun `section shows signature, summary, then parameters, and folds its history`() {
        val body = docBody(
            """<h4 id="f"><code>fs.f(a)</code></h4> <div class="api_metadata"> <details class="changelog"><summary>History</summary> <table><tr><td><p><span>Added in: v0.1.29</span></p></td></tr></table> </details> </div>""" +
                """ <ul> <li><code>a</code> <a class="type">&lt;string&gt;</a></li> </ul> <p>Does it.</p> <h5 id="x">Details</h5>""",
            node = true, section = true,
        )
        val order = listOf("class=\"signature\"", "Does it.", "class=\"param\"", "<h2 id=\"x\"", "class=\"fold\"").map(body.html::indexOf)
        assertEquals(order.sorted(), order)
        assertFalse(-1 in order)
        assertEquals(listOf("since v0.1.29"), body.badges.map { it.text })
        assertEquals("fs.f(a)", body.title)
    }

    @Test
    fun `text after the version of a section stays`() {
        val metadata = """<h4 id="on">emitter.on(name)</h4> <div class="api_metadata"> <span>Added in: v0.1.101</span> </div>"""
        val body = docBody("""$metadata <p>Adds a listener.</p> <div><details open><summary>JavaScript modules</summary><pre>a</pre></details> </div>""", node = true, section = true)
        assertTrue(body.html, "Adds a listener." in body.html)
        assertEquals(listOf("since v0.1.101"), body.badges.map { it.text })
    }

    @Test
    fun `markup in code is escaped once and tokens keep their text`() {
        val body = docBody("<pre data-language=\"jsx\"><span>const</span> a = <span>&lt;</span>b c=\"&amp;lt;\"/&gt;; `x\n  y`</pre>")
        assertEquals("const a = <b c=\"&lt;\"/>; `x\n  y`", body.codes.single())
        assertEquals(body.codes.single(), unescape(body.html.substringAfter("<code>").substringBefore("</code>").replace(Regex("<[^>]*>"), "")).trimEnd())
    }

    @Test
    fun `entities`() = assertEquals("<é' &#99999999; &#99999999999;", unescape("&lt;&#233;&#x27; &#99999999; &#99999999999;"))

    @Test
    fun `names and kinds`() {
        assertEquals("Element.closest()" to "method", nameAndKind("Element: closest() method"))
        assertEquals("fetch()" to "function", nameAndKind("Window: fetch() method"))
        assertEquals("fs.readFile()" to "function", nameAndKind("fs.readFile(path[, options], callback)"))
        assertEquals("EventEmitter" to "class", nameAndKind("Class: EventEmitter"))
        assertEquals("useState" to "Hook", nameAndKind("useState"))
        assertEquals("flex" to "CSS property", nameAndKind("flex CSS property"))
        assertEquals("Optional chaining (?.)" to null, nameAndKind("Optional chaining (?.)"))
    }

    @Test
    fun `contents list counts long groups and stands before the first heading`() {
        fun h(level: Int, id: String) = """<h$level id="$id">${id.uppercase()}</h$level>"""
        val html = docBody("<h1>T</h1><p>Lead</p>" + h(2, "a") + h(3, "a1") + h(3, "a2") + h(2, "b") + (1..5).joinToString("") { h(3, "b$it") }).html
        assertEquals(listOf("A", "A1", "A2", "B (5)"), Regex("""<li><a href="#\w+">(.*?)</a>""").findAll(html).map { it.groupValues[1] }.toList())
        assertTrue(html, html.startsWith("<p>Lead</p><details class=\"toc\">"))
        assertFalse("toc" in docBody("<h1>T</h1>" + h(2, "a") + h(2, "b")).html)
    }

    @Test
    fun `long strings do not overflow the stack`() {
        for (quote in listOf("\"", "'", "`")) for (end in listOf(quote, ""))
            docBody("<pre data-language=\"js\">" + quote + "\\n ".repeat(50_000) + end + "</pre>")
    }

    @Test
    fun `deprecated in Node, names with type parameters, and a summary of another section`() {
        val html = """<h4 id="a">a()</h4> <div class="api_metadata"> <span>Added in: v1.4.1</span><span>Deprecated in: v17.0.0, v16.12.0</span> </div> <ul><li>X</li></ul><h5 id="b">b</h5><ul><li>Y</li></ul><p>About b.</p>"""
        val body = docBody(html, node = true, section = true)
        assertEquals(listOf("since v1.4.1", "deprecated since v17.0.0"), body.badges.map { it.text })
        assertTrue(body.html, body.html.indexOf("About b.") > body.html.indexOf("id=\"b\""))
        assertEquals("cold()" to "function", nameAndKind("cold<T = string>(marbles: string)"))
        assertEquals("<Suspense>" to null, nameAndKind("<Suspense>"))
    }
}
