package filedocs

import com.intellij.ide.ui.UISettings
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.ui.ColorUtil
import com.intellij.ui.jcef.JBCefApp
import com.intellij.ui.jcef.JBCefScrollbarsHelper
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import java.awt.Color
import java.nio.file.Files
import java.nio.file.Path
import java.util.Base64

private object PageTheme

private val pageCss by lazy { PageTheme::class.java.getResource("/filedocs/page.css")!!.readText() }

/** Chromium sees only the fonts of the operating system. The IDE's defaults, Inter and JetBrains Mono, come with its Java runtime. */
val fontFaces by lazy {
    listOf(
        Triple("Inter", 400, "Inter-Regular.otf"), Triple("Inter", 600, "Inter-SemiBold.otf"),
        Triple("JetBrains Mono", 400, "JetBrainsMono-Regular.ttf"), Triple("JetBrains Mono", 600, "JetBrainsMono-SemiBold.ttf"),
    ).joinToString("\n") { (family, weight, file) ->
        val path = Path.of(System.getProperty("java.home"), "lib", "fonts", file)
        if (!Files.exists(path)) "" else "@font-face { font-family: '$family'; font-weight: $weight; src: url(data:font/${file.substringAfterLast('.')};base64,${Base64.getEncoder().encodeToString(Files.readAllBytes(path))}); }"
    }
}

/** ColorUtil.toHex() drops the alpha of translucent theme colours. */
private fun css(color: Color) = if (color.alpha == 255) "#" + ColorUtil.toHex(color) else "rgba(${color.red},${color.green},${color.blue},${color.alpha / 255f})"

/** The style of the docs page in the colours and fonts of the IDE. */
fun css(): String {
    val scheme = EditorColorsManager.getInstance().globalScheme
    fun code(key: TextAttributesKey) = css(scheme.getAttributes(key)?.foregroundColor ?: scheme.defaultForeground)
    // An off-screen browser multiplies CSS pixels by the zoom of the IDE, which the size of the label font already contains.
    val zoom = if (JBCefApp.isOffScreenRenderingModeEnabled()) UISettings.getInstance().currentIdeScale else 1f
    // A light IDE can have a dark editor scheme, whose colours need their own background.
    val codeBackground = if (ColorUtil.isDark(scheme.defaultBackground) == ColorUtil.isDark(JBUI.CurrentTheme.ToolWindow.background())) "" else "--code-bg: ${css(scheme.defaultBackground)};"
    return """
        $pageCss
        :root {
          color-scheme: ${if (ColorUtil.isDark(JBUI.CurrentTheme.ToolWindow.background())) "dark" else "light"};
          --bg: ${css(JBUI.CurrentTheme.ToolWindow.background())}; --fg: ${css(UIUtil.getLabelForeground())};
          --link: ${css(JBUI.CurrentTheme.Link.Foreground.ENABLED)}; --accent: ${css(JBUI.CurrentTheme.DefaultTabs.underlineColor())};
          --font: '${UIUtil.getLabelFont().family}'; --font-size: ${UIUtil.getLabelFont().size2D / zoom}px; --mono: '${scheme.editorFontName}';
          --info-bg: ${css(JBUI.CurrentTheme.Banner.INFO_MUTED_BACKGROUND)}; --info-line: ${css(JBUI.CurrentTheme.Banner.INFO_MUTED_BORDER_COLOR)};
          --warning-bg: ${css(JBUI.CurrentTheme.Banner.WARNING_BACKGROUND)}; --warning-line: ${css(JBUI.CurrentTheme.Banner.WARNING_BORDER_COLOR)};
          --error-bg: ${css(JBUI.CurrentTheme.Banner.ERROR_BACKGROUND)}; --error-line: ${css(JBUI.CurrentTheme.Banner.ERROR_BORDER_COLOR)};
          $codeBackground
          --code-fg: ${css(scheme.defaultForeground)}; --code-comment: ${code(DefaultLanguageHighlighterColors.LINE_COMMENT)};
          --code-string: ${code(DefaultLanguageHighlighterColors.STRING)}; --code-number: ${code(DefaultLanguageHighlighterColors.NUMBER)};
          --code-keyword: ${code(DefaultLanguageHighlighterColors.KEYWORD)}; --code-call: ${code(DefaultLanguageHighlighterColors.FUNCTION_DECLARATION)};
          --code-tag: ${code(DefaultLanguageHighlighterColors.MARKUP_TAG)};
        }
        ${JBCefScrollbarsHelper.buildScrollbarsStyle()}
    """
}
