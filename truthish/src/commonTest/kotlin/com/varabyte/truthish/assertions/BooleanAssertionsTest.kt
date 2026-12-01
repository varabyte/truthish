package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.failure.assertSubstrings
import com.varabyte.truthish.*
import kotlin.test.Test

class BooleanAssertionsTest {
    @Test
    fun boolChecks() {
        run {
            // Test true statements
            assertThat(true).isEqualTo(true)
            assertThat(true).isNotEqualTo(false)

            assertThat(true).isTrue()
            assertThat(false).isFalse()
        }

        run {
            // Test false statements
            assertThrows<AssertionError> {
                assertThat(true).isFalse()
            }.assertSubstrings(Summaries.EXPECTED_FALSE)

            assertThrows<AssertionError> {
                assertThat(false).isTrue()
            }.assertSubstrings(Summaries.EXPECTED_TRUE)
        }
    }
}