package com.varabyte.truthish.assertions

import com.varabyte.truthish.Correspondence
import com.varabyte.truthish.MismatchExplainer
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.StringifierContext
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.KeyedCorrespondenceSubject
import com.varabyte.truthish.subjects.KeyedSubject
import com.varabyte.truthish.subjects.PairedSubject
import com.varabyte.truthish.subjects.toCenteredOnContext
import com.varabyte.truthish.util.truncate.Anchor
import com.varabyte.truthish.util.truncate.Truncation

private val <K> KeyedSubject<*, K, *>.keys: Set<K> get() = actualSnapshot.list.map { it.first }.toSet()
private val <V> KeyedSubject<*, *, V>.values: List<V> get() = actualSnapshot.list.map { it.second }

/**
 * Like [PairedSubject.explainingMismatchesWith], but for a keyed container such as a map, where entries are already
 * paired by key.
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
fun <C, K, V> KeyedSubject<C, K, V>.explainingMismatchesWith(
    explainer: MismatchExplainer<V, V>,
): PairedSubject<C, Pair<K, V>, Pair<K, V>> =
    PairedSubject(asserter.withExplainer { actual, expected -> explainer(actual.second, expected.second) })

/**
 * Register a [correspondence] for comparing this container's values more loosely against expected values.
 *
 * Meanwhile, its keys are still compared using direct equality.
 *
 * For example:
 * ```
 * assertThat(weightsInPounds)
 *     .comparingValuesUsing(Correspondence.within(0.5))
 *     .containsExactly(mapOf("patient1" to 135.0, "patient2" to 85.3))
 * ```
 * would allow the test to pass even if "patient1" mapped to `134.8` and "patient2" mapped to `85.0`.
 */
fun <C, K, V, E> KeyedSubject<C, K, V>.comparingValuesUsing(correspondence: Correspondence<V, E>) =
    KeyedCorrespondenceSubject(this, correspondence)

/**
 * Like [KeyedSubject.comparingValuesUsing], for a one-off correspondence written inline.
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
fun <C, K, V, E> KeyedSubject<C, K, V>.comparingValuesUsing(
    description: String,
    predicate: (actual: V, expected: E) -> Boolean,
) = comparingValuesUsing(Correspondence(description, predicate))

/**
 * Like [KeyedSubject.explainingMismatchesWith], for entries whose values are compared using a correspondence. So
 * [explainer] is called with the actual and expected values of the same key, which can have different types.
 */
fun <C, K, V, E> KeyedCorrespondenceSubject<C, K, V, E>.explainingMismatchesWith(
    explainer: MismatchExplainer<V, E>,
): PairedSubject<C, Pair<K, V>, Pair<K, E>> =
    PairedSubject(asserter.withExplainer { actual, expected -> explainer(actual.second, expected.second) })

/**
 * Asserts that [key] is one of the collection's keys.
 */
fun <K, V> KeyedSubject<*, K, V>.containsKey(key: K) {
    if (key !in keys) {
        report(
            Report(
                Summaries.EXPECTED_COLLECTION_CONTAINS,
                DetailsFor.expectedActual("to contain key", key, keys)
            )
        )
    }
}

/**
 * Asserts that [value] is one of the collection's values.
 */
fun <K, V> KeyedSubject<*, K, V>.containsValue(value: V) {
    if (value !in values) {
        report(
            Report(
                Summaries.EXPECTED_COLLECTION_CONTAINS,
                DetailsFor.expectedActual(
                    "to contain value",
                    value,
                    values,
                )
            )
        )
    }
}

/**
 * Asserts that [key] isn't one of the collection's keys.
 */
fun <K, V> KeyedSubject<*, K, V>.doesNotContainKey(key: K) {
    if (key in keys) {
        val foundAtContext = StringifierContext(Truncation.Anchored(Anchor.CenteredOn(keys.indexOf(key))))
        report(
            Report(
                Summaries.EXPECTED_COLLECTION_NOT_CONTAINS,
                DetailsFor.expectedActual(
                    "not to contain key",
                    key,
                    keys,
                    actualContext = foundAtContext,
                )
            )
        )
    }
}

/**
 * Asserts that [value] isn't one of the collection's values.
 */
fun <K, V> KeyedSubject<*, K, V>.doesNotContainValue(value: V) {
    if (value in values) {
        val foundAtContext = StringifierContext(
            Truncation.Anchored(Anchor.CenteredOn(values.indexOf(value)))
        )
        report(
            Report(
                Summaries.EXPECTED_COLLECTION_NOT_CONTAINS,
                DetailsFor.expectedActual(
                    "not to contain value",
                    value,
                    values,
                    actualContext = foundAtContext,
                )
            )
        )
    }
}

/**
 * Asserts that [key] is mapped to [value].
 *
 * Prefer this over `contains(key to value)`, because it can generate a more informative report if [key] is present with
 * a different value.
 */
fun <K, V> KeyedSubject<*, K, V>.containsEntry(key: K, value: V) {
    val entries = actualSnapshot.list
    if ((key to value) in entries) return
    val keyIndex = entries.indexOfFirst { it.first == key }.takeIf { it >= 0 }
    report(
        Report(
            Summaries.EXPECTED_COLLECTION_CONTAINS,
            DetailsFor.expectedActual(
                "to contain",
                key to value,
                actualSnapshot.snapshot,
                actualContext = keyIndex.toCenteredOnContext(),
            )
        )
    )
}

/**
 * Asserts that [key] isn't mapped to [value] (though it may be mapped to another value).
 */
fun <K, V> KeyedSubject<*, K, V>.doesNotContainEntry(key: K, value: V) = doesNotContain(key to value)
