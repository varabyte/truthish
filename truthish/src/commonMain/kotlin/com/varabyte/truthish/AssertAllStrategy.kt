package com.varabyte.truthish

import com.varabyte.truthish.failure.AnyStringifier
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.FailureStrategy
import com.varabyte.truthish.failure.MultipleReportsError
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.util.stacktrace.StackTrace

/** How the stack trace frame of a call to `assertAll` starts on the current platform. */
internal expect val assertAllCall: String

/**
 * The strategy behind an [assertAll] block, which collects its failures so they can all be reported at the end, via
 * [handleNow].
 */
internal class AssertAllStrategy(private val summary: String?) : FailureStrategy {
    private val reports = mutableListOf<Report>()

    override fun handle(report: Report) {
        reports.add(report)
        // The frame `assertAll` invoked is the line in its block that led here. Finding it by `assertAll`, instead of
        // by skipping Truthish's own frames, keeps it right when the failure happens inside a user's own assertion.
        StackTrace.parse(Throwable().stackTraceToString().lines())
            ?.findFrameCalledBy(assertAllCall)
            ?.let { blockFrame -> report.details.add(DetailsFor.AT to AnyStringifier(blockFrame)) }
    }

    /** Throws an error listing every report collected so far, if there are any. */
    fun handleNow() {
        if (reports.isNotEmpty()) {
            throw MultipleReportsError(reports, summary)
        }
    }
}
