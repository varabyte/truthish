package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.ArraySubject
import com.varabyte.truthish.subjects.BooleanArraySubject
import com.varabyte.truthish.subjects.ByteArraySubject
import com.varabyte.truthish.subjects.CharArraySubject
import com.varabyte.truthish.subjects.DoubleArraySubject
import com.varabyte.truthish.subjects.FloatArraySubject
import com.varabyte.truthish.subjects.IntArraySubject
import com.varabyte.truthish.subjects.LongArraySubject
import com.varabyte.truthish.subjects.ShortArraySubject
import com.varabyte.truthish.subjects.expectedActualLists

fun <T> ArraySubject<T>.isEqualTo(expected: Array<T>) {
    if (!actualArray.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actualArray.toList())
            )
        )
    }
}

fun <T> ArraySubject<T>.isNotEqualTo(expected: Array<T>) {
    if (actualArray.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actualArray.toList())))
    }
}

fun BooleanArraySubject.isEqualTo(expected: BooleanArray) {
    if (!actualPrimitiveArray.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actualPrimitiveArray.toList())
            )
        )
    }
}

fun BooleanArraySubject.isNotEqualTo(expected: BooleanArray) {
    if (actualPrimitiveArray.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actualPrimitiveArray.toList())))
    }
}

fun BooleanArraySubject.containsAnyIn(other: BooleanArray) = containsAnyIn(other.toTypedArray())
fun BooleanArraySubject.containsAllIn(other: BooleanArray) = containsAllIn(other.toTypedArray())
fun BooleanArraySubject.containsNoneIn(other: BooleanArray) = containsNoneIn(other.toTypedArray())
fun BooleanArraySubject.containsExactly(other: BooleanArray) = containsExactly(other.toTypedArray())

fun ByteArraySubject.isEqualTo(expected: ByteArray) {
    if (!actualPrimitiveArray.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actualPrimitiveArray.toList())
            )
        )
    }
}

fun ByteArraySubject.isNotEqualTo(expected: ByteArray) {
    if (actualPrimitiveArray.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actualPrimitiveArray.toList())))
    }
}

fun ByteArraySubject.containsAnyIn(other: ByteArray) = containsAnyIn(other.toTypedArray())
fun ByteArraySubject.containsAllIn(other: ByteArray) = containsAllIn(other.toTypedArray())
fun ByteArraySubject.containsNoneIn(other: ByteArray) = containsNoneIn(other.toTypedArray())
fun ByteArraySubject.containsExactly(other: ByteArray) = containsExactly(other.toTypedArray())

fun CharArraySubject.isEqualTo(expected: CharArray) {
    if (!actualPrimitiveArray.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actualPrimitiveArray.toList())
            )
        )
    }
}

fun CharArraySubject.isNotEqualTo(expected: CharArray) {
    if (actualPrimitiveArray.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actualPrimitiveArray.toList())))
    }
}

fun CharArraySubject.containsAnyIn(other: CharArray) = containsAnyIn(other.toTypedArray())
fun CharArraySubject.containsAllIn(other: CharArray) = containsAllIn(other.toTypedArray())
fun CharArraySubject.containsNoneIn(other: CharArray) = containsNoneIn(other.toTypedArray())
fun CharArraySubject.containsExactly(other: CharArray) = containsExactly(other.toTypedArray())

fun ShortArraySubject.isEqualTo(expected: ShortArray) {
    if (!actualPrimitiveArray.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actualPrimitiveArray.toList())
            )
        )
    }
}

fun ShortArraySubject.isNotEqualTo(expected: ShortArray) {
    if (actualPrimitiveArray.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actualPrimitiveArray.toList())))
    }
}

fun ShortArraySubject.containsAnyIn(other: ShortArray) = containsAnyIn(other.toTypedArray())
fun ShortArraySubject.containsAllIn(other: ShortArray) = containsAllIn(other.toTypedArray())
fun ShortArraySubject.containsNoneIn(other: ShortArray) = containsNoneIn(other.toTypedArray())
fun ShortArraySubject.containsExactly(other: ShortArray) = containsExactly(other.toTypedArray())

fun IntArraySubject.isEqualTo(expected: IntArray) {
    if (!actualPrimitiveArray.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actualPrimitiveArray.toList())
            )
        )
    }
}

fun IntArraySubject.isNotEqualTo(expected: IntArray) {
    if (actualPrimitiveArray.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actualPrimitiveArray.toList())))
    }
}

fun IntArraySubject.containsAnyIn(other: IntArray) = containsAnyIn(other.toTypedArray())
fun IntArraySubject.containsAllIn(other: IntArray) = containsAllIn(other.toTypedArray())
fun IntArraySubject.containsNoneIn(other: IntArray) = containsNoneIn(other.toTypedArray())
fun IntArraySubject.containsExactly(other: IntArray) = containsExactly(other.toTypedArray())

fun LongArraySubject.isEqualTo(expected: LongArray) {
    if (!actualPrimitiveArray.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actualPrimitiveArray.toList())
            )
        )
    }
}

fun LongArraySubject.isNotEqualTo(expected: LongArray) {
    if (actualPrimitiveArray.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actualPrimitiveArray.toList())))
    }
}

fun LongArraySubject.containsAnyIn(other: LongArray) = containsAnyIn(other.toTypedArray())
fun LongArraySubject.containsAllIn(other: LongArray) = containsAllIn(other.toTypedArray())
fun LongArraySubject.containsNoneIn(other: LongArray) = containsNoneIn(other.toTypedArray())
fun LongArraySubject.containsExactly(other: LongArray) = containsExactly(other.toTypedArray())

fun FloatArraySubject.isEqualTo(expected: FloatArray) {
    if (!actualPrimitiveArray.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actualPrimitiveArray.toList())
            )
        )
    }
}

fun FloatArraySubject.isNotEqualTo(expected: FloatArray) {
    if (actualPrimitiveArray.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actualPrimitiveArray.toList())))
    }
}

fun FloatArraySubject.containsAnyIn(other: FloatArray) = containsAnyIn(other.toTypedArray())
fun FloatArraySubject.containsAllIn(other: FloatArray) = containsAllIn(other.toTypedArray())
fun FloatArraySubject.containsNoneIn(other: FloatArray) = containsNoneIn(other.toTypedArray())
fun FloatArraySubject.containsExactly(other: FloatArray) = containsExactly(other.toTypedArray())

fun DoubleArraySubject.isEqualTo(expected: DoubleArray) {
    if (!actualPrimitiveArray.contentEquals(expected)) {
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActualLists(expected.toList(), actualPrimitiveArray.toList())
            )
        )
    }
}

fun DoubleArraySubject.isNotEqualTo(expected: DoubleArray) {
    if (actualPrimitiveArray.contentEquals(expected)) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actualPrimitiveArray.toList())))
    }
}

fun DoubleArraySubject.containsAnyIn(other: DoubleArray) = containsAnyIn(other.toTypedArray())
fun DoubleArraySubject.containsAllIn(other: DoubleArray) = containsAllIn(other.toTypedArray())
fun DoubleArraySubject.containsNoneIn(other: DoubleArray) = containsNoneIn(other.toTypedArray())
fun DoubleArraySubject.containsExactly(other: DoubleArray) = containsExactly(other.toTypedArray())
