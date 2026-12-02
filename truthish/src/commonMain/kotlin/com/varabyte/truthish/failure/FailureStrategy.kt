package com.varabyte.truthish.failure

import com.varabyte.truthish.assertAll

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
