package filedocs

import com.intellij.codeInsight.completion.CompletionContributor
import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.completion.CompletionResultSet
import com.intellij.codeInsight.completion.InsertionContext
import com.intellij.codeInsight.completion.PrioritizedLookupElement
import com.intellij.codeInsight.lookup.AutoCompletionPolicy
import com.intellij.codeInsight.lookup.CharFilter
import com.intellij.codeInsight.lookup.Lookup
import com.intellij.codeInsight.lookup.LookupElement
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.icons.AllIcons
import com.intellij.lang.javascript.DialectDetector
import com.intellij.lang.javascript.psi.JSAssignmentExpression
import com.intellij.lang.javascript.psi.JSBinaryExpression
import com.intellij.lang.javascript.psi.JSCallExpression
import com.intellij.lang.javascript.psi.JSExpressionStatement
import com.intellij.lang.javascript.psi.JSFile
import com.intellij.lang.javascript.psi.JSPrefixExpression
import com.intellij.lang.javascript.psi.JSProperty
import com.intellij.lang.javascript.psi.JSReferenceExpression
import com.intellij.lang.javascript.psi.ecma6.ES6Decorator
import com.intellij.lang.javascript.psi.ecma6.TypeScriptType
import com.intellij.lang.javascript.psi.ecmal4.JSReferenceListMember
import com.intellij.openapi.editor.Document
import com.intellij.patterns.StandardPatterns
import com.intellij.psi.xml.XmlDocument
import com.intellij.psi.xml.XmlText

/** Offers snippets while the user types, below what WebStorm offers itself. */
class SnippetCompletion : CompletionContributor() {
    override fun fillCompletionVariants(parameters: CompletionParameters, result: CompletionResultSet) {
        val prefix = result.prefixMatcher.prefix
        if (prefix.length < MIN_PREFIX) return result.restartCompletionOnPrefixChange(StandardPatterns.string().longerThan(MIN_PREFIX - 1))
        if (parameters.isAutoPopup && parameters.position.parent is JSReferenceExpression) {
            // After a complete word, such as `return email`, Enter must start a new line. So the snippets go when the word is complete.
            val typed = parameters.originalPosition?.parent as? JSReferenceExpression
            if (prefix in WORDS || typed?.resolve()?.containingFile == parameters.originalFile) return result.restartCompletionOnAnyPrefixChange()
            val words = Regex("\\b${Regex.escape(prefix)}[\\w$]*").findAll(parameters.originalFile.text).map { it.value }.toSet() + WORDS.filter { it.startsWith(prefix) } - prefix
            if (words.isNotEmpty()) result.restartCompletionOnPrefixChange(StandardPatterns.string().oneOf(words))
        }
        val codeFor = codeFor(parameters, prefix) ?: return
        val found = Snippets.suggest(prefix).mapNotNull { snippet -> codeFor(snippet)?.let { snippet to it } }
        if (found.size > MAX_ITEMS) result.restartCompletionOnAnyPrefixChange()
        found.take(MAX_ITEMS).forEachIndexed { i, (snippet, code) -> result.addElement(PrioritizedLookupElement.withPriority(element(snippet, code), PRIORITY - i)) }
    }

