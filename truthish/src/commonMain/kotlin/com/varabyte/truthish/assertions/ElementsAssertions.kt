package com.varabyte.truthish.assertions

import com.varabyte.truthish.Correspondence
import com.varabyte.truthish.PairingCorrespondence
import com.varabyte.truthish.failure.Details
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.StringifierContext
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.ElementsCorrespondenceSubject
import com.varabyte.truthish.subjects.ElementsSubject
import com.varabyte.truthish.subjects.KeepStartContext
import com.varabyte.truthish.subjects.PairedSubject
import com.varabyte.truthish.subjects.toCenteredOnContext
import com.varabyte.truthish.util.truncate.Anchor
import com.varabyte.truthish.util.truncate.Truncation

/**
 * Asserts that no two elements of the collection are equal.
 */
fun <T> ElementsSubject<*, T>.hasNoDuplicates() {
    val duplicates = actualSnapshot.list.groupingBy { it }.eachCount().filter { it.value > 1 }
    if (duplicates.isNotEmpty()) {
        // Show both copies of the first duplicate as an example. Others, if any, are still listed in full under
        // Duplicates.
        val seen = mutableSetOf<T>()
        // `add` returns false for an element that was already seen
        val repeatIndex = actualSnapshot.list.indexOfFirst { !seen.add(it) }
        val originalIndex = actualSnapshot.list.indexOf(actualSnapshot.list[repeatIndex])
        val firstDuplicateContext = StringifierContext(
            Truncation.Anchored(Anchor.CenteredOn(originalIndex), Anchor.CenteredOn(repeatIndex))
        )
        report(
            Report(
                Summaries.EXPECTED_COLLECTION_NO_DUPLICATES,
                Details().apply {
                    add(DetailsFor.VALUE to actualSnapshot.snapshot, firstDuplicateContext)
                    add(DetailsFor.DUPLICATES to duplicates.map { it.key }.toList(), KeepStartContext)
                }
            )
        )
    }
}

/**
 * Asserts that each element is less than or equal to the next one, according to [comparator].
 *
 * If the collection's elements are already [Comparable], it may be simpler to use the overload that takes no
 * comparator.
 *
 * @param strict If true, each element must be strictly less than the next one, so equal neighbors fail. In other
 *   words, a strictly ordered collection has no duplicates.
 */
fun <T> ElementsSubject<*, T>.isInOrder(comparator: Comparator<in T>, strict: Boolean = false) {
    val list = actualSnapshot.list
    val index = list.indices.drop(1).firstOrNull { i ->
        val comparison = comparator.compare(list[i - 1], list[i])
        if (strict) comparison >= 0 else comparison > 0
    } ?: return

    report(
        Report(
            if (strict) Summaries.EXPECTED_COLLECTION_STRICTLY_SORTED else Summaries.EXPECTED_COLLECTION_SORTED,
            Details().apply {
                add(DetailsFor.VALUE to actualSnapshot.snapshot, (index - 1).toCenteredOnContext())
                add(DetailsFor.OUT_OF_ORDER to listOf(list[index - 1], list[index]))
            }
        )
    )
}

/**
 * Asserts that each element is less than or equal to the next one.
 *
 * @param strict If true, each element must be strictly less than the next one, so equal neighbors fail. In other
 *   words, a strictly ordered collection has no duplicates.
 */
fun <T : Comparable<T>> ElementsSubject<*, T>.isInOrder(strict: Boolean = false) = isInOrder(naturalOrder(), strict)

/**
 * Register a [correspondence] which allows transforming this collection's elements before comparing them.
 *
 * For example:
 * ```
 * assertThat(errors)
 *     .comparingElementsUsing(Correspondence.contains)
 *     .containsExactly("unresolved", "cannot be reassigned")
 * ```
 */
fun <C, T, E> ElementsSubject<C, T>.comparingElementsUsing(correspondence: Correspondence<T, E>) =
    ElementsCorrespondenceSubject(this, correspondence)

/**
 * Like [ElementsSubject.comparingElementsUsing], for a one-off correspondence written inline.
 *
 * ```
 * assertThat(words)
 *     .comparingElementsUsing("has length") { word, length: Int -> word.length == length }
 *     .containsExactly(3, 5)
 * ```
 *
 * @param description What an actual element does to the expected element it corresponds to, e.g. "has length".
 *   See [Correspondence] for how it's used.
 */
