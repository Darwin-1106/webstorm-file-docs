package filedocs

import com.intellij.icons.AllIcons
import com.intellij.ide.BrowserUtil
import com.intellij.ide.ui.LafManagerListener
import com.intellij.lang.LanguageDocumentation
import com.intellij.lang.javascript.psi.JSFile
import com.intellij.markdown.utils.doc.DocMarkdownToHtmlConverter
import com.intellij.openapi.Disposable
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.EDT
import com.intellij.openapi.application.PathManager
import com.intellij.openapi.application.ReadConstraint
import com.intellij.openapi.application.constrainedReadAction
import com.intellij.openapi.application.smartReadAction
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.editor.EditorModificationUtilEx
import com.intellij.openapi.editor.colors.EditorColorsListener
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.openapi.editor.event.CaretEvent
import com.intellij.openapi.editor.event.CaretListener
import com.intellij.openapi.editor.event.DocumentEvent
import com.intellij.openapi.editor.event.DocumentListener
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.fileEditor.FileEditorManagerEvent
import com.intellij.openapi.fileEditor.FileEditorManagerListener
import com.intellij.openapi.fileEditor.OpenFileDescriptor
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.vfs.VfsUtilCore
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.wm.IdeFocusManager
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.openapi.wm.ToolWindowManager
import com.intellij.openapi.wm.ex.ToolWindowManagerListener
import com.intellij.psi.PsiDocumentManager
import com.intellij.ui.DocumentAdapter
import com.intellij.ui.DoubleClickListener
import com.intellij.ui.ScrollPaneFactory
import com.intellij.ui.SearchTextField
import com.intellij.ui.components.JBLabel
import com.intellij.ui.jcef.JBCefApp
import com.intellij.util.concurrency.AppExecutorUtil
import com.intellij.util.io.HttpRequests
import com.intellij.util.ui.JBUI
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.awt.BorderLayout
import java.awt.event.KeyAdapter
import java.awt.event.KeyEvent
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.io.IOException
import java.net.URI
import java.nio.file.Path
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import javax.swing.JPanel
import javax.swing.ScrollPaneConstants
import javax.swing.event.DocumentEvent as SwingDocumentEvent

private val LOG = logger<FileDocsPanel>()
private const val TOOL_WINDOW_ID = "File Docs"

/** Opens the tool window with the caret in its search field. */
class SearchDocsAction : DumbAwareAction() {
    override fun getActionUpdateThread() = ActionUpdateThread.BGT
    override fun update(e: AnActionEvent) {
        e.presentation.isEnabled = e.project != null
    }

    override fun actionPerformed(e: AnActionEvent) {
        val selection = e.getData(CommonDataKeys.EDITOR)?.selectionModel?.selectedText
        val toolWindow = ToolWindowManager.getInstance(e.project ?: return).getToolWindow(TOOL_WINDOW_ID) ?: return
        toolWindow.activate({ (toolWindow.contentManager.getContent(0)?.component as? FileDocsPanel)?.startSearch(selection) }, false)
    }
}

@Service
class FileDocsStore {
    private val dir = Path.of(PathManager.getSystemPath(), "filedocs")
    val docs = DocsStore(dir, ::download)
    val translator = dir.resolve("vi").let { folder -> Translator(folder) { askGemini(folder, it) } }

    private fun download(url: String): String =
        firstAnswer { HttpRequests.request(url).connectTimeout(8_000).readTimeout(8_000).readString() }
}

/**
 * The servers usually answer in a third of a second but sometimes accept a connection and never answer.
 * So while there is no answer, [request] is made again every [patience] milliseconds, and the first answer counts.
 */
fun <T : Any> firstAnswer(patience: Long = 1_500, request: () -> T): T {
    val answers = LinkedBlockingQueue<Result<T>>()
    var running = 0
    var failure: Throwable? = null
    for (attempt in 1..ATTEMPTS) {
        AppExecutorUtil.getAppExecutorService().execute { answers.put(runCatching(request)) }
        running++
        while (running > 0) {
            val answer = (if (attempt < ATTEMPTS) answers.poll(patience, TimeUnit.MILLISECONDS) else answers.take()) ?: break
            running--
            answer.onSuccess { return it }
            failure = answer.exceptionOrNull()
            // "Not found" is an answer. After other errors, the remaining attempts follow at once.
            if (failure is HttpRequests.HttpStatusException) throw failure
        }
    }
    throw failure!!
}

