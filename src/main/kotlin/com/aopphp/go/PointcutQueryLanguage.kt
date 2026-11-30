package com.aopphp.go

import com.intellij.lang.Language

object PointcutQueryLanguage : Language("Go! AOP Pointcut query") {
    private fun readResolve(): Any = PointcutQueryLanguage
}
