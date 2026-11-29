package com.varabyte.truthish.assertions

import com.varabyte.truthish.Correspondence
import com.varabyte.truthish.failure.Details
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.StringifierContext
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.ConsecutiveOrderedAsserter
import com.varabyte.truthish.subjects.CorrespondenceSubject
import com.varabyte.truthish.subjects.IterableSubject
import com.varabyte.truthish.subjects.KeepStartContext
import com.varabyte.truthish.subjects.OrderedAsserter
import com.varabyte.truthish.subjects.PairedSubject
import com.varabyte.truthish.subjects.Subject
import com.varabyte.truthish.subjects.expectedActualLists
import com.varabyte.truthish.subjects.expectedActualSets
import com.varabyte.truthish.subjects.toCenteredOnContext
import com.varabyte.truthish.util.truncate.Anchor
import com.varabyte.truthish.util.truncate.Truncation
import kotlin.jvm.JvmName

// Each `@JvmName` on an `Array` overload avoids a clash on the JVM with the `vararg` overload, which also compiles
// to an array parameter. This is required for technical reasons but Kotlin users won't otherwise be affected by it.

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

fun <T> IterableSubject<T>.isEmpty() {
    if (actualSnapshot.list.isNotEmpty()) {
        report(Report(Summaries.EXPECTED_COLLECTION_EMPTY, DetailsFor.actual(actualSnapshot.snapshot)))
    }
}

fun <T> IterableSubject<T>.isNotEmpty() {
    if (actualSnapshot.list.isEmpty()) {
        report(Report(Summaries.EXPECTED_COLLECTION_NOT_EMPTY))
    }
}

fun <T> IterableSubject<T>.hasSize(size: Int) {
    val actualSize = actualSnapshot.list.count()
    if (actualSize != size) {
        report(
            Report(
                Summaries.EXPECTED_COLLECTION_SIZE,
                DetailsFor.expectedActual(size, actualSize).apply { add(DetailsFor.VALUE to actualSnapshot.snapshot) }
            )
        )
    }
}

fun <T> IterableSubject<T>.contains(element: T) = asserter.contains(element)

fun <T> IterableSubject<T>.doesNotContain(element: T) = asserter.doesNotContain(element)

fun <T> IterableSubject<T>.hasNoDuplicates() {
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

fun <T> IterableSubject<T>.containsAnyIn(other: Iterable<T>) = asserter.containsAnyIn(other)

fun <T> IterableSubject<T>.containsAnyIn(vararg elements: T) = containsAnyIn(elements.asIterable())

@JvmName("containsAnyInArray")
fun <T> IterableSubject<T>.containsAnyIn(other: Array<T>) = containsAnyIn(*other)

fun <T> IterableSubject<T>.containsAllIn(other: Iterable<T>): ConsecutiveOrderedAsserter =
    asserter.containsAllIn(other)

fun <T> IterableSubject<T>.containsAllIn(vararg elements: T) = containsAllIn(elements.asIterable())

@JvmName("containsAllInArray")
fun <T> IterableSubject<T>.containsAllIn(other: Array<T>) = containsAllIn(*other)

fun <T> IterableSubject<T>.containsNoneIn(other: Iterable<T>) = asserter.containsNoneIn(other)

fun <T> IterableSubject<T>.containsNoneIn(vararg elements: T) = containsNoneIn(elements.asIterable())

@JvmName("containsNoneInArray")
fun <T> IterableSubject<T>.containsNoneIn(other: Array<T>) = containsNoneIn(*other)

fun <T> IterableSubject<T>.containsExactly(other: Iterable<T>): OrderedAsserter =
    asserter.containsExactly(other)

fun <T> IterableSubject<T>.containsExactly(vararg elements: T) = containsExactly(elements.asIterable())

@JvmName("containsExactlyArray")
fun <T> IterableSubject<T>.containsExactly(other: Array<T>) = containsExactly(*other)

/**
 * Checks that each element is less than or equal to the next one, according to [comparator].
 *
 * For elements that are [Comparable], see also the overload that takes no comparator.
 *
 * @param strict If true, each element must be strictly less than the next one, so equal neighbors fail. In other
 *   words, a strictly ordered collection has no duplicates.
 */
fun <T> IterableSubject<T>.isInOrder(comparator: Comparator<in T>, strict: Boolean = false) {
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
 * Checks that each element is less than or equal to the next one.
 *
 * @param strict If true, each element must be strictly less than the next one, so equal neighbors fail. In other
 *   words, a strictly ordered collection has no duplicates.
 */
fun <T : Comparable<T>> IterableSubject<T>.isInOrder(strict: Boolean = false) = isInOrder(naturalOrder(), strict)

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
fun <T, E> IterableSubject<T>.comparingElementsUsing(correspondence: Correspondence<T, E>) =
    CorrespondenceSubject(this, actualSnapshot, correspondence)

/**
 * Like [IterableSubject.comparingElementsUsing], for a one-off correspondence written inline.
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
fun <T, E> IterableSubject<T>.comparingElementsUsing(
    description: String,
    predicate: (actual: T, expected: E) -> Boolean,
) = comparingElementsUsing(Correspondence(description, predicate))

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
fun <T> IterableSubject<T>.pairingMismatchesWhen(predicate: (actual: T, expected: T) -> Boolean) =
    PairedSubject(asserter.withPairing(predicate))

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
fun <T> IterableSubject<T>.pairingMismatchesBy(key: (T) -> Any?) =
    pairingMismatchesWhen { actual, expected -> key(actual)?.let { it == key(expected) } ?: false }
