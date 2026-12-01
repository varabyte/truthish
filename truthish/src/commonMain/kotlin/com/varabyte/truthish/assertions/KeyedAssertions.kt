package com.varabyte.truthish.assertions

import com.varabyte.truthish.Correspondence
import com.varabyte.truthish.MismatchExplainer
import com.varabyte.truthish.subjects.KeyedCorrespondenceSubject
import com.varabyte.truthish.subjects.KeyedSubject
import com.varabyte.truthish.subjects.PairedSubject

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
fun <K, V> KeyedSubject<*, K, V>.explainingMismatchesWith(explainer: MismatchExplainer<V, V>) =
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
fun <K, V, E> KeyedSubject<*, K, V>.comparingValuesUsing(correspondence: Correspondence<V, E>) =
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
fun <K, V, E> KeyedSubject<*, K, V>.comparingValuesUsing(
    description: String,
    predicate: (actual: V, expected: E) -> Boolean,
) = comparingValuesUsing(Correspondence(description, predicate))

/**
 * Like [KeyedSubject.explainingMismatchesWith], for entries whose values are compared using a correspondence. So
 * [explainer] is called with the actual and expected values of the same key, which can have different types.
 */
fun <K, V, E> KeyedCorrespondenceSubject<K, V, E>.explainingMismatchesWith(explainer: MismatchExplainer<V, E>) =
    PairedSubject(asserter.withExplainer { actual, expected -> explainer(actual.second, expected.second) })