private const val ATTEMPTS = 4

@Service(Service.Level.PROJECT)
class FileDocsScope(val scope: CoroutineScope)

class FileDocsToolWindowFactory : ToolWindowFactory, DumbAware {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val panel = FileDocsPanel(project, toolWindow)
        val content = toolWindow.contentManager.factory.createContent(panel, null, false)
        content.setDisposer(panel)
        toolWindow.contentManager.addContent(content)
    }
}

@OptIn(FlowPreview::class)
class FileDocsPanel(private val project: Project, private val toolWindow: ToolWindow) : JPanel(BorderLayout()), Disposable {
    private sealed interface Request {
        class Item(val item: DocItem) : Request
        class Theory(val reference: DocView) : Request
        class Link(val url: String) : Request
        class Hit(val hit: SearchHit) : Request
        class Code(val snippet: Snippet) : Request

        /** Stops what is loading. */
        data object None : Request
    }

    private val scope = project.service<FileDocsScope>().scope
    private val store = service<FileDocsStore>().docs
    private val translator = service<FileDocsStore>().translator
    private val filter = SearchTextField(false)
    private val tree = ApiTree()
    private val browser = if (JBCefApp.isSupported()) DocBrowser(this, ::follow) else null
    private val history = History<DocView>()

    private val rescans = signal<Unit>()
    private val caretMoves = signal<Unit>()
    private val requests = signal<Request>()
    private val queries = signal<String>()

    @Volatile
    private var current: DocView? = null
    private val loading = messageView("Loading…")
    private var scannedFile: VirtualFile? = null

    @Volatile
    private var searchSets = FileScanner.DEFAULT_SEARCH_SETS

    /** The item that is on screen or on its way there. */
    private var shown: DocItem.Key? = null

    /** What was in the search field when Enter opened the first result. Enter again uses that result. */
    private var opened: String? = null

    /** Caret position the selection last followed. A rescan must not pull the user back to it while they browse the list. */
    private var followed: Pair<VirtualFile?, Int>? = null

    init {
        tree.addTreeSelectionListener {
            if (!tree.isRestoring) openSelected()
        }
        tree.addKeyListener(object : KeyAdapter() {
            override fun keyPressed(e: KeyEvent) {
                if (e.keyCode == KeyEvent.VK_ENTER) use()
            }
        })
        tree.addMouseListener(object : MouseAdapter() {
            // Clicking the selected row fires no selection event, but must retry a failed download or return from a followed link.
            override fun mouseClicked(e: MouseEvent) {
                if (tree.getClosestPathForLocation(e.x, e.y) == tree.selectionPath) openSelected()
            }
        })
        object : DoubleClickListener() {
            override fun onDoubleClick(event: MouseEvent) = use()
        }.installOn(tree)
        filter.textEditor.emptyText.text = "Search docs, or code such as: day, alert, sort"
        filter.textEditor.addKeyListener(object : KeyAdapter() {
            override fun keyPressed(e: KeyEvent) {
                if (e.keyCode != KeyEvent.VK_ENTER && e.keyCode != KeyEvent.VK_DOWN) return
                val isAgain = e.keyCode == KeyEvent.VK_ENTER && opened == filter.text && tree.selectedSnippet != null
                if (isAgain) use() else tree.selectFirst()
                opened = filter.text
                if (e.keyCode == KeyEvent.VK_DOWN) tree.requestFocusInWindow()
                e.consume()
            }
        })
        filter.addDocumentListener(object : DocumentAdapter() {
            override fun textChanged(e: SwingDocumentEvent) {
                tree.filter(filter.text.trim())
                queries.tryEmit(filter.text.trim())
            }
        })

        val list = JPanel(BorderLayout()).apply {
            add(filter, BorderLayout.NORTH)
            add(ScrollPaneFactory.createScrollPane(tree, true).apply { horizontalScrollBarPolicy = ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER }, BorderLayout.CENTER)
        }
        add(AdaptiveSplitter().apply {
            firstComponent = list
            secondComponent = browser?.component ?: JBLabel("File Docs needs the embedded browser (JCEF), which this IDE runtime lacks.").apply { border = JBUI.Borders.empty(8) }
        }, BorderLayout.CENTER)
        toolWindow.setTitleActions(
            listOf(
                action("Back", AllIcons.Actions.Back, { canGoBack }) { go(-1) },
                action("Forward", AllIcons.Actions.Forward, { history.canGoForward }) { go(1) },
                action("Open in Browser", AllIcons.General.Web, { current?.webUrl != null }) { current?.webUrl?.let(BrowserUtil::browse) },
                FollowCaretAction { caretMoves.tryEmit(Unit) },
            ),
        )
        browser?.show(messageView("Select an API to read its docs."))
        listenToEditor()
        startWorkers()
        rescans.tryEmit(Unit)
    }

