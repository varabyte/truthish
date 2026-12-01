package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.StringifierContext
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.KeyedCorrespondenceSubject
import com.varabyte.truthish.subjects.KeepStartContext
import com.varabyte.truthish.subjects.MapSubject
import com.varabyte.truthish.subjects.PairedSubject
import com.varabyte.truthish.subjects.toCenteredOnContext
import com.varabyte.truthish.subjects.toKeyValuePairs
import com.varabyte.truthish.util.truncate.Anchor
import com.varabyte.truthish.util.truncate.Truncation

fun <K, V> MapSubject<K, V>.isEqualTo(expected: Map<K, V>) {
    if (actual != expected) {
        val expectedEntries = expected.toList()
        val actualEntries = actual.toList()
        val missing = expectedEntries - actualEntries.toSet()
        val extraneous = actualEntries - expectedEntries.toSet()
        // Each side centers on its own first entry that the other side lacks
        val firstMissingIndex = missing.firstOrNull()?.let { expectedEntries.indexOf(it) }
        val firstExtraneousIndex = extraneous.firstOrNull()?.let { actualEntries.indexOf(it) }
        // A key in both maps with different values is shown as a mismatch, not as extraneous or missing
        val extraneousByKey = extraneous.toMap()
        val mismatches = missing.filter { it.first in extraneousByKey }
            .map { expected -> (expected.first to extraneousByKey.getValue(expected.first)) to expected }
        val mismatchedKeys = mismatches.map { (_, expected) -> expected.first }.toSet()
        report(
            Report(
                Summaries.EXPECTED_EQUAL,
                DetailsFor.expectedActual(
                    expected,
                    actual,
                    expectedContext = firstMissingIndex.toCenteredOnContext(),
                    actualContext = firstExtraneousIndex.toCenteredOnContext(),
                ).apply {
                    // Shadow missing / extraneous collections, after removing mismatches (which are shown separately)
                    val missing = missing.filter { it.first !in mismatchedKeys }
                    val extraneous = extraneous.filter { it.first !in mismatchedKeys }
                    if (missing.isNotEmpty()) {
                        add(DetailsFor.MISSING to missing.toMap(), KeepStartContext)
                    }
                    if (extraneous.isNotEmpty()) {
                        add(DetailsFor.EXTRANEOUS to extraneous.toMap(), KeepStartContext)
                    }
                    addMismatches(mismatches)
                }
            )
        )
    }
}

fun <K, V> MapSubject<K, V>.isNotEqualTo(expected: Map<K, V>) {
    if (actual == expected) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actual)))
    }
}

fun <K, V> MapSubject<K, V>.containsKey(key: K) {
    if (!actual.containsKey(key)) {
        report(
            Report(
                Summaries.EXPECTED_COLLECTION_CONTAINS,
                DetailsFor.expectedActual("to contain key", key, actual.keys)
            )
        )
    }
}

fun <K, V> MapSubject<K, V>.containsValue(value: V) {
    if (!actual.containsValue(value)) {
        report(
            Report(
                Summaries.EXPECTED_COLLECTION_CONTAINS,
                DetailsFor.expectedActual(
                    "to contain value",
                    value,
                    actual.values,
                )
            )
        )
    }
}

fun <K, V> MapSubject<K, V>.doesNotContainKey(key: K) {
    if (actual.containsKey(key)) {
        val foundAtContext = StringifierContext(Truncation.Anchored(Anchor.CenteredOn(actual.keys.indexOf(key))))
        report(
            Report(
                Summaries.EXPECTED_COLLECTION_NOT_CONTAINS,
                DetailsFor.expectedActual(
                    "not to contain key",
                    key,
                    actual.keys,
                    actualContext = foundAtContext,
                )
            )
        )
    }
}

fun <K, V> MapSubject<K, V>.doesNotContainValue(value: V) {
    if (actual.containsValue(value)) {
        val foundAtContext = StringifierContext(
            Truncation.Anchored(Anchor.CenteredOn(actual.values.indexOf(value)))
        )
        report(
            Report(
                Summaries.EXPECTED_COLLECTION_NOT_CONTAINS,
                DetailsFor.expectedActual(
                    "not to contain value",
                    value,
                    actual.values,
                    actualContext = foundAtContext,
                )
            )
        )
    }
}

/**
 * Like `contains(key to value)`, except a report centers on [key] if it's present, so its actual value is shown.
 *
 * In other words, this method should be preferred over a raw `contains`.
 */
fun <K, V> MapSubject<K, V>.containsEntry(key: K, value: V) {
    if (actual.containsKey(key) && actual[key] == value) return
    val keyIndex = actual.keys.indexOf(key).takeIf { it >= 0 }
    report(
        Report(
            Summaries.EXPECTED_COLLECTION_CONTAINS,
            DetailsFor.expectedActual(
                "to contain",
                key to value,
                actual.toKeyValuePairs(),
                actualContext = keyIndex.toCenteredOnContext(),
            )
        )
    )
}

fun <K, V> MapSubject<K, V>.doesNotContainEntry(key: K, value: V) = doesNotContain(key to value)

fun <K, V> MapSubject<K, V>.containsAnyIn(other: Map<K, V>) = containsAnyIn(other.toKeyValuePairs())
fun <K, V> MapSubject<K, V>.containsAllIn(other: Map<K, V>) = containsAllIn(other.toKeyValuePairs())
fun <K, V> MapSubject<K, V>.containsNoneIn(other: Map<K, V>) = containsNoneIn(other.toKeyValuePairs())
fun <K, V> MapSubject<K, V>.containsExactly(other: Map<K, V>) = containsExactly(other.toKeyValuePairs())

fun <K, V, E> KeyedCorrespondenceSubject<K, V, E>.containsAnyIn(other: Map<K, E>) = containsAnyIn(other.toKeyValuePairs())
fun <K, V, E> KeyedCorrespondenceSubject<K, V, E>.containsAllIn(other: Map<K, E>) = containsAllIn(other.toKeyValuePairs())
fun <K, V, E> KeyedCorrespondenceSubject<K, V, E>.containsNoneIn(other: Map<K, E>) =
    containsNoneIn(other.toKeyValuePairs())
fun <K, V, E> KeyedCorrespondenceSubject<K, V, E>.containsExactly(other: Map<K, E>) =
    containsExactly(other.toKeyValuePairs())

fun <K, V, E> PairedSubject<Pair<K, V>, Pair<K, E>>.containsAllIn(other: Map<K, E>) =
    containsAllIn(other.toKeyValuePairs())
fun <K, V, E> PairedSubject<Pair<K, V>, Pair<K, E>>.containsExactly(other: Map<K, E>) =
    containsExactly(other.toKeyValuePairs())
