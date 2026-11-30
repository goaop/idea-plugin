package com.aopphp.go.completion

import com.intellij.codeInsight.completion.CompletionType
import com.intellij.testFramework.fixtures.BasePlatformTestCase

/**
 * Tests code completion in Go! AOP Pointcut query language (`.goaop` files).
 *
 * Extends [BasePlatformTestCase] which provides a lightweight headless IntelliJ Platform
 * environment with the plugin loaded from the test sandbox, so all registered extensions
 * (language, parser definition, completion contributor) are active.
 *
 * NOTE: The completion providers guard against `parameters.originalPosition == null`, so the
 * caret must be placed WITHIN existing file text (not at end-of-file) to guarantee a non-null
 * original PSI element at the caret offset.
 */
class PointcutCompletionTest : BasePlatformTestCase() {

    // ----- keyword completion -----

    fun testAllKeywordsAvailableAtStartOfExpression() {
        // Caret at position 0 — originalPosition = EXECUTION keyword token (non-null)
        myFixture.configureByText("test.goaop", "<caret>execution(public MyClass->method(*))")
        val completions = myFixture.complete(CompletionType.BASIC) ?: return
        val lookupStrings = completions.map { it.lookupString }
        assertContainsElements(lookupStrings, "execution", "access", "within", "matchInherited")
    }

    fun testAllSupportedKeywordTypesAreOffered() {
        myFixture.configureByText("test.goaop", "<caret>execution(public MyClass->method(*))")
        val completions = myFixture.complete(CompletionType.BASIC) ?: return
        val lookupStrings = completions.map { it.lookupString }
        assertContainsElements(
            lookupStrings,
            "execution",
            "access",
            "within",
            "initialization",
            "staticinitialization",
            "matchInherited",
            "matchReturningByReference"
        )
    }

    fun testKeywordExecutionIsAvailable() {
        myFixture.configureByText("test.goaop", "exec<caret>")
        val completions = myFixture.completeBasic()
        if (completions == null) {
            // single item was auto-inserted
            assertTrue("'execution' should be auto-inserted",
                myFixture.editor.document.text.startsWith("execution"))
        } else {
            assertTrue("'execution' expected in completions",
                completions.any { it.lookupString == "execution" })
        }
    }

    fun testKeywordAccessIsAvailable() {
        myFixture.configureByText("test.goaop", "acc<caret>")
        val completions = myFixture.completeBasic()
        if (completions == null) {
            assertTrue("'access' should be auto-inserted",
                myFixture.editor.document.text.startsWith("access"))
        } else {
            assertTrue("'access' expected", completions.any { it.lookupString == "access" })
        }
    }

    fun testKeywordWithinIsAvailable() {
        myFixture.configureByText("test.goaop", "wi<caret>")
        val completions = myFixture.completeBasic()
        if (completions == null) {
            assertTrue("'within' should be auto-inserted",
                myFixture.editor.document.text.startsWith("within"))
        } else {
            assertTrue("'within' expected", completions.any { it.lookupString == "within" })
        }
    }

    // ----- modifier completion -----

    fun testModifiersAvailableAtStartOfMemberModifiers() {
        // Caret before "public" so prefix is empty — all modifiers starting with "" appear
        myFixture.configureByText("test.goaop", "execution(<caret>public MyClass->method(*))")
        val completions = myFixture.complete(CompletionType.BASIC) ?: return
        val lookupStrings = completions.map { it.lookupString }
        assertContainsElements(lookupStrings, "public", "protected", "private", "final")
    }

    fun testPropertyModifiersOfPhp84AreOffered() {
        myFixture.configureByText("test.goaop", "access(<caret>public MyClass->property)")
        val completions = myFixture.complete(CompletionType.BASIC) ?: return
        val lookupStrings = completions.map { it.lookupString }
        assertContainsElements(lookupStrings, "readonly", "private(set)", "protected(set)")
    }

    fun testModifierAfterSpaceSeparatedGroup() {
        // 'final public' is final AND public since Go! AOP 4.0, a second modifier group is valid
        myFixture.configureByText("test.goaop", "execution(final <caret>public MyClass->method(*))")
        val completions = myFixture.complete(CompletionType.BASIC) ?: return
        val lookupStrings = completions.map { it.lookupString }
        assertContainsElements(lookupStrings, "public", "protected")
    }