    override fun dispose() = Unit

    private fun <T> signal() = MutableSharedFlow<T>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    private fun listenToEditor() {
        val bus = project.messageBus.connect(this)
        bus.subscribe(FileEditorManagerListener.FILE_EDITOR_MANAGER, object : FileEditorManagerListener {
            override fun selectionChanged(event: FileEditorManagerEvent) {
                rescans.tryEmit(Unit)
            }
        })
        bus.subscribe(ToolWindowManagerListener.TOPIC, object : ToolWindowManagerListener {
            override fun toolWindowShown(toolWindow: ToolWindow) {
                if (toolWindow.id == TOOL_WINDOW_ID) rescans.tryEmit(Unit)
            }
        })
        val application = ApplicationManager.getApplication().messageBus.connect(this)
        application.subscribe(LafManagerListener.TOPIC, LafManagerListener { repaintPage() })
        application.subscribe(EditorColorsManager.TOPIC, EditorColorsListener { repaintPage() })
        val events = EditorFactory.getInstance().eventMulticaster
        events.addDocumentListener(object : DocumentListener {
            override fun documentChanged(event: DocumentEvent) {
                if (toolWindow.isVisible && event.document == currentEditor()?.document) rescans.tryEmit(Unit)
            }
        }, this)
        events.addCaretListener(object : CaretListener {
            override fun caretPositionChanged(event: CaretEvent) {
                if (toolWindow.isVisible && event.editor == currentEditor()) caretMoves.tryEmit(Unit)
            }
        }, this)
    }

    /** In the colours and fonts of the new theme. */
    private fun repaintPage() {
        current?.let { browser?.show(it) }
    }

    private fun startWorkers() {
        val job = scope.launch {
            launch { rescans.debounce(400).collectLatest { guarded { rescan() } } }
            launch { caretMoves.debounce(250).collectLatest { guarded { withContext(Dispatchers.EDT) { selectAtCaret() } } } }
            launch { queries.debounce(200).collectLatest { guarded { search(it) } } }
            launch { requests.collectLatest { guarded { load(it) } } }
        }
        Disposer.register(this) { job.cancel() }
    }

    /** One bad file or page must not end the worker. */
    private suspend fun guarded(action: suspend () -> Unit) = try {
        action()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        LOG.error(e)
    }

    private fun currentEditor() = if (project.isDisposed) null else FileEditorManager.getInstance(project).selectedTextEditor

    private suspend fun rescan() {
        val (visible, document) = withContext(Dispatchers.EDT) { toolWindow.isVisible to currentEditor()?.document }
        if (!visible) return
        val (file, scanned) = constrainedReadAction(ReadConstraint.withDocumentsCommitted(project), ReadConstraint.inSmartMode(project)) {
            val psi = document?.let(PsiDocumentManager.getInstance(project)::getPsiFile)
            psi?.virtualFile to (psi as? JSFile)?.let { FileScanner(it).run { searchSets = searchSets(); scan() } }
        }
        withContext(Dispatchers.EDT) {
            scannedFile = file
            tree.emptyText.text = if (scanned == null) "Open a JavaScript or TypeScript file" else "No documented APIs in this file"
            tree.show(scanned.orEmpty())
            selectAtCaret()
        }
    }

