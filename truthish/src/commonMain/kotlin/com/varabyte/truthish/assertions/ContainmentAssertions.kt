package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.ConsecutiveOrderedAsserter
import com.varabyte.truthish.subjects.ContainmentSubject
import com.varabyte.truthish.subjects.OrderedAsserter
import kotlin.jvm.JvmName

// Each `@JvmName` on an `Array` overload avoids a clash on the JVM with the `vararg` overload, which also compiles
// to an array parameter. This is required for technical reasons but Kotlin users won't otherwise be affected by it.

/**
 * Asserts that the collection has no elements.
 */
fun <T> ContainmentSubject<*, T>.isEmpty() {
    if (actualSnapshot.list.isNotEmpty()) {
        report(Report(Summaries.EXPECTED_COLLECTION_EMPTY, DetailsFor.actual(actualSnapshot.snapshot)))
    }
}

/**
 * Asserts that the collection has at least one element.
 */
fun <T> ContainmentSubject<*, T>.isNotEmpty() {
    if (actualSnapshot.list.isEmpty()) {
        report(Report(Summaries.EXPECTED_COLLECTION_NOT_EMPTY))
    }
}

/**
 * Asserts that the collection has exactly [size] elements.
 */
fun <T> ContainmentSubject<*, T>.hasSize(size: Int) {
    val actualSize = actualSnapshot.list.count()
    if (actualSize != size) {
        report(
            Report(
                Summaries.EXPECTED_COLLECTION_SIZE,
                DetailsFor.expectedActual(size, actualSize).apply { add(DetailsFor.VALUE to actualSnapshot.snapshot) }
            )
        )
    }
}

/**
 * Asserts that the collection contains [element].
 */
fun <T> ContainmentSubject<*, T>.contains(element: T) = asserter.contains(element)

/**
 * Asserts that the collection doesn't contain [element].
 */
fun <T> ContainmentSubject<*, T>.doesNotContain(element: T) = asserter.doesNotContain(element)

/**
 * Asserts that the collection contains at least one of the elements in [other].
 */
fun <T> ContainmentSubject<*, T>.containsAnyIn(other: Iterable<T>) = asserter.containsAnyIn(other)

/**
 * Asserts that the collection contains at least one of [elements].
 */
fun <T> ContainmentSubject<*, T>.containsAnyIn(vararg elements: T) = containsAnyIn(elements.asIterable())

/**
 * Asserts that the collection contains at least one of the elements in [other].
 */
@JvmName("containsAnyInArray")
fun <T> ContainmentSubject<*, T>.containsAnyIn(other: Array<T>) = containsAnyIn(*other)

/**
 * Asserts that the collection contains every element in [other], and possibly others too.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the collection. To also check that the
 * elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun <T> ContainmentSubject<*, T>.containsAllIn(other: Iterable<T>): ConsecutiveOrderedAsserter =
    asserter.containsAllIn(other)

/**
 * Asserts that the collection contains every one of [elements], and possibly others too.
 *
 * Duplicates count: each copy of an element in [elements] needs its own copy in the collection. To also check that
 * the elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun <T> ContainmentSubject<*, T>.containsAllIn(vararg elements: T) = containsAllIn(elements.asIterable())

/**
 * Asserts that the collection contains every element in [other], and possibly others too.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the collection. To also check that the
 * elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
@JvmName("containsAllInArray")
fun <T> ContainmentSubject<*, T>.containsAllIn(other: Array<T>) = containsAllIn(*other)

/**
 * Asserts that the collection contains none of the elements in [other].
 */
fun <T> ContainmentSubject<*, T>.containsNoneIn(other: Iterable<T>) = asserter.containsNoneIn(other)

/**
 * Asserts that the collection contains none of [elements].
 */
fun <T> ContainmentSubject<*, T>.containsNoneIn(vararg elements: T) = containsNoneIn(elements.asIterable())

/**
 * Asserts that the collection contains none of the elements in [other].
 */
@JvmName("containsNoneInArray")
fun <T> ContainmentSubject<*, T>.containsNoneIn(other: Array<T>) = containsNoneIn(*other)

/**
 * Asserts that the collection contains every element in [other] and nothing else.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the collection. To also check that the
 * elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun <T> ContainmentSubject<*, T>.containsExactly(other: Iterable<T>): OrderedAsserter =
    asserter.containsExactly(other)

/**
 * Asserts that the collection contains every one of [elements] and nothing else.
 *
 * Duplicates count: each copy of an element in [elements] needs its own copy in the collection. To also check that
 * the elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun <T> ContainmentSubject<*, T>.containsExactly(vararg elements: T) = containsExactly(elements.asIterable())

/**
 * Asserts that the collection contains every element in [other] and nothing else.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the collection. To also check that the
 * elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
@JvmName("containsExactlyArray")
fun <T> ContainmentSubject<*, T>.containsExactly(other: Array<T>) = containsExactly(*other)
