package com.aopphp.go.navigation

import com.aopphp.go.psiutil.PointcutFile
import com.intellij.ide.navigationToolbar.AbstractNavBarModelExtension
import com.intellij.lang.injection.InjectedLanguageManager
import com.intellij.openapi.util.text.StringUtil
import com.jetbrains.php.lang.psi.elements.MethodReference
import com.jetbrains.php.lang.psi.elements.ParameterList
import com.jetbrains.php.lang.psi.elements.PhpAttribute

/**
 * Presents a pointcut injected into PHP in the navigation bar by the PHP code that holds it,
 * e.g. `#[Before('execution(public Demo\Example->*(*))')]`, instead of the synthetic
 * `<Injected Go! AOP Pointcut query file>` name of the injected file.
 *
 * Registered first, so that it takes over from the default extension, which shows the file name.
 */
class PointcutNavBarExtension : AbstractNavBarModelExtension() {

    override fun getPresentableText(item: Any?): String? {
        val file = item as? PointcutFile ?: return null
        val host = InjectedLanguageManager.getInstance(file.project).getInjectionHost(file) ?: return null
        val owner = (host.parent as? ParameterList)?.parent
        val text = when (owner) {
            is PhpAttribute -> "#[${owner.text}]"
            is MethodReference -> "${owner.name}(${host.text})"
            else -> host.text
        }
        return StringUtil.shortenTextWithEllipsis(collapseWhitespace(text), MAX_LENGTH, KEPT_SUFFIX, true)
    }

    private fun collapseWhitespace(text: String) = text.replace(WHITESPACE, " ")

    private companion object {
        const val MAX_LENGTH = 120

        /** Keeps the end of a shortened text visible: the closing quote and brackets, e.g. `')]` */
        const val KEPT_SUFFIX = 3
        val WHITESPACE = Regex("\\s+")
    }
}
