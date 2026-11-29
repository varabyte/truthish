package com.varabyte.truthish

import com.varabyte.truthish.failure.assertSubstrings
import com.varabyte.truthish.assertions.*
import kotlin.test.Test

class AmbiguityTest {
    class ClassA(private val value: String) {
        override fun toString() = value
    }

    class ClassB(private val value: String) {
        override fun toString() = value
    }

    class TestEntry(override val key: String, override val value: Int) : Map.Entry<String, Int>

    @Test
    fun extraInformationShownIfToStringIsAmbiguous() {
        assertThrows<AssertionError> {
            assertThat<Any>(ClassA("x")).isEqualTo(ClassB("x"))
        }.assertSubstrings("x (Type: `ClassB`)", "x (Type: `ClassA`)")

        assertThrows<AssertionError> {
            assertThat<Any>(ClassA("x")).isEqualTo("x")
        }.assertSubstrings("\"x\" (Type: `String`)", "x (Type: `ClassA`)")

        assertThrows<AssertionError> {
            assertThat<Any>("x").isEqualTo(ClassB("x"))
        }.assertSubstrings("x (Type: `ClassB`)", "\"x\" (Type: `String`)")

        assertThrows<AssertionError> {
            assertThat(ClassA("x")).isEqualTo(ClassA("x"))
        }.assertSubstrings("x", "x (a different value that prints the same)")

        assertThrows<AssertionError> {
            assertThat("x").isEqualTo(StringBuilder("x"))
        }.assertSubstrings("\"x\" (Type: `StringBuilder`)", "\"x\" (Type: `String`)")
    }

    @Test
    fun anonymousTypesAreReportedAsAnonymous() {
        assertThrows<AssertionError> {
            assertThat<Any>(object { override fun toString() = "x" }).isEqualTo("x")
        }.assertSubstrings("\"x\" (Type: `String`)", "x (Type: `<anonymous>`)")
    }

    @Test
    fun mapEntriesAndPairsPrintTheSameButReportTheirTypes() {
        assertThrows<AssertionError> {
            assertThat<Any>(TestEntry("a", 1)).isEqualTo("a" to 1)
        }.assertSubstrings("\"a\" to 1 (Type: `Pair`)", "\"a\" to 1 (Type: `TestEntry`)")
    }
}
