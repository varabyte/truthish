package com.varabyte.truthish

import com.varabyte.truthish.failure.*
import com.varabyte.truthish.assertions.*
import kotlin.test.Test

class TruthTest {
    @Test
    fun assertThrows() {
        run { // assertThrows returns the expected exception.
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

        run { // assertThrows doesn't accept different exceptions.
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
        run { // assertThrows doesn't accept no exceptions.
            val e = assertThrows<AssertionError> {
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
        }

        run { // assertThrows doesn't accept different exceptions.
            val e = assertThrows<AssertionError> {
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
        }
    }
}
