package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.failure.assertSubstrings
import com.varabyte.truthish.*
import kotlin.test.Test

class SequenceAssertionsTest {
    @Test
    fun sequenceChecks() {
        run {
            // Test true statements
            assertThat(sequenceOf("a", "b", "c")).isEqualTo(sequenceOf("a", "b", "c"))
            assertThat(sequenceOf("a", "b", "c")).isNotEqualTo(sequenceOf("a", "b", "d"))
            assertThat(sequenceOf("a", "b", "c")).isNotEqualTo(sequenceOf("c", "b", "a"))

            assertThat(sequenceOf<String>()).isEmpty()
            assertThat(sequenceOf(1, 2, 3)).isNotEmpty()
            assertThat(('a'..'z').asSequence()).hasSize(26)

            assertThat(sequenceOf("a", "b", "c")).contains("b")
            assertThat(sequenceOf("a", "b", "c")).containsExactly("c", "b", "a")
            assertThat(sequenceOf("a", "b", "c")).containsExactly(listOf("a", "b", "c")).inOrder()
            assertThat(sequenceOf("a", "b", "c")).isInOrder()
        }

        run {
            // Test false statements
            assertThrows<AssertionError> {
                assertThat(sequenceOf("a", "b", "c")).isEqualTo(sequenceOf("a", "b", "d"))
            }.assertSubstrings(
                Summaries.EXPECTED_EQUAL,
                "[ \"a\", \"b\", \"d\" ]",
                "[ \"a\", \"b\", \"c\" ]",
                DetailsFor.MISSING, "[ \"d\" ]",
                DetailsFor.EXTRANEOUS, "[ \"c\" ]",
            )
            assertThrows<AssertionError> {
                assertThat(sequenceOf("a", "b", "c")).isNotEqualTo(sequenceOf("a", "b", "c"))
            }.assertSubstrings(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.VALUE, "[ \"a\", \"b\", \"c\" ]")
            assertThrows<AssertionError> {
                assertThat(sequenceOf("a", "b", "c")).isSameAs(sequenceOf("a", "b", "c"))
            }.assertSubstrings(Summaries.EXPECTED_SAME, DetailsFor.BUT_WAS, "[ \"a\", \"b\", \"c\" ]")

            assertThrows<AssertionError> {
                assertThat(sequenceOf(1, 2, 3)).hasSize(2)
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_SIZE, "[ 1, 2, 3 ]")
            assertThrows<AssertionError> {
                assertThat(sequenceOf("a", "b", "c")).containsExactly("c", "b", "a").inOrder()
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_ORDERED)

            assertThrows<AssertionError> {
                assertThat(sequenceOf("apple", "banana"))
                    .pairingMismatchesBy { it.first() }
                    .containsExactly("apple", "blueberry")
            }.assertSubstrings(DetailsFor.MISMATCH, "expected \"blueberry\"", "but was  \"banana\"")
        }
    }
}
