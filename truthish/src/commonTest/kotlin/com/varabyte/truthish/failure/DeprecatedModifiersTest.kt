// Checks that the deprecated copies of the modifiers, kept in this package for backwards compatibility, still work.
// Delete this file along with them.
@file:Suppress("DEPRECATION")

package com.varabyte.truthish.failure

import com.varabyte.truthish.assertThat
import com.varabyte.truthish.assertThrows
import com.varabyte.truthish.assertions.*
import com.varabyte.truthish.subjects.Subject
import kotlin.test.Test

class DeprecatedModifiersTest {
    class Stub

    @Test
    fun namedAddsName() {
        val stub: Stub? = Stub()
        assertThrows<AssertionError> {
            assertThat(stub).named("Stubby McStubberson").isNull()
        }.assertSubstrings(DetailsFor.NAME, "Stubby McStubberson")
    }

    @Test
    fun withMessageAddsMessage() {
        val stub: Stub? = Stub()
        assertThrows<AssertionError> {
            assertThat(stub).withMessage("Stubs should be null").isNull()
        }.assertSubstrings(DetailsFor.MESSAGE, "Stubs should be null")
    }

    @Test
    fun valueOfAddsValueOf() {
        val stub: Stub? = Stub()
        assertThrows<AssertionError> {
            assertThat(stub).valueOf("Factory.stub").isNull()
        }.assertSubstrings(DetailsFor.VALUE_OF, "Factory.stub")
    }

    @Test
    fun withStrategyHandlesFailures() {
        val reports = mutableListOf<Report>()
        val collectReports = object : FailureStrategy {
            override fun handle(report: Report) {
                reports.add(report)
            }
        }

        val stub: Stub? = Stub()
        assertThat(stub).withStrategy(collectReports).isNull()

        assertThat(reports).hasSize(1)
        reports[0].assertSubstrings(Summaries.EXPECTED_NULL)
    }

    @Test
    fun derivedFromCopiesNameAndMessage() {
        val parent = assertThat(Stub()).withMessage("Stubs should be null").named("Parent stub")
        val child: Stub? = Stub()
        assertThrows<AssertionError> {
            Subject(child).derivedFrom(parent).isNull()
        }.assertSubstrings(DetailsFor.MESSAGE, "Stubs should be null", DetailsFor.NAME, "Parent stub")
    }
}
