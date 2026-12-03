package com.varabyte.truthish.assertions

import com.varabyte.truthish.MismatchExplainer
import com.varabyte.truthish.subjects.ConsecutiveOrderedAsserter
import com.varabyte.truthish.subjects.OrderedAsserter
import com.varabyte.truthish.subjects.PairedSubject
import kotlin.jvm.JvmName

/**
 * Explain each paired mismatch with [explainer], so a failure says how the two elements differ.
 *
 * This can be useful, for example, when their `toString` doesn't show it:
 * ```
 * assertThat(users)
 *     .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
 *     .explainingMismatchesWith { actual, expected ->
 *         if (actual.age != expected.age) "age is off by ${actual.age - expected.age}" else null
 *     }
 *     .containsExactly(expectedUsers)
 * ```
 *
 * could report:
 * ```
 * Mismatch: expected User(id=2, name=Bob, age=40)
 *           but was  User(id=2, name=Bob, age=41)
 *           → age is off by 1
 * ```
 *
 * Only unambiguous pairs, where one expected element matches with one actual element, are explained. If the pairing
 * links several, the report shows them together without an explanation and adds a note saying so.
 */
fun <C, A, E> PairedSubject<C, A, E>.explainingMismatchesWith(explainer: MismatchExplainer<A, E>) =
    PairedSubject<C, A, E>(asserter.withExplainer(explainer))

/**
 * Asserts that the collection contains [element].
 */
fun <A, E> PairedSubject<*, A, E>.contains(element: E) = asserter.contains(element)

/**
 * Asserts that the collection contains every element in [other], and possibly others too.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the collection. To also check that the
 * elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun <A, E> PairedSubject<*, A, E>.containsAllIn(other: Iterable<E>): ConsecutiveOrderedAsserter =
    asserter.containsAllIn(other)

/**
 * Asserts that the collection contains every one of [elements], and possibly others too.
 *
 * Duplicates count: each copy of an element in [elements] needs its own copy in the collection. To also check that
 * the elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun <A, E> PairedSubject<*, A, E>.containsAllIn(vararg elements: E) = containsAllIn(elements.asIterable())

/**
 * Asserts that the collection contains every element in [other], and possibly others too.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the collection. To also check that the
 * elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
// Avoids a clash on the JVM with the `vararg` overload, which also compiles to an array parameter
@IgnorableReturnValue
@JvmName("containsAllInArray")
fun <A, E> PairedSubject<*, A, E>.containsAllIn(other: Array<out E>) = containsAllIn(*other)

/**
 * Asserts that the collection contains every element in [other] and nothing else.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the collection. To also check that the
 * elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun <A, E> PairedSubject<*, A, E>.containsExactly(other: Iterable<E>): OrderedAsserter = asserter.containsExactly(other)

/**
 * Asserts that the collection contains every one of [elements] and nothing else.
 *
 * Duplicates count: each copy of an element in [elements] needs its own copy in the collection. To also check that
 * the elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun <A, E> PairedSubject<*, A, E>.containsExactly(vararg elements: E) = containsExactly(elements.asIterable())

/**
 * Asserts that the collection contains every element in [other] and nothing else.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the collection. To also check that the
 * elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
// Avoids a clash on the JVM with the `vararg` overload, which also compiles to an array parameter
@IgnorableReturnValue
@JvmName("containsExactlyArray")
fun <A, E> PairedSubject<*, A, E>.containsExactly(other: Array<out E>) = containsExactly(*other)
