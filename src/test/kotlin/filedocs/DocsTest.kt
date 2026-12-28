package filedocs

import filedocs.Origin.DevDocs.DOM
import filedocs.Origin.DevDocs.JAVASCRIPT
import filedocs.Origin.DevDocs.NODE
import filedocs.Origin.DevDocs.REACT
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.IOException

class DocsTest {
    @get:Rule
    val temp = TemporaryFolder()

    private fun index(vararg entries: Pair<String, String>) = DocsIndex(entries.map { Entry(it.first, it.second) })
    private fun DocsIndex.path(origin: Origin, module: String?, owner: String?, name: String, static: Boolean = false) =
        find(ApiSymbol(origin, module, owner, name, static))?.path

    @Test
    fun `JavaScript owners`() {
        val index = index(
            "Array.map" to "map", "Array.from" to "from", "TypedArray.map" to "typed", "Intl.numberFormat.format" to "format", "Intl.numberFormat" to "nf",
        )
        assertEquals("map", index.path(JAVASCRIPT, null, "ReadonlyArray", "map"))
        assertEquals("from", index.path(JAVASCRIPT, null, "ArrayConstructor", "from", static = true))
        assertEquals("typed", index.path(JAVASCRIPT, null, "Uint8ClampedArray", "map"))
        assertEquals("format", index.path(JAVASCRIPT, "Intl", "NumberFormat", "format"))
        assertEquals("nf", index.path(JAVASCRIPT, "Intl", null, "NumberFormat"))
        assertNull(index.path(JAVASCRIPT, null, "Set", "map"))
    }

    @Test
    fun `DOM statics, mixins and events`() {
        val index = index(
            "Response.json static" to "static", "Response.json" to "instance", "console.log static" to "log", "Window.fetch" to "fetch",
            "Element.click event" to "click", "Element.querySelector" to "query", "EventTarget.addEventListener" to "listen",
        )
        assertEquals("instance", index.path(DOM, null, "Body", "json"))
        assertEquals("static", index.path(DOM, null, "Response", "json", static = true))
        assertEquals("log", index.path(DOM, null, "Console", "log"))
        assertEquals("fetch", index.path(DOM, null, null, "fetch"))
        assertEquals("click", index.path(DOM, null, "GlobalEventHandlers", "onclick"))
        assertEquals("query", index.path(DOM, null, "ParentNode", "querySelector"))
        assertEquals("listen", index.path(DOM, null, "HTMLElement", "addEventListener"))
    }

    @Test
    fun `Node pages and React names`() {
        val index = index(
            "fs.readFile()" to "fs#a", "fsPromises.readFile()" to "fs#b", "server.listen()" to "http#listen", "server.listen()" to "net#listen",
            "emitter.on()" to "events#on", "File system" to "fs", "process.env" to "environment_variables#e", "process.env" to "process#env",
        )
        assertEquals("fs#a", index.path(NODE, "fs", null, "readFile"))
        assertEquals("fs#b", index.path(NODE, "fs/promises", null, "readFile"))
        assertEquals("net#listen", index.path(NODE, "net", "Server", "listen"))
        assertEquals("events#on", index.path(NODE, "events", "EventEmitter", "on"))
        assertEquals("process#env", index.path(NODE, "process", "Process", "env"))
        assertEquals("fs", index.path(NODE, "fs", null, ""))
        assertNull("ambiguous without a page", index.path(NODE, "tls", "Server", "listen"))
        assertEquals("reference/react/s", index("<Suspense>" to "reference/react/s").path(REACT, "React", null, "Suspense"))
        assertEquals("reference/react/f", index("<Fragment> (<>...</>)" to "reference/react/f").path(REACT, "React", null, "Fragment"))
    }

    @Test
    fun `no page rather than a wrong one`() {
        val react = index("target" to "reference/react-compiler/target", "<style>" to "reference/react-dom/components/style", "Children" to "reference/react/Children")
        assertNull(react.path(REACT, "React", "ChangeEvent", "target"))
        assertNull(react.path(REACT, "React", null, "target"))
        assertNull(react.path(REACT, "React", "HTMLAttributes", "style"))
        assertEquals("reference/react/Children", react.path(REACT, "React", "ReactChildren", "map"))
        assertNull(index("fs.close()" to "fs#close").path(NODE, "fs", "ReadStream", "close"))
    }

