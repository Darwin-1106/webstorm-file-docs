package filedocs

import com.intellij.icons.AllIcons
import com.intellij.ide.util.PropertiesComponent
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.DumbAwareToggleAction
import com.intellij.ui.OnePixelSplitter
import com.intellij.util.ui.JBUI
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import javax.swing.Icon

private const val FOLLOW_CARET = "filedocs.followCaret"

var followCaret: Boolean
    get() = PropertiesComponent.getInstance().getBoolean(FOLLOW_CARET, true)
    set(value) = PropertiesComponent.getInstance().setValue(FOLLOW_CARET, value, true)

private const val VIETNAMESE = "filedocs.vietnamese"

/** Whether pages that have a translation show it. Never starts a translation by itself, because that uses up the user's Gemini limit. */
var vietnamese: Boolean
    get() = PropertiesComponent.getInstance().getBoolean(VIETNAMESE)
    set(value) = PropertiesComponent.getInstance().setValue(VIETNAMESE, value)

class FollowCaretAction(private val changed: () -> Unit) : DumbAwareToggleAction("Follow Caret", "Select the API at the caret", AllIcons.General.Locate) {
    override fun getActionUpdateThread() = ActionUpdateThread.EDT
    override fun isSelected(e: AnActionEvent) = followCaret
    override fun setSelected(e: AnActionEvent, state: Boolean) {
        followCaret = state
        changed()
    }
}

fun action(text: String, icon: Icon, enabled: () -> Boolean, run: () -> Unit) = object : DumbAwareAction(text, null, icon) {
    override fun getActionUpdateThread() = ActionUpdateThread.EDT
    override fun update(e: AnActionEvent) {
        e.presentation.isEnabled = enabled()
    }

    override fun actionPerformed(e: AnActionEvent) = run()
}

/** Visited pages, like those of a browser tab. */
class History<T> {
    private val entries = mutableListOf<T>()
    private var current = -1

    val value get() = entries.getOrNull(current)
    val canGoBack get() = current > 0
    val canGoForward get() = current < entries.lastIndex

    fun add(entry: T) {
        entries.subList(current + 1, entries.size).clear()
        entries += entry
        if (entries.size > LIMIT) entries.removeFirst()
        current = entries.lastIndex
    }

    fun move(step: Int): T? = entries.getOrNull(current + step)?.also { current += step }

    private companion object {
        const val LIMIT = 100
    }
}

/** List above the docs, or beside them when the tool window is wide. Each layout remembers its own proportion. */
class AdaptiveSplitter : OnePixelSplitter(true, ABOVE, ABOVE_PROPORTION) {
    init {
        addComponentListener(object : ComponentAdapter() {
            override fun componentResized(e: ComponentEvent) = adapt()
        })
    }

    private fun adapt() {
        if (width == 0 || height == 0) return
        val above = width < JBUI.scale(700)
        if (above == orientation) return
        orientation = above
        val key = if (above) ABOVE else BESIDE
        val saved = PropertiesComponent.getInstance().isValueSet(key)
        // Setting the proportion saves it under the current key, so the key comes first.
        setAndLoadSplitterProportionKey(key)
        if (!saved) proportion = if (above) ABOVE_PROPORTION else BESIDE_PROPORTION
    }

    private companion object {
        const val ABOVE = "filedocs.list.above"
        const val BESIDE = "filedocs.list.beside"
        const val ABOVE_PROPORTION = 0.28f
        const val BESIDE_PROPORTION = 0.27f
    }
}
