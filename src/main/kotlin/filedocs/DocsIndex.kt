package filedocs

import filedocs.Origin.DevDocs

/** @param type the heading DevDocs groups it under, e.g. `Array` or `React: Hooks` */
data class Entry(val name: String, val path: String, val type: String = "") {
    val page get() = path.substringBefore('#')
    val anchor get() = path.substringAfter('#', "")
}

/**
 * Finds the DevDocs entry for a symbol. TypeScript and DevDocs name some owners differently, hence the aliases.
 * Returns nothing rather than a page that may be about something else: the caller then shows the JSDoc.
 */
class DocsIndex(private val entries: List<Entry>) {
    private val byKey = HashMap<String, MutableList<Entry>>()
    private val byPath = entries.associateBy { it.path }

    /** Pages, without the entries that are sections of one. */
    val paths: Set<String> = byPath.keys.filterTo(HashSet()) { '#' !in it }

    init {
        for (entry in entries) for (key in setOf(entry.name, normalize(entry.name))) byKey.getOrPut(key) { mutableListOf() } += entry
    }

    private val libraryNames by lazy {
        HashMap<String, MutableList<Entry>>().also { names -> for (entry in entries) for (key in setOf(entry.name, libraryName(entry.name))) names.getOrPut(key) { mutableListOf() } += entry }
    }

    /** Entries of an npm package called [name], in the order of the index. */
    fun named(name: String): List<Entry> = libraryNames[name].orEmpty()

    /** Entries that contain every word of [query], best match first. */
    fun search(query: String): List<Pair<Int, Entry>> {
        val words = query.lowercase().split(' ').filter(String::isNotEmpty)
        if (words.isEmpty()) return emptyList()
        return entries.mapNotNull { entry -> score(entry.name, words)?.let { it to entry } }.sortedWith(compareBy({ it.first }, { it.second.name.length }))
    }

    operator fun contains(path: String) = path in byPath

    operator fun get(path: String): Entry? = byPath[path]

    fun find(symbol: ApiSymbol): Entry? = when (symbol.origin) {
        DevDocs.NODE -> findNode(symbol)
        DevDocs.REACT -> findReact(symbol)
        DevDocs.SYNTAX, DevDocs.TYPES -> byPath[symbol.module]
        else -> keys(symbol).firstNotNullOfOrNull { byKey[it] }?.first()
    }

    private fun findReact(symbol: ApiSymbol): Entry? {
        if (symbol.name.isEmpty()) return byPath["reference/${symbol.module}"] ?: byPath["reference/react"]
        // Members of React types (`event.target`) have no pages of their own; `Children.map` is on the `Children` page.
        val name = if (symbol.owner == null) symbol.name else REACT_OWNERS[symbol.owner] ?: return null
        return byKey[name]?.find { it.path.startsWith("reference/react/") || it.path.startsWith("reference/react-dom/") }
    }

    private fun findNode(symbol: ApiSymbol): Entry? {
        if (symbol.owner == null && symbol.name in COMMONJS_GLOBALS) return byKey[symbol.name]?.find { it.page == "modules" }
        val page = symbol.module?.substringBefore('/')
        if (symbol.owner == null && (symbol.name.isEmpty() || symbol.name == symbol.module)) return byPath[page]
        if (symbol.owner == null && symbol.module == null) byPath[symbol.name]?.let { return it } // the globals `process`, `console`
        val hits = nodeKeys(symbol).mapNotNull { byKey[it] }
        // "server.listen()" exists for http, net and tls: the page tells them apart.
        for (found in hits) found.filter { it.page == page }.minByOrNull { if (it.isReferenceFor(symbol)) 0 else 1 }?.let { return it }
        return hits.firstNotNullOfOrNull { it.singleOrNull() }
    }

    /** Some names head both a reference section and a chapter of prose. */
    private fun Entry.isReferenceFor(symbol: ApiSymbol) = anchor.startsWith("class-") || symbol.static && anchor.startsWith("static-method-")

