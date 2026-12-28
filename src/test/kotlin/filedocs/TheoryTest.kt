package filedocs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TheoryTest {
    private fun page(location: String, html: String) =
        DocPage(DocSet(location.substringBefore('/'), "", "", "", 0), location.substringAfter('/'), html)

    private fun find(reference: DocPage, vararg paths: String, other: (String) -> DocPage? = { null }) =
        TheoryFinder(other).find(reference, DocsIndex((paths.toList() + reference.path).map { Entry(it, it) }))

    private fun guide(location: String, html: String, vararg paths: String, other: (String) -> DocPage? = { null }) =
        find(page(location, html), *paths, other = other)?.guide

    @Test
    fun `JavaScript guide comes from See also, then from the owner`() {
        val link = """<a href="https://developer.mozilla.org/en-US/docs/Web/JavaScript/Guide/Regular_expressions">Regular expressions</a>"""
        val see = """<h2 id="see_also">See also</h2>$link<div class="_attribution">"""
        assertEquals("mdn/Web/JavaScript/Guide/Regular_expressions", guide("javascript/global_objects/string/replace", see))
        assertEquals("mdn/Web/JavaScript/Guide/Indexed_collections", guide("javascript/global_objects/array/at", link, "global_objects/array"))
        assertNull(guide("javascript/global_objects/escape", link))
    }

    @Test
    fun `DOM guide belongs to the API of the interface`() {
        val using = """<h2 id="see_also">See also</h2><a href="../web_storage_api/using_the_web_storage_api">Using</a>"""
        assertEquals("dom/web_storage_api/using_the_web_storage_api", guide("dom/storage/getitem", using, "storage", "web_storage_api/using_the_web_storage_api"))
        val worker = """<p><strong>Note:</strong> This feature is available in <a href="web_workers_api">Web Workers</a>.</p>"""
        val api = "intersection_observer_api"
        val lead = """$worker<p>The interface of the <a href="intersection_observer_api">Intersection Observer API</a></p><h2 id="x">X</h2>"""
        assertEquals("dom/intersection_observer_api", guide("dom/intersectionobserver", lead, api))
        assertEquals("dom/intersection_observer_api", guide("dom/intersectionobserver/observe", "<p>x</p>", "intersectionobserver", api) { page(it, lead) })
        assertEquals("mdn/Learn_web_development/Core/Scripting/Events", guide("dom/element/click_event", "", "element"))
    }

    @Test
    fun `React guide has the version of the page`() {
        assertEquals("react~18/learn/state-a-components-memory", guide("react~18/reference/react/usestate", "", "learn/state-a-components-memory"))
        assertNull("not in this version", guide("react~18/reference/react/usecallback", ""))
    }

    @Test
    fun `Node theory is the introduction, the sections around and the returned class`() {
        val text = "word ".repeat(100)
        val html = """<h2 id="file-system">File system</h2><p>Intro $text</p><h3 id="promise-example">Promise example</h3><p>$text</p>
            <h3 id="promises-api">Promises API</h3><p>Around $text</p><h4 id="class-x">Class: X</h4><p>Class $text</p>
            <h4 id="open">open()</h4><a href="#class-x">X</a><h4 id="close">close()</h4><p>Other $text</p>"""
        val theory = find(page("node~22_lts/fs#open", html), "fs", "fs#promises-api", "fs#class-x", "fs#close")!!
        assertNull(theory.guide)
        val parts = theory.overviews().map { it.html }
        assertEquals(listOf("Intro", "Around", "Class"), parts.map { Regex("Intro|Around|Class(?= word)").find(it)!!.value })
        assertTrue("promise-example" in parts[0] && parts.none { "Other" in it })
    }

    @Test
    fun `JavaScript theory includes the description of the class`() {
        val array = page("javascript/global_objects/array", """<h1>Array</h1><h2 id="description">Description</h2><p>Arrays are resizable.</p><h2 id="x">X</h2>""")
        val overview = find(page("javascript/global_objects/array/map", ""), "global_objects/array") { array }!!.overviews().single()
        assertEquals("""<h2 id="filedocs-about">About Array</h2><p>Arrays are resizable.</p>""", overview.html)
    }

    @Test
    fun `related guides, most linked first`() {
        val html = """<a href="../../learn/b#x">b</a><a href="../../learn/a">a</a><a href="../../learn/a#y">a</a><a href="usememo">m</a><a href="https://react.dev/">r</a>"""
        assertEquals(listOf("react/learn/a", "react/learn/b"), relatedGuides(page("react/reference/react/usestate", html)))
    }

    @Test
    fun `MDN article without buttons, hidden code and samples`() {
        val content = """<ul class=\"prev-next\"><li>Next</li></ul><p><a href=\"/en-US/docs/X\">x</a></p><pre class=\"brush: js notranslate\">a</pre><iframe src=\"about:blank\"></iframe>"""
        val json = """{"doc":{"titleHTML":"Using <code>p</code>","body":[{"type":"prose","value":{"id":null,"title":null,"isH3":false,"content":"$content"}},
            {"type":"prose","value":{"id":"c","title":"C","isH3":true,"content":"<p>c</p>"}},{"type":"specifications","value":{"title":"S"}}]}}"""
        val html = mdnHtml(json, "https://developer.mozilla.org/en-US/docs/G")
        assertTrue(html, html.startsWith("""<h1>Using <code>p</code></h1><p><a href="https://developer.mozilla.org/en-US/docs/X">x</a></p><pre data-language="js">a</pre><h3 id="c">C</h3><p>c</p><div class="_attribution">"""))
    }

    @Test
    fun `MDN links the plugin can show`() {
        val mdn = "https://developer.mozilla.org/en-US/docs"
        assertEquals(listOf("dom/element/closest#syntax", "dom/window/element/closest#syntax"), mdnLocations("$mdn/Web/API/Element/closest#syntax"))
        assertEquals("javascript/global_objects/promise", mdnLocations("$mdn/Web/JavaScript/Reference/Promise")[1])
        assertEquals(listOf("mdn/Web/JavaScript/Guide/Using_promises#chaining"), mdnLocations("$mdn/Web/JavaScript/Guide/Using_promises#chaining"))
        assertEquals(emptyList<String>(), mdnLocations("$mdn/Web/CSS/Reference/color"))
    }
}
