package com.varabyte.truthish.subjects

import com.varabyte.truthish.failure.Details
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.StringifierContext
import com.varabyte.truthish.failure.Truncators
import com.varabyte.truthish.util.truncate.Anchor
import com.varabyte.truthish.util.truncate.Truncation
import com.varabyte.truthish.util.truncate.Truncator

internal val KeepStartContext = StringifierContext(Truncation.Anchored(Anchor.CenteredOn(0)))

/**
 * A subject for an iterable, which it reads only once, since some can't be read twice (e.g. a sequence).
 *
 * @param pairing How mismatched elements are paired by default, if at all. See [ContainmentAsserter].
 */
open class IterableSubject<T> internal constructor(
    actual: Iterable<T>,
    pairing: ((actual: T, expected: T) -> Boolean)?,
) : Subject<Iterable<T>>(actual) {
    constructor(actual: Iterable<T>) : this(actual, pairing = null)

    internal val actualSnapshot = IterableSnapshot(actual)

    internal val asserter = ContainmentAsserter<T, T>(
        this,
        actualSnapshot,
        ElementComparison.Equality,
        pairer = pairing?.let { ContainmentAsserter.MismatchPairer(it) },
    )
}

/**
 * Details for two unequal lists, both truncated around where they first differ, plus the elements each one lacks.
 */
internal fun DetailsFor.expectedActualLists(expected: List<*>, actual: List<*>): Details {
    val context = expected.createSharedContext(actual, Truncators.forCollections)
    return expectedActual(expected, actual, expectedContext = context, actualContext = context)
        .apply { addElementDifferences(expected, actual) }
}

/** Details for two unequal sets, plus the elements each one lacks. */
internal fun DetailsFor.expectedActualSets(expected: Set<*>, actual: Set<*>): Details {
    return expectedActual(expected, actual).apply { addElementDifferences(expected, actual) }
}

/**
 * A copy of an iterable, read only once, since some can't be read twice (e.g. a sequence).
 *
 * The copy also guards against the original changing before a deferred report renders it.
 */
internal class IterableSnapshot<T>(iterable: Iterable<T>) {
    /**
     * The original iterable itself, kept around for equality checks.
     *
     * For example, a range equals another range with the same bounds, but not a list with the same elements.
     */
    val original = iterable

    /** The copy to show in reports. A set stays a set, so it renders as `{ … }`. */
    val snapshot: Iterable<T>

    /** The same elements, in the same order, exposed as a list, useful for checking assertions. */
    val list: List<T>

    init {
        if (iterable is Set<T>) {
            snapshot = iterable.toSet()
            list = snapshot.toList()
        } else {
            list = iterable.toList()
            snapshot = list
        }
    }
}

/**
 * A context for this list and [other], two lists (or, for strings, character lists) being compared, that truncates both
 * around where they first differ, with their shown elements lined up.
 */
internal fun List<*>.createSharedContext(other: List<*>, truncator: Truncator): StringifierContext {
    val shorterSize = minOf(size, other.size)
    val firstDifference = (0 until shorterSize).firstOrNull { this[it] != other[it] }
        ?: shorterSize.takeIf { size != other.size }
        ?: return StringifierContext.Default

    val anchor = when {
        // A list that fits is never truncated, so the other list starts where it does, to line up
        shorterSize <= truncator.maxElements -> Anchor.CenteredOn(0)
        // One list starts with the other, so show where the shorter one ends
        firstDifference == shorterSize -> Anchor.EndingAt(firstDifference)
        else -> Anchor.CenteredOn(firstDifference, listSizeOverride = maxOf(size, other.size))
    }
    return StringifierContext(Truncation.Anchored(anchor))
}

// Centers a long list on this int value (which should be an index), or keeps both ends if there's nothing to center on
internal fun Int?.toCenteredOnContext(): StringifierContext {
    val index = this ?: return StringifierContext.Default
    return StringifierContext(Truncation.Anchored(Anchor.CenteredOn(index)))
}

/** The elements of this iterable that [other] lacks, considering duplicates, so `[a, a, b]` minus `[a]` is `[a, b]`. */
private fun Iterable<*>.minusEach(other: Iterable<*>): List<*> {
    val counts = other.groupingBy { it }.eachCount().toMutableMap()
    return filter { element ->
        val count = counts[element] ?: 0
        if (count > 0) counts[element] = count - 1
        count == 0
    }
}

/**
 * Adds the elements [expected] has that [actual] lacks and vice versa, since truncating the two values can hide every
 * difference but the first. If neither lacks anything, they must differ in order, so a note says so instead.
 */
private fun Details.addElementDifferences(expected: Iterable<*>, actual: Iterable<*>) {
    val missing = expected.minusEach(actual)
    val extraneous = actual.minusEach(expected)
    if (missing.isEmpty() && extraneous.isEmpty()) {
        addNote("same elements, in a different order")
        return
    }
    if (missing.isNotEmpty()) add(DetailsFor.MISSING to missing, KeepStartContext)
    if (extraneous.isNotEmpty()) add(DetailsFor.EXTRANEOUS to extraneous, KeepStartContext)
}

/**
 * Lets an assertion that passed also check that elements appear in the expected order, via [inOrder].
 */
class OrderedAsserter internal constructor(private val checkInOrder: () -> Unit) {
    fun inOrder() = checkInOrder()
}

/**
 * Lets an assertion that passed also check that the expected elements appear in order, via [inOrder], optionally with
 * a strict consecutive requirement.
 */
class ConsecutiveOrderedAsserter internal constructor(private val checkInOrder: (consecutive: Boolean) -> Unit) {
    /**
     * @param consecutive If true, the elements must also appear next to each other, with nothing in between.
     */
    fun inOrder(consecutive: Boolean = false) = checkInOrder(consecutive)
}
