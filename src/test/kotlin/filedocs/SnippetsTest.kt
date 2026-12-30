package filedocs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SnippetsTest {
    private fun titles(query: String) = Snippets.search(query).map { it.title }

    @Test
    fun `finds code by what it is for`() {
        assertEquals("Ngày/tháng/năm", titles("day").first())
        assertEquals("Ngày/tháng/năm", titles("month").first())
        assertEquals("Cảnh báo", titles("alert").first())
        assertEquals("accents do not matter", titles("cảnh báo").sorted(), titles("canh bao").sorted())
        assertEquals("Cảnh báo", titles("canh bao").first())
        assertEquals("both words must match", "Sắp xếp theo ngày", titles("sort date").first())
        assertEquals("Tiền Việt Nam", titles("tiền").first())
        assertEquals(false, "Bỏ dấu tiếng Việt" in titles("tiền"))
        assertTrue("Bỏ dấu tiếng Việt" in titles("tieng viet"))
        assertEquals("the topic counts too", "Lọc", titles("array filter").first())
        for (nothing in listOf("", "d", "?!", "xyzzy")) assertEquals(emptyList<String>(), titles(nothing))
    }

    @Test
    fun `everyday words find the obvious code first`() {
        val expected = mapOf(
            "date" to "Ngày/tháng/năm", "react" to "State", "array" to "Lọc", "time" to "Chỉ giờ và phút", "form" to "Form", "currency" to "Tiền Việt Nam", "center" to "Căn giữa cả ngang và dọc", "useref" to "Đưa con trỏ vào ô nhập", "upsert" to "Có thì sửa, chưa có thì thêm",
            "uuid" to "Mã ngẫu nhiên", "debounce" to "Chờ người dùng gõ xong", "inner join" to "Nối hai bảng", "git stash" to "Cất tạm thay đổi", "css spinner" to "Vòng xoay chờ tải",
            "react modal" to "Hộp thoại", "căn giữa" to "Căn giữa cả ngang và dọc", "localstorage" to "Lưu vào localStorage", "jwt" to "Tạo và đọc JWT",
        )
        assertEquals(expected, expected.mapValues { titles(it.key).firstOrNull() })
        for (snippet in Snippets.all) assertTrue(snippet.title, snippet in Snippets.search(snippet.title))
    }

    @Test
    fun `a topic is a page with code to insert`() {
        assertTrue(Snippets.all.size > 600)
        assertEquals("no title twice in a topic", Snippets.all.size, Snippets.all.distinctBy { it.topic to it.title }.size)
        for (topic in Snippets.all.map { it.topic }.distinct()) {
            val own = Snippets.all.filter { it.topic == topic }
            val view = Snippets.view(topic)
            assertEquals(own.map { it.code }, view.codes)
            for (snippet in own) assertTrue(view.contains(Snippets.anchor(snippet)))
        }
    }
}
