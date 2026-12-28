package filedocs

import com.google.gson.JsonParser
import com.intellij.icons.AllIcons
import com.intellij.lang.ecmascript6.psi.ES6ImportDeclaration
import com.intellij.lang.ecmascript6.psi.ES6ImportExportSpecifier
import com.intellij.lang.ecmascript6.psi.ES6ImportSpecifier
import com.intellij.lang.ecmascript6.psi.ES6ImportedBinding
import com.intellij.lang.javascript.documentation.JSDocumentationUtils
import com.intellij.lang.javascript.psi.JSElement
import com.intellij.lang.javascript.psi.JSFile
import com.intellij.lang.javascript.psi.JSFunction
import com.intellij.lang.javascript.psi.JSFunctionExpression
import com.intellij.lang.javascript.psi.JSParameter
import com.intellij.lang.javascript.psi.JSRecursiveWalkingElementVisitor
import com.intellij.lang.javascript.psi.JSReferenceExpression
import com.intellij.lang.javascript.psi.JSVariable
import com.intellij.lang.javascript.psi.ecma6.TypeScriptImportStatement
import com.intellij.lang.javascript.psi.ecma6.TypeScriptIndexSignature
import com.intellij.lang.javascript.psi.ecma6.TypeScriptModule
import com.intellij.lang.javascript.psi.ecmal4.JSAttributeList
import com.intellij.lang.javascript.psi.ecmal4.JSAttributeListOwner
import com.intellij.lang.javascript.psi.ecmal4.JSClass
import com.intellij.lang.javascript.psi.resolve.JSResolveUtil
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.roots.ProjectFileIndex
import com.intellij.openapi.util.TextRange
import com.intellij.openapi.vfs.VfsUtilCore
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiNamedElement
import com.intellij.psi.ResolveResult
import com.intellij.psi.SmartPointerManager
import com.intellij.psi.SmartPsiElementPointer
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.xml.XmlTag
import javax.swing.Icon

/**
 * One API used in the file.
 *
 * @property symbols every declaration it may mean, e.g. `console` from both the DOM and Node typings
 * @param usages where the file uses it, in document order
 */
class DocItem(val key: Key, val declaration: SmartPsiElementPointer<PsiElement>?, val usages: List<TextRange>, val icon: Icon, val context: String?) {
    /** Two items with equal keys show the same docs. [localDoc] tells apart project functions that share a name, and edits to their JSDoc. */
    data class Key(val symbols: List<ApiSymbol>, val localDoc: String?)

    val symbols get() = key.symbols
    val symbol get() = symbols.first()
}

/** Collects the documented APIs a JavaScript or TypeScript file uses. Call in a smart-mode read action. */
class FileScanner(private val file: JSFile) {
    private class Found(val declaration: PsiElement?, val usages: MutableList<TextRange> = mutableListOf())

    private val fileIndex = ProjectFileIndex.getInstance(file.project)
    private val majors = HashMap<Origin, Int?>()
    private val imports: Map<String, PsiElement> = PsiTreeUtil.findChildrenOfType(file, ES6ImportDeclaration::class.java)
        .flatMap { it.importedBindings.toList() + it.importSpecifiers }
        .mapNotNull { part -> ((part as? ES6ImportSpecifier)?.declaredName ?: (part as? PsiNamedElement)?.name)?.let { it to part } }
        .toMap()
    private val found = LinkedHashMap<DocItem.Key, Found>()

