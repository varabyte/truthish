package com.varabyte.truthish.assertions

import com.varabyte.truthish.Correspondence
import com.varabyte.truthish.subjects.ConsecutiveOrderedAsserter
import com.varabyte.truthish.subjects.CorrespondenceSubject
import com.varabyte.truthish.subjects.OrderedAsserter
import kotlin.jvm.JvmName

// Each `@JvmName` on an `Array` overload avoids a clash on the JVM with the `vararg` overload, which also compiles
// to an array parameter. This is required for technical reasons but Kotlin users won't otherwise be affected by it.

/**
 * Asserts that at least one element corresponds to [expected].
 *
 * @see Correspondence
 */
fun <A, E> CorrespondenceSubject<A, E>.contains(expected: E) = asserter.contains(expected)

/**
 * Asserts that no element corresponds to [expected].
 *
 * @see Correspondence
 */
fun <A, E> CorrespondenceSubject<A, E>.doesNotContain(expected: E) = asserter.doesNotContain(expected)

/**
 * Asserts that at least one element corresponds to an element in [other].
 *
 * @see Correspondence
 */
fun <A, E> CorrespondenceSubject<A, E>.containsAnyIn(other: Iterable<E>) = asserter.containsAnyIn(other)

/**
 * Asserts that at least one element corresponds to one of [elements].
 *
 * @see Correspondence
 */
fun <A, E> CorrespondenceSubject<A, E>.containsAnyIn(vararg elements: E) = containsAnyIn(elements.asIterable())

/**
 * Asserts that at least one element corresponds to an element in [other].
 *
 * @see Correspondence
 */
@JvmName("containsAnyInArray")
fun <A, E> CorrespondenceSubject<A, E>.containsAnyIn(other: Array<out E>) = containsAnyIn(*other)

/**
 * Asserts that each element in [other] corresponds to a different element of the collection. The collection may contain
 * other elements too.
 *
 * To also check that the elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the
 * result.
 *
 * @see Correspondence
 */
@IgnorableReturnValue
fun <A, E> CorrespondenceSubject<A, E>.containsAllIn(other: Iterable<E>): ConsecutiveOrderedAsserter =
    asserter.containsAllIn(other)

/**
 * Asserts that each of [elements] corresponds to a different element of the collection. The collection may contain
 * other elements too.
 *
 * To also check that the elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the
 * result.
 *
 * @see Correspondence
 */
@IgnorableReturnValue
fun <A, E> CorrespondenceSubject<A, E>.containsAllIn(vararg elements: E) = containsAllIn(elements.asIterable())

/**
 * Asserts that each element in [other] corresponds to a different element of the collection. The collection may contain
 * other elements too.
 *
 * To also check that the elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the
 * result.
 *
 * @see Correspondence
 */
@IgnorableReturnValue
@JvmName("containsAllInArray")
fun <A, E> CorrespondenceSubject<A, E>.containsAllIn(other: Array<out E>) = containsAllIn(*other)

/**
 * Asserts that no element corresponds to any element in [other].
 *
 * @see Correspondence
 */
fun <A, E> CorrespondenceSubject<A, E>.containsNoneIn(other: Iterable<E>) = asserter.containsNoneIn(other)

/**
 * Asserts that no element corresponds to any of [elements].
 *
 * @see Correspondence
 */
fun <A, E> CorrespondenceSubject<A, E>.containsNoneIn(vararg elements: E) = containsNoneIn(elements.asIterable())

/**
 * Asserts that no element corresponds to any element in [other].
 *
 * @see Correspondence
 */
@JvmName("containsNoneInArray")
fun <A, E> CorrespondenceSubject<A, E>.containsNoneIn(other: Array<out E>) = containsNoneIn(*other)

/**
 * Asserts that the collection's elements and the elements in [other] correspond one to one, with none left over on
 * either side.
 *
 * To also check that the elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 *
 * @see Correspondence
 */
@IgnorableReturnValue
fun <A, E> CorrespondenceSubject<A, E>.containsExactly(other: Iterable<E>): OrderedAsserter =
    asserter.containsExactly(other)

/**
 * Asserts that the collection's elements and [elements] correspond one to one, with none left over on either side.
 *
 * To also check that the elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 *
 * @see Correspondence
 */
@IgnorableReturnValue
fun <A, E> CorrespondenceSubject<A, E>.containsExactly(vararg elements: E) = containsExactly(elements.asIterable())

/**
 * Asserts that the collection's elements and the elements in [other] correspond one to one, with none left over on
 * either side.
 *
 * To also check that the elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 *
 * @see Correspondence
 */
@IgnorableReturnValue
@JvmName("containsExactlyArray")
fun <A, E> CorrespondenceSubject<A, E>.containsExactly(other: Array<out E>) = containsExactly(*other)