    private fun selectAtCaret() {
        val editor = currentEditor() ?: return
        // While the user searches, the caret must not take the page away.
        if (!followCaret || filter.text.isNotBlank() || editor.virtualFile != scannedFile) return
        val caret = scannedFile to editor.caretModel.offset
        if (caret == followed) return
        if (tree.select { item -> item.usages.any { it.containsOffset(caret.second) } }) followed = caret
    }

    private fun openSelected() {
        tree.selected?.let(::open)
        tree.selectedHit?.let {
            shown = null
            requests.tryEmit(Request.Hit(it))
        }
        tree.selectedSnippet?.let {
            shown = null
            requests.tryEmit(Request.Code(it))
        }
    }

    private suspend fun search(query: String) {
        if (query.length < 2) return
        withContext(Dispatchers.EDT) { tree.emptyText.text = "Searching all docs…" }
        val hits = try {
            download(quiet = true) { store.search(query, searchSets) }
        } catch (e: IOException) {
            LOG.info(e)
            emptyList()
        }
        withContext(Dispatchers.EDT) { 
            tree.emptyText.text = "Nothing found"
            if (filter.text.trim() == query) tree.showHits(hits)
        }
    }

    /** For the shortcut: ready to type, starting with what is selected in the editor. */
    fun startSearch(text: String?) {
        if (!text.isNullOrBlank()) filter.text = text.trim().lineSequence().first().take(60)
        filter.selectText()
        IdeFocusManager.getInstance(project).requestFocus(filter.textEditor, true)
    }

    private fun open(item: DocItem) {
        if (item.key == shown) return
        shown = item.key
        requests.tryEmit(Request.Item(item))
    }

    /** Inserts the selected snippet, or goes to where the selected API is used. */
    private fun use(): Boolean = tree.selectedSnippet?.let { insertAtCaret(it.code) } ?: goToUsage()

    private fun goToUsage(): Boolean {
        val usage = tree.selected?.usages?.firstOrNull() ?: return false
        val file = scannedFile?.takeIf { it.isValid } ?: return false
        OpenFileDescriptor(project, file, usage.startOffset).navigate(true)
        return true
    }

    private suspend fun load(request: Request) {
        try {
            when (request) {
                is Request.Item -> {
                    val page = download { request.item.symbols.firstNotNullOfOrNull(store::find) }
                    if (page != null) showPage(page, request.item) else show(localView(request.item) ?: throw IOException("this symbol has no docs"))
                }
                is Request.Theory -> show(request.reference.theoryView ?: theory(request.reference))
                is Request.Hit -> showPage(download { store.page(request.hit.location) } ?: throw IOException("there is no such page"), null)
                is Request.Code -> show(Snippets.view(request.snippet.topic), Snippets.anchor(request.snippet))
                is Request.Link -> {
                    val location = if (request.url.startsWith(INTERNAL_URL)) location(request.url) else download { store.locate(request.url) }
                    if (location == null) {
                        BrowserUtil.browse(request.url)
                        withContext(Dispatchers.EDT) { if (current === loading) history.value?.let { display(it) } }
                    } else showPage(download { store.page(location) } ?: throw IOException("there is no such page"), null)
                }
                Request.None -> Unit
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e is IOException) LOG.info(e) else LOG.error(e)
            withContext(Dispatchers.EDT) { display(messageView("Could not load the docs: ${e.message}. Click the item to retry.")) }
        }
    }

    /** Runs apart from the caller, because a blocked read cannot be cancelled and would hold up the next request. */
    private suspend fun <T> download(quiet: Boolean = false, block: () -> T): T {
        val result = scope.async(Dispatchers.IO) { runCatching(block) }
        if (!quiet) withTimeoutOrNull(300) { result.join() } ?: withContext(Dispatchers.EDT) {
            // Not display(): the item stays the one that is on its way.
            current = loading
            browser?.show(loading)
        }
        return result.await().getOrThrow()
    }

