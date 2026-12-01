package com.varabyte.truthish.assertions

import com.varabyte.truthish.Correspondence
import com.varabyte.truthish.MismatchExplainer
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.StringifierContext
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.MapCorrespondenceSubject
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

/**
 * Like [PairedSubject.explainingMismatchesWith], but for a map, where entries are already paired by key.
 *
 * So if [explainer] is triggered, it is with two different values associated with the same key.
 *
 * For example:
 * ```
 * assertThat(mapOf("apple" to 1.dollars, "pear" to 2.dollars(75)))
 *     .explainingMismatchesWith { actual, expected -> "off by ${actual - expected}" }
 *     .containsExactly(mapOf("apple" to 1.dollars, "pear" to 2.dollars(50)))
 * ```
 *
 * could report:
 * ```
 * Mismatch: expected "pear" to $2.50
 *           but was  "pear" to $2.75
 *           → off by $0.25
 * ```
 */
fun <K, V> MapSubject<K, V>.explainingMismatchesWith(explainer: MismatchExplainer<V, V>) =
    PairedSubject(asserter.withExplainer { actual, expected -> explainer(actual.second, expected.second) })

/**
 * Register a [correspondence] for comparing this map's values more loosely against expected values.
 *
 * Meanwhile, its keys are still compared with direct equality.
 *
 * For example:
 * ```
 * assertThat(weightsInPounds)
 *     .comparingValuesUsing(Correspondence.within(0.5))
 *     .containsExactly(mapOf("patient1" to 135.0, "patient2" to 85.3))
 * ```
 * would allow the test to pass even if "patient1" mapped to `134.8` and "patient2" mapped to `85.0`.
 */
fun <K, V, E> MapSubject<K, V>.comparingValuesUsing(correspondence: Correspondence<V, E>) =
    MapCorrespondenceSubject(this, actualSnapshot, correspondence)

/**
 * Like [MapSubject.comparingValuesUsing], for a one-off correspondence written inline.
 *
 * ```
 * assertThat(wordsByLength)
 *     .comparingValuesUsing("has size") { words, size: Int -> words.size == size }
 *     .containsExactly(mapOf(3 to 2, 5 to 1))
 * ```
 *
 * @param description What an actual value does to the expected value it corresponds to, e.g. "has size".
 *   See [Correspondence] for how it's used.
 */
fun <K, V, E> MapSubject<K, V>.comparingValuesUsing(
    description: String,
    predicate: (actual: V, expected: E) -> Boolean,
) = comparingValuesUsing(Correspondence(description, predicate))

fun <K, V, E> MapCorrespondenceSubject<K, V, E>.containsAnyIn(other: Map<K, E>) = containsAnyIn(other.toKeyValuePairs())
fun <K, V, E> MapCorrespondenceSubject<K, V, E>.containsAllIn(other: Map<K, E>) = containsAllIn(other.toKeyValuePairs())
fun <K, V, E> MapCorrespondenceSubject<K, V, E>.containsNoneIn(other: Map<K, E>) =
    containsNoneIn(other.toKeyValuePairs())
fun <K, V, E> MapCorrespondenceSubject<K, V, E>.containsExactly(other: Map<K, E>) =
    containsExactly(other.toKeyValuePairs())

/**
 * Like [MapSubject.explainingMismatchesWith], for a map whose values are compared using a correspondence. So
 * [explainer] is called with the actual and expected values of the same key, which can have different types.
 */
fun <K, V, E> MapCorrespondenceSubject<K, V, E>.explainingMismatchesWith(explainer: MismatchExplainer<V, E>) =
    PairedSubject(asserter.withExplainer { actual, expected -> explainer(actual.second, expected.second) })

fun <K, V, E> PairedSubject<Pair<K, V>, Pair<K, E>>.containsAllIn(other: Map<K, E>) =
    containsAllIn(other.toKeyValuePairs())
fun <K, V, E> PairedSubject<Pair<K, V>, Pair<K, E>>.containsExactly(other: Map<K, E>) =
    containsExactly(other.toKeyValuePairs())
