package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.AnyStringifier
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.failure.ValueStringifier
import com.varabyte.truthish.subjects.Subject

/**
 * Asserts that the value is greater than [target].
 */
fun <T : Comparable<T>> Subject<T>.isGreaterThan(target: T) {
    if (actual <= target) {
        report(Report(Summaries.EXPECTED_COMPARISON, DetailsFor.expectedActual("greater than", target, actual)))
    }
}

/**
 * Asserts that the value is greater than or equal to [target].
 */
fun <T : Comparable<T>> Subject<T>.isAtLeast(target: T) {
    if (actual < target) {
        report(Report(Summaries.EXPECTED_COMPARISON, DetailsFor.expectedActual("at least", target, actual)))
    }
}

/**
 * Asserts that the value is less than or equal to [target].
 */
fun <T : Comparable<T>> Subject<T>.isAtMost(target: T) {
    if (actual > target) {
        report(Report(Summaries.EXPECTED_COMPARISON, DetailsFor.expectedActual("at most", target, actual)))
    }
}

/**
 * Asserts that the value is greater than or equal to [target].
 */
@Deprecated("Renamed to isAtLeast", ReplaceWith("isAtLeast(target)"))
fun <T : Comparable<T>> Subject<T>.isGreaterThanEqual(target: T) = isAtLeast(target)

/**
 * Asserts that the value is less than or equal to [target].
 */
@Deprecated("Renamed to isAtMost", ReplaceWith("isAtMost(target)"))
fun <T : Comparable<T>> Subject<T>.isLessThanEqual(target: T) = isAtMost(target)

/**
 * Asserts that the value is less than [target].
 */
fun <T : Comparable<T>> Subject<T>.isLessThan(target: T) {
    if (actual >= target) {
        report(Report(Summaries.EXPECTED_COMPARISON, DetailsFor.expectedActual("less than", target, actual)))
    }
}

/**
 * Asserts that the value is within [range] (inclusive).
 */
fun <T : Comparable<T>> Subject<T>.isIn(range: ClosedRange<T>) {
    if (actual !in range) {
        report(Report(Summaries.EXPECTED_IN_RANGE, DetailsFor.expectedActual("in", range.toBoundsString(), actual)))
    }
}

/**
 * Asserts that the value isn't in [range] (inclusive).
 */
fun <T : Comparable<T>> Subject<T>.isNotIn(range: ClosedRange<T>) {
    if (actual in range) {
        report(
            Report(
                Summaries.EXPECTED_NOT_IN_RANGE,
                DetailsFor.expectedActual("not in", range.toBoundsString(), actual),
            )
        )
    }
}

/**
 * Renders a range by its bounds, e.g. `1..10`, since a range that's also a collection (e.g. an `IntRange`) would
 * otherwise render as all of its elements.
 */
private fun ClosedRange<*>.toBoundsString(): AnyStringifier {
    val start = ValueStringifier.createFor(start).render()
    val end = ValueStringifier.createFor(endInclusive).render()
    return AnyStringifier("$start..$end")
}