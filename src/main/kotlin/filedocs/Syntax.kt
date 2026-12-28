package filedocs

import com.intellij.lang.javascript.psi.JSFunction
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import filedocs.Origin.DevDocs.SYNTAX
import filedocs.Origin.DevDocs.TYPES

/**
 * The part of the language that a token stands for: `instanceof`, `async function`, `?.`.
 * What everyone reads without help, such as `=`, `+`, `if` and `return`, is left out.
 */
fun syntaxOf(token: PsiElement): ApiSymbol? {
    val parent = token.parent ?: return null
    if (parent is PsiFile) return null
    val type = token.node.elementType.toString().removePrefix("JS:")
    val inside = parent.javaClass.simpleName.removeSuffix("Impl")
    fun js(name: String, path: String) = ApiSymbol(SYNTAX, path, null, name)
    fun ts(name: String, path: String) = ApiSymbol(TYPES, "docs/handbook/$path", null, name)
    fun has(token: String) = generateSequence(parent.firstChild) { it.nextSibling }.any { it.node.elementType.toString() == "JS:$token" }

    if (inside.startsWith("TypeScript")) when (type) {
        "KEYOF_KEYWORD" -> return ts("keyof", "2/keyof-types")
        "INFER_KEYWORD" -> return ts("infer", "2/conditional-types")
        "INTERFACE_KEYWORD" -> return ts("interface", "2/objects")
        "TYPE_KEYWORD" -> return ts("type", "2/everyday-types")
        "ENUM_KEYWORD" -> return ts("enum", "enums")
        "AS_KEYWORD" -> return ts("as", "2/everyday-types")
        "IS_KEYWORD" -> return ts("is (type predicate)", "2/narrowing")
        "NAMESPACE_KEYWORD" -> return ts("namespace", "namespaces")
        "LT" -> return if (inside == "TypeScriptTypeParameterList") ts("<T> generics", "2/generics") else null
        "OR" -> return ts("| union type", "2/everyday-types")
        "TYPEOF_KEYWORD" -> return ts("typeof type", "2/typeof-types")
        "QUEST" -> return if (inside == "TypeScriptConditionalType") ts("extends ? : conditional type", "2/conditional-types") else null
        "IN_KEYWORD" -> return ts("[K in T] mapped type", "2/mapped-types")
        "LBRACKET" -> return if (inside == "TypeScriptIndexedAccessType") ts("T[K] indexed access", "2/indexed-access-types") else null
        "EXTENDS_KEYWORD", "EXCL" -> return null
    }
    return when (type) {
        "ASYNC_KEYWORD" -> {
            val function = PsiTreeUtil.getParentOfType(token, JSFunction::class.java)
            if (function?.isGenerator == true) js("async function*", "statements/async_function*") else js("async function", "statements/async_function")
        }
        "AWAIT_KEYWORD" -> if (inside == "JSForInStatement") null else js("await", "operators/await")
        "YIELD_KEYWORD" -> if (has("MULT")) js("yield*", "operators/yield*") else js("yield", "operators/yield")
        "MULT" -> if (inside.contains("Function") || inside == "JSAttributeList") js("function*", "statements/function*") else null
        "EQGT" -> js("=> arrow function", "functions/arrow_functions")
        "FUNCTION_KEYWORD" -> js("function", if (inside.contains("Expression")) "operators/function" else "statements/function")
        "CLASS_KEYWORD" -> js("class", "statements/class")
        "EXTENDS_KEYWORD" -> js("extends", "classes/extends")
        "STATIC_KEYWORD" -> js("static", "classes/static")
        "PRIVATE_IDENTIFIER" -> js("#private", "classes/private_elements")
        "SUPER_KEYWORD" -> js("super", "operators/super")
        "THIS_KEYWORD" -> js("this", "operators/this")
        "GET_KEYWORD" -> js("get", "functions/get")
        "SET_KEYWORD" -> js("set", "functions/set")
        "NEW_KEYWORD" -> if (inside == "ES6MetaProperty") js("new.target", "operators/new.target") else js("new", "operators/new")
        "IMPORT_KEYWORD" -> when (inside) {
            "ES6ImportCall" -> js("import()", "operators/import")
            "ES6MetaProperty" -> js("import.meta", "operators/import.meta")
            else -> js("import", "statements/import")
        }
        "EXPORT_KEYWORD" -> js("export", "statements/export")
        "INSTANCEOF_KEYWORD" -> js("instanceof", "operators/instanceof")
        "TYPEOF_KEYWORD" -> js("typeof", "operators/typeof")
        "DELETE_KEYWORD" -> js("delete", "operators/delete")
        "VOID_KEYWORD" -> if (inside == "JSPrefixExpression") js("void", "operators/void") else null
        "IN_KEYWORD" -> if (inside == "JSForInStatement") js("for...in", "statements/for...in") else js("in", "operators/in")
        "OF_KEYWORD" -> if (has("AWAIT_KEYWORD")) js("for await...of", "statements/for-await...of") else js("for...of", "statements/for...of")
        "CONST_KEYWORD" -> js("const", "statements/const")
        "LET_KEYWORD" -> js("let", "statements/let")
        "VAR_KEYWORD" -> js("var", "statements/var")
        "TRY_KEYWORD" -> js("try...catch", "statements/try...catch")
        "THROW_KEYWORD" -> js("throw", "statements/throw")
        "SWITCH_KEYWORD" -> js("switch", "statements/switch")
        "QUEST_QUEST" -> js("?? nullish coalescing", "operators/nullish_coalescing")
        "ELVIS" -> js("?. optional chaining", "operators/optional_chaining")
        "QUEST" -> if (inside == "JSConditionalExpression") js("? : conditional", "operators/conditional_operator") else null
        "ANDAND" -> js("&& logical AND", "operators/logical_and")
        "OROR" -> js("|| logical OR", "operators/logical_or")
        "OR_OR_EQ" -> js("||=", "operators/logical_or_assignment")
        "EQEQEQ" -> js("===", "operators/strict_equality")
        "NEQEQ" -> js("!==", "operators/strict_inequality")
        "EQEQ" -> js("==", "operators/equality")
        "NE" -> js("!=", "operators/inequality")
        "BACKQUOTE" -> if (token.prevSibling == null) js("`${'$'}{}` template literal", "template_literals") else null
        "REGEXP_LITERAL" -> js("/regex/", "regular_expressions")
        "DOT_DOT_DOT" -> if (inside == "JSSpreadExpression") js("... spread", "operators/spread_syntax") else if (inside.contains("Parameter")) js("... rest parameters", "functions/rest_parameters") else null
        "LBRACE", "LBRACKET" -> if (inside.startsWith("JSDestructuring")) js("{ } destructuring", "operators/destructuring") else null
        else -> null
    }
}
