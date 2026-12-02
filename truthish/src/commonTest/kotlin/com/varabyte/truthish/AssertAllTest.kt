package com.varabyte.truthish

import com.varabyte.truthish.failure.*
import com.varabyte.truthish.assertions.*
import com.varabyte.truthish.subjects.Subject
import kotlin.test.Test

class AssertAllTest {
    @Test
    fun assertAllCollectsMultipleErrors() {
        val a = "A"
        val b = "B"
        val c = "C"

        assertThrows<MultipleReportsError> {
            assertAll("Just an assertAll test") {
                that(a).isEqualTo(a) // ✅
                that(a).isEqualTo(b) // ❌
                that(b).isEqualTo(b) // ✅
                that(b).isEqualTo(c) // ❌
                that(c).isEqualTo(a) // ❌
                that(c).isEqualTo(c) // ✅
                that(a).isEqualTo(c) // ❌
            }
        }.let { e ->
            assertAll {
                that(e.summary).isEqualTo("Just an assertAll test")
                that(e.reports.size).isEqualTo(4)
                // Failure 1: "that(a).isEqualTo(b)"
                with(e.reports[0].details) {
                    that(this.find(DetailsFor.EXPECTED)!!).isEqualTo(b)
                    that(this.find(DetailsFor.BUT_WAS)!!).isEqualTo(a)
                }
                // Failure 4: "that(a).isEqualTo(c)"
                with(e.reports[3].details) {
                    that(this.find(DetailsFor.EXPECTED)!!).isEqualTo(c)
                    that(this.find(DetailsFor.BUT_WAS)!!).isEqualTo(a)
                }
            }
        }
    }

    @Test
    fun assertAllWithMessageWorks() {
        assertThrows<MultipleReportsError> {
            val a = "A"
            val b = "B"
            val c = "C"

            assertAll {
                withMessage("A is equal to B").that(a).isEqualTo(b)
                withMessage("B is equal to C").that(b).isEqualTo(c)
            }
        }.let { e ->
            assertAll {
                that(e.summary).isNull()
                that(e.reports.size).isEqualTo(2)
                // that(a).isEqualTo(b)
                assertThat(e.reports[0].assertSubstrings("A is equal to B"))
                assertThat(e.reports[1].assertSubstrings("B is equal to C"))
            }
        }
    }

    class DummyComparable(private val value: Int) : Comparable<DummyComparable> {
        override fun compareTo(other: DummyComparable) = value.compareTo(other.value)
    }

    @Test
    fun assertAllTestForCoverage() {
        assertAll {
            that(null).isNull()
            that(Any()).isNotSameAs(Any())
            that(DummyComparable(10)).isGreaterThan(DummyComparable(9))
            that(true).isTrue()
            that(100.toByte()).isEqualTo(100.toByte())
            that(100.toShort()).isEqualTo(100.toShort())
            that(100).isEqualTo(100)
            that(100L).isEqualTo(100L)
            that(100.0f).isEqualTo(100.0f)
            that(100.0).isEqualTo(100.0)
            that("Hello").isEqualTo("Hello")
            that(listOf(1, 2, 3)).isEqualTo(listOf(1, 2, 3))
            that(mapOf(1 to 2, 3 to 4)).isEqualTo(mapOf(1 to 2, 3 to 4))
            that(sequenceOf(1, 2, 3)).containsAllIn(1, 2, 3)
            that(arrayOf(1, 2, 3)).isEqualTo(arrayOf(1, 2, 3))
            that(booleanArrayOf(true, false)).isEqualTo(booleanArrayOf(true, false))
            that(byteArrayOf(1, 2, 3)).isEqualTo(byteArrayOf(1, 2, 3))
            that(charArrayOf('a', 'b', 'c')).isEqualTo(charArrayOf('a', 'b', 'c'))
            that(shortArrayOf(1, 2, 3)).isEqualTo(shortArrayOf(1, 2, 3))
            that(intArrayOf(1, 2, 3)).isEqualTo(intArrayOf(1, 2, 3))
            that(longArrayOf(1, 2, 3)).isEqualTo(longArrayOf(1, 2, 3))
            that(floatArrayOf(1.0f, 2.0f, 3.0f)).isEqualTo(floatArrayOf(1.0f, 2.0f, 3.0f))
            that(doubleArrayOf(1.0, 2.0, 3.0)).isEqualTo(doubleArrayOf(1.0, 2.0, 3.0))
        }

        assertThrows<MultipleReportsError> {
            assertAll {
                // Dummy "inOrder" asserters are provided from a different code branch if the first part of the
                // assert fails early.
                that(arrayOf(1, 2, 3)).containsAllIn(4, 5, 6).inOrder()
                that(arrayOf(1, 2, 3)).containsExactly(1, 2, 3, 4).inOrder()
            }
        }.let { e ->
            e.assertSubstrings(
                Summaries.EXPECTED_COLLECTION_CONTAINS, DetailsFor.MISSING, "[ 4, 5, 6 ]",
                Summaries.EXPECTED_COLLECTION_CONTAINS_EXACTLY, DetailsFor.MISSING, "[ 4 ]",
            )
            assertThat(e.message!!).doesNotContain(Summaries.EXPECTED_COLLECTION_ORDERED)
        }
    }

