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

fun <A, E> PairedSubject<*, A, E>.contains(element: E) = asserter.contains(element)

fun <A, E> PairedSubject<*, A, E>.containsAllIn(other: Iterable<E>): ConsecutiveOrderedAsserter =
    asserter.containsAllIn(other)

fun <A, E> PairedSubject<*, A, E>.containsAllIn(vararg elements: E) = containsAllIn(elements.asIterable())

// Avoids a clash on the JVM with the `vararg` overload, which also compiles to an array parameter
@JvmName("containsAllInArray")
fun <A, E> PairedSubject<*, A, E>.containsAllIn(other: Array<out E>) = containsAllIn(*other)

fun <A, E> PairedSubject<*, A, E>.containsExactly(other: Iterable<E>): OrderedAsserter = asserter.containsExactly(other)

fun <A, E> PairedSubject<*, A, E>.containsExactly(vararg elements: E) = containsExactly(elements.asIterable())

// Avoids a clash on the JVM with the `vararg` overload, which also compiles to an array parameter
@JvmName("containsExactlyArray")
fun <A, E> PairedSubject<*, A, E>.containsExactly(other: Array<out E>) = containsExactly(*other)