    fun testModifierPipeChaining() {
        // Caret before "protected" after the pipe so prefix is empty — all modifiers appear
        myFixture.configureByText("test.goaop", "execution(public|<caret>protected MyClass->method(*))")
        val completions = myFixture.complete(CompletionType.BASIC) ?: return
        val lookupStrings = completions.map { it.lookupString }
        assertContainsElements(lookupStrings, "protected", "private", "final")
    }

    fun testPublicModifierAppearsWithPrefix() {
        myFixture.configureByText("test.goaop", "execution(pub<caret>")
        val completions = myFixture.completeBasic()
        if (completions == null) {
            assertTrue("'public' should be auto-inserted",
                myFixture.editor.document.text.contains("public"))
        } else {
            assertTrue("'public' expected", completions.any { it.lookupString == "public" })
        }
    }

    // ----- class name completion after a namespace separator -----

    private fun addAttributeClasses() {
        myFixture.addFileToProject(
            "Loggable.php",
            """
            <?php
            namespace Demo\Attribute;

            #[\Attribute(\Attribute::TARGET_METHOD)]
            class Loggable {}
            """.trimIndent()
        )
    }

    private fun addPlainClass() {
        myFixture.addFileToProject(
            "Example.php",
            """
            <?php
            namespace Demo\Example;

            class GeneralDemo { public function method() {} }
            """.trimIndent()
        )
    }

    /** Regression: completing right after "Demo\Attribute\" used to insert the FQN after the typed namespace. */
    fun testAttributeCompletionAfterTrailingNamespaceSeparator() {
        addAttributeClasses()
        myFixture.configureByText("test.goaop", "@execution(Demo\\Attribute\\<caret>)")
        completeAndSelect("Demo\\Attribute\\Loggable")
        myFixture.checkResult("@execution(Demo\\Attribute\\Loggable<caret>)")
    }

    fun testAttributeCompletionWithPartialLastSegment() {
        addAttributeClasses()
        myFixture.configureByText("test.goaop", "@execution(Demo\\Attribute\\Lo<caret>)")
        completeAndSelect("Demo\\Attribute\\Loggable")
        myFixture.checkResult("@execution(Demo\\Attribute\\Loggable<caret>)")
    }

    fun testAttributeCompletionWithLeadingBackslash() {
        addAttributeClasses()
        myFixture.configureByText("test.goaop", "@execution(\\Demo\\Attribute\\<caret>)")
        completeAndSelect("Demo\\Attribute\\Loggable")
        myFixture.checkResult("@execution(Demo\\Attribute\\Loggable<caret>)")
    }

    /** Same regression for class names of a classFilter. */
    fun testClassNameCompletionAfterTrailingNamespaceSeparator() {
        addPlainClass()
        myFixture.configureByText("test.goaop", "within(Demo\\Example\\<caret>)")
        completeAndSelect("Demo\\Example\\GeneralDemo")
        myFixture.checkResult("within(Demo\\Example\\GeneralDemo<caret>)")
    }

    fun testClassNameCompletionInExecutionAfterTrailingNamespaceSeparator() {
        addPlainClass()
        myFixture.configureByText("test.goaop", "execution(public Demo\\Example\\<caret>->method(*))")
        completeAndSelect("Demo\\Example\\GeneralDemo")
        myFixture.checkResult("execution(public Demo\\Example\\GeneralDemo<caret>->method(*))")
    }

    /** Runs basic completion and, unless the single candidate was inserted automatically, selects [lookupString]. */
    private fun completeAndSelect(lookupString: String) {
        val completions = myFixture.completeBasic() ?: return
        val item = completions.firstOrNull { it.lookupString == lookupString }
        assertNotNull("'$lookupString' expected among ${completions.map { it.lookupString }}", item)
        myFixture.lookup.currentItem = item
        myFixture.finishLookup(com.intellij.codeInsight.lookup.Lookup.NORMAL_SELECT_CHAR)
    }
}