    @Test
    fun assertAllCallstacksAreCorrect() {
        // This test can be useful if we ever refactor code and don't realize we broke our logic for determining how
        // callstacks are collected.

        val a = "A"
        val b = "B"
        val c = "C"

        assertThrows<MultipleReportsError> {
            assertAll {
                that(a).isEqualTo(a) // ✅
                that(a).isEqualTo(b) // ❌   // First failure, line0
                that(b).isEqualTo(b) // ✅
                that(b).isEqualTo(c) // ❌   // Second failure, line0 + 2
                that(c).isEqualTo(a) // ❌   // Third failure, line0 + 3
                that(c).isEqualTo(c) // ✅
                that(a).isEqualTo(c) // ❌   // Fourth failure, line0 + 5
            }
        }.let { e ->
            // JS callstacks are mangled in release mode, so "At" details are skipped in that case
            val atValue = e.reports[0].details.find(DetailsFor.AT)?.toString() ?: return

            // Without line numbers, at least verify the callstack points at this class and not at some random part of
            // the Truthish codebase.
            val lineNumber = e.reports[0].findAtLineNumber() ?: run {
                assertThat(atValue).contains(AssertAllTest::class.simpleName.toString())
                return
            }

            assertAll("Comparing callstacks against \"$atValue\"") {
                // "Error report" to "delta distance from the first report"
                val reportsToCheck = listOf(
                    e.reports[1] to 2,
                    e.reports[2] to 3,
                    e.reports[3] to 5
                )

                reportsToCheck.forEachIndexed { i, (report, lineDelta) ->
                    that(report.findAtLineNumber()).named("Line delta for report ${i + 1}").isEqualTo(lineNumber + lineDelta)
                }
            }
        }
    }

    @Test
    fun assertAllAtDetailsPointIntoTest() {
        val testName = "assertAllAtDetailsPointIntoTest"
        assertThrows<MultipleReportsError> {
            assertAll {
                that("a").isEqualTo("b") // ❌ Fails inside truthish code, line0
                that("quiet").isUppercase() // ❌ Fails inside a custom assertion, line0 + 1
            }
        }.let { e ->
            // JS callstacks are mangled in release mode, so "At" details are skipped in that case
            val firstAt = e.reports[0].details.find(DetailsFor.AT)?.toString() ?: return
            val secondAt = e.reports[1].details.find(DetailsFor.AT).toString()

            assertThat(firstAt).contains(testName)
            assertThat(secondAt).contains(testName)

            val firstLine = e.reports[0].findAtLineNumber() ?: return
            assertThat(e.reports[1].findAtLineNumber()).isEqualTo(firstLine + 1)
        }
    }

    // Finds the line number in this report's "At" row, so tests still pass when lines shift around in this file.
    // Returns null if there's no line number, as Kotlin/Native stack traces on Windows and Linux may not have one.
    // Example "At" values:
    //   JVM: com.varabyte.truthish.AssertAllTest.assertAllCallstacksAreCorrect$lambda$0(AssertAllTest.kt:123)
    //   K/N: com.varabyte.truthish.AssertAllTest#assertAllCallstacksAreCorrect(){} + 1847 (/Users/me/truthish/src/commonTest/kotlin/com/varabyte/truthish/AssertAllTest.kt:123:21)
    private fun Report.findAtLineNumber(): Int? {
        val lineRegex = Regex(".+${AssertAllTest::class.simpleName}\\.kt:(\\d+).*")
        return lineRegex.matchEntire(details.find(DetailsFor.AT).toString())?.groupValues?.get(1)?.toInt()
    }
}

// A custom assertion, like a user might write, which lives outside Truthish's packages
private fun Subject<String>.isUppercase() {
    if (actual != actual.uppercase()) {
        report(Report("A value was not uppercase", DetailsFor.actual(actual)))
    }
}
