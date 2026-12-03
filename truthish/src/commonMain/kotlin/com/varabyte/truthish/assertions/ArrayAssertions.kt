package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.ArraySubject
import com.varabyte.truthish.subjects.BooleanArraySubject
import com.varabyte.truthish.subjects.ByteArraySubject
import com.varabyte.truthish.subjects.CharArraySubject
import com.varabyte.truthish.subjects.ConsecutiveOrderedAsserter
import com.varabyte.truthish.subjects.DoubleArraySubject
import com.varabyte.truthish.subjects.FloatArraySubject
import com.varabyte.truthish.subjects.IntArraySubject
import com.varabyte.truthish.subjects.LongArraySubject
import com.varabyte.truthish.subjects.OrderedAsserter
import com.varabyte.truthish.subjects.ShortArraySubject
import com.varabyte.truthish.subjects.expectedActualLists

/**
 * Asserts that the array has the same elements as [expected], in the same order.
 *
 * This compares contents, unlike `==` on arrays, which only checks whether they're the same instance.
 */
fun <T> ArraySubject<T>.isEqualTo(expected: Array<T>) {
    if (!actual.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actual.toList())
            )
        )
    }
}

/**
 * Asserts that the array doesn't have the same elements as [expected] in the same order.
 *
 * This compares contents, unlike `!=` on arrays, which only checks whether they're different instances.
 */
fun <T> ArraySubject<T>.isNotEqualTo(expected: Array<T>) {
    if (actual.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actual.toList())))
    }
}

/**
 * Asserts that the array has the same elements as [expected], in the same order.
 *
 * This compares contents, unlike `==` on arrays, which only checks whether they're the same instance.
 */
fun BooleanArraySubject.isEqualTo(expected: BooleanArray) {
    if (!actual.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actual.toList())
            )
        )
    }
}

/**
 * Asserts that the array doesn't have the same elements as [expected] in the same order.
 *
 * This compares contents, unlike `!=` on arrays, which only checks whether they're different instances.
 */
fun BooleanArraySubject.isNotEqualTo(expected: BooleanArray) {
    if (actual.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actual.toList())))
    }
}

/**
 * Asserts that the array contains at least one of the elements in [other].
 */
fun BooleanArraySubject.containsAnyIn(other: BooleanArray) = containsAnyIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other], and possibly others too.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun BooleanArraySubject.containsAllIn(other: BooleanArray) = containsAllIn(other.toTypedArray())

/**
 * Asserts that the array contains none of the elements in [other].
 */
fun BooleanArraySubject.containsNoneIn(other: BooleanArray) = containsNoneIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other] and nothing else.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun BooleanArraySubject.containsExactly(other: BooleanArray) = containsExactly(other.toTypedArray())

/**
 * Asserts that the array has the same elements as [expected], in the same order.
 *
 * This compares contents, unlike `==` on arrays, which only checks whether they're the same instance.
 */
fun ByteArraySubject.isEqualTo(expected: ByteArray) {
    if (!actual.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actual.toList())
            )
        )
    }
}

/**
 * Asserts that the array doesn't have the same elements as [expected] in the same order.
 *
 * This compares contents, unlike `!=` on arrays, which only checks whether they're different instances.
 */
fun ByteArraySubject.isNotEqualTo(expected: ByteArray) {
    if (actual.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actual.toList())))
    }
}

/**
 * Asserts that the array contains at least one of the elements in [other].
 */
fun ByteArraySubject.containsAnyIn(other: ByteArray) = containsAnyIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other], and possibly others too.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun ByteArraySubject.containsAllIn(other: ByteArray) = containsAllIn(other.toTypedArray())

/**
 * Asserts that the array contains none of the elements in [other].
 */
fun ByteArraySubject.containsNoneIn(other: ByteArray) = containsNoneIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other] and nothing else.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun ByteArraySubject.containsExactly(other: ByteArray) = containsExactly(other.toTypedArray())

/**
 * Asserts that the array has the same elements as [expected], in the same order.
 *
 * This compares contents, unlike `==` on arrays, which only checks whether they're the same instance.
 */
fun CharArraySubject.isEqualTo(expected: CharArray) {
    if (!actual.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actual.toList())
            )
        )
    }
}

/**
 * Asserts that the array doesn't have the same elements as [expected] in the same order.
 *
 * This compares contents, unlike `!=` on arrays, which only checks whether they're different instances.
 */
fun CharArraySubject.isNotEqualTo(expected: CharArray) {
    if (actual.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actual.toList())))
    }
}

/**
 * Asserts that the array contains at least one of the elements in [other].
 */
fun CharArraySubject.containsAnyIn(other: CharArray) = containsAnyIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other], and possibly others too.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun CharArraySubject.containsAllIn(other: CharArray) = containsAllIn(other.toTypedArray())

/**
 * Asserts that the array contains none of the elements in [other].
 */
fun CharArraySubject.containsNoneIn(other: CharArray) = containsNoneIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other] and nothing else.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun CharArraySubject.containsExactly(other: CharArray) = containsExactly(other.toTypedArray())

/**
 * Asserts that the array has the same elements as [expected], in the same order.
 *
 * This compares contents, unlike `==` on arrays, which only checks whether they're the same instance.
 */
fun ShortArraySubject.isEqualTo(expected: ShortArray) {
    if (!actual.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actual.toList())
            )
        )
    }
}

/**
 * Asserts that the array doesn't have the same elements as [expected] in the same order.
 *
 * This compares contents, unlike `!=` on arrays, which only checks whether they're different instances.
 */
