package filedocs

import com.intellij.lang.javascript.psi.JSFile
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class FileScannerTest : BasePlatformTestCase() {
    private fun scanAll(code: String) = FileScanner(myFixture.configureByText("a.tsx", code.trimIndent()) as JSFile).scan()

    private fun scan(code: String) = scanAll(code).filter { it.symbol.origin != Origin.DevDocs.SYNTAX && it.symbol.origin != Origin.DevDocs.TYPES }

    private fun names(code: String) = scan(code).map { "${it.symbol.origin.label}: ${it.symbol.displayName}" }.toSet()

    fun testBuiltIns() = assertEquals(
        setOf(
            "JavaScript: Array.map", "JavaScript: Array.from", "JavaScript: Array", "JavaScript: Promise", "JavaScript: Intl.NumberFormat.format",
            "JavaScript: Intl.NumberFormat", "JavaScript: Intl", "Web APIs: Element.closest", "Web APIs: Document.querySelector", "Web APIs: document",
            "Web APIs: fetch", "JavaScript: Promise.then", "Web APIs: Response.json", "Web APIs: URL.parse", "Web APIs: URL",
        ),
        names(
            """
            const xs = [1, 2, 3];
            xs.map(x => x + 1); Array.from(xs); new Promise<void>(() => {});
            new Intl.NumberFormat("en").format(1);
            document.querySelector("a")?.closest("b"); fetch("/x").then(r => r.json()); URL.parse("x");
            """,
        ),
    )

    fun testImportsWithoutTypings() = assertEquals(
        setOf("Node.js: fs", "Node.js: fs.readFileSync", "Node.js: fs/promises.readFile", "React: useState", "React: Suspense", "@scope/pkg: @scope/pkg"),
        names(
            """
            import fs from "fs";
            import { readFile } from "node:fs/promises";
            import { useState, Suspense } from "react";
            import pkg from "@scope/pkg/sub";
            fs.readFileSync("a"); readFile("a"); pkg();
            const C = <><Suspense>{useState(0)}</Suspense></>;
            """,
        ).map { it.replace("/sub", "") }.toSet(),
    )

    fun testInstalledVersionAndShadowedImport() {
        myFixture.addFileToProject("node_modules/@types/node/package.json", """{"version":"22.1.0"}""")
        val items = scan("import path from 'path';\npath.join('a');\nfunction f() { const path = { join() {} }; path.join() }")
        assertEquals(1, items.single { it.symbol.displayName == "path.join" && it.symbol.origin == Origin.DevDocs.NODE }.usages.size)
        assertEquals(22, items.first { it.symbol.origin == Origin.DevDocs.NODE }.symbol.major)
    }

    fun testSameNameInOtherFileOrNewJsDocIsAnotherItem() {
        fun key(jsDoc: String) = scan("/** $jsDoc */ function render() {}\nrender()").single().key
        assertFalse(key("One.") == key("Two."))
        assertEquals(key("One."), key("One."))
    }

    fun testProjectSymbols() {
        myFixture.addFileToProject("helper.ts", "/** Helps. */ export function helper(): void {}")
        val items = scan("import { helper } from './helper';\nfunction local(param: string) { const inner = param; return inner }\nhelper(); local('')")
        assertEquals(setOf("helper", "local"), items.map { it.symbol.displayName }.toSet())
        assertEquals(2, items.first { it.symbol.name == "helper" }.usages.size)
    }

    fun testSyntax() {
        fun syntax(code: String) = scanAll(code).filter { it.symbol.origin == Origin.DevDocs.SYNTAX || it.symbol.origin == Origin.DevDocs.TYPES }.map { it.symbol.name }.toSet()
        assertEquals(setOf("async function", "await", "function", "=> arrow function"), syntax("async function f(p) { await p }; async () => 1; // instanceof"))
        assertEquals(setOf("instanceof", "in", "typeof", "?. optional chaining", "?? nullish coalescing"), syntax("a instanceof B; 'x' in o; typeof a; a?.b ?? 1; 'async await'; o.of"))
        assertEquals(setOf("async function*", "function*", "function", "yield", "yield*", "for await...of", "const"), syntax("async function* g() { yield 1; yield* h(); for await (const x of y) {} }"))
        assertEquals(setOf("interface", "<T> generics", "type", "keyof", "| union type"), syntax("interface I<T extends string> { a?: T } type U = keyof I<any> | 1"))
        assertEquals(setOf("... spread", "... rest parameters", "function", "const", "{ } destructuring"), syntax("function f(...a) { const { b, ...c } = [...a] }"))
    }

    fun testFirstAnswerCounts() {
        val calls = java.util.concurrent.atomic.AtomicInteger()
        assertEquals("second", firstAnswer(20) { if (calls.incrementAndGet() == 1) { Thread.sleep(3_000); "first" } else "second" })
        calls.set(0)
        val error = runCatching { firstAnswer<String>(20) { calls.incrementAndGet(); throw java.io.IOException("offline") } }.exceptionOrNull()
        assertEquals("offline", error?.message)
        assertEquals(4, calls.get())
    }
}
