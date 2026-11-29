package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.DoubleEpsilonAsserter
import com.varabyte.truthish.subjects.Subject

fun Subject<Double>.isWithin(epsilon: Double) = DoubleEpsilonAsserter(this, epsilon)
fun Subject<Double>.isNotWithin(epsilon: Double) = DoubleEpsilonAsserter(this, epsilon, within = false)

fun Subject<Double>.isNaN() {
    if (!actual.isNaN()) report(Report(Summaries.EXPECTED_NAN, DetailsFor.actual(actual)))
}

fun Subject<Double>.isNotNaN() {
    if (actual.isNaN()) report(Report(Summaries.EXPECTED_NOT_NAN))
}

/** Checks that this value is neither infinite nor NaN. */
fun Subject<Double>.isFinite() {
    if (!actual.isFinite()) report(Report(Summaries.EXPECTED_FINITE, DetailsFor.actual(actual)))
}

fun Subject<Double>.isPositiveInfinity() {
    if (actual != Double.POSITIVE_INFINITY) {
        report(Report(Summaries.EXPECTED_POSITIVE_INFINITY, DetailsFor.actual(actual)))
    }
}

fun Subject<Double>.isNegativeInfinity() {
    if (actual != Double.NEGATIVE_INFINITY) {
        report(Report(Summaries.EXPECTED_NEGATIVE_INFINITY, DetailsFor.actual(actual)))
    }
}

/**
 * Checks that this value is zero, where `-0.0` counts as zero too.
 *
 * This differs from `isEqualTo(0.0)`, which tells `0.0` and `-0.0` apart.
 */
fun Subject<Double>.isZero() {
    if (actual != 0.0) report(Report(Summaries.EXPECTED_ZERO, DetailsFor.actual(actual)))
}

/** Checks that this value isn't zero, where `-0.0` counts as zero too. NaN isn't zero, so it passes. */
fun Subject<Double>.isNonZero() {
    if (actual == 0.0) report(Report(Summaries.EXPECTED_NON_ZERO, DetailsFor.actual(actual)))
}
