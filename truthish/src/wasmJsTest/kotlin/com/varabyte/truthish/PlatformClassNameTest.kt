package com.varabyte.truthish

import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.failure.assertSubstrings
import com.varabyte.truthish.assertions.*
import kotlin.test.Test

class PlatformClassNameTest {
    object SameHolderA { class Same }
    object SameHolderB { class Same }

    @Test
    fun sameSimpleNamesShowQualifiedNames() {
        assertThrows<AssertionError> {
            assertThat(SameHolderA.Same()).isInstanceOf<SameHolderB.Same>()
        }.assertSubstrings(
            Summaries.EXPECTED_INSTANCE,
            "Same (class com.varabyte.truthish.PlatformClassNameTest.SameHolderB.Same)",
            "Same (class com.varabyte.truthish.PlatformClassNameTest.SameHolderA.Same)",
        )
    }

    // Wasm doesn't give anonymous classes a qualified name, so the report can only say that the classes differ
    @Test
    fun anonymousClassesShowNote() {
        val first = object : Exception() {}
        val second = object : Exception() {}
        assertThrows<AssertionError> {
            assertThat(first).isInstanceOf(second::class)
        }.assertSubstrings(
            Summaries.EXPECTED_INSTANCE,
            "<anonymous>",
            "<anonymous> (a different value that prints the same)",
        )
    }
}
