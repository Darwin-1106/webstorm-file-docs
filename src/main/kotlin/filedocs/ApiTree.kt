package filedocs

import com.intellij.icons.AllIcons
import com.intellij.ui.ClientProperty
import com.intellij.ui.ColoredTreeCellRenderer
import com.intellij.ui.SimpleColoredComponent
import com.intellij.ui.SimpleTextAttributes
import com.intellij.ui.render.RenderingHelper
import com.intellij.ui.treeStructure.Tree
import com.intellij.util.ui.GraphicsUtil
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import com.intellij.util.ui.tree.TreeUtil
import java.awt.Graphics
import java.awt.Rectangle
import javax.swing.JTree
import javax.swing.SwingConstants.CENTER
import javax.swing.SwingConstants.LEFT
import javax.swing.SwingUtilities
import javax.swing.tree.DefaultMutableTreeNode
import javax.swing.tree.DefaultTreeModel
import javax.swing.tree.TreeSelectionModel

/** The APIs of a file, grouped by where they come from. While the user searches, code to insert comes first and pages from all docs follow. */
class ApiTree : Tree(DefaultTreeModel(DefaultMutableTreeNode())) {
    private val root get() = model.root as DefaultMutableTreeNode
    private var items = emptyList<DocItem>()
    private var query = ""
    private var hits = emptyList<SearchHit>()
    private var snippets = emptyList<Snippet>()

    /** The selection only returns to its row after the rows changed; the user did not choose it. */
    var isRestoring = false
        private set

    private val chosen get() = (lastSelectedPathComponent as? DefaultMutableTreeNode)?.userObject
    val selected get() = chosen as? DocItem
    val selectedHit get() = chosen as? SearchHit
    val selectedSnippet get() = chosen as? Snippet

    init {
        // Setters by name: inside a subclass of JTree, property syntax would write the protected fields instead.
        setRootVisible(false)
        setShowsRootHandles(true)
        getSelectionModel().selectionMode = TreeSelectionModel.SINGLE_TREE_SELECTION
        getAccessibleContext().accessibleName = "APIs used in the current file"
        // Rows never scroll sideways: a long name is cut, and hovering it shows the rest.
        ClientProperty.put(this, RenderingHelper.SHRINK_LONG_RENDERER, true)
        setCellRenderer(Renderer())
    }

    fun show(items: List<DocItem>) {
        val sameRows = root.childCount > 0 && this.items.map { it.key to it.usages.size } == items.map { it.key to it.usages.size }
        this.items = items
        if (sameRows) refresh() else rebuild()
    }

    fun filter(text: String) {
        query = text
        snippets = Snippets.search(text)
        if (text.isEmpty()) hits = emptyList()
        rebuild()
        scrollLater(Rectangle(0, 0, 1, 1))
    }

    fun showHits(hits: List<SearchHit>) {
        this.hits = hits
        // They arrive below what the user may be reading already.
        val seen = visibleRect
        rebuild()
        scrollLater(seen)
    }

    /** After the tree has scrolled to the selection by itself. */
    private fun scrollLater(to: Rectangle) = SwingUtilities.invokeLater { SwingUtilities.invokeLater { scrollRectToVisible(to) } }

    fun selectFirst() {
        nodes().find { it.userObject is DocItem || it.userObject is SearchHit || it.userObject is Snippet }?.let { TreeUtil.selectNode(this, it) }
    }

    /** @return false when no row matches */
    fun select(matches: (DocItem) -> Boolean): Boolean {
        val node = nodes().find { (it.userObject as? DocItem)?.let(matches) == true } ?: return false
        TreeUtil.selectNode(this, node)
        return true
    }

    private fun nodes() = TreeUtil.treeNodeTraverser(root).filter(DefaultMutableTreeNode::class.java)

    /** New text offsets only: keep the rows, so that scrolling and collapsed groups survive typing. */
    private fun refresh() {
        val byKey = items.associateBy { it.key }
        for (node in nodes()) (node.userObject as? DocItem)?.let { node.userObject = byKey.getValue(it.key) }
    }