    /** What to insert for a snippet at this place, or null when none fits here. */
    private fun codeFor(parameters: CompletionParameters, prefix: String): ((Snippet) -> Inserted?)? {
        val file = parameters.originalFile
        val position = parameters.position
        val parent = position.parent
        val before = file.text.substring(0, (parameters.offset - prefix.length).coerceIn(0, file.textLength))
        val startsLine = before.substringAfterLast('\n').isBlank()
        // Prose goes on after other words; a new element stands alone.
        val isAlone = before.trimEnd().lastOrNull().let { it == null || it == '>' || it == '}' }
        val isJsx = file is JSFile && !file.name.endsWith("ts")
        val scripts = listOfNotNull("js", "jsx".takeIf { isJsx }) + if (DialectDetector.isTypeScript(position)) listOfNotNull("ts", "tsx".takeIf { isJsx }) else emptyList()
        if (parent is JSReferenceExpression) {
            val use = parent.parent
            val isName = use is JSProperty && use.textRange.startOffset == parent.textRange.startOffset
            if (parent.qualifier != null || isName || use is JSReferenceExpression || use is JSCallExpression || use is TypeScriptType || use is JSReferenceListMember || use is ES6Decorator) return null
            if (use is JSExpressionStatement) return if (startsLine) ({ if (it.language in scripts && !it.isMarkup) Inserted(it.code, isBlock = true) else null }) else null
            // `!empty` must negate all of `keys.length === 0`.
            val isOperand = use is JSPrefixExpression || use is JSBinaryExpression && use !is JSAssignmentExpression
            return { snippet -> if (snippet.language in scripts) (snippet.value ?: snippet.code.takeIf { snippet.isMarkup && it.startsWith("<") })?.let { Inserted(if (isOperand) "($it)" else it, isBlock = false) } else null }
        }
        return when {
            file is JSFile -> if (parent is XmlText && isAlone) ({ if (it.language in scripts && it.isMarkup) Inserted(it.code, isBlock = false) else null }) else null
            position.language.isKindOf("CSS") -> {
                val styles = if ("<style" in before) before.substringAfterLast("<style") else before
                if (startsLine && styles.count { it == '{' } == styles.count { it == '}' }) ({ if (it.language == "css") Inserted(it.code, isBlock = true) else null }) else null
            }
            parent is XmlText || parent is XmlDocument -> if (startsLine && isAlone) ({ if (it.language == "html") Inserted(it.code, isBlock = true) else null }) else null
            else -> null
        }
    }

    /** @param isBlock stands on lines of its own */
    private class Inserted(val code: String, val isBlock: Boolean)

    private fun element(snippet: Snippet, inserted: Inserted): LookupElement =
        // The space keeps a word from being exactly what is typed: such items jump to the top, above the user's own names.
        LookupElementBuilder.create(snippet, snippet.title).withLookupStrings(snippet.words.map { "$it " }).withIcon(AllIcons.Nodes.Template)
            .withTailText("  " + inserted.code.lineSequence().first().trim().let { if (it.length > MAX_PREVIEW) it.take(MAX_PREVIEW) + "…" else it }, true)
            .withTypeText(snippet.topic)
            .withInsertHandler { context, _ -> insert(context, inserted) }
            .withAutoCompletionPolicy(AutoCompletionPolicy.NEVER_AUTOCOMPLETE)

    private fun insert(context: InsertionContext, inserted: Inserted) {
        val document = context.document
        document.deleteString(context.startOffset, context.tailOffset)
        val code = fitted(inserted.code, document, context.startOffset, inserted.isBlock)
        document.insertString(context.startOffset, code)
        context.editor.caretModel.moveToOffset(context.startOffset + code.length)
    }

    private companion object {
        const val MIN_PREFIX = 3
        const val MAX_ITEMS = 8
        const val MAX_PREVIEW = 48
        const val PRIORITY = -1_000.0

        /** Words that often end a line. */
        val WORDS = setOf("break", "continue", "debugger", "default", "else", "false", "finally", "null", "return", "super", "this", "true", "try", "undefined")
    }
}

/** Only Enter and Tab insert a snippet; "day." or "day(" must stay what the user typed. */
class SnippetCharFilter : CharFilter() {
    override fun acceptChar(c: Char, prefixLength: Int, lookup: Lookup): Result? =
        if (lookup.currentItem?.`object` is Snippet && !Character.isJavaIdentifierPart(c)) Result.HIDE_LOOKUP else null
}

/** [code] with the indentation of the line at [offset]. A [isBlock] does not run into code that follows on this line. */
fun fitted(code: String, document: Document, offset: Int, isBlock: Boolean = true): String {
    val line = document.getLineNumber(offset)
    val indent = document.charsSequence.subSequence(document.getLineStartOffset(line), offset).takeWhile { it == ' ' || it == '\t' }
    val isBeforeCode = isBlock && document.charsSequence.subSequence(offset, document.getLineEndOffset(line)).isNotBlank()
    return code.replace(Regex("\\n(?=[^\\n])"), "\n$indent") + if (isBeforeCode) "\n$indent" else ""
}
