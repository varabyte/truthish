package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.FloatEpsilonAsserter
import com.varabyte.truthish.subjects.Subject

/**
 * Asserts that the value is within [epsilon] of the target passed to [of][FloatEpsilonAsserter.of], e.g.
 * `assertThat(0.1f + 0.2f).isWithin(0.0001f).of(0.3f)`.
 *
 * A value exactly [epsilon] away passes. If either value is NaN, the check fails.
 */
fun Subject<Float>.isWithin(epsilon: Float) = FloatEpsilonAsserter(this, epsilon)

/**
 * Asserts that the value is more than [epsilon] away from the target passed to [of][FloatEpsilonAsserter.of], e.g.
 * `assertThat(0.1f + 0.2f).isNotWithin(0.0001f).of(0.4f)`.
 *
 * If either value is NaN, the check fails.
 */
fun Subject<Float>.isNotWithin(epsilon: Float) = FloatEpsilonAsserter(this, epsilon, within = false)

/**
 * Asserts that the value is NaN.
 */
fun Subject<Float>.isNaN() {
    if (!actual.isNaN()) report(Report(Summaries.EXPECTED_NAN, DetailsFor.actual(actual)))
}

/**
 * Asserts that the value isn't NaN.
 */
fun Subject<Float>.isNotNaN() {
    if (actual.isNaN()) report(Report(Summaries.EXPECTED_NOT_NAN))
}

/** Asserts that the value is neither infinite nor NaN. */
fun Subject<Float>.isFinite() {
    if (!actual.isFinite()) report(Report(Summaries.EXPECTED_FINITE, DetailsFor.actual(actual)))
}

/**
 * Asserts that the value is positive infinity.
 */
fun Subject<Float>.isPositiveInfinity() {
    if (actual != Float.POSITIVE_INFINITY) {
        report(Report(Summaries.EXPECTED_POSITIVE_INFINITY, DetailsFor.actual(actual)))
    }
}

/**
 * Asserts that the value is negative infinity.
 */
fun Subject<Float>.isNegativeInfinity() {
    if (actual != Float.NEGATIVE_INFINITY) {
        report(Report(Summaries.EXPECTED_NEGATIVE_INFINITY, DetailsFor.actual(actual)))
    }
}

/**
 * Asserts that the value is zero, where `-0f` counts as zero too.
 *
 * This differs from `isEqualTo(0f)`, which tells `0f` and `-0f` apart.
 */
fun Subject<Float>.isZero() {
    if (actual != 0f) report(Report(Summaries.EXPECTED_ZERO, DetailsFor.actual(actual)))
}

/** Asserts that the value isn't zero, where `-0f` counts as zero too. NaN isn't zero, so it passes. */
fun Subject<Float>.isNonZero() {
    if (actual == 0f) report(Report(Summaries.EXPECTED_NON_ZERO, DetailsFor.actual(actual)))
}
