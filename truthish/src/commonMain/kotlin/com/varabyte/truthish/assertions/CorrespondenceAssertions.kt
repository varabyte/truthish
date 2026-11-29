package com.varabyte.truthish.assertions

import com.varabyte.truthish.subjects.ConsecutiveOrderedAsserter
import com.varabyte.truthish.subjects.CorrespondenceSubject
import com.varabyte.truthish.subjects.OrderedAsserter
import com.varabyte.truthish.subjects.PairedSubject
import kotlin.jvm.JvmName

// Each `@JvmName` on an `Array` overload avoids a clash on the JVM with the `vararg` overload, which also compiles
// to an array parameter. This is required for technical reasons but Kotlin users won't otherwise be affected by it.

fun <A, E> CorrespondenceSubject<A, E>.contains(expected: E) = asserter.contains(expected)

fun <A, E> CorrespondenceSubject<A, E>.doesNotContain(expected: E) = asserter.doesNotContain(expected)

fun <A, E> CorrespondenceSubject<A, E>.containsAnyIn(other: Iterable<E>) = asserter.containsAnyIn(other)

fun <A, E> CorrespondenceSubject<A, E>.containsAnyIn(vararg elements: E) = containsAnyIn(elements.asIterable())

@JvmName("containsAnyInArray")
fun <A, E> CorrespondenceSubject<A, E>.containsAnyIn(other: Array<out E>) = containsAnyIn(*other)

fun <A, E> CorrespondenceSubject<A, E>.containsAllIn(other: Iterable<E>): ConsecutiveOrderedAsserter =
    asserter.containsAllIn(other)

fun <A, E> CorrespondenceSubject<A, E>.containsAllIn(vararg elements: E) = containsAllIn(elements.asIterable())

@JvmName("containsAllInArray")
fun <A, E> CorrespondenceSubject<A, E>.containsAllIn(other: Array<out E>) = containsAllIn(*other)

fun <A, E> CorrespondenceSubject<A, E>.containsNoneIn(other: Iterable<E>) = asserter.containsNoneIn(other)

fun <A, E> CorrespondenceSubject<A, E>.containsNoneIn(vararg elements: E) = containsNoneIn(elements.asIterable())

@JvmName("containsNoneInArray")
fun <A, E> CorrespondenceSubject<A, E>.containsNoneIn(other: Array<out E>) = containsNoneIn(*other)

fun <A, E> CorrespondenceSubject<A, E>.containsExactly(other: Iterable<E>): OrderedAsserter =
    asserter.containsExactly(other)

fun <A, E> CorrespondenceSubject<A, E>.containsExactly(vararg elements: E) = containsExactly(elements.asIterable())

@JvmName("containsExactlyArray")
fun <A, E> CorrespondenceSubject<A, E>.containsExactly(other: Array<out E>) = containsExactly(*other)

/**
 * Like [IterableSubject.pairingMismatchesWhen][com.varabyte.truthish.assertions.pairingMismatchesWhen], for elements
 * compared using a correspondence, where actual and expected elements can have different types.
 *
 * For example, pairing each warning with the fragments it was meant to contain:
 * ```
 * assertThat(warnings)
 *     .comparingElementsUsing("contains every string in") { warning, fragments: List<String> ->
 *         fragments.all { it in warning }
 *     }
 *     .pairingMismatchesWhen { warning, fragments -> fragments.any { it in warning } }
 *     .containsExactly(expectedFragments)
 * ```
 */
fun <A, E> CorrespondenceSubject<A, E>.pairingMismatchesWhen(predicate: (actual: A, expected: E) -> Boolean) =
    PairedSubject(asserter.withPairing(predicate))
