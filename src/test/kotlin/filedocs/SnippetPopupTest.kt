package filedocs

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.testFramework.fixtures.CompletionAutoPopupTester

/** Types key by key, as a user does. */
class SnippetPopupTest : BasePlatformTestCase() {
    override fun runInDispatchThread() = false

    private fun typed(code: String, keys: String): String {
        var result = ""
        val tester = CompletionAutoPopupTester(myFixture)
        tester.runWithAutoPopupEnabled {
            myFixture.configureByText("a.ts", code)
            tester.typeWithPauses(keys)
            result = tester.lookup?.items.orEmpty().joinToString { (it.`object` as? Snippet)?.title ?: it.lookupString }
        }
        return result
    }

    fun testPopup() {
        assertTrue("Ngày/tháng/năm" in typed("<caret>", "day"))
        assertTrue("Che email" in typed("function f(email: string) {\n  return <caret>\n}", "ema"))
        assertFalse("a complete word", "Che email" in typed("function f(email: string) {\n  return <caret>\n}", "email"))
        assertTrue("goes on after a word that is the start of another", "Che email" in typed("const ema = 1;\n<caret>", "emai"))
        // The popup must come back for the next word, also after a complete one.
        assertTrue("usersService" in typed("const usersService = 1;\n<caret>", "use"))
        assertTrue("usersService" in typed("const usersService = 1;\nfunction f(email: string) {\n  <caret>\n}", "return email\nuse"))
        assertTrue("Kiểm tra object rỗng" in typed("function f() {\n  <caret>\n}", "return null\nif (!empty"))
        for (word in listOf("null", "break", "true", "return")) assertEquals(word, false, typed("function f() {\n  <caret>\n}", word).contains(Regex("[À-ỹ]")))
    }
}
