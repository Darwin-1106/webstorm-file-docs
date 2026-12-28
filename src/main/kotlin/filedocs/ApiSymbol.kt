package filedocs

/** Where a symbol is declared. DevDocs covers the first four; the rest fall back to JSDoc and the package README. */
sealed interface Origin {
    val label: String

    enum class DevDocs(val slug: String, override val label: String) : Origin {
        JAVASCRIPT("javascript", "JavaScript"),
        DOM("dom", "Web APIs"),
        NODE("node", "Node.js"),
        REACT("react", "React"),
        SYNTAX("javascript", "JavaScript syntax"),
        TYPES("typescript", "TypeScript syntax"),
    }

    data class Package(val name: String) : Origin {
        override val label get() = name
    }

    data object Project : Origin {
        override val label get() = "Project"
    }
}

/**
 * @param module path of the page for syntax, else Node module (`fs/promises`) or TypeScript namespace (`Intl`) around the declaration
 * @param owner class, interface or typed variable that holds the member
 * @param name empty when the symbol is the module itself
 * @param major major version of the package that declares it, to choose matching docs
 * @param file declaring file below node_modules, for packages
 */
data class ApiSymbol(
    val origin: Origin,
    val module: String?,
    val owner: String?,
    val name: String,
    val static: Boolean = false,
    val major: Int? = null,
    val file: String? = null,
) {
    /** The member alone, for the list, which names [context] after it. */
    val label get() = name.ifEmpty { module.orEmpty() }

    /** Class or module the member belongs to. */
    val context: String?
        get() = when {
            name.isEmpty() || origin == Origin.DevDocs.SYNTAX || origin == Origin.DevDocs.TYPES -> null
            // `_.chunk` is declared on `LoDashStatic`, a name users never see.
            origin is Origin.Package -> owner?.takeUnless { it.endsWith("Static") } ?: origin.name
            else -> owner?.removeSuffix("Constructor")?.takeUnless { it == "PlatformPath" } ?: module?.takeIf { origin != Origin.DevDocs.REACT }
        }.takeIf { it != label }

    val displayName: String
        get() {
            val showModule = name.isEmpty() || origin == Origin.DevDocs.NODE || origin == Origin.DevDocs.JAVASCRIPT
            return listOfNotNull(module.takeIf { showModule }, owner?.removeSuffix("Constructor"), name.ifEmpty { null }).distinct().joinToString(".")
        }
}

private val DOM_BUILTIN_LIB = Regex("""lib\.(dom|webworker|scripthost)(\.\w+)*\.d\.ts""")
private val JS_BUILTIN_LIB = Regex("""lib(\.\w+)*\.d\.ts""")
private const val NODE_MODULES = "/node_modules/"

/** Package that owns [path], with `@types/scope__name` mapped back to `@scope/name`. */
fun packageName(path: String): String? {
    if (NODE_MODULES !in path) return null
    val parts = path.substringAfterLast(NODE_MODULES).split('/')
    val name = if (parts[0].startsWith("@") && parts.size > 1) "${parts[0]}/${parts[1]}" else parts[0]
    val untyped = name.removePrefix("@types/")
    return if (untyped != name && "__" in untyped) "@" + untyped.replaceFirst("__", "/") else untyped
}

fun originOfPackage(name: String): Origin = when (name) {
    "node" -> Origin.DevDocs.NODE
    "react", "react-dom" -> Origin.DevDocs.REACT
    "undici-types" -> Origin.DevDocs.DOM // Node's typings take `Response` and the like from there
    else -> Origin.Package(Library.of(name)?.npm?.first() ?: name)
}

fun originOf(path: String, inProject: Boolean): Origin {
    val file = path.substringAfterLast('/')
    val pkg = packageName(path)
    if (pkg == null && inProject) return Origin.Project
    if (pkg == null || pkg == "typescript") {
        if (DOM_BUILTIN_LIB.matches(file)) return Origin.DevDocs.DOM
        if (JS_BUILTIN_LIB.matches(file)) return Origin.DevDocs.JAVASCRIPT
        if (file == "react.d.ts") return Origin.DevDocs.REACT // bundled with WebStorm for projects without @types/react
    }
    return pkg?.let(::originOfPackage) ?: Origin.Package("Other libraries")
}
