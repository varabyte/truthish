package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.SequenceSubject
import com.varabyte.truthish.subjects.Subject
import com.varabyte.truthish.subjects.expectedActualLists

/**
 * Like [Subject.isEqualTo], except two sequences are equal when they hold equal elements in the same order.
 *
 * Kotlin's own `==` only treats a sequence as equal to itself.
 */
fun <T> SequenceSubject<T>.isEqualTo(expected: Sequence<T>) {
    val expectedList = expected.toList()
    if (actualSnapshot.list != expectedList) {
        report(Report(Summaries.EXPECTED_EQUAL, DetailsFor.expectedActualLists(expectedList, actualSnapshot.list)))
    }
}

/**
 * Like [Subject.isNotEqualTo], except two sequences are equal when they hold equal elements in the same order.
 */
fun <T> SequenceSubject<T>.isNotEqualTo(expected: Sequence<T>) {
    if (actualSnapshot.list == expected.toList()) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actualSnapshot.list)))
    }
}
