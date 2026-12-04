package com.varabyte.truthish

import com.varabyte.truthish.assertions.*
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.FailureStrategy
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.failure.assertSubstrings
import kotlin.test.Test

class ModifiersTest {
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
}
