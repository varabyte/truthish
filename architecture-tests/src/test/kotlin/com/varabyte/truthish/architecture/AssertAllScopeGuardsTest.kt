package com.varabyte.truthish.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertTrue
import kotlin.test.Test

class AssertAllScopeGuardsTest {
    // A top-level Truthish function called inside an `assertAll` block usually throws right away, ending the block and
    // dropping the failures it collected so far. `AssertAllScope` shadows each one with an error-level deprecated
    // member of the same name, so the mistake doesn't compile.
    @Test
    fun assertAllScopeShadowsTopLevelFunctions() {
        val allowedInAssertAll = setOf("assertThrows")

        val scope = Konsist.scopeFromProduction()
        val guards = scope.classes()
            .single { it.name == "AssertAllScope" }
            .functions()
            .filter { function ->
                function.annotations.any { it.name == "Deprecated" && "DeprecationLevel.ERROR" in it.text }
            }
            .map { it.name }
            .toSet()

        scope.functions()
            .filter { it.isTopLevel && it.resideInPackage("com.varabyte.truthish") && it.receiverType == null }
            .filter { it.hasPublicOrDefaultModifier && it.name !in allowedInAssertAll }
            .assertTrue(
                additionalMessage = "Shadow this function in AssertAllScope with an error-level deprecated member, or " +
                        "add it to `allowedInAssertAll` in this test if it's safe to call inside `assertAll`.",
            ) { it.name in guards }
    }
}