    fun scan(): List<DocItem> {
        file.accept(object : JSRecursiveWalkingElementVisitor() {
            override fun visitElement(element: PsiElement) {
                ProgressManager.checkCanceled()
                when (element) {
                    is JSReferenceExpression -> add(targets(element), element.referenceNameElement?.textRange)
                    is ES6ImportSpecifier -> add(throughImport(element), element.textRange)
                    is XmlTag -> if (element.name.firstOrNull()?.isUpperCase() == true) { // a fragment `<>` has no name
                        val start = element.textRange.startOffset + 1
                        add(element.references.flatMap { ref -> ref.resolve()?.let(::throughImport).orEmpty() }, TextRange(start, start + element.name.length))
                    }
                }
                if (element.firstChild == null) syntaxOf(element)?.let { add(listOf(it to null), element.textRange) }
                super.visitElement(element)
            }
        })
        val pointers = SmartPointerManager.getInstance(file.project)
        return found.map { (key, it) ->
            val symbol = key.symbols.first()
            val context = if (symbol.origin == Origin.Project) it.declaration?.containingFile?.name.takeIf { name -> name != file.name } else symbol.context
            DocItem(key, it.declaration?.let(pointers::createSmartPsiElementPointer), it.usages, icon(symbol, it.declaration), context)
        }
    }

    /** The language, the platforms and the packages that a package.json above the file names. */
    fun searchSets(): List<WantedSet> {
        val packages = generateSequence(file.originalFile.virtualFile?.parent) { it.parent }.mapNotNull { it.findChild("package.json") }.flatMap { manifest ->
            runCatching { JsonParser.parseString(VfsUtilCore.loadText(manifest)).asJsonObject }.getOrNull()
                ?.let { json -> listOf("dependencies", "devDependencies").flatMap { json.getAsJsonObject(it)?.keySet().orEmpty() } }.orEmpty()
        }.mapNotNull { Library.of(it.removePrefix("@types/")) }.distinct().toList()
        return DEFAULT_SEARCH_SETS.map { set -> Origin.DevDocs.entries.find { it.slug == set.slug }?.let { set.copy(major = major(it)) } ?: set } +
            packages.map { WantedSet(it.slug, major(Origin.Package(it.npm.first())), it.minMajor ?: 0) }
    }

    private fun icon(symbol: ApiSymbol, declaration: PsiElement?): Icon {
        val target = declaration?.navigationElement
        val type = (target as? JSVariable)?.typeElement?.text
        return when {
            symbol.name.isEmpty() -> AllIcons.Nodes.Module
            symbol.origin == Origin.DevDocs.SYNTAX || symbol.origin == Origin.DevDocs.TYPES -> AllIcons.FileTypes.JavaScript
            // `declare var Array: ArrayConstructor` is a class to its users.
            type != null && (type.endsWith("Constructor") || "prototype:" in type) -> AllIcons.Nodes.Class
            else -> target?.getIcon(0) ?: AllIcons.Nodes.Function
        }
    }

    private fun add(targets: List<Pair<ApiSymbol, PsiElement?>>, range: TextRange?) {
        if (targets.isEmpty() || range == null) return
        val (symbol, declaration) = targets.first()
        val localDoc = if (symbol.origin != Origin.Project || declaration == null) null
        else declaration.containingFile.originalFile.virtualFile?.path + JSDocumentationUtils.findDocComment(declaration)?.text
        found.getOrPut(DocItem.Key(targets.map { it.first }.distinct(), localDoc)) { Found(declaration) }.usages += range
    }

    private fun targets(reference: JSReferenceExpression): List<Pair<ApiSymbol, PsiElement?>> {
        if (reference.referenceName in PRIMITIVES) return emptyList() // the `string` type resolves to the `String` interface
        val resolved = reference.multiResolve(false).elements().flatMap(::throughImport)
        if (resolved.isNotEmpty()) return resolved.map { (symbol, declaration) -> symbol.onReceiver(reference) to declaration }
        // No typings, or a default import they do not allow: the import still tells where `fs.readFile` comes from.
        val name = reference.referenceName ?: return emptyList()
        val qualifier = reference.qualifier ?: return listOfNotNull(imported(reference)?.let { it to null })
        val module = (qualifier as? JSReferenceExpression)?.let(::imported)
        if (module != null) return if (module.name.isEmpty()) listOf(module.copy(name = name) to null) else emptyList()
        // WebStorm cannot resolve the members of Node's `EventEmitter`, but it knows that type.
        val (from, owner) = JSResolveUtil.getExpressionJSType(qualifier)?.typeText?.let(NODE_TYPE::find)?.destructured ?: return emptyList()
        return if (from in NODE_MODULES) listOf(ApiSymbol(Origin.DevDocs.NODE, from, owner, name, major = major(Origin.DevDocs.NODE)) to null) else emptyList()
    }

