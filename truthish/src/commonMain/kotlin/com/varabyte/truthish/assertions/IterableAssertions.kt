package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.IterableSubject
import com.varabyte.truthish.subjects.Subject
import com.varabyte.truthish.subjects.expectedActualLists
import com.varabyte.truthish.subjects.expectedActualSets

/**
 * Like [Subject.isEqualTo], except two lists or two sets also list the elements each one lacks, and two long
 * lists are truncated around where they first differ.
 */
fun <T> IterableSubject<T>.isEqualTo(expected: Iterable<T>?) {
    val actual = actual
    if (actual == expected) return
    val details = when (expected) {
        is List<*> if actual is List<*> -> DetailsFor.expectedActualLists(expected, actual)
        is Set<*> if actual is Set<*> -> DetailsFor.expectedActualSets(expected, actual)
        // Use `snapshot` here, as in the else branch we could possibly be dealing with a one-shot sequence.
        else -> DetailsFor.expectedActual(expected, actualSnapshot.snapshot)
    }
    report(Report(Summaries.EXPECTED_EQUAL, details))
}