    companion object {
        /** The interface to document for a mixin member, given the type it is used on: `Body` on a `Request` is `Request`. */
        fun ownerFor(declared: String?, receiverType: String?): String? =
            if (receiverType != null && OWNER_ALIASES[declared]?.contains(receiverType) == true) receiverType else declared

        private val JSX_NAME = Regex("""^<(\w+)>.*""")

        /** 0 is the exact name, 1 the exact member (`map` for `Array.map`), higher is worse; null is no match. */
        private fun score(name: String, words: List<String>): Int? {
            val lower = name.lowercase()
            if (words.any { it !in lower }) return null
            val whole = lower.substringBefore('(').removeSuffix(" static").removeSuffix(" event").trim('<', '>', ' ').ifEmpty { lower }
            val member = whole.substringAfterLast('.')
            val query = words.joinToString(" ")
            return when {
                whole == query -> 0
                member == query -> 1
                whole.startsWith(query) -> 2
                member.startsWith(query) -> 3
                else -> 4
            }
        }

        /** `_.chunk(array)` is `_.chunk`, but `page.on('close')` is not `page.on`. */
        fun libraryName(name: String) =
            if (QUOTED_CALL.containsMatchIn(name)) name else name.replace(INVISIBLE, "").replace(ARGUMENTS, "").replace(VERSION_NOTE, "").replace(LEAFLET_CREATION, "").trim()

        private val QUOTED_CALL = Regex("""\(['"‘]""")
        private val INVISIBLE = Regex("""[\u200B-\u200D\u2060\u2063\uFEFF]""")
        private val ARGUMENTS = Regex("""[(\[].*$""", RegexOption.DOT_MATCHES_ALL)
        private val VERSION_NOTE = Regex("""\s+(\d+\.\d+\.\d+\+|experimental|deprecated).*$""")
        private val LEAFLET_CREATION = Regex("""^.* creation: (?=L\.)""")

        private fun normalize(name: String) = name
            .replace(JSX_NAME, "$1")
            .substringBefore('(')
            .removePrefix("Class ").removePrefix("Class: ")
            .trim()

        /** `URLSearchParams` becomes `urlSearchParams`, `Array` becomes `array`. */
        fun decapitalize(s: String): String {
            val capitals = s.takeWhile(Char::isUpperCase).length
            val lower = if (capitals > 1 && capitals < s.length) capitals - 1 else capitals
            return s.take(lower).lowercase() + s.drop(lower)
        }

        private fun keys(s: ApiSymbol): List<String> {
            val owner = s.owner ?: return buildList {
                if (s.module != null) {
                    add("${s.module}.${s.name}")
                    add("${s.module}.${s.name} static")
                    add("${s.module}.${decapitalize(s.name)}") // DevDocs writes "Intl.numberFormat"
                }
                add(s.name)
                if (s.origin == DevDocs.DOM) add("Window.${s.name}")
            }
            return buildList {
                for (o in owners(owner, s)) {
                    if (s.module != null) add("${s.module}.${decapitalize(o)}.${s.name}")
                    if (s.static) add("$o.${s.name} static")
                    add("$o.${s.name}")
                    if (!s.static) add("$o.${s.name} static")
                    if (s.name.startsWith("on")) add("$o.${s.name.drop(2)} event")
                }
                if (s.origin == DevDocs.JAVASCRIPT) add("${decapitalize(owner)}.${s.name}") // "error.stack"
                if (s.origin == DevDocs.DOM && s.name in EVENT_TARGET_METHODS) add("EventTarget.${s.name}")
            }
        }

        private val EVENT_TARGET_METHODS = setOf("addEventListener", "removeEventListener", "dispatchEvent")
        private val TYPED_ARRAY = Regex("""(Big)?(Int|Uint|Float)\d+(Clamped)?Array""")
        private val HTML_ELEMENT = Regex("""HTML\w*Element""")
        private val SVG_ELEMENT = Regex("""SVG\w*Element""")

        private fun owners(raw: String, s: ApiSymbol): List<String> {
            val owner = raw.removeSuffix("Constructor")
            val aliases = OWNER_ALIASES[owner] ?: when {
                TYPED_ARRAY.matches(owner) -> listOf("TypedArray")
                s.origin != DevDocs.DOM -> emptyList()
                // The typings redeclare inherited members; MDN has them on the interface that defines them.
                HTML_ELEMENT.matches(owner) -> listOf("HTMLElement", "Element", "Node")
                SVG_ELEMENT.matches(owner) -> listOf("SVGElement", "Element", "Node")
                owner.startsWith("Canvas") -> listOf("CanvasRenderingContext2D")
                owner.startsWith("Navigator") -> listOf("Navigator")
                else -> emptyList()
            }
            return listOf(owner) + aliases
        }

        private val OWNER_ALIASES = mapOf(
            "ReadonlyArray" to listOf("Array"),
            "ReadonlyMap" to listOf("Map"),
            "ReadonlySet" to listOf("Set"),
            "PromiseLike" to listOf("Promise"),
            "CallableFunction" to listOf("Function"),
            "NewableFunction" to listOf("Function"),
            "IteratorObject" to listOf("Iterator"),
            // DOM mixins: MDN documents the members on the interfaces that include them.
            "Animatable" to listOf("Element"),
            "AnimationFrameProvider" to listOf("Window"),
            "ARIAMixin" to listOf("Element"),
            "Body" to listOf("Response", "Request"),
            "BodyMixin" to listOf("Response", "Request"),
            "ChildNode" to listOf("Element", "CharacterData"),
            "Console" to listOf("console"),
            "CSSStyleProperties" to listOf("CSSStyleDeclaration"),
            "CSSStyleDeclarationBase" to listOf("CSSStyleDeclaration"),
            "Document" to listOf("Node"),
            "DocumentOrShadowRoot" to listOf("Document", "ShadowRoot"),
            "Element" to listOf("Node"),
            "ElementCSSInlineStyle" to listOf("HTMLElement"),
            "GlobalEventHandlers" to listOf("HTMLElement", "Element", "Document", "Window", "HTMLFormElement", "HTMLMediaElement"),
            "HTMLCollectionBase" to listOf("HTMLCollection"),
            "HTMLCollectionOf" to listOf("HTMLCollection"),
            "HTMLHyperlinkElementUtils" to listOf("HTMLAnchorElement"),
            "HTMLOrSVGElement" to listOf("HTMLElement"),
            "IRouter" to listOf("Express", "Application", "Router"),
            "InnerHTML" to listOf("Element"),
            "NodeListOf" to listOf("NodeList"),
            "NonDocumentTypeChildNode" to listOf("Element"),
            "NonElementParentNode" to listOf("Document"),
            "ParentNode" to listOf("Element", "Document", "DocumentFragment"),
            "Slottable" to listOf("Element"),
            "WebGLRenderingContextBase" to listOf("WebGLRenderingContext"),
            "WebGLRenderingContextOverloads" to listOf("WebGLRenderingContext"),
            "WebGL2RenderingContextBase" to listOf("WebGL2RenderingContext"),
            "WebGL2RenderingContextOverloads" to listOf("WebGL2RenderingContext", "WebGLRenderingContext"),
            "WindowEventHandlers" to listOf("Window"),
            "WindowLocalStorage" to listOf("Window"),
            "WindowOrWorkerGlobalScope" to listOf("Window"),
            "WindowSessionStorage" to listOf("Window"),
        )

        private val REACT_OWNERS = mapOf("Component" to "Component", "PureComponent" to "PureComponent", "ReactChildren" to "Children")

        private val COMMONJS_GLOBALS = setOf("require", "module", "exports", "__dirname", "__filename")

        /** Node names instance members after a sample variable: `emitter.on()`, `buf.toString()`. */
        private val NODE_INSTANCES = mapOf(
            "Buffer" to "buf",
            "ChildProcess" to "subprocess",
            "ClientRequest" to "request",
            "DatabaseSync" to "database",
            "EventEmitter" to "emitter",
            "FileHandle" to "filehandle",
            "FSWatcher" to "watcher",
            "IncomingMessage" to "message",
            "Interface" to "rl",
            "MessagePort" to "port",
            "MockTracker" to "mock",
            "PlatformPath" to "path",
            "ServerResponse" to "response",
            "StatementSync" to "statement",
            "StatsBase" to "stats",
            "SubtleCrypto" to "subtle",
            "TestContext" to "context",
            "X509Certificate" to "x509",
        )

        /** Every emitter class redeclares these; only the `events` page documents them. */
        private val EMITTER_METHODS = setOf(
            "addListener", "emit", "eventNames", "getMaxListeners", "listenerCount", "listeners", "off", "on", "once", "prependListener",
            "prependOnceListener", "rawListeners", "removeAllListeners", "removeListener", "setMaxListeners",
        )

        private fun nodeKeys(s: ApiSymbol): List<String> {
            val prefixes = s.module?.let { module ->
                val promises = if (module.endsWith("/promises")) module.removeSuffix("/promises") + "Promises" else null
                listOfNotNull(promises, module.replace('/', '.'), module.substringBefore('/')).distinct()
            }.orEmpty()
            val owner = s.owner?.removeSuffix("Constructor") ?: return prefixes.map { "$it.${s.name}" } + s.name
            val instance = listOfNotNull(NODE_INSTANCES[owner]?.let { "$it.${s.name}" }, "${decapitalize(owner)}.${s.name}")
            val static = listOf("$owner.${s.name}") + prefixes.map { "$it.$owner.${s.name}" }
            return when {
                s.static -> static + prefixes.map { "$it.${s.name}" } + instance
                s.name in EMITTER_METHODS -> instance + static + "emitter.${s.name}"
                else -> instance + static
            }
        }
    }
}