fun <C, T, E> ElementsSubject<C, T>.comparingElementsUsing(
    description: String,
    predicate: (actual: T, expected: E) -> Boolean,
) = comparingElementsUsing(Correspondence(description, predicate))

/**
 * Like [ElementsSubject.comparingElementsUsing] with a plain [Correspondence], but for a [correspondence] with pairing
 * information already bundled in.
 *
 * This lets users avoid needing to specify the pairing and explaining logic in the assertion chain.
 *
 * ```
 * // With a PairingCorrespondence
 * assertThat(warnings)
 *     .comparingElementsUsing(pairingCorrespondence)
 *     .containsExactly(expectedFragments)
 *
 * // With a plain Correspondence
 * assertThat(warnings)
 *     .comparingElementsUsing(correspondence)
 *     .pairingMismatchesWhen { warning, fragments -> ... }
 *     .explainingMismatchesWith { warning, fragments -> ... }
 *     .containsExactly(expectedFragments)
 * ```
 *
 * To replace its explainer for one assertion, call [PairedSubject.explainingMismatchesWith] on the result.
 *
 * @see PairingCorrespondence
 */
fun <C, A, E> ElementsSubject<C, A>.comparingElementsUsing(
    correspondence: PairingCorrespondence<A, E>,
): PairedSubject<C, A, E> {
    val paired = comparingElementsUsing(correspondence.correspondence).pairingMismatchesWhen(correspondence.pairer)
    return correspondence.explainer?.let { paired.explainingMismatchesWith(it) } ?: paired
}

/**
 * Pair each mismatched element with the expected element it was meant to be, so a failure shows them side by side in
 * a Mismatch row.
 *
 * For example:
 * ```
 * assertThat(users)
 *     .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
 *     .containsExactly(expectedUsers)
 * ```
 *
 * could report, after pairing a `User` class by its `id` field:
 * ```
 * Mismatch: • expected User(id=2, name=Bob, age=40)
 *             but was  User(id=2, name=Bob, age=41)
 *           • expected User(id=5, name=Eve, age=20)
 *                      User(id=5, name=Eva, age=21)
 *             but was  User(id=5, name=Eve, age=22)
 *                      User(id=5, name=Eva, age=23)
 * ```
 *
 * Only missing expected elements and actual elements that matched nothing are paired, so [predicate] never sees an
 * element that matched. Ideally, [predicate] links each element with exactly one other. If it links several, they're
 * all shown together.
 */
fun <C, T> ElementsSubject<C, T>.pairingMismatchesWhen(predicate: (actual: T, expected: T) -> Boolean) =
    PairedSubject<C, T, T>(asserter.withPairing(predicate))

/**
 * A convenience method for [pairingMismatchesWhen], when [key] is the same for both expected and actual values.
 *
 * For example:
 * ```
 * pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
 * ```
 *
 * can be simplified to:
 * ```
 * pairingMismatchesBy { it.id }
 * ```
 *
 * Elements whose key is `null` are never paired.
 */
fun <C, T> ElementsSubject<C, T>.pairingMismatchesBy(key: (T) -> Any?) =
    pairingMismatchesWhen { actual, expected -> key(actual)?.let { it == key(expected) } ?: false }

/**
 * Like [ElementsSubject.pairingMismatchesWhen][com.varabyte.truthish.assertions.pairingMismatchesWhen], for elements
 * compared using a correspondence, where actual and expected elements can have different types.
 *
 * For example, pairing each warning with the fragments it was meant to contain:
 * ```
 * assertThat(warnings)
 *     .comparingElementsUsing("contains every string in") { warning, fragments: List<String> ->
 *         fragments.all { it in warning }
 *     }
 *     .pairingMismatchesWhen { warning, fragments -> fragments.any { it in warning } }
 *     .containsExactly(expectedFragments)
 * ```
 */
fun <C, A, E> ElementsCorrespondenceSubject<C, A, E>.pairingMismatchesWhen(
    predicate: (actual: A, expected: E) -> Boolean,
) = PairedSubject<C, A, E>(asserter.withPairing(predicate))
