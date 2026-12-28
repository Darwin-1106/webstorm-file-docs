package filedocs

import com.google.gson.Gson
import com.intellij.openapi.Disposable
import com.intellij.openapi.util.Disposer
import com.intellij.ui.jcef.JBCefBrowser
import org.cef.browser.CefBrowser
import org.cef.browser.CefFrame
import org.cef.handler.CefLifeSpanHandlerAdapter
import org.cef.handler.CefLoadHandlerAdapter
import org.cef.handler.CefRequestHandlerAdapter
import org.cef.network.CefRequest
import javax.swing.JComponent

/**
 * Shows [DocView]s. One document lives as long as the panel and views replace its body, so that nothing navigates and nothing flashes.
 * Docs and READMEs are third-party HTML and never run scripts: `innerHTML` runs none and the policy of the document forbids the rest.
 *
 * @param follow handles a click on a link; not called on the event dispatch thread
 */
class DocBrowser(parent: Disposable, private val follow: (String) -> Unit) {
    private val browser = JBCefBrowser()
    private val waiting = mutableListOf<String>()
    private var ready = false

    val component: JComponent get() = browser.component

    init {
        Disposer.register(parent, browser)
        browser.jbCefClient.addLoadHandler(object : CefLoadHandlerAdapter() {
            override fun onLoadEnd(cef: CefBrowser, frame: CefFrame, httpStatusCode: Int) = synchronized(waiting) {
                ready = true
                waiting.forEach(::run)
                waiting.clear()
            }
        }, browser.cefBrowser)
        browser.jbCefClient.addRequestHandler(object : CefRequestHandlerAdapter() {
            override fun onBeforeBrowse(cef: CefBrowser, frame: CefFrame, request: CefRequest, userGesture: Boolean, isRedirect: Boolean): Boolean {
                // loadHTML() uses this prefix. Anything else without a click is a page redirecting itself, e.g. a README to a file: URL.
                if (!userGesture) return !request.url.startsWith("file:///jbcefbrowser/") && request.url != "about:blank"
                follow(request.url)
                return true
            }
        }, browser.cefBrowser)
        browser.jbCefClient.addLifeSpanHandler(object : CefLifeSpanHandlerAdapter() {
            override fun onBeforePopup(cef: CefBrowser, frame: CefFrame, url: String, name: String?): Boolean {
                follow(url)
                return true
            }
        }, browser.cefBrowser)
        browser.loadHTML(SHELL)
    }

    /** A view shown before returns to its scroll position and open sections; a new one starts at [anchor] or at the top. */
    fun show(view: DocView, anchor: String? = null) =
        execute("($SHOW)(${view.id}, ${js(view.html(vietnamese))}, ${js(INTERNAL_URL + view.location.orEmpty())}, ${js(css())}, ${js(anchor)})")

    fun scrollTo(id: String) = execute("($SCROLL)(${js(id)})")

    /** Shows for a moment that the link [url] on a code block has worked. */
    fun confirm(url: String, done: String) = execute("($CONFIRM)(${js(url)}, ${js(done)})")

    private fun execute(script: String) = synchronized(waiting) { if (ready) run(script) else waiting += script }

    /** Not subject to the content security policy. */
    private fun run(script: String) = browser.cefBrowser.executeJavaScript(script, "", 0)

    private fun js(value: String?): String = Gson().toJson(value)

    private companion object {
        /** The fonts are large, so they are loaded once. */
        val SHELL get() = """<!DOCTYPE html><html lang="en"><head><meta charset="utf-8">
<meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; img-src data: https:; font-src data:">
<base href="$INTERNAL_URL"><style>$fontFaces</style><style id="theme"></style></head><body></body></html>"""

        /** Headings can be inside a closed section. */
        const val SCROLL = """id => {
  const target = document.getElementById(id);
  const folded = target?.closest('details');
  if (folded) folded.open = true;
  target?.scrollIntoView();
}"""

        const val SHOW = """(id, body, base, css, anchor) => {
  const at = window.fileDocsScroll ??= new Map();
  const sections = () => [...document.querySelectorAll('details')];
  if (window.fileDocsView !== undefined) at.set(window.fileDocsView, { y: scrollY, open: sections().map(d => d.open) });
  window.fileDocsView = id;
  document.querySelector('base').href = base;
  const style = document.getElementById('theme');
  if (style.textContent !== css) style.textContent = css;
  document.body.innerHTML = body;
  const before = at.get(id);
  if (before) sections().forEach((d, i) => d.open = before.open[i] ?? d.open);
  if (before || !anchor) scrollTo(0, before?.y ?? 0); else ($SCROLL)(anchor);
}"""

        const val CONFIRM = """(url, done) => {
  const link = [...document.querySelectorAll('.copy')].find(a => a.href === url);
  if (!link) return;
  const name = link.dataset.name ??= link.textContent;
  link.textContent = done;
  setTimeout(() => link.textContent = name, 1500);
}"""
    }
}
