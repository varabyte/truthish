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

fun <T> ContainmentSubject<*, T>.isEmpty() {
    if (actualSnapshot.list.isNotEmpty()) {
        report(Report(Summaries.EXPECTED_COLLECTION_EMPTY, DetailsFor.actual(actualSnapshot.snapshot)))
    }
}

fun <T> ContainmentSubject<*, T>.isNotEmpty() {
    if (actualSnapshot.list.isEmpty()) {
        report(Report(Summaries.EXPECTED_COLLECTION_NOT_EMPTY))
    }
}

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

fun <T> ContainmentSubject<*, T>.contains(element: T) = asserter.contains(element)

fun <T> ContainmentSubject<*, T>.doesNotContain(element: T) = asserter.doesNotContain(element)

fun <T> ContainmentSubject<*, T>.containsAnyIn(other: Iterable<T>) = asserter.containsAnyIn(other)

fun <T> ContainmentSubject<*, T>.containsAnyIn(vararg elements: T) = containsAnyIn(elements.asIterable())

@JvmName("containsAnyInArray")
fun <T> ContainmentSubject<*, T>.containsAnyIn(other: Array<T>) = containsAnyIn(*other)

fun <T> ContainmentSubject<*, T>.containsAllIn(other: Iterable<T>): ConsecutiveOrderedAsserter =
    asserter.containsAllIn(other)

fun <T> ContainmentSubject<*, T>.containsAllIn(vararg elements: T) = containsAllIn(elements.asIterable())

@JvmName("containsAllInArray")
fun <T> ContainmentSubject<*, T>.containsAllIn(other: Array<T>) = containsAllIn(*other)

fun <T> ContainmentSubject<*, T>.containsNoneIn(other: Iterable<T>) = asserter.containsNoneIn(other)

fun <T> ContainmentSubject<*, T>.containsNoneIn(vararg elements: T) = containsNoneIn(elements.asIterable())

@JvmName("containsNoneInArray")
fun <T> ContainmentSubject<*, T>.containsNoneIn(other: Array<T>) = containsNoneIn(*other)

fun <T> ContainmentSubject<*, T>.containsExactly(other: Iterable<T>): OrderedAsserter =
    asserter.containsExactly(other)

fun <T> ContainmentSubject<*, T>.containsExactly(vararg elements: T) = containsExactly(elements.asIterable())

@JvmName("containsExactlyArray")
fun <T> ContainmentSubject<*, T>.containsExactly(other: Array<T>) = containsExactly(*other)
