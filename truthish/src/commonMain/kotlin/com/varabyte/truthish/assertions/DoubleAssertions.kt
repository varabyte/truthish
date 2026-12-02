package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.DoubleEpsilonAsserter
import com.varabyte.truthish.subjects.Subject

/**
 * Asserts that the value is within [epsilon] of the target passed to [of][DoubleEpsilonAsserter.of], e.g.
 * `assertThat(0.1 + 0.2).isWithin(0.0001).of(0.3)`.
 *
 * A value exactly [epsilon] away passes. If either value is NaN, the check fails.
 */
fun Subject<Double>.isWithin(epsilon: Double) = DoubleEpsilonAsserter(this, epsilon)

/**
 * Asserts that the value is more than [epsilon] away from the target passed to [of][DoubleEpsilonAsserter.of], e.g.
 * `assertThat(0.1 + 0.2).isNotWithin(0.0001).of(0.4)`.
 *
 * If either value is NaN, the check fails.
 */
fun Subject<Double>.isNotWithin(epsilon: Double) = DoubleEpsilonAsserter(this, epsilon, within = false)

/**
 * Asserts that the value is NaN.
 */
fun Subject<Double>.isNaN() {
    if (!actual.isNaN()) report(Report(Summaries.EXPECTED_NAN, DetailsFor.actual(actual)))
}

/**
 * Asserts that the value isn't NaN.
 */
fun Subject<Double>.isNotNaN() {
    if (actual.isNaN()) report(Report(Summaries.EXPECTED_NOT_NAN))
}

/** Asserts that the value is neither infinite nor NaN. */
fun Subject<Double>.isFinite() {
    if (!actual.isFinite()) report(Report(Summaries.EXPECTED_FINITE, DetailsFor.actual(actual)))
}

/**
 * Asserts that the value is positive infinity.
 */
fun Subject<Double>.isPositiveInfinity() {
    if (actual != Double.POSITIVE_INFINITY) {
        report(Report(Summaries.EXPECTED_POSITIVE_INFINITY, DetailsFor.actual(actual)))
    }
}

/**
 * Asserts that the value is negative infinity.
 */
fun Subject<Double>.isNegativeInfinity() {
    if (actual != Double.NEGATIVE_INFINITY) {
        report(Report(Summaries.EXPECTED_NEGATIVE_INFINITY, DetailsFor.actual(actual)))
    }
}

/**
 * Asserts that the value is zero, where `-0.0` counts as zero too.
 *
 * This differs from `isEqualTo(0.0)`, which tells `0.0` and `-0.0` apart.
 */
fun Subject<Double>.isZero() {
    if (actual != 0.0) report(Report(Summaries.EXPECTED_ZERO, DetailsFor.actual(actual)))
}

/** Asserts that the value isn't zero, where `-0.0` counts as zero too. NaN isn't zero, so it passes. */
fun Subject<Double>.isNonZero() {
    if (actual == 0.0) report(Report(Summaries.EXPECTED_NON_ZERO, DetailsFor.actual(actual)))
}