    private suspend fun showPage(page: DocPage, item: DocItem?) {
        val (entry, isSection) = download { store.entry(page.location) to store.sections(page) }
        val view = withContext(Dispatchers.Default) { referenceView(page, entry, item, isSection) }
        val late = AtomicBoolean()
        // Finding the theory may take one more download. The page does not wait for it: the tabs appear when it is there.
        val theory = scope.launch(Dispatchers.IO) {
            try {
                view.related = relatedGuides(page)
                view.theory = store.theory(page)
            } catch (e: IOException) {
                LOG.info(e)
            }
            // Here and not below, because the next request ends this one.
            if (late.get() && view.theory != null) withContext(Dispatchers.EDT) { if (current === view) browser?.show(view) }
        }
        withTimeoutOrNull(200) { theory.join() } ?: late.set(true)
        show(view, page.path.substringAfter('#', "").takeIf { it.isNotEmpty() && !view.isSection })
    }

    /** @param quiet does not show that it is loading, because another page is on screen */
    private suspend fun theory(reference: DocView, quiet: Boolean = false): DocView {
        val theory = reference.theory!!
        var problem: String? = null
        suspend fun <T> orNull(block: () -> T): T? = try {
            download(quiet, block)
        } catch (e: IOException) {
            LOG.info(e)
            problem = "Part of the theory could not be loaded: ${e.message}. Click Theory again to retry."
            null
        }
        val guide = theory.guide?.let { location -> orNull { store.page(location) } }
        val overviews = orNull(theory.overviews).orEmpty()
        val related = orNull {
            reference.related.filter { it != theory.guide?.substringBefore('#') }.take(3)
                .map { location -> (store.entry(location)?.name ?: location.substringAfterLast('/').replace('_', ' ')) to location }
        }.orEmpty()
        return withContext(Dispatchers.Default) { theoryView(reference, guide, overviews, related, problem) }.also { if (problem == null) reference.theoryView = it }
    }

    /** JSDoc of the declaration, then the README of its package. */
    private suspend fun localView(item: DocItem): DocView? {
        val usedIn = withContext(Dispatchers.EDT) { scannedFile }
        return smartReadAction(project) { localView(item, usedIn) }
    }

    private fun localView(item: DocItem, usedIn: VirtualFile?): DocView? {
        val declaration = item.declaration?.element
        val jsDoc = declaration?.let { LanguageDocumentation.INSTANCE.forLanguage(it.language)?.generateDoc(it, null) }?.let { withoutRemoteContent(withoutPsiLinks(it)) }
        val readme = (item.symbol.origin as? Origin.Package)?.let { origin ->
            val file = declaration?.containingFile?.virtualFile ?: usedIn
            setOfNotNull(file?.let { packageName(it.path) }, origin.name).firstNotNullOfOrNull { readme(it, file) }
        }?.let { withHeadingIds(withoutRemoteContent(DocMarkdownToHtmlConverter.convert(project, it))) }
        return if (jsDoc == null && readme == null) null else localView(item, jsDoc, readme)
    }

    /** Of the package that a file imports by this name, found the way Node does. */
    private fun readme(npm: String, file: VirtualFile?): String? =
        generateSequence(file?.parent) { it.parent }.firstNotNullOfOrNull { it.findFileByRelativePath("node_modules/$npm") }?.children
            ?.find { it.name.equals("README.md", ignoreCase = true) && it.length < 500_000 }
            ?.let(VfsUtilCore::loadText)

    private suspend fun show(view: DocView, anchor: String? = null) {
        withContext(Dispatchers.IO) {
            val location = view.location
            if (location != null && view.translations.isEmpty()) translator.saved(location).ifEmpty { null }
                ?.let { view.translations = translator.known(view.text!!.sentences, it) }
        }
        withContext(Dispatchers.EDT) {
            history.add(view)
            display(view, anchor)
        }
    }

