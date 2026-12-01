package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.failure.assertSubstrings
import com.varabyte.truthish.*
import kotlin.test.Test

class MapAssertionsTest {
    data class UsCurrency(val cents: Int) {
        operator fun minus(other: UsCurrency) = UsCurrency(cents - other.cents)
        override fun toString() = $$"$$${cents / 100}.$${(cents % 100).toString().padStart(2, '0')}"
    }

    private val Int.dollars get() = UsCurrency(this * 100)
    private fun Int.dollars(cents: Int) = UsCurrency(this * 100 + cents)

    @Test
    fun mapChecks() {
        val asciiMap = ('a'..'z').associateWith { it.code }

        run {
            assertThat(asciiMap).isEqualTo(asciiMap.toMap())
            assertThat(asciiMap).isNotEqualTo(emptyMap())

            assertThat(asciiMap).containsKey('g')
            assertThat(asciiMap.keys).contains('g')
            assertThat(asciiMap).doesNotContainKey('G')
            assertThat(asciiMap.keys).doesNotContain('G')
            assertThat(asciiMap).containsValue(107)
            assertThat(asciiMap.values).contains(107)
            assertThat(asciiMap).doesNotContainValue(9999)
            assertThat(asciiMap.values).doesNotContain(9999)
            assertThat(asciiMap).contains('e' to 101)
            assertThat(asciiMap).doesNotContain('e' to 102)
            assertThat(asciiMap).containsEntry('e', 101)
            assertThat(asciiMap).doesNotContainEntry('e', 102)

            assertThat(asciiMap).containsAnyIn('a' to 97, 'a' to 98)
            assertThat(asciiMap).containsAllIn('a' to 97, 'z' to 122).inOrder()
            assertThat(asciiMap).containsNoneIn('a' to 122, 'z' to 97)
            assertThat(asciiMap).containsAnyIn(mapOf('a' to 97, '?' to 9999))
            assertThat(asciiMap).containsAllIn(mapOf('a' to 97, 'z' to 122)).inOrder()
            assertThat(asciiMap).containsNoneIn(mapOf('a' to 122, 'z' to 97))

            assertThat(asciiMap).containsExactly(asciiMap.toMap())
        }

        run {
            // Test false statements
            assertThrows<AssertionError> {
                assertThat(asciiMap).isEqualTo(asciiMap - 'z' + ('a' to 0) + ('?' to 63))
            }.assertSubstrings(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.BUT_WAS, "{ 'a' to 97, 'b' to 98",
                DetailsFor.MISSING, "{ '?' to 63 }",
                DetailsFor.EXTRANEOUS, "{ 'z' to 122 }",
                // A key with a different value is paired instead
                DetailsFor.MISMATCH, "expected 'a' to 0",
                "but was  'a' to 97",
            )

            // Rows without entries are left out
            val e = assertThrows<AssertionError> {
                assertThat(asciiMap).isEqualTo(emptyMap())
            }
            e.assertSubstrings(Summaries.EXPECTED_EQUAL, DetailsFor.EXTRANEOUS, "{ 'a' to 97, 'b' to 98")
            assertThat(e.message!!).doesNotContain(DetailsFor.MISSING)

            assertThrows<AssertionError> {
                assertThat(asciiMap).isNotEqualTo(asciiMap)
            }.assertSubstrings(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.VALUE)

            assertThrows<AssertionError> {
                assertThat(asciiMap).doesNotContainKey('g')
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_NOT_CONTAINS, "'g'")

            assertThrows<AssertionError> {
                assertThat(asciiMap.keys).doesNotContain('g')
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_NOT_CONTAINS, "'g'")

            assertThrows<AssertionError> {
                assertThat(asciiMap).containsKey('G')
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_CONTAINS, "'G'")

            assertThrows<AssertionError> {
                assertThat(asciiMap.keys).contains('G')
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_CONTAINS, "'G'")

            assertThrows<AssertionError> {
                assertThat(asciiMap).doesNotContainValue(107)
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_NOT_CONTAINS, "107")

            assertThrows<AssertionError> {
                assertThat(asciiMap.values).doesNotContain(107)
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_NOT_CONTAINS, "107")

            assertThrows<AssertionError> {
                assertThat(asciiMap).containsValue(9999)
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_CONTAINS, "9999")

            assertThrows<AssertionError> {
                assertThat(asciiMap.values).contains(9999)
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_CONTAINS, "9999")

            assertThrows<AssertionError> {
                assertThat(asciiMap).doesNotContain('e' to 101)
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_NOT_CONTAINS, "'e' to 101")

            assertThrows<AssertionError> {
                assertThat(asciiMap).contains('e' to 102)
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_CONTAINS, "'e' to 102")

            // A key that's present with another value is shown, even far from the start
            assertThrows<AssertionError> {
                assertThat(asciiMap).containsEntry('m', 0)
            }.assertSubstrings(
                Summaries.EXPECTED_COLLECTION_CONTAINS,
                "${DetailsFor.EXPECTED} to contain", "'m' to 0",
                DetailsFor.BUT_WAS, "'m' to 109",
            )
            assertThrows<AssertionError> {
                assertThat(asciiMap).containsEntry('E', 69)
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_CONTAINS, "'E' to 69")
            assertThrows<AssertionError> {
                assertThat(asciiMap).doesNotContainEntry('e', 101)
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_NOT_CONTAINS, "'e' to 101")

            assertThrows<AssertionError> {
                assertThat(asciiMap).containsAllIn('a' to 122, 'z' to 122, '0' to 0)
            }.assertSubstrings(
                Summaries.EXPECTED_COLLECTION_CONTAINS,
                DetailsFor.MISSING, "'0' to 0",
                DetailsFor.MISMATCH, "expected 'a' to 122",
                "but was  'a' to 97",
            )

            assertThrows<AssertionError> {
                assertThat(asciiMap).containsAllIn('z' to 122, 'a' to 97).inOrder()
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_ORDERED)

            // Entries are rendered using set formatting (e.g. "{ ... }")
            assertThrows<AssertionError> {
                assertThat(mapOf('a' to 97, 'b' to 98)).contains('c' to 99)
            }.assertSubstrings(Summaries.EXPECTED_COLLECTION_CONTAINS, DetailsFor.BUT_WAS, "{ 'a' to 97, 'b' to 98 }")
            assertThrows<AssertionError> {
                assertThat(mapOf('a' to 97)).containsExactly(mapOf('a' to 97, 'b' to 98))
            }.assertSubstrings(
                Summaries.EXPECTED_COLLECTION_CONTAINS_EXACTLY,
                "{ 'a' to 97, 'b' to 98 }",
                DetailsFor.BUT_WAS, "{ 'a' to 97 }",
            )
        }
    }