    private fun imported(reference: JSReferenceExpression): ApiSymbol? {
        if (reference.qualifier != null) return null
        val part = imports[reference.referenceName] ?: return null
        val resolved = reference.resolve()
        val shadowed = resolved != null && resolved.containingFile == file && PsiTreeUtil.getParentOfType(resolved, ES6ImportDeclaration::class.java, false) == null
        return if (shadowed) null else fromImport(part)
    }

    /** `document.querySelector` is declared on the mixin `ParentNode`; its docs are those of `Document`. */
    private fun ApiSymbol.onReceiver(reference: JSReferenceExpression): ApiSymbol {
        val qualifier = reference.qualifier
        if (origin != Origin.DevDocs.DOM && owner != "IRouter" || owner == null || qualifier == null) return this
        val type = JSResolveUtil.getExpressionJSType(qualifier)?.substitute()?.typeText ?: return this
        return copy(owner = DocsIndex.ownerFor(owner, TYPE_NAME.find(type)?.value))
    }

    private fun Array<out ResolveResult>.elements() = mapNotNull { it.element }

    /** Follows an import or re-export to the real declaration. */
    private fun throughImport(element: PsiElement): List<Pair<ApiSymbol, PsiElement?>> {
        val targets = when (element) {
            is ES6ImportExportSpecifier -> element.resolveOverAliases().elements()
            is ES6ImportedBinding -> element.multiResolve(false).elements()
            else -> return listOfNotNull(describe(element)?.let { it to element })
        }
        // `import internal = require("node:events")` in typings is a hop, not a declaration.
        return targets.filter { it !is ES6ImportExportSpecifier && it !is ES6ImportedBinding && it !is TypeScriptImportStatement }
            .mapNotNull { target -> describe(target)?.let { it to target } }
            .ifEmpty { listOfNotNull(fromImport(element)?.let { it to null }) }
    }

    private fun fromImport(element: PsiElement): ApiSymbol? {
        val from = PsiTreeUtil.getParentOfType(element, ES6ImportDeclaration::class.java)?.fromClause?.referenceText?.trim('"', '\'', '`') ?: return null
        if (from.startsWith(".") || from.startsWith("/")) return null
        val name = (element as? ES6ImportExportSpecifier)?.referenceName.orEmpty()
        val module = from.removePrefix("node:")
        if (module != from || module.substringBefore('/') in NODE_MODULES) return ApiSymbol(Origin.DevDocs.NODE, module, null, name, major = major(Origin.DevDocs.NODE))
        val origin = originOfPackage(packageName("/node_modules/$from")!!)
        return ApiSymbol(origin, from, null, name, major = major(origin))
    }

