package com.varabyte.truthish

import com.varabyte.truthish.failure.*
import com.varabyte.truthish.assertions.*
import kotlin.test.Test

class BasicAsserts {
    data class IntValue(val value: Int) : Comparable<IntValue> {
        override fun compareTo(other: IntValue) = value.compareTo(other.value)
    }

    class Stub

    enum class State { IDLE, RUNNING, DONE }

    @Test
    fun assertEquality() {
        run {
            // Test true statements
            assertThat("str").isEqualTo("str")
            assertThat("str1").isNotEqualTo("str2")

            assertThat(IntValue(10)).isEqualTo(IntValue(10))
            assertThat(IntValue(10)).isNotEqualTo(IntValue(11))
        }

        run {
            // Test false statements
            assertThrows<AssertionError> {
                assertThat("str").isNotEqualTo("str")
            }.assertSubstrings(Summaries.EXPECTED_NOT_EQUAL, "str")
            assertThrows<AssertionError> {
                assertThat("str1").isEqualTo("str2")
            }.assertSubstrings(Summaries.EXPECTED_EQUAL, "str2", "str1")
        }
    }

    @Test
    fun assertNullity() {
        run {
            // Test true statements
            var stub: Stub? = Stub()
            assertThat(stub).isNotNull()

            stub = null
            assertThat(stub).isNull()
        }

        run {
            // Test false statements
            var stub: Stub? = Stub()
            assertThrows<AssertionError> {
                assertThat(stub).isNull()
            }.assertSubstrings(Summaries.EXPECTED_NULL)

            stub = null
            assertThrows<AssertionError> {
                assertThat(stub).isNotNull()
            }.assertSubstrings(Summaries.EXPECTED_NOT_NULL)
        }
    }

    @Test
    fun assertInstance() {
        run {
            // Test true statements
            assertThat(IntValue(234)).isInstanceOf<IntValue>()
            assertThat(IntValue(456)).isNotInstanceOf<Int>()
            assertThat(IntValue(789)).isInstanceOf<Any>()
        }

        run {
            // Test false statements
            assertThrows<AssertionError> {
                assertThat(IntValue(234)).isInstanceOf<Int>()
            }.assertSubstrings(Summaries.EXPECTED_INSTANCE, "Int", "IntValue")

            assertThrows<AssertionError> {
                assertThat(IntValue(234)).isNotInstanceOf<IntValue>()
            }.assertSubstrings(Summaries.EXPECTED_NOT_INSTANCE, "IntValue")

            // Anonymous classes have no name of their own
            assertThrows<AssertionError> {
                assertThat(object : Exception("boom") {}).isInstanceOf<IllegalStateException>()
            }.assertSubstrings(
                Summaries.EXPECTED_INSTANCE,
                DetailsFor.EXPECTED, "IllegalStateException",
                DetailsFor.BUT_WAS, "<anonymous>",
            )
        }
    }

    @Test
    fun assertSame() {
        run {
            // Test true statements
            val stubValue1 = Stub()
            val stubValue2 = Stub()
            val stubValue3 = stubValue1

            assertThat(stubValue1).isSameAs(stubValue1)
            assertThat(stubValue1).isNotSameAs(stubValue2)
            assertThat(stubValue1).isSameAs(stubValue3)

        }

        run {
            // Test false statements
            val stubValue1 = Stub()
            val stubValue2 = Stub()
            val stubValue3 = stubValue1

            assertThrows<AssertionError> {
                assertThat(stubValue1).isSameAs(stubValue2)
            }.assertSubstrings(Summaries.EXPECTED_SAME)

            assertThrows<AssertionError> {
                assertThat(stubValue1).isNotSameAs(stubValue3)
            }.assertSubstrings(Summaries.EXPECTED_NOT_SAME)
        }
    }

