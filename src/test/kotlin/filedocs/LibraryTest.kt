package filedocs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LibraryTest {
    private fun path(npm: String, owner: String?, name: String, vararg entries: Pair<String, String>, module: String? = null, file: String? = null, html: String = "") =
        Library.of(npm)!!.find(ApiSymbol(originOfPackage(npm), module, owner, name, file = file), DocsIndex(entries.map { Entry(it.first, it.second) })) { html }

    @Test
    fun `entries by owner`() {
        assertEquals("index#chunk", path("lodash", "LoDashStatic", "chunk", "_.chunk" to "index#chunk", module = "../index"))
        val get = arrayOf("app.get(path, callback)" to "app#get", "router.get()" to "router#get")
        assertEquals("app#get", path("express-serve-static-core", "Express", "get", *get))
        assertEquals("router#get", path("express-serve-static-core", "Router", "get", *get))
        assertNull(path("axios", "AxiosError", "message", "message" to "x"))
    }

    @Test
    fun `not the entry of another function with the same name`() {
        assertNull(path("rxjs", null, "merge", "merge" to "api/operators/merge", file = "rxjs/dist/types/internal/observable/merge.d.ts"))
        assertNull(path("playwright", "Page", "on", "page.on('close')" to "api/class-page#page-event-close"))
        assertEquals("d3-scale/linear#domain", path("d3-scale", "ScaleLinear", "domain", "linear.domain()" to "d3-other#domain", "linear.domain()" to "d3-scale/linear#domain", file = "@types/d3-scale/index.d.ts"))
    }

    @Test
    fun `member under a heading of its owner's page`() =
        assertEquals("framework/react/reference/QueryClient#fetchquery", path("@tanstack/query-core", "QueryClient", "fetchQuery", "QueryClient" to "framework/react/reference/QueryClient", html = """<h2 id="x">Other</h2><h3 id="fetchquery"><code>fetchQuery()</code></h3>"""))

    @Test
    fun `packages that only hold declarations belong to the package users install`() {
        assertEquals(Origin.Package("express"), originOfPackage("express-serve-static-core"))
        assertEquals(Origin.Package("vue"), originOfPackage("@vue/runtime-core"))
        assertEquals(Origin.Package("zod"), originOfPackage("zod"))
    }

    @Test
    fun `docs of a version that differs too much are not used`() {
        val sets = listOf("vitest" to "5.0", "vitest~4" to "4.1", "lodash~4" to "4.17", "lodash~3" to "3.10").map { DocSet(it.first, "", it.second, "", 0) }
        assertEquals("vitest~4", DocsStore.chooseSet(sets, "vitest", 4, 2)?.slug)
        assertNull(DocsStore.chooseSet(sets, "vitest", 1, 2))
        assertEquals("lodash~4", DocsStore.chooseSet(sets, "lodash", null, 2)?.slug)
    }
}
