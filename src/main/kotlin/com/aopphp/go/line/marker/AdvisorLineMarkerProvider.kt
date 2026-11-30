package com.aopphp.go.line.marker

import com.aopphp.go.GoAopIcons
import com.aopphp.go.pointcut.PointcutAdvisor
import com.aopphp.go.util.PluginUtil
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerInfo
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerProvider
import com.intellij.codeInsight.navigation.NavigationGutterIconBuilder
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil
import com.jetbrains.php.lang.lexer.PhpTokenTypes
import com.jetbrains.php.lang.psi.elements.Field
import com.jetbrains.php.lang.psi.elements.Method
import com.jetbrains.php.lang.psi.elements.PhpClassMember
import com.jetbrains.php.lang.psi.elements.PhpNamedElement

/**
 * Provides gutter icons on behaviors (advices) and class extensions (introductions) of behavior classes (aspects),
 * pointing to the code they are attached to.
 */
class AdvisorLineMarkerProvider : RelatedItemLineMarkerProvider() {

    override fun collectNavigationMarkers(
        element: PsiElement,
        result: MutableCollection<in RelatedItemLineMarkerInfo<*>>
    ) {
        val node = element.node ?: return
        val elementType = node.elementType
        val parent = element.parent

        val isMethod = elementType == PhpTokenTypes.IDENTIFIER && parent is Method
        val isField  = elementType == PhpTokenTypes.VARIABLE   && parent is Field
        if (!isMethod && !isField) return

        val containingClass = (parent as? PhpClassMember)?.containingClass ?: return
        if (!PluginUtil.isAspect(containingClass)) return

        val aspectMember = PsiTreeUtil.getParentOfType(element, PhpNamedElement::class.java) ?: return
        val matched = PointcutAdvisor.getMatchedElements(aspectMember)
        if (matched.isNullOrEmpty()) return

        // Only #[DeclareParents] introductions are declared on aspect properties
        val isIntroduction = aspectMember is Field
        val builder = NavigationGutterIconBuilder.create(
            if (isIntroduction) GoAopIcons.INTRODUCTION else GoAopIcons.ADVISED_ELEMENT
        )
        builder.setTooltipText(
            when {
                matched.size > 1 && isIntroduction -> "Navigate to the classes this class extension applies to"
                matched.size > 1 -> "Navigate to the code this behavior is attached to"
                isIntroduction -> "Extends '${matched[0].fqn}'"
                else -> "Attached to '${matched[0].fqn}'"
            }
        )
        builder.setTargets(matched)
        result.add(builder.createLineMarkerInfo(element))
    }
}