    @Test
    fun assertAnyOf() {
        run {
            // Test true statements
            assertThat(State.RUNNING).isAnyOf(State.IDLE, State.RUNNING)
            assertThat(State.DONE).isNoneOf(State.IDLE, State.RUNNING)
            assertThat(null as State?).isAnyOf(State.IDLE, null)
            assertThat(State.DONE).isAnyOf(State.IDLE, State.RUNNING, State.DONE)
            assertThat(State.DONE).isNoneOf(State.IDLE, State.RUNNING, null)
        }

        run {
            // Test false statements
            assertThrows<AssertionError> {
                assertThat(State.DONE).isAnyOf(State.IDLE, State.RUNNING)
            }.assertSubstrings(
                Summaries.EXPECTED_ANY_OF,
                "${DetailsFor.EXPECTED} any of", "[ IDLE, RUNNING ]",
                DetailsFor.BUT_WAS, "DONE",
            )

            assertThrows<AssertionError> {
                assertThat(State.RUNNING).isNoneOf(State.IDLE, State.RUNNING)
            }.assertSubstrings(
                Summaries.EXPECTED_NONE_OF,
                "${DetailsFor.EXPECTED} none of", "[ IDLE, RUNNING ]",
                DetailsFor.BUT_WAS, "RUNNING",
            )
        }
    }

    @Test
    fun assertNamed() {
        val stub: Stub? = Stub()
        assertThrows<AssertionError> {
            assertThat(stub).named("Stubby McStubberson").isNull()
        }.assertSubstrings("Stubby McStubberson")
    }

    @Test
    fun assertThrows() {
        run { // Verify the correct path
            val e = assertThrows<IllegalArgumentException> {
                throw IllegalArgumentException("xyz")
            }
            assertThat(e.message).isEqualTo("xyz")
        }

        run { // assertThrows doesn't accept no exceptions.
            val e = assertThrows<AssertionError> {
                // This is the real assert test. The outer one captures it in order to verify the failure text.
                assertThrows<IllegalArgumentException> {
                }
            }
            assertThat(e.message!!).contains(Summaries.EXPECTED_EXCEPTION)
            assertThat(e.message!!).contains("IllegalArgumentException")
            assertThat(e.cause).isNull()
        }

        run { // assertThrows doesn't accept invalid exceptions.
            val e = assertThrows<AssertionError> {
                // This is the real assert test. The outer one captures it in order to verify the failure text.
                assertThrows<IllegalArgumentException> {
                    throw IllegalStateException("boom")
                }
            }
            assertThat(e.message!!).contains(Summaries.EXPECTED_EXCEPTION_TYPE)
            assertThat(e.message!!).contains("IllegalArgumentException")
            assertThat(e.message!!).contains("IllegalStateException")
            assertThat(e.cause).isInstanceOf<IllegalStateException>()
            assertThat(e.cause!!.message).isEqualTo("boom")
        }
    }

    @Test
    fun assertThrowsWithMessage() {
        run { // Verify the correct path
            val e = assertThrows<IllegalArgumentException>(message = "not used") {
                throw IllegalArgumentException("xyz")
            }
            assertThat(e.message).isEqualTo("xyz")
        }

        run { // assertThrows doesn't accept no exceptions.
            val e = assertThrows<AssertionError>(message = "outer assert") {
                // This is the real assert test. The outer one captures it in order to verify the failure text.
                assertThrows<IllegalArgumentException>(message = "inner assert") {
                }
            }
            e.assertSubstrings(
                Summaries.EXPECTED_EXCEPTION,
                DetailsFor.MESSAGE, "inner assert",
                DetailsFor.EXPECTED, "IllegalArgumentException",
            )
            assertThat(e.message!!).doesNotContain("\"inner assert\"")
            assertThat(e.message!!).doesNotContain("outer assert")
        }

        run { // assertThrows doesn't accept invalid exceptions.
            val e = assertThrows<AssertionError>(message = "outer assert") {
                // This is the real assert test. The outer one captures it in order to verify the failure text.
                assertThrows<IllegalArgumentException>(message = "inner assert") {
                    throw IllegalStateException()
                }
            }
            e.assertSubstrings(
                Summaries.EXPECTED_EXCEPTION_TYPE,
                DetailsFor.MESSAGE, "inner assert",
                DetailsFor.EXPECTED, "IllegalArgumentException",
                DetailsFor.BUT_WAS, "IllegalStateException",
            )
            assertThat(e.message!!).doesNotContain("\"inner assert\"")
            assertThat(e.message!!).doesNotContain("outer assert")
        }
    }
}