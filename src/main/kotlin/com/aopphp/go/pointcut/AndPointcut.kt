package com.aopphp.go.pointcut

import com.jetbrains.php.lang.psi.elements.PhpNamedElement

open class AndPointcut protected constructor(
    protected val first: Pointcut,
    protected val second: Pointcut,
    private val kind: Set<KindFilter>,
    private val classFilter: PointFilter
) : Pointcut {

    constructor(first: Pointcut, second: Pointcut) : this(
        first,
        second,
        first.getKind().intersect(second.getKind()),
        AndPointFilter(first.getClassFilter(), second.getClassFilter())
    )

    override fun getKind() = kind
    override fun getClassFilter() = classFilter

    override fun matches(element: PhpNamedElement) =
        isMatchesPointcut(element, first) && isMatchesPointcut(element, second)

    protected fun isMatchesPointcut(point: PhpNamedElement, pointcut: Pointcut): Boolean {
        val context = contextClassOf(point) ?: return false
        return pointcut.getKind().supports(point) && pointcut.matches(point) &&
            pointcut.getClassFilter().matches(context)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AndPointcut) return false
        return kind == other.kind && classFilter == other.classFilter
            && first == other.first && second == other.second
    }

    override fun hashCode() = 31 * (31 * (31 * kind.hashCode() + classFilter.hashCode()) + first.hashCode()) + second.hashCode()
}