    /** Translates the tab on screen, then the other one. Goes on when the user turns to another page: what arrives is saved. */
    private fun translate(view: DocView) {
        if (view.isTranslating) return
        vietnamese = true
        view.isTranslating = true
        scope.launch {
            translateNow(view)
            // Another request would meet the same problem, such as a used-up limit.
            if (view.translationProblem != null) return@launch
            val other = view.reference ?: view.theoryView ?: view.theory?.let { theory(view, quiet = true) } ?: return@launch
            if (other.isTranslating) return@launch
            other.isTranslating = true
            translateNow(other)
        }
    }

    private suspend fun translateNow(view: DocView) {
        suspend fun update() = withContext(Dispatchers.EDT) { if (current === view) browser?.show(view) }
        view.translationProblem = null
        try {
            val location = view.location ?: return
            // An earlier try can have saved more than it showed.
            val saved = withContext(Dispatchers.IO) { translator.known(view.text!!.sentences, translator.saved(location)) }
            synchronized(view) { view.translations += saved }
            update()
            translator.translate(location, view.untranslated) { arrived ->
                synchronized(view) { view.translations += arrived }
                update()
            }
        } catch (e: IOException) {
            LOG.info(e)
            view.translationProblem = e.message
        } finally {
            view.isTranslating = false
        }
        update()
    }

    private fun display(view: DocView, anchor: String? = null) {
        current = view
        shown = view.key
        browser?.show(view, anchor)
    }

    /** An error message is not part of the history, so going back from one returns to the last page. */
    private val canGoBack get() = history.canGoBack || history.value.let { it != null && it !== current }

    private fun go(step: Int) {
        val view = (if (step < 0 && history.value !== current) history.value else history.move(step)) ?: return
        requests.tryEmit(Request.None)
        display(view)
        tree.select { it.key == view.key }
    }

    /** @return false when no file is open or the file is read-only */
    private fun insertAtCaret(code: String): Boolean {
        val editor = currentEditor() ?: return false
        val document = editor.document
        if (!FileDocumentManager.getInstance().requestWriting(document, project)) return false
        WriteCommandAction.runWriteCommandAction(project, "Insert Example", null, { EditorModificationUtilEx.insertStringAtCaret(editor, fitted(code, document, editor.caretModel.offset)) })
        IdeFocusManager.getInstance(project).requestFocus(editor.contentComponent, true)
        return true
    }

    private fun follow(url: String) {
        val view = current
        when {
            url == THEORY_URL -> if (view?.theory != null) requests.tryEmit(Request.Theory(view)) else view?.reference?.let { requests.tryEmit(Request.Theory(it)) }
            url == REFERENCE_URL -> view?.reference?.let { reference -> scope.launch(Dispatchers.EDT) { show(reference) } }
            url == TRANSLATE_URL -> view?.let(::translate)
            url == VIETNAMESE_URL || url == ENGLISH_URL -> scope.launch(Dispatchers.EDT) {
                vietnamese = url == VIETNAMESE_URL
                repaintPage()
            }
            url.startsWith(INSERT_URL) -> url.removePrefix(INSERT_URL).toIntOrNull()?.let { view?.codes?.getOrNull(it) }?.let { code ->
                scope.launch(Dispatchers.EDT) { if (insertAtCaret(code)) browser?.confirm(url, "Inserted") }
            }
            url.startsWith(COPY_URL) -> url.removePrefix(COPY_URL).toIntOrNull()?.let { view?.codes?.getOrNull(it) }?.let { code ->
                scope.launch(Dispatchers.EDT) {
                    CopyPasteManager.copyTextToClipboard(code)
                    browser?.confirm(url, "Copied")
                }
            }
            url.startsWith(INTERNAL_URL) -> {
                val location = location(url)
                val anchor = location.substringAfter('#', "")
                if (anchor.isNotEmpty() && view != null && view.contains(anchor) && location.substringBefore('#') == view.location.orEmpty()) browser?.scrollTo(anchor)
                else requests.tryEmit(Request.Link(url))
            }
            url.startsWith("https://") || url.startsWith("http://") -> requests.tryEmit(Request.Link(url))
        }
    }

    private fun location(url: String): String {
        val uri = runCatching { URI(url) }.getOrNull() ?: return url.removePrefix(INTERNAL_URL)
        return uri.path.removePrefix("/") + uri.fragment?.let { "#$it" }.orEmpty()
    }
}