    @Test
    fun entriesArePairedByKey() {
        val e = assertThrows<AssertionError> {
            assertThat(mapOf("apple" to 1, "pear" to 3, "kiwi" to 4))
                .containsExactly(mapOf("apple" to 1, "pear" to 2, "plum" to 5))
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: { "apple" to 1, "pear" to 2, "plum" to 5 }
            But was                           : { "apple" to 1, "pear" to 3, "kiwi" to 4 }
            Missing                           : [ "plum" to 5 ]
            Extraneous                        : [ "kiwi" to 4 ]
            Mismatch                          : expected "pear" to 2
                                                but was  "pear" to 3

            """.trimIndent()
        )

        assertThrows<AssertionError> {
            assertThat(mapOf("apple" to 1, "pear" to 3)).contains("pear" to 2)
        }.assertSubstrings(
            DetailsFor.MISMATCH, "expected \"pear\" to 2",
            "but was  \"pear\" to 3",
        )
    }

    @Test
    fun mapMismatchesCanBeExplained() {
        val e = assertThrows<AssertionError> {
            assertThat(mapOf("apple" to 1.dollars, "pear" to 2.dollars(75), "kiwi" to 0.dollars(50)))
                .explainingMismatchesWith { actual, expected -> "off by ${actual - expected}" }
                .containsExactly(mapOf("apple" to 1.dollars, "pear" to 2.dollars(50), "plum" to 0.dollars(75)))
        }
        assertThat(e.message!!).isEqualTo(
            $$"""
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: { "apple" to $1.00, "pear" to $2.50, "plum" to $0.75 }
            But was                           : { "apple" to $1.00, "pear" to $2.75, "kiwi" to $0.50 }
            Missing                           : [ "plum" to $0.75 ]
            Extraneous                        : [ "kiwi" to $0.50 ]
            Mismatch                          : expected "pear" to $2.50
                                                but was  "pear" to $2.75
                                                → off by $0.25

            """.trimIndent()
        )

        assertThrows<AssertionError> {
            assertThat(mapOf("apple" to 1.dollars, "pear" to 2.dollars(75)))
                .explainingMismatchesWith { actual, expected -> "off by ${actual - expected}" }
                .containsAllIn(mapOf("pear" to 2.dollars(50)))
        }.assertSubstrings(
            DetailsFor.MISMATCH, $$"expected \"pear\" to $2.50",
            $$"but was  \"pear\" to $2.75",
            $$"→ off by $0.25",
        )
    }

    @Test
    fun longMapsAreTruncated() {
        val tens = (1..30).associateWith { it * 10 }

        assertThrows<AssertionError> {
            assertThat(tens).doesNotContainKey(16)
        }.assertSubstrings(
            Summaries.EXPECTED_COLLECTION_NOT_CONTAINS,
            DetailsFor.BUT_WAS, "{ … (10 more), 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, … (9 more) }",
        )

        assertThrows<AssertionError> {
            assertThat(tens).doesNotContainValue(160)
        }.assertSubstrings(
            Summaries.EXPECTED_COLLECTION_NOT_CONTAINS,
            DetailsFor.BUT_WAS, "[ … (10 more), 110, 120, 130, 140, 150, 160, 170, 180, 190, 200, 210, … (9 more) ]",
        )

        assertThrows<AssertionError> {
            assertThat(tens + (16 to 0)).isEqualTo(tens)
        }.assertSubstrings(
            Summaries.EXPECTED_EQUAL,
            DetailsFor.EXPECTED, "{ … (10 more), 11 to 110", "16 to 160", "21 to 210, … (9 more) }",
            DetailsFor.BUT_WAS, "{ … (10 more), 11 to 110", "16 to 0", "21 to 210, … (9 more) }",
            DetailsFor.MISMATCH, "expected 16 to 160",
            "but was  16 to 0",
        )

        // Long lists of mismatched entries are cut short at the end
        assertThrows<AssertionError> {
            assertThat(tens).isEqualTo(tens.mapValues { it.value + 1 })
        }.assertSubstrings(
            Summaries.EXPECTED_EQUAL,
            DetailsFor.MISMATCH, "• expected 1 to 11",
            "  but was  1 to 10",
            "• expected 11 to 111",
            "  but was  11 to 110",
            "… (19 more mismatches)",
        )
    }
}