package com.varabyte.truthish.subjects

import com.varabyte.truthish.Correspondence
import com.varabyte.truthish.failure.AnyStringifier
import com.varabyte.truthish.failure.Details
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Reportable

/**
 * Assertions about a collection whose elements are compared with expected ones using a [Correspondence].
 *
 * This class is extended with the checks shared by every kind of collection, e.g. `contains` or `containsExactly`.
 *
 * Failures are reported through the collection's subject, so any message, name and failure
 * strategy (e.g. inside `assertAll`) applied to the parent still apply here.
 *
 * @param pairing How mismatched elements are paired by default, if at all. See [ContainmentAsserter].
 */
abstract class CorrespondenceSubject<A, E> internal constructor(
    parent: Reportable,
    actual: IterableSnapshot<A>,
    correspondence: Correspondence<A, E>,
    pairing: ((actual: A, expected: E) -> Boolean)?,
) {
    internal val asserter = ContainmentAsserter(
        parent,
        actual,
        ElementComparison.Using(correspondence::compare),
        interceptDetails = { it.addTestingWhether(correspondence) },
        pairer = pairing?.let { ContainmentAsserter.MismatchPairer(it) },
    )
}

/**
 * Adds a detail saying how elements were compared, e.g. "actual value contains expected value", after "But was".
 */
private fun Details.addTestingWhether(correspondence: Correspondence<*, *>) {
    val butWasIndex = items.indexOfFirst { it.first == DetailsFor.BUT_WAS }
    add(
        butWasIndex + 1,
        DetailsFor.TESTING_WHETHER to AnyStringifier("actual value ${correspondence.description} expected value"),
    )
}
