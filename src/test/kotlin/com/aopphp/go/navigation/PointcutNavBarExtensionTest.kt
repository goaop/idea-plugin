package com.aopphp.go.navigation

import com.aopphp.go.PointcutQueryLanguage
import com.intellij.ide.navigationToolbar.NavBarModelExtension
import com.intellij.lang.injection.InjectedLanguageManager
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.jetbrains.php.lang.PhpFileType
import com.jetbrains.php.lang.psi.elements.PhpClass
import com.jetbrains.php.lang.psi.elements.StringLiteralExpression

/**
 * Tests that the navigation bar shows an injected pointcut as the PHP code that holds it
 * instead of the `<Injected Go! AOP Pointcut query file>` name of the injected file.
 */
class PointcutNavBarExtensionTest : BasePlatformTestCase() {

    fun testAdviceAttributeIsShownAsWritten() {
        configure(
            """
            use Go\Lang\Attribute\Before;
            class LoggingAspect {
                #[Before("@execution(Demo\Attribute\Loggable)")]
                public function beforeMethod() {}
            }
            """
        )
        assertEquals("#[Before(\"@execution(Demo\\Attribute\\Loggable)\")]", navBarText(injectedPointcut()))
    }

    fun testAllArgumentsOfTheAttributeAreShown() {
        configure(
            """
            class MyAspect {
                #[\Go\Lang\Attribute\Around(order: 10, expression: 'execution(public MyService->*(*))')]
                public function advice() {}
            }
            """
        )
        assertEquals(
            "#[\\Go\\Lang\\Attribute\\Around(order: 10, expression: 'execution(public MyService->*(*))')]",
            navBarText(injectedPointcut())
        )
    }

    fun testMultilineAttributeIsShownOnOneLine() {
        configure(
            """
            class MyAspect {
                #[\Go\Lang\Attribute\Pointcut(
                    'within(App\**)'
                )]
                protected function inApp() {}
            }
            """
        )
        assertEquals("#[\\Go\\Lang\\Attribute\\Pointcut( 'within(App\\**)' )]", navBarText(injectedPointcut()))
    }

    fun testLongAttributeIsShortened() {
        val expression = "execution(public App\\Service\\" + "Very".repeat(40) + "LongName->*(*))"
        configure(
            """
            class MyAspect {
                #[\Go\Lang\Attribute\Before('$expression')]
                public function advice() {}
            }
            """
        )
        val text = navBarText(injectedPointcut())!!
        assertTrue(text, text.length <= 120)
        assertTrue(text, text.startsWith("#[\\Go\\Lang\\Attribute\\Before('execution(public App\\Service\\Very"))
        assertTrue(text, text.endsWith("…')]"))
    }

    fun testPointcutBuilderCallIsShownByItsMethod() {
        configure(
            """
            namespace Go\Aop\Support {
                class PointcutBuilder {
                    public function before(string ${'$'}pointcutExpression, \Closure ${'$'}adviceToInvoke): void {}
                }
            }
            namespace {
                function configure(\Go\Aop\Support\PointcutBuilder ${'$'}builder) {
                    ${'$'}builder->before('execution(public Example->*(*))', function () {});
                }
            }
            """
        )
        assertEquals("before('execution(public Example->*(*))')", navBarText(injectedPointcut()))
    }

    fun testOtherFilesAreLeftToOtherExtensions() {
        configure("class MyAspect {}")
        assertNull(PointcutNavBarExtension().getPresentableText(myFixture.file))
        assertNull(PointcutNavBarExtension().getPresentableText(PsiTreeUtil.findChildOfType(myFixture.file, PhpClass::class.java)))
    }

    // ----- helpers -----

    private fun configure(code: String) {
        myFixture.configureByText(PhpFileType.INSTANCE, "<?php\n" + code.trimIndent())
        PsiDocumentManager.getInstance(project).commitAllDocuments()
    }

    private fun injectedPointcut(): PsiFile {
        val literal = PsiTreeUtil.findChildrenOfType(myFixture.file, StringLiteralExpression::class.java)
            .single { it.text.contains('(') }
        val injectedFiles = InjectedLanguageManager.getInstance(project).getInjectedPsiFiles(literal).orEmpty()
        return injectedFiles.map { it.first }.filterIsInstance<PsiFile>().single { it.language == PointcutQueryLanguage }
    }

    /** The text the navigation bar uses: the first one given by the registered extensions, as the navbar does */
    private fun navBarText(element: Any): String? =
        NavBarModelExtension.EP_NAME.extensionList.firstNotNullOfOrNull { it.getPresentableText(element, false) }
}
