package com.varabyte.truthish.failure

import com.varabyte.truthish.assertAll
import com.varabyte.truthish.util.stacktrace.StackTrace

/** How the stack trace frame of a call to `assertAll` starts on the current platform. */
internal expect val assertAllCall: String

/**
 * A strategy for how an assertion failure should be handled.
 *
 * The most common strategy is to throw an exception, but a custom strategy can be registered with
 * a [Reportable] if needed.
 */
interface FailureStrategy {
    /** Handles a failed assertion's [report], e.g. by throwing an error or by collecting it for later. */
    fun handle(report: Report)
}

/**
 * A strategy that will cause the test to fail immediately.
 */
class AssertionStrategy : FailureStrategy {
    override fun handle(report: Report) {
        throw report.toAssertionError()
    }
}

/**
 * A strategy that collects reports and defers them from asserting until we request it.
 *
 * This is useful for cases where multiple assertions are being made in a group, and you want to collect all the
 * failures at the same time, instead of dying on the first one you run into.
 */
class DeferredStrategy(private val summary: String? = null) : FailureStrategy {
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

/**
 * A strategy that ignores every failure.
 *
 * This is useful for a subject that is already considered invalid after an earlier failure (e.g. one returned for a
 * derived value that turned out to be missing), at which point later assertions would just be noise.
 *
 * This is especially important in an [assertAll] block, where failures aren't simply thrown on the first error but
 * are instead collected in their entirety.
 */
object SkipStrategy : FailureStrategy {
    override fun handle(report: Report) = Unit
}