    private fun describe(wrapped: PsiElement): ApiSymbol? {
        // The TypeScript engine wraps declarations in light elements whose parent is the declaration itself.
        val target = wrapped.navigationElement.takeIf { it.containingFile == wrapped.containingFile } ?: wrapped
        val declaration = if (target is JSFunction && target.isConstructor) PsiTreeUtil.getParentOfType(target, JSClass::class.java) ?: target else target
        if (declaration is JSParameter || declaration is TypeScriptIndexSignature || declaration !is JSElement) return null
        val psiFile = declaration.containingFile ?: return null
        if (declaration is PsiFile) return packageFile(psiFile)
        val virtualFile = psiFile.originalFile.virtualFile ?: return null
        val origin = originOf(virtualFile.path, fileIndex.isInContent(virtualFile))
        if (origin == Origin.Project && !isWorthListing(declaration)) return null

        var owner: String? = null
        var module: String? = null
        var static = (declaration as? JSAttributeListOwner)?.attributeList?.hasModifier(JSAttributeList.ModifierType.STATIC) == true
        for (parent in generateSequence(declaration.parent) { it.parent }.takeWhile { it !is PsiFile && it !is JSFunction }) when (parent) {
            is JSClass -> if (owner == null) {
                owner = parent.name
                if (owner?.endsWith("Constructor") == true) static = true
            }
            // `declare var URL: { parse(): URL }` holds the static members.
            is JSVariable -> if (owner == null) {
                owner = parent.name
                static = true
            }
            is TypeScriptModule -> if (module == null || parent.isExternal) module = parent.moduleName()
        }
        if (declaration is TypeScriptModule && declaration.isExternal) {
            return ApiSymbol(origin, declaration.moduleName(), null, "", major = major(origin))
        }
        val name = (declaration as? PsiNamedElement)?.name
            ?: owner?.removeSuffix("Constructor")?.also { owner = null } // construct signature: document the class
            ?: return null
        val file = if (origin is Origin.Package) virtualFile.path.substringAfterLast("/node_modules/") else null
        return ApiSymbol(origin, module, owner, name, static, major(origin), file)
    }

    /** `import x from "pkg"` can resolve to the package's entry file. */
    private fun packageFile(psiFile: PsiFile): ApiSymbol? {
        val virtualFile = psiFile.originalFile.virtualFile ?: return null
        val name = packageName(virtualFile.path) ?: return null
        val origin = originOfPackage(name)
        val file = virtualFile.name.removeSuffix(".d.ts")
        val module = if (origin == Origin.DevDocs.NODE) file else if (name == "react-dom" && file != "index") "$name/$file" else name
        return ApiSymbol(origin, module, null, "", major = major(origin))
    }

    private fun TypeScriptModule.moduleName() = (if (isExternal) externalModuleText else name)?.trim('"', '\'')?.removePrefix("node:")

    /** Locals and fields of the open file are noise; its functions and classes are not. */
    private fun isWorthListing(declaration: PsiElement): Boolean =
        declaration.containingFile.originalFile != file.originalFile || declaration is JSFunction || declaration is JSClass ||
            (declaration as? JSVariable)?.initializer is JSFunctionExpression

    /** Major version installed for this file, so that every symbol of a package gets the same docs. */
    private fun major(origin: Origin): Int? = majors.getOrPut(origin) {
        val packages = when (origin) {
            Origin.DevDocs.NODE -> listOf("@types/node")
            Origin.DevDocs.REACT -> listOf("react", "@types/react")
            is Origin.Package -> Library.of(origin.name)?.npm.orEmpty().flatMap { listOf(it, "@types/" + it.removePrefix("@").replace("/", "__")) }
            else -> return null
        }
        val folders = generateSequence(file.originalFile.virtualFile?.parent) { it.parent }
        val manifest = packages.firstNotNullOfOrNull { name -> folders.firstNotNullOfOrNull { it.findFileByRelativePath("node_modules/$name/package.json") } }
        runCatching {
            JsonParser.parseString(VfsUtilCore.loadText(manifest!!)).asJsonObject["version"].asString.substringBefore('.').toInt()
        }.getOrNull()
    }

    companion object {
        val DEFAULT_SEARCH_SETS = listOf("javascript", "typescript", "react", "node", "dom", "css").map(::WantedSet)
        private val TYPE_NAME = Regex("""\w+""")
        private val NODE_TYPE = Regex("""^module:(?:node:)?(\w+)\.(\w+)""")
        private val PRIMITIVES = setOf("string", "number", "boolean", "symbol", "bigint", "object")
        private val NODE_MODULES = setOf(
            "assert", "async_hooks", "buffer", "child_process", "cluster", "console", "crypto", "dgram", "diagnostics_channel", "dns", "events",
            "fs", "http", "http2", "https", "inspector", "module", "net", "os", "path", "perf_hooks", "process", "querystring", "readline", "repl",
            "stream", "string_decoder", "timers", "tls", "tty", "url", "util", "v8", "vm", "worker_threads", "zlib",
        )
    }
}
