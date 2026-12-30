package filedocs

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.util.Collections

class TranslationTest {
    @get:Rule
    val temp = TemporaryFolder()

    private val html = """<h2 id="d">Description</h2><p>The <code>a&lt;b</code> operator is <a href="x">an <em>old</em> one</a> &amp; good.</p><div class="code"><pre><code>let it = be</code></pre><a class="copy">Copy</a></div><p>123</p>"""

    @Test
    fun `sentences without code, markup or numbers`() {
        val text = PageText(html)
        assertEquals(listOf("Description", "The ⟦1⟧ operator is <2>an <3>old</3> one</2> & good."), text.sentences.toList())
        assertEquals(html, text.render(emptyMap()))
    }

    @Test
    fun `translation keeps code and links, and cannot add markup`() {
        val text = PageText(html)
        val (_, sentence) = text.sentences.toList()
        fun render(vi: String) = text.render(mapOf(sentence to vi))
        assertTrue("<p><a href=\"x\">Toán <em>tử</em></a> <code>a&lt;b</code> &lt;script&gt;</p>" in render("<2>Toán <3>tử</3></2> ⟦1⟧ <script>"))
        for (damaged in listOf("<2>Toán <3>tử</3></2>", "⟦1⟧ ⟦1⟧ <2><3>a</3></2>", "⟦1⟧ <2><3>a</2></3>", "⟦1⟧ ⟦9⟧ <2><3>a</3></2>")) assertEquals(html, render(damaged))
    }

    @Test
    fun `parts are saved and not asked again`() {
        val dir = temp.root.toPath().resolve("vi")
        val translator = Translator(dir) { lines -> lines.lines().joinToString("\n") { it.substringBefore('\t') + "\tvi " + it.substringAfter('\t') } }
        val sentences = (1..30).map { "Sentence $it " + "x".repeat(1_600) }
        val arrived = Collections.synchronizedList(mutableListOf<Int>())
        runBlocking { translator.translate("javascript/a*b", sentences) { arrived += it.size } }
        assertEquals(30, arrived.sum())
        assertEquals("48,000 characters", 3, arrived.size)
        val known = translator.known(sentences.toSet(), translator.saved("javascript/a*b"))
        assertEquals("vi " + sentences[7], known[sentences[7]])
        assertEquals(30, known.size)
        assertTrue(translator.saved("other").isEmpty())
    }

    @Test
    fun `answer among the events of the command line`() {
        assertEquals("""{"event":"user","message":{"content":"a \"b\"\nc"}}""", geminiMessage("a \"b\"\nc"))
        val events = "note\n{\"event\":\"init\"}\n{\"event\":\"result\",\"result\":{\"status\":\"SUCCESS\",\"response\":\"xin chào\"}}\n"
        assertEquals("xin chào", geminiAnswer(events))
        assertEquals(null, geminiAnswer("{\"event\":\"init\"}"))
        assertTrue(runCatching { geminiAnswer("{\"event\":\"result\",\"result\":{\"status\":\"ERROR\",\"error\":\"quota\"}}") }.exceptionOrNull()?.message.orEmpty().contains("quota"))
    }
}