    @Test
    fun `Node statics, globals and emitters`() {
        val index = index(
            "Buffer.from()" to "buffer#bufferfrom-bufferalloc", "Buffer.from()" to "buffer#static-method-bufferfromarray", "buf.compare()" to "buffer#buf",
            "Buffer.compare()" to "buffer#static-method-buffercompare", "emitter.on()" to "events#on", "events.on()" to "events#static", "module.require()" to "modules#m",
            "require()" to "modules#requireid", "stats.isFile()" to "fs#isfile", "stream.pipeline()" to "stream#pipeline", "stream.Readable.from()" to "stream#from",
            "util.types.isDate()" to "util#isdate", "urlSearchParams.get()" to "url#get", "Process" to "process",
        )
        assertEquals("buffer#static-method-bufferfromarray", index.path(NODE, "buffer", "BufferConstructor", "from", static = true))
        assertEquals("buffer#static-method-buffercompare", index.path(NODE, "buffer", "BufferConstructor", "compare", static = true))
        assertEquals("events#static", index.path(NODE, "events", "EventEmitter", "on", static = true))
        assertEquals("events#on", index.path(NODE, "process", "Process", "on"))
        assertEquals("modules#requireid", index.path(NODE, "module", null, "require"))
        assertEquals("fs#isfile", index.path(NODE, "fs", "StatsBase", "isFile"))
        assertEquals("stream#pipeline", index.path(NODE, "stream/promises", null, "pipeline"))
        assertEquals("stream#from", index.path(NODE, "stream", "Readable", "from", static = true))
        assertEquals("util#isdate", index.path(NODE, "util/types", null, "isDate"))
        assertEquals("url#get", index.path(NODE, "url", "URLSearchParams", "get"))
        assertEquals("process", index.path(NODE, "process", null, "process"))
    }

    @Test
    fun `inherited DOM members and lowercase owners`() {
        val index = index("Node.textContent" to "text", "HTMLElement.click" to "click", "error.stack" to "stack", "CSS.escape static" to "escape")
        assertEquals("text", index.path(DOM, null, "Element", "textContent"))
        assertEquals("click", index.path(DOM, null, "HTMLInputElement", "click"))
        assertEquals("stack", index.path(JAVASCRIPT, null, "Error", "stack"))
        assertEquals("escape", index.path(DOM, "CSS", null, "escape"))
        assertEquals("Document", DocsIndex.ownerFor("ParentNode", "Document"))
        assertEquals("ParentNode", DocsIndex.ownerFor("ParentNode", "HTMLDivElement"))
    }

    @Test
    fun `README headings get GitHub ids and JSDoc loses IDE links`() {
        assertEquals("""<h2 id="style-types">Style <code>types</code>!</h2>""", withHeadingIds("<h2>Style <code>types</code>!</h2>"))
        assertEquals("""x<p>y</p><img src="data:a">""", withoutRemoteContent("""x<img alt='1' src='http://a/b'><p style="background:url(http://a)">y</p><img src="data:a">"""))
        assertEquals("a <code>T</code> b", withoutPsiLinks("""a <a href="psi_element://T"><code>T</code></a> b"""))
    }

    @Test
    fun `a bad response is not cached and does not hide an old copy`() {
        var body = "<!DOCTYPE html><p>Sign in"
        val store = DocsStore(temp.root.toPath()) { body }
        assertThrows(IOException::class.java) { store.page("javascript/a") }
        body = "[]"
        assertNull(store.page("javascript/a"))
    }

    @Test
    fun `an unwritable cache still shows the docs`() {
        val notADirectory = temp.newFile().toPath()
        val store = DocsStore(notADirectory) { if (it.endsWith("docs.json")) """[{"slug":"javascript"}]""" else "<h1>A</h1>" }
        assertEquals("<h1>A</h1>", store.page("javascript/a")?.html)
    }