fun ShortArraySubject.isNotEqualTo(expected: ShortArray) {
    if (actual.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actual.toList())))
    }
}

/**
 * Asserts that the array contains at least one of the elements in [other].
 */
fun ShortArraySubject.containsAnyIn(other: ShortArray) = containsAnyIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other], and possibly others too.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun ShortArraySubject.containsAllIn(other: ShortArray) = containsAllIn(other.toTypedArray())

/**
 * Asserts that the array contains none of the elements in [other].
 */
fun ShortArraySubject.containsNoneIn(other: ShortArray) = containsNoneIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other] and nothing else.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun ShortArraySubject.containsExactly(other: ShortArray) = containsExactly(other.toTypedArray())

/**
 * Asserts that the array has the same elements as [expected], in the same order.
 *
 * This compares contents, unlike `==` on arrays, which only checks whether they're the same instance.
 */
fun IntArraySubject.isEqualTo(expected: IntArray) {
    if (!actual.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actual.toList())
            )
        )
    }
}

/**
 * Asserts that the array doesn't have the same elements as [expected] in the same order.
 *
 * This compares contents, unlike `!=` on arrays, which only checks whether they're different instances.
 */
fun IntArraySubject.isNotEqualTo(expected: IntArray) {
    if (actual.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actual.toList())))
    }
}

/**
 * Asserts that the array contains at least one of the elements in [other].
 */
fun IntArraySubject.containsAnyIn(other: IntArray) = containsAnyIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other], and possibly others too.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun IntArraySubject.containsAllIn(other: IntArray) = containsAllIn(other.toTypedArray())

/**
 * Asserts that the array contains none of the elements in [other].
 */
fun IntArraySubject.containsNoneIn(other: IntArray) = containsNoneIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other] and nothing else.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun IntArraySubject.containsExactly(other: IntArray) = containsExactly(other.toTypedArray())

/**
 * Asserts that the array has the same elements as [expected], in the same order.
 *
 * This compares contents, unlike `==` on arrays, which only checks whether they're the same instance.
 */
fun LongArraySubject.isEqualTo(expected: LongArray) {
    if (!actual.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actual.toList())
            )
        )
    }
}

/**
 * Asserts that the array doesn't have the same elements as [expected] in the same order.
 *
 * This compares contents, unlike `!=` on arrays, which only checks whether they're different instances.
 */
fun LongArraySubject.isNotEqualTo(expected: LongArray) {
    if (actual.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actual.toList())))
    }
}

/**
 * Asserts that the array contains at least one of the elements in [other].
 */
fun LongArraySubject.containsAnyIn(other: LongArray) = containsAnyIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other], and possibly others too.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun LongArraySubject.containsAllIn(other: LongArray) = containsAllIn(other.toTypedArray())

/**
 * Asserts that the array contains none of the elements in [other].
 */
fun LongArraySubject.containsNoneIn(other: LongArray) = containsNoneIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other] and nothing else.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun LongArraySubject.containsExactly(other: LongArray) = containsExactly(other.toTypedArray())

/**
 * Asserts that the array has the same elements as [expected], in the same order.
 *
 * This compares contents, unlike `==` on arrays, which only checks whether they're the same instance.
 */
fun FloatArraySubject.isEqualTo(expected: FloatArray) {
    if (!actual.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actual.toList())
            )
        )
    }
}

/**
 * Asserts that the array doesn't have the same elements as [expected] in the same order.
 *
 * This compares contents, unlike `!=` on arrays, which only checks whether they're different instances.
 */
fun FloatArraySubject.isNotEqualTo(expected: FloatArray) {
    if (actual.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actual.toList())))
    }
}

/**
 * Asserts that the array contains at least one of the elements in [other].
 */
fun FloatArraySubject.containsAnyIn(other: FloatArray) = containsAnyIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other], and possibly others too.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun FloatArraySubject.containsAllIn(other: FloatArray) = containsAllIn(other.toTypedArray())

/**
 * Asserts that the array contains none of the elements in [other].
 */
fun FloatArraySubject.containsNoneIn(other: FloatArray) = containsNoneIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other] and nothing else.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun FloatArraySubject.containsExactly(other: FloatArray) = containsExactly(other.toTypedArray())

/**
 * Asserts that the array has the same elements as [expected], in the same order.
 *
 * This compares contents, unlike `==` on arrays, which only checks whether they're the same instance.
 */
fun DoubleArraySubject.isEqualTo(expected: DoubleArray) {
    if (!actual.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actual.toList())
            )
        )
    }
}

/**
 * Asserts that the array doesn't have the same elements as [expected] in the same order.
 *
 * This compares contents, unlike `!=` on arrays, which only checks whether they're different instances.
 */
fun DoubleArraySubject.isNotEqualTo(expected: DoubleArray) {
    if (actual.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actual.toList())))
    }
}

/**
 * Asserts that the array contains at least one of the elements in [other].
 */
fun DoubleArraySubject.containsAnyIn(other: DoubleArray) = containsAnyIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other], and possibly others too.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun DoubleArraySubject.containsAllIn(other: DoubleArray) = containsAllIn(other.toTypedArray())

/**
 * Asserts that the array contains none of the elements in [other].
 */
fun DoubleArraySubject.containsNoneIn(other: DoubleArray) = containsNoneIn(other.toTypedArray())

/**
 * Asserts that the array contains every element in [other] and nothing else.
 *
 * Duplicates count: each copy of an element in [other] needs its own copy in the array. To also check that the
 * elements appear in the same order, call [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun DoubleArraySubject.containsExactly(other: DoubleArray) = containsExactly(other.toTypedArray())
