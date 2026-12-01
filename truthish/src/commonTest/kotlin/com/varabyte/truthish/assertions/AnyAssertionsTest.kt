package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.*
import com.varabyte.truthish.*
import kotlin.test.Test

class AnyAssertionsTest {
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
}
