package filedocs

import com.intellij.codeInsight.lookup.LookupElement
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class SnippetCompletionTest : BasePlatformTestCase() {
    private fun offers(file: String, code: String): List<LookupElement> {
        myFixture.configureByText(file, code)
        return myFixture.completeBasic().orEmpty().toList()
    }

    private fun titles(file: String, code: String) = offers(file, code).mapNotNull { (it.`object` as? Snippet)?.title }

    private fun choose(file: String, code: String, title: String): String {
        val item = offers(file, code).first { (it.`object` as? Snippet)?.title == title }
        myFixture.lookup.currentItem = item
        myFixture.type('\n')
        return myFixture.editor.document.text
    }

    fun testStatement() {
        assertEquals("Ngày/tháng/năm", titles("a.ts", "day<caret>").first())
        assertTrue("Cảnh báo" in titles("a.ts", "function f() {\n  alert<caret>\n}"))
        assertEquals("function f() {\n  const now = new Date();\n  const day = now.getDate(); // 30\n  const month = now.getMonth() + 1; // 12\n  const year = now.getFullYear(); // 2026\n}", choose("a.ts", "function f() {\n  mon<caret>\n}", "Lấy riêng ngày, tháng, năm"))
        assertEquals("  alert('Bạn chưa nhập email!');\n  foo()", choose("a.ts", "  ale<caret> foo()", "Cảnh báo").replace("\n   foo", "\n  foo"))
    }

    fun testOnlyTheValueWhereAnExpressionStands() {
        assertEquals("const x = new Date().toLocaleDateString('sv-SE')", choose("a.ts", "const x = iso<caret>", "Dạng yyyy-mm-dd"))
        assertEquals("const C = () => <p>{new Date().toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })}</p>", choose("a.tsx", "const C = () => <p>{day<caret>}</p>", "Ngày/tháng/năm"))
        assertFalse("several lines are no value", "Lấy riêng ngày, tháng, năm" in titles("a.ts", "const x = day<caret>"))
        assertTrue("<button" in choose("a.tsx", "const C = () => but<caret>", "Nút bấm"))
    }

    fun testNothingWhereItWouldDisturb() {
        for (code in listOf("da<caret>", "x.day<caret>", "// day<caret>", "const s = 'day<caret>'", "let x: day<caret>", "import { day<caret> } from './x'", "const { day<caret> } = x", "const x = { day<caret>: 1 }", "class A { day<caret> }", "function day<caret>() {}"))
            assertEquals(code, emptyList<String>(), titles("a.ts", code))
        // The user's own names come first.
        val own = offers("a.ts", "const dayCount = 1;\nday<caret>").map { it.lookupString }
        assertEquals(own.toString(), "dayCount", own.first())
        for (code in listOf("const formData = 1;\nform<caret>", "const formData = 1;\nconst x = form<caret>", "function sortBy() {}\nsor<caret>")) {
            val items = offers("a.ts", code)
            assertTrue(items.map { it.lookupString }.toString(), items.indexOfFirst { it.`object` is Snippet } > items.indexOfFirst { it.lookupString in setOf("formData", "sortBy") })
        }
        assertFalse("JSX does not fit into a .ts file", titles("a.ts", "form<caret>").any { it == "Form có kiểm tra lỗi" })
    }

    fun testPlainJavaScriptGetsNoTypes() {
        titles("a.js", "style<caret>").let { assertFalse("js: $it", "Đổi kiểu dáng bằng JavaScript" in it) }
        titles("a.ts", "style<caret>").let { assertTrue("ts: $it", "Đổi kiểu dáng bằng JavaScript" in it) }
        assertFalse("Hộp thoại nhận props có kiểu", offers("a.jsx", "modal<caret>").any { (it.`object` as? Snippet)?.language in setOf("ts", "tsx") })
        assertFalse(offers("a.html", "<script>\n  const b = but<caret>\n</script>").any { (it.`object` as? Snippet)?.isMarkup == true })
        assertTrue("Ngày/tháng/năm" in titles("a.js", "day<caret>"))
    }

    fun testOperandsAndNames() {
        assertEquals("if (!(Object.keys({}).length === 0)) {}", choose("a.ts", "if (!empty<caret>) {}", "Kiểm tra object rỗng"))
        for (code in listOf("const d = new dat<caret>", "const user = {\n  name: 'An',\n  email<caret>\n}", "save({ day<caret> })", "day<caret>()"))
            assertEquals(code, emptyList<String>(), titles("a.ts", code))
        assertTrue("Ngày/tháng/năm" in titles("a.ts", "save({ x: day<caret> })"))
    }

    fun testJsxText() {
        assertTrue("Nút bấm" in titles("a.tsx", "const C = () => <p>\n  but<caret>\n</p>"))
        assertEquals(emptyList<String>(), titles("a.tsx", "const C = () => <p>\n  Mời bạn chọn<caret>\n</p>"))
    }

    fun testCssAndHtml() {
        assertTrue("Căn giữa cả ngang và dọc" in titles("a.css", "a { color: red }\ncenter<caret>"))
        assertEquals(emptyList<String>(), titles("a.css", "a {\n  center<caret>\n}"))
        assertEquals(".spinner {", choose("a.css", "spinner<caret>", "Vòng xoay chờ tải").lines().first())
        assertTrue("Form đăng nhập" in titles("a.html", "<body>\n  login<caret>\n</body>"))
        assertEquals(emptyList<String>(), titles("a.html", "<body>\n  <login<caret>\n</body>"))
        assertEquals(emptyList<String>(), titles("a.html", "<body>\n  Mời bạn\n  login<caret>\n</body>"))
        titles("a.html", "<script>function f() { if (1) {</script><style>\n  table<caret>\n</style>").let { assertTrue("CSS in a page: $it", "Bảng dễ đọc" in it) }
        assertFalse("no HTML in CSS", "Bảng" in titles("a.html", "<style>\n  table<caret>\n</style>"))
        assertEquals(emptyList<String>(), titles("a.html", "<script>\nclass Cart {\n  form<caret>\n}\n</script>"))
        assertTrue("Ngày/tháng/năm" in titles("a.html", "<script>\n  day<caret>\n</script>"))
    }

    fun testOtherCharactersDoNotInsert() {
        myFixture.configureByText("a.ts", "mont<caret>")
        myFixture.completeBasic()
        myFixture.lookup.currentItem = myFixture.lookupElements!!.first { it.`object` is Snippet }
        myFixture.type('.')
        assertEquals("mont.", myFixture.editor.document.text)
    }
}
