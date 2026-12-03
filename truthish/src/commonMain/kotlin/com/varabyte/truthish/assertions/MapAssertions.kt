package com.varabyte.truthish.assertions

import com.varabyte.truthish.Correspondence
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.ConsecutiveOrderedAsserter
import com.varabyte.truthish.subjects.KeyedCorrespondenceSubject
import com.varabyte.truthish.subjects.KeepStartContext
import com.varabyte.truthish.subjects.MapSubject
import com.varabyte.truthish.subjects.OrderedAsserter
import com.varabyte.truthish.subjects.PairedSubject
import com.varabyte.truthish.subjects.toCenteredOnContext
import com.varabyte.truthish.subjects.toKeyValuePairs

/**
 * Asserts that the map equals [expected], using `==` (so the order of their entries doesn't matter).
 */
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

/**
 * Asserts that the map doesn't equal [expected], using `!=` (so the order of their entries doesn't matter).
 */
fun <K, V> MapSubject<K, V>.isNotEqualTo(expected: Map<K, V>) {
    if (actual == expected) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actual)))
    }
}

/**
 * Asserts that the map contains at least one of the entries in [other].
 */
fun <K, V> MapSubject<K, V>.containsAnyIn(other: Map<K, V>) = containsAnyIn(other.toKeyValuePairs())

/**
 * Asserts that the map contains every entry in [other], and possibly others too.
 *
 * If the map keeps its entries in order (as `mapOf` does), you can also check that they appear in the same order by
 * calling [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun <K, V> MapSubject<K, V>.containsAllIn(other: Map<K, V>) = containsAllIn(other.toKeyValuePairs())

/**
 * Asserts that the map contains none of the entries in [other].
 */
fun <K, V> MapSubject<K, V>.containsNoneIn(other: Map<K, V>) = containsNoneIn(other.toKeyValuePairs())

/**
 * Asserts that the map contains every entry in [other] and nothing else.
 *
 * If the map keeps its entries in order (as `mapOf` does), you can also check that they appear in the same order by
 * calling [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun <K, V> MapSubject<K, V>.containsExactly(other: Map<K, V>) = containsExactly(other.toKeyValuePairs())

/**
 * Asserts that at least one key in [other] is in the map, with a value that corresponds to its value in [other].
 *
 * @see Correspondence
 */
fun <K, V, E> KeyedCorrespondenceSubject<Map<K, V>, K, V, E>.containsAnyIn(other: Map<K, E>) =
    containsAnyIn(other.toKeyValuePairs())

/**
 * Asserts that every key in [other] is in the map, with a value that corresponds to its value in [other]. The map may
 * contain other entries too.
 *
 * If the map keeps its entries in order (as `mapOf` does), you can also check that they appear in the same order by
 * calling [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 *
 * @see Correspondence
 */
@IgnorableReturnValue
fun <K, V, E> KeyedCorrespondenceSubject<Map<K, V>, K, V, E>.containsAllIn(other: Map<K, E>) =
    containsAllIn(other.toKeyValuePairs())

/**
 * Asserts that no key in [other] is in the map with a value that corresponds to its value in [other].
 *
 * @see Correspondence
 */
fun <K, V, E> KeyedCorrespondenceSubject<Map<K, V>, K, V, E>.containsNoneIn(other: Map<K, E>) =
    containsNoneIn(other.toKeyValuePairs())

/**
 * Asserts that the map has exactly the keys in [other], each with a value that corresponds to its value in [other].
 *
 * If the map keeps its entries in order (as `mapOf` does), you can also check that they appear in the same order by
 * calling [inOrder][OrderedAsserter.inOrder] on the result.
 *
 * @see Correspondence
 */
@IgnorableReturnValue
fun <K, V, E> KeyedCorrespondenceSubject<Map<K, V>, K, V, E>.containsExactly(other: Map<K, E>) =
    containsExactly(other.toKeyValuePairs())

/**
 * Asserts that the map contains every entry in [other], and possibly others too.
 *
 * If the map keeps its entries in order (as `mapOf` does), you can also check that they appear in the same order by
 * calling [inOrder][ConsecutiveOrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun <K, V, E> PairedSubject<Map<K, V>, Pair<K, V>, Pair<K, E>>.containsAllIn(other: Map<K, E>) =
    containsAllIn(other.toKeyValuePairs())

/**
 * Asserts that the map contains every entry in [other] and nothing else.
 *
 * If the map keeps its entries in order (as `mapOf` does), you can also check that they appear in the same order by
 * calling [inOrder][OrderedAsserter.inOrder] on the result.
 */
@IgnorableReturnValue
fun <K, V, E> PairedSubject<Map<K, V>, Pair<K, V>, Pair<K, E>>.containsExactly(other: Map<K, E>) =
    containsExactly(other.toKeyValuePairs())