    private fun rebuild() {
        val previous = chosen
        val collapsed = groups().filter { !isExpanded(TreeUtil.getPathFromRoot(it)) }.map { it.userObject }.toSet()
        root.removeAllChildren()
        if (snippets.isNotEmpty()) root.add(DefaultMutableTreeNode(SNIPPETS).also { group -> snippets.forEach { group.add(DefaultMutableTreeNode(it)) } })
        items.filter { it.symbol.displayName.contains(query, ignoreCase = true) }
            .sortedBy { it.symbol.label.lowercase() }
            .groupBy { it.symbol.origin }
            .toSortedMap(compareBy({ rank(it) }, { it.label }))
            .forEach { (origin, group) ->
                val node = DefaultMutableTreeNode(origin)
                group.forEach { node.add(DefaultMutableTreeNode(it)) }
                root.add(node)
            }
        if (hits.isNotEmpty()) root.add(DefaultMutableTreeNode(ALL_DOCS).also { group -> hits.forEach { group.add(DefaultMutableTreeNode(it)) } })
        (model as DefaultTreeModel).reload()
        for (group in groups()) if (query.isNotEmpty() || group.userObject !in collapsed) expandPath(TreeUtil.getPathFromRoot(group))
        if (previous == null) return
        isRestoring = true
        try {
            if (previous is DocItem) select { it.key == previous.key } else nodes().find { it.userObject == previous }?.let { TreeUtil.selectNode(this, it) }
        } finally {
            isRestoring = false
        }
    }

    private fun groups() = root.children().asSequence().map { it as DefaultMutableTreeNode }.toList()

    private fun rank(origin: Origin) = when (origin) {
        Origin.DevDocs.SYNTAX -> 0
        Origin.DevDocs.TYPES -> 1
        Origin.DevDocs.REACT -> 2
        is Origin.DevDocs -> 3 + origin.ordinal
        is Origin.Package -> 10
        Origin.Project -> 11
    }

    private companion object {
        const val ALL_DOCS = "All docs"
        const val SNIPPETS = "Mẫu code"
    }

    /** Draws the number of usages at the right edge; the tree gives the renderer the whole visible width when it paints. */
    private class Renderer : ColoredTreeCellRenderer() {
        private var usages = ""
        private val inset get() = JBUI.scale(20) // the selection ends 12 before the edge

        private val clipper = SimpleColoredComponent.FragmentTextClipper { _, g, _, text, available ->
            val taken = inset + if (usages.isEmpty()) 0 else g.fontMetrics.stringWidth(usages) + JBUI.scale(8)
            SwingUtilities.layoutCompoundLabel(
                g.fontMetrics, text, null, CENTER, LEFT, CENTER, LEFT, Rectangle(maxOf(0, available - taken), height), Rectangle(), Rectangle(), 0,
            )
        }

        override fun customizeCellRenderer(tree: JTree, value: Any?, selected: Boolean, expanded: Boolean, leaf: Boolean, row: Int, hasFocus: Boolean) {
            usages = ""
            when (val data = (value as? DefaultMutableTreeNode)?.userObject) {
                is Origin -> {
                    append(data.label, SimpleTextAttributes.REGULAR_BOLD_ATTRIBUTES)
                    append("  ${value.childCount}", SimpleTextAttributes.GRAYED_ATTRIBUTES)
                }
                is String -> {
                    append(data, SimpleTextAttributes.REGULAR_BOLD_ATTRIBUTES)
                    append("  ${value.childCount}", SimpleTextAttributes.GRAYED_ATTRIBUTES)
                }
                is SearchHit -> {
                    icon = AllIcons.Toolwindows.Documentation
                    append(data.name)
                    appendWithClipping("  ${data.source}", SimpleTextAttributes.GRAYED_ATTRIBUTES, clipper)
                }
                is Snippet -> {
                    icon = AllIcons.Nodes.Template
                    append(data.title)
                    appendWithClipping("  ${data.topic}", SimpleTextAttributes.GRAYED_ATTRIBUTES, clipper)
                }
                is DocItem -> {
                    icon = data.icon
                    append(data.symbol.label)
                    data.context?.let { appendWithClipping("  $it", SimpleTextAttributes.GRAYED_ATTRIBUTES, clipper) }
                    if (data.usages.size > 1) {
                        usages = "×${data.usages.size}"
                        setAccessibleStatusText("used ${data.usages.size} times")
                    }
                }
            }
        }

        override fun paintComponent(g: Graphics) {
            super.paintComponent(g)
            if (usages.isEmpty()) return
            GraphicsUtil.setupAntialiasing(g)
            g.font = font
            g.color = if (mySelected && isFocused) UIUtil.getTreeSelectionForeground(true) else SimpleTextAttributes.GRAYED_ATTRIBUTES.fgColor
            g.drawString(usages, width - g.fontMetrics.stringWidth(usages) - inset, (height - g.fontMetrics.height) / 2 + g.fontMetrics.ascent)
        }
    }
}