    @Test
    fun `origin from declaration path`() {
        assertEquals(JAVASCRIPT, originOf("/ide/external/lib.es2015.core.d.ts", false))
        assertEquals(DOM, originOf("/p/node_modules/typescript/lib/lib.dom.iterable.d.ts", true))
        assertEquals(REACT, originOf("/ide/external/react.d.ts", false))
        assertEquals(NODE, originOf("/p/node_modules/@types/node/fs.d.ts", true))
        assertEquals(REACT, originOf("/p/node_modules/.pnpm/x/node_modules/react-dom/index.js", true))
        assertEquals(Origin.Package("@scope/pkg"), originOf("/p/node_modules/@types/scope__pkg/index.d.ts", true))
        assertEquals(Origin.Project, originOf("/p/src/lib.d.ts", true))
    }

    @Test
    fun `docs set follows the project's major version`() {
        val sets = listOf("react" to "19.3", "react~18" to "18.3.1", "react_native" to "0.89").map { DocSet(it.first, "", it.second, "", 0) }
        assertEquals("react~18", DocsStore.chooseSet(sets, "react", 18)?.slug)
        assertEquals("react", DocsStore.chooseSet(sets, "react", 0)?.slug)
        assertEquals("react", DocsStore.chooseSet(sets, "react", null)?.slug)
    }

    @Test
    fun `section ends at the next heading of its level`() {
        val html = """<h1>FS</h1><h3 id="ab">x</h3><h3 class="c" id="a">A</h3><p>1</p><h4 id="c">C</h4><p>2</p><h3 id="b">B</h3>"""
        assertEquals("""<h3 class="c" id="a">A</h3><p>1</p><h4 id="c">C</h4><p>2</p>""", sectionOf(html, "a"))
        assertNull(sectionOf(html, "missing"))
        val overloads = """<h4 id="get1">http.get(options)</h4> <h4 id="get2">http.get(url)</h4><p>Both.</p><h4 id="next">next</h4>"""
        assertEquals("""<h4 id="get1">http.get(options)</h4> <h4 id="get2">http.get(url)</h4><p>Both.</p>""", sectionOf(overloads, "get1"))
    }

    @Test
    fun `visited pages work offline`() {
        val online = mapOf(
            "https://devdocs.io/docs.json" to """[{"slug":"javascript","name":"JavaScript","attribution":"MDN"}]""",
            "https://documents.devdocs.io/javascript/index.json" to """{"entries":[{"name":"async","path":"statements/async_function*"},{"name":"other","path":"other"}]}""",
            "https://documents.devdocs.io/javascript/statements/async_function*.html" to "<h1>async</h1>",
        )
        fun symbol(name: String) = ApiSymbol(JAVASCRIPT, null, null, name)
        assertEquals("<h1>async</h1>", DocsStore(temp.root.toPath()) { online.getValue(it) }.find(symbol("async"))?.html)
        val offline = DocsStore(temp.root.toPath()) { throw IOException("offline") }
        assertEquals("<h1>async</h1>", offline.find(symbol("async"))?.html)
        assertNull(offline.find(symbol("unknown")))
        assertThrows(IOException::class.java) { offline.find(symbol("other")) }
    }

    @Test
    fun `search ranks exact names and members first, over all sets that load`() {
        val index = index("Array.reduceRight" to "rr", "Array.reduce" to "r", "TypedArray.reduce" to "t", "switch" to "s", "String.replace()" to "p")
        assertEquals(listOf("r", "t", "rr"), index.search("reduce").map { it.second.path })
        assertEquals(listOf("r", "rr"), index.search("array.red").map { it.second.path }.filter { it != "t" })
        assertEquals("p", index.search("string rep").single().second.path)
        assertTrue(index.search("nothing").isEmpty() && index.search(" ").isEmpty())

        val online = mapOf(
            "https://devdocs.io/docs.json" to """[{"slug":"javascript","name":"JavaScript"},{"slug":"dom","name":"Web APIs"},{"slug":"node","name":"Node.js"}]""",
            "https://documents.devdocs.io/javascript/index.json" to """{"entries":[{"name":"Array.map","path":"map"}]}""",
            "https://documents.devdocs.io/dom/index.json" to """{"entries":[{"name":"map","path":"m"}]}""",
        )
        val store = DocsStore(temp.root.toPath()) { online[it] ?: throw IOException("offline") }
        val wanted = listOf("javascript", "dom", "node").map(::WantedSet)
        assertEquals(listOf("dom/m", "javascript/map"), store.search("map", wanted).map { it.location })
        assertThrows(IOException::class.java) { store.search("map", listOf(WantedSet("node"))) }
    }
}
