package com.aopphp.go.pointcut

import com.jetbrains.php.lang.psi.elements.PhpNamedElement

/** Matches either operand: its kind is the union of both kinds, not the intersection used by [AndPointcut] */
class OrPointcut(first: Pointcut, second: Pointcut) : AndPointcut(
    first,
    second,
    first.getKind() + second.getKind(),
    OrPointFilter(first.getClassFilter(), second.getClassFilter())
) {
    override fun matches(element: PhpNamedElement) =
        isMatchesPointcut(element, first) || isMatchesPointcut(element, second)
}
