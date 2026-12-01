package com.varabyte.truthish.subjects

import com.varabyte.truthish.Correspondence
import com.varabyte.truthish.failure.AnyStringifier
import com.varabyte.truthish.failure.Details
import com.varabyte.truthish.failure.DetailsFor

/**
 * Assertions about a collection whose elements are compared with expected ones using a [Correspondence].
 *
 * This class is extended with the checks shared by every kind of collection, e.g. `contains` or `containsExactly`.
 *
 * Failures are reported through the collection's subject, so any message, name and failure
 * strategy (e.g. inside `assertAll`) applied to the parent still apply here.
 *
 * @param parent The subject whose elements are compared.
 * @param pairing Optional predicate for whether an actual element is probably the one a missing expected element was
 *   meant to be, e.g. map entries with the same key, so failure reports show the two together.
 */
// The constructor taking `pairing` is intentionally internal to prevent API misuse for third-party code. Biggest
// concern would be a Correspondence subclass with a default pairing without the ability to register mismatch
// explainers.
abstract class CorrespondenceSubject<A, E> internal constructor(
    parent: ContainmentSubject<*, A>,
    correspondence: Correspondence<A, E>,
    pairing: ((actual: A, expected: E) -> Boolean)?,
) {
    protected constructor(parent: ContainmentSubject<*, A>, correspondence: Correspondence<A, E>) :
        this(parent, correspondence, pairing = null)

    internal val asserter = ContainmentAsserter(
        parent,
        parent.actualSnapshot,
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
