package com.varabyte.truthish.subjects

import com.varabyte.truthish.MismatchExplainer
import com.varabyte.truthish.failure.AnyStringifier
import com.varabyte.truthish.failure.Details
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Reportable
import com.varabyte.truthish.failure.StringifierContext
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.failure.Truncators
import com.varabyte.truthish.failure.ValueStringifier
import com.varabyte.truthish.failure.findSimpleName
import com.varabyte.truthish.failure.joinAsBlocks
import com.varabyte.truthish.failure.withHangingIndent
import com.varabyte.truthish.invokeSafely
import com.varabyte.truthish.util.truncate.Anchor
import com.varabyte.truthish.util.truncate.Truncation

/**
 * Elements, by index, sorted into groups that start out separate and can be merged, using the standard "union-find"
 * algorithm.
 */
private class Groups(size: Int) {
    // Each element points at another element of its group, until reaching the group's representative, which points at
    // itself
    private val parent = IntArray(size) { it }

    /** Returns the representative of [i]'s group, which is the same for every element in it. */
    fun findGroup(i: Int): Int {
        var group = i
        while (parent[group] != group) group = parent[group]
        return group
    }

    /** Merges the groups of [i] and [j] into one. */
    fun merge(i: Int, j: Int) {
        parent[findGroup(i)] = findGroup(j)
    }
}

/** How actual elements are compared with expected ones. */
internal sealed interface ElementComparison<in A, in E> {
    fun matches(actual: A, expected: E): Boolean

    object Equality : ElementComparison<Any?, Any?> {
        override fun matches(actual: Any?, expected: Any?) = actual == expected
    }

    class Using<in A, in E>(private val predicate: (actual: A, expected: E) -> Boolean) : ElementComparison<A, E> {
        override fun matches(actual: A, expected: E) = predicate(actual, expected)
    }
}

/**
 * The result of pairing up elements from a failed report that are mismatches, along with values that couldn't be
 * paired (missing expected elements and extraneous actual ones).
 *
 * @property mismatches In the order of their first expected element.
 * @property extraneous The extraneous leftovers that weren't paired.
 * @property missing The missing leftovers that weren't paired.
 * @property predicateFailures Each distinct exception the pairing predicate threw, with the first pair it threw for.
 */
private class PairingResult<A, E>(
    val mismatches: List<Mismatch<A, E>>,
    val extraneous: Leftovers,
    val missing: Leftovers,
    val predicateFailures: List<PredicateFailure<A, E>>,
) {
    /**
     * Missing elements and extraneous elements that were paired explicitly via a user-specified predicate.
     *
     * If each list only has a single element, that is a clean pair. More represents an ambiguous pairing.
     */
    class Mismatch<A, E>(val expected: List<E>, val actual: List<A>) {
        val isAmbiguous get() = expected.size > 1 || actual.size > 1
    }

    /** An exception the pairing predicate threw, and the pair it was evaluating. */
    class PredicateFailure<A, E>(val actual: A, val expected: E, val exception: Exception)

    companion object {
        /**
         * Pairs the certain leftovers only, since elements in a "Possibly" row may not be leftovers at all. Choices are
         * passed through untouched.
         *
         * @param extraneous The extraneous leftovers of [actual].
         * @param missing The missing leftovers of [expected].
         */
        fun <A, E> create(
            actual: List<A>,
            expected: List<E>,
            extraneous: Leftovers,
            missing: Leftovers,
            pairing: (actual: A, expected: E) -> Boolean,
        ): PairingResult<A, E> {
            val extraneousIndices = extraneous.certainIndices
            val missingIndices = missing.certainIndices

            // In this method, we will be linking missing elements with extraneous ones.
            // Every link joins a missing element with an extraneous one, so missing elements are in the same group
            // when they link to the same extraneous element (directly or through others).
            val groups = Groups(missingIndices.size)

            val predicateFailures = mutableListOf<PredicateFailure<A, E>>()
            fun isLinked(a: A, e: E) = try {
                pairing(a, e)
            } catch (ex: Exception) {
                predicateFailures.add(PredicateFailure(a, e, ex))
                false
            }

            val isMissingLinked = BooleanArray(missingIndices.size)
            // For each extraneous element, a missing element it's linked to, whose group it joins, or null if none
            val linkedMissing = extraneousIndices.map { a ->
                val links = missingIndices.indices.filter { m -> isLinked(actual[a], expected[missingIndices[m]]) }
                links.forEach { m ->
                    isMissingLinked[m] = true
                    groups.merge(m, links.first())
                }
                links.firstOrNull()
            }

            val extraneousByGroup = extraneousIndices.indices
                .filter { linkedMissing[it] != null }
                .groupBy { groups.findGroup(linkedMissing[it]!!) }
            // `groupBy` keeps groups in the order of their first missing element
            val mismatches = missingIndices.indices
                .filter { isMissingLinked[it] }
                .groupBy { groups.findGroup(it) }
                .map { (group, ms) ->
                    Mismatch(
                        ms.map { expected[missingIndices[it]] },
                        extraneousByGroup.getValue(group).map { actual[extraneousIndices[it]] },
                    )
                }
            return PairingResult(
                mismatches,
                extraneous = Leftovers(
                    extraneousIndices.filterIndexed { x, _ -> linkedMissing[x] == null },
                    extraneous.choices,
                ),
                missing = Leftovers(missingIndices.filterIndexed { m, _ -> !isMissingLinked[m] }, missing.choices),
                // One bad element can make the predicate throw for every pair it's in, so show each failure once
                predicateFailures = predicateFailures.distinctBy { it.exception::class to it.exception.message },
            )
        }
    }
}

/**
 * Renders this mismatch as lines of expected and actual elements, e.g.
 *
 * ```
 * expected User(id=4, name=Diana, age=50)
 *          User(id=4, name=Dee, age=51)
 * but was  User(id=4, name=Diana, age=52)
 * ```
 *
 * followed, for a clean pair, by [explainer]'s explanation, if any, e.g. `→ age is off by 2`.
 */
private fun <A, E> PairingResult.Mismatch<A, E>.render(explainer: MismatchExplainer<A, E>?): String {
    fun List<*>.renderUnder(label: String) =
        joinToString("\n") { ValueStringifier.createFor(it).render() }.withHangingIndent(label)

    val explanation = explainer?.takeUnless { isAmbiguous }?.invokeSafely(actual.single(), expected.single())
    return listOfNotNull(
        expected.renderUnder("expected "),
        actual.renderUnder("but was  "),
        explanation?.withHangingIndent("→ "),
    ).joinToString("\n")
}

/**
 * Adds a Mismatch row for [mismatches], if there are any.
 *
 * If there are many mismatches, the results are cut short, ending with e.g. `… (19 more mismatches)`.
 */
private fun <A, E> Details.addMismatchRow(
    mismatches: List<PairingResult.Mismatch<A, E>>,
    explainer: MismatchExplainer<A, E>?,
) {
    if (mismatches.isEmpty()) return
    val maxShown = Truncators.forCollections.maxElements
    val rendered = mismatches.take(maxShown).map { it.render(explainer) }.joinAsBlocks()
    val hiddenCount = mismatches.size - maxShown
    val row = buildString {
        append(rendered)
        if (hiddenCount > 0) {
            append("\n… ($hiddenCount more ${if (hiddenCount == 1) "mismatch" else "mismatches"})")
        }
    }
    add(DetailsFor.MISMATCH to AnyStringifier(row))
}

/**
 * Adds a Mismatch row for [pairs] of an actual value and the expected value it was meant to be, as
 * `actual to expected`, for checks that pair values themselves instead of going through [ContainmentAsserter].
 */
internal fun <A, E> Details.addMismatchRow(pairs: List<Pair<A, E>>) {
    addMismatchRow(pairs.map { (a, e) -> PairingResult.Mismatch(listOf(e), listOf(a)) }, explainer = null)
}

/**
 * Renders these failures, each with the pair it was evaluating, e.g.
 *
 * ```
 * the pairing predicate threw when evaluating these pairs:
 * IllegalArgumentException → no email
 *   actual   User(id=2, name=Bob, email=null)
 *   expected User(id=1, name=Annie, email=ANN@a.com)
 * ```
 */
private fun List<PairingResult.PredicateFailure<*, *>>.render(): String {
    val lines = mutableListOf("the pairing predicate threw when evaluating these pairs:")
    forEach { failure ->
        val name = failure.exception::class.findSimpleName() ?: "Exception"
        lines.add(name + failure.exception.message?.let { " → $it" }.orEmpty())
        lines.add("  actual   " + ValueStringifier.createFor(failure.actual).render())
        lines.add("  expected " + ValueStringifier.createFor(failure.expected).render())
    }
    return lines.joinToString("\n")
}

/**
 * Checks for which elements a collection contains, shared by subjects that make these assertions so they all check and
 * report failures the same way.
 *
 * Failures are reported through [parent], so its message, name and failure strategy (e.g. inside `assertAll`) apply.
 *
 * @param interceptDetails Called with each failure's details before they're reported, e.g. to add a line.
 * @param pairer Links missing elements with the unmatched actual elements they were probably meant to be, so reports
 *   show them together in a Mismatch row.
 */
@Suppress("NAME_SHADOWING")
internal class ContainmentAsserter<A, E>(
    private val parent: Reportable,
    private val actual: IterableSnapshot<A>,
    private val comparison: ElementComparison<A, E>,
    private val interceptDetails: (Details) -> Unit = {},
    private val pairer: MismatchPairer<A, E>? = null,
) {
    /**
     * How mismatched elements are paired. See [PairingResult].
     *
     * @property explainer Explains each mismatch that [predicate] pairs cleanly, i.e. one missing element with one
     *   actual element.
     */
    class MismatchPairer<A, E>(
        val predicate: (actual: A, expected: E) -> Boolean,
        val explainer: MismatchExplainer<A, E>? = null,
    )

    /** A copy of this asserter that pairs mismatched elements using [predicate]. */
    fun withPairing(predicate: (actual: A, expected: E) -> Boolean) =
        ContainmentAsserter(parent, actual, comparison, interceptDetails, MismatchPairer(predicate))

    /** A copy of this asserter that explains paired mismatches using [explainer]. Requires a pairing. */
    fun withExplainer(explainer: MismatchExplainer<A, E>): ContainmentAsserter<A, E> {
        val pairer = MismatchPairer(checkNotNull(pairer).predicate, explainer)
        return ContainmentAsserter(parent, actual, comparison, interceptDetails, pairer)
    }

    fun contains(expected: E) {
        if (actual.list.none { comparison.matches(it, expected) }) {
            report(
                Summaries.EXPECTED_COLLECTION_CONTAINS,
                DetailsFor.expectedActual(
                    "to contain",
                    expected,
                    actual.snapshot,
                ).apply {
                    // Nothing matched, so any element may be the one that was meant
                    val pairingResult = pairer?.let {
                        PairingResult.create(
                            actual.list,
                            listOf(expected),
                            extraneous = Leftovers(actual.list.indices.toList(), choices = emptyList()),
                            missing = Leftovers(listOf(0), choices = emptyList()),
                            it.predicate,
                        )
                    }
                    addMismatches(pairingResult)
                }
            )
        }
    }

    fun doesNotContain(expected: E) {
        val foundIndex = actual.list.indexOfFirst { comparison.matches(it, expected) }
        if (foundIndex >= 0) {
            report(
                Summaries.EXPECTED_COLLECTION_NOT_CONTAINS,
                DetailsFor.expectedActual(
                    "not to contain",
                    expected,
                    actual.snapshot,
                    actualContext = foundIndex.toCenteredOnContext(),
                )
            )
        }
    }

    fun containsAnyIn(other: Iterable<E>) {
        val other = IterableSnapshot(other)
        if (actual.list.none { a -> other.list.any { e -> comparison.matches(a, e) } }) {
            report(
                Summaries.EXPECTED_COLLECTION_CONTAINS,
                DetailsFor.expectedActual("at least one element from", other.snapshot, actual.snapshot)
            )
        }
    }

    fun containsAllIn(other: Iterable<E>): ConsecutiveOrderedAsserter {
        val other = IterableSnapshot(other)

        val matching = MatchingResult.create(actual.list, other.list, comparison)
        val missing = matching.missing
        if (missing.isNotEmpty()) {
            report(
                Summaries.EXPECTED_COLLECTION_CONTAINS,
                DetailsFor.expectedActual(
                    "all elements from",
                    other.snapshot,
                    actual.snapshot,
                    expectedContext = other.list.anchorOnCopiesOf(missing.firstIndex),
                ).apply {
                    // Extra elements are allowed, but they may still be what a missing element was meant to be
                    val pairingResult = pairer?.let {
                        PairingResult.create(actual.list, other.list, matching.extraneous, missing, it.predicate)
                    }
                    val missing = pairingResult?.missing ?: missing
                    addLeftovers(DetailsFor.MISSING, DetailsFor.POSSIBLY_MISSING, missing, other.list)
                    addMismatches(pairingResult)
                }
            )
            return skipInOrderConsecutiveCheck()
        }
        return ConsecutiveOrderedAsserter { consecutive ->
            if (consecutive) checkConsecutive(other) else createInOrderCheck(other)()
        }
    }

    fun containsNoneIn(other: Iterable<E>) {
        val other = IterableSnapshot(other)

        val unexpectedIndices = actual.list.indices.filter { i ->
            other.list.any { e -> comparison.matches(actual.list[i], e) }
        }
        if (unexpectedIndices.isNotEmpty()) {
            val firstUnexpectedIndex = unexpectedIndices.first()
            val firstUnexpected = actual.list[firstUnexpectedIndex]
            report(
                Summaries.EXPECTED_COLLECTION_NOT_CONTAINS,
                DetailsFor.expectedActual(
                    "no elements from",
                    other.snapshot,
                    actual.snapshot,
                    expectedContext = other.list
                        .indexOfFirst { comparison.matches(firstUnexpected, it) }
                        .toCenteredOnContext(),
                    actualContext = firstUnexpectedIndex.toCenteredOnContext(),
                ).apply {
                    // Each unexpected element is listed once, however many copies there are, like `IterableSubject`
                    val unexpected = unexpectedIndices.map { actual.list[it] }.distinct()
                    add(DetailsFor.UNEXPECTED to unexpected, KeepStartContext)
                }
            )
        }
    }

    fun containsExactly(other: Iterable<E>): OrderedAsserter {
        val other = IterableSnapshot(other)

        val matching = MatchingResult.create(actual.list, other.list, comparison)
        val missing = matching.missing
        val extraneous = matching.extraneous
        if (missing.isNotEmpty() || extraneous.isNotEmpty()) {
            report(
                Summaries.EXPECTED_COLLECTION_CONTAINS_EXACTLY,
                DetailsFor.expectedActual(
                    "exactly all elements from",
                    other.snapshot,
                    actual.snapshot,
                    expectedContext = other.list.anchorOnCopiesOf(missing.firstIndex),
                    actualContext = actual.list.anchorOnCopiesOf(extraneous.firstIndex),
                ).apply {
                    val pairingResult = pairer?.let {
                        PairingResult.create(actual.list, other.list, extraneous, missing, it.predicate)
                    }
                    val missing = pairingResult?.missing ?: missing
                    val extraneous = pairingResult?.extraneous ?: extraneous
                    addLeftovers(DetailsFor.MISSING, DetailsFor.POSSIBLY_MISSING, missing, other.list)
                    addLeftovers(DetailsFor.EXTRANEOUS, DetailsFor.POSSIBLY_EXTRANEOUS, extraneous, actual.list)
                    addMismatches(pairingResult)
                }
            )
            return skipInOrderCheck()
        }

        return OrderedAsserter(createInOrderCheck(other))
    }

    /**
     * Creates a check that [expected]'s elements appear in [actual] in the same order, though not necessarily next to
     * each other.
     */
    private fun createInOrderCheck(expected: IterableSnapshot<E>): () -> Unit = {
        // It's possible that our lists might have duplicate values - make sure we don't ever recount the same element
        // in order!
        val usedIndices = mutableSetOf<Int>()
        var actualIndex = 0
        var expectedIndex = 0
        var lastMatchIndex: Int? = null

        while (expectedIndex < expected.list.size) {
            val lookingFor = expected.list[expectedIndex]
            while (actualIndex < actual.list.size) {
                if (!usedIndices.contains(actualIndex) && comparison.matches(actual.list[actualIndex], lookingFor)) {
                    usedIndices.add(actualIndex)
                    lastMatchIndex = actualIndex
                    break
                }
                ++actualIndex
            }
            if (actualIndex == actual.list.size) {
                // If we got here, we couldn't find the next element from [expected]
                // Where the element sits in the actual list, which is before where the elements so far were found
                val foundIndex = actual.list.indices.firstOrNull {
                    !usedIndices.contains(it) && comparison.matches(actual.list[it], lookingFor)
                }
                // Show the element next to the previous match, which it was expected to come after
                val actualContext = if (foundIndex != null && lastMatchIndex != null) {
                    StringifierContext(
                        Truncation.Anchored(Anchor.CenteredOn(foundIndex), Anchor.CenteredOn(lastMatchIndex))
                    )
                } else {
                    foundIndex.toCenteredOnContext()
                }
                report(
                    Summaries.EXPECTED_COLLECTION_ORDERED,
                    DetailsFor.expectedActual(
                        "in order",
                        expected.snapshot,
                        actual.snapshot,
                        expectedContext = expectedIndex.toCenteredOnContext(),
                        actualContext = actualContext,
                    ).apply {
                        add(DetailsFor.OUT_OF_ORDER to lookingFor)
                    }
                )
                break
            }

            ++expectedIndex
        }

        // If we got here -- congrats! All elements of [expected] were found in [actual] in order.
    }

    /** Checks that [expected]'s elements appear in [actual] in the same order, with nothing between them. */
    private fun checkConsecutive(expected: IterableSnapshot<E>) {
        val windowSize = expected.list.size
        fun matchesAt(start: Int, i: Int) = comparison.matches(actual.list[start + i], expected.list[i])

        // `actual` contains every expected element, so it's at least as long as `expected`
        val bestStart = (0..actual.list.size - windowSize)
            .maxBy { start -> (0 until windowSize).count { matchesAt(start, it) } }
        // Center both lists on where the best match goes wrong
        val mismatch = (0 until windowSize).firstOrNull { !matchesAt(bestStart, it) } ?: return
        report(
            Summaries.EXPECTED_COLLECTION_ORDERED,
            DetailsFor.expectedActual(
                "consecutively, in order",
                expected.snapshot,
                actual.snapshot,
                expectedContext = mismatch.toCenteredOnContext(),
                actualContext = (bestStart + mismatch).toCenteredOnContext(),
            )
        )
    }

    /** Adds the Mismatch row for [pairingResult], if there are any mismatches, and notes about how pairing went. */
    private fun Details.addMismatches(pairingResult: PairingResult<A, E>?) {
        if (pairingResult == null) return
        val explainer = pairer?.explainer
        val mismatches = pairingResult.mismatches
        addMismatchRow(mismatches, explainer)
        pairingResult.predicateFailures.takeIf { it.isNotEmpty() }?.let { addNote(it.render()) }
        if (explainer != null && mismatches.any { it.isAmbiguous }) {
            addNote("some mismatches could pair with more than one element, so they weren't explained")
        }
    }

    private fun report(summary: String, details: Details) {
        interceptDetails(details)
        parent.report(Report(summary, details))
    }
}

/**
 * Adds the [leftovers] of [list]: the certain ones under [label], and each choice, e.g. "1 of [ "a", "ab" ]", under
 * [possiblyLabel].
 */
private fun <T> Details.addLeftovers(label: String, possiblyLabel: String, leftovers: Leftovers, list: List<T>) {
    if (leftovers.certainIndices.isNotEmpty()) {
        add(label to leftovers.certainIndices.map { list[it] }, KeepStartContext)
    }
    if (leftovers.choices.isNotEmpty()) {
        val choices = leftovers.choices.joinToString(", ") { choice ->
            val elements = choice.indices.map { list[it] }
            "${choice.count} of ${ValueStringifier.createFor(elements, KeepStartContext).render()}"
        }
        add(possiblyLabel to AnyStringifier(choices))
    }
}

/**
 * We don't want to test inorder if a check already failed, so provide this [OrderedAsserter]
 * instead, which is guaranteed to pass.
 */
private fun skipInOrderCheck() = OrderedAsserter {}

/** Like [skipInOrderCheck], for a [ConsecutiveOrderedAsserter]. */
private fun skipInOrderConsecutiveCheck() = ConsecutiveOrderedAsserter { _ -> }

/**
 * The elements of a list that a check couldn't match with another list.
 *
 * Sometimes which elements are left over depends on how the matches are chosen. For example, when checking that
 * collection `["ab"]` contains exactly `["a", "b", "c"]` using a `contains` matcher:
 * - `"c"` matches nothing, so it's left over however the matches are chosen.
 * - `"ab"` contains both `"a"` and `"b"` but can only match one of them, so one of the two is left over, and which one
 *   is up to the matching.
 *
 * The report shows these as:
 * ```
 * Missing         : [ "c" ]
 * Possibly missing: 1 of [ "a", "b" ]
 * ```
 *
 * @property certainIndices Elements left over no matter how the matches are chosen, e.g. one that matches nothing.
 * @property choices Groups of elements that compete for too few matches in the other list, so a known number of each
 *   group are left over, but which ones depends on how the matches are chosen.
 */
private class Leftovers(val certainIndices: List<Int>, val choices: List<Choice>) {
    class Choice(val count: Int, val indices: List<Int>)

    fun isNotEmpty() = certainIndices.isNotEmpty() || choices.isNotEmpty()

    /** The first left-out element, e.g. to center a long list on, or `null` if there's none. */
    val firstIndex: Int? = certainIndices.firstOrNull() ?: choices.firstOrNull()?.indices?.first()
}

/**
 * The result of matching up actual and expected elements: what's really [extraneous] or [missing].
 */
private class MatchingResult(val extraneous: Leftovers, val missing: Leftovers) {
    companion object {
        /**
         * Matches up [actual] and [expected] elements, as many matches as possible, using each element at most once.
         * Whatever is left unmatched is considered either extraneous or missing.
         *
         * With [ElementComparison.Equality], matching each expected element with the first free actual element it
         * equals is enough. Any element it equals, the others equal too, so moving them around can't make more
         * matches, or change which values are left out.
         *
         * Other comparisons need a real search. For example, when matching means "contains", `actual = ["ab", "a"]`
         * and `expected = ["a", "ab"]` can be matched up, but greedily matching wouldn't allow that.
         */
        fun <A, E> create(actual: List<A>, expected: List<E>, comparison: ElementComparison<A, E>): MatchingResult {
            // The actual indices each expected element matches, or `null` when a greedy match is enough
            val candidates = if (comparison is ElementComparison.Equality) {
                null
            } else {
                expected.map { e -> actual.indices.filter { comparison.matches(actual[it], e) } }
            }

            // The expected index each actual element is matched with, and vice versa, or -1
            val matchedExpected = if (candidates == null) {
                matchGreedily(actual, expected, comparison)
            } else {
                matchBySearching(actual.size, candidates)
            }
            val matchedActual = IntArray(expected.size) { -1 }
            actual.indices.filter { matchedExpected[it] != -1 }.forEach { matchedActual[matchedExpected[it]] = it }

            val unmatchedActual = actual.indices.filter { matchedExpected[it] == -1 }
            val unmatchedExpected = expected.indices.filter { matchedActual[it] == -1 }
            if (candidates == null) {
                return MatchingResult(
                    extraneous = Leftovers(unmatchedActual, choices = emptyList()),
                    missing = Leftovers(unmatchedExpected, choices = emptyList()),
                )
            }

            val actualCandidates = List(actual.size) { mutableListOf<Int>() }
            candidates.forEachIndexed { e, matches -> matches.forEach { actualCandidates[it].add(e) } }
            return MatchingResult(
                extraneous = findLeftovers(actual, unmatchedActual, { actualCandidates[it] }, { matchedActual[it] }),
                missing = findLeftovers(expected, unmatchedExpected, { candidates[it] }, { matchedExpected[it] }),
            )
        }

        /**
         * Sorts the [unmatched] indices of [elements] into certain ones and choices.
         *
         * A different closest matching could leave out another element instead of an unmatched one: one matched with
         * something the unmatched element matches (which would take its partner), or one matched with something *that*
         * element matches, and so on. Unmatched elements whose alternatives overlap form one group. If everything in a
         * group is equal, the left-out values are certain; otherwise, which ones are left out is a choice.
         *
         * @param matchesOf The indices in the other list that an element matches.
         * @param partnerOf The index of the element in this list matched with an element of the other list.
         */
        private fun <T> findLeftovers(
            elements: List<T>,
            unmatched: List<Int>,
            matchesOf: (Int) -> List<Int>,
            partnerOf: (Int) -> Int,
        ): Leftovers {
            val groups = Groups(elements.size)

            val reached = BooleanArray(elements.size)
            unmatched.forEach { reached[it] = true }
            val toVisit = ArrayDeque(unmatched)
            while (toVisit.isNotEmpty()) {
                val i = toVisit.removeFirst()
                for (match in matchesOf(i)) {
                    // Every match is taken, or the two could be matched too, and the matching wouldn't be a closest one
                    val alternative = partnerOf(match)
                    groups.merge(alternative, i)
                    if (!reached[alternative]) {
                        reached[alternative] = true
                        toVisit.addLast(alternative)
                    }
                }
            }

            val isUnmatched = BooleanArray(elements.size)
            unmatched.forEach { isUnmatched[it] = true }
            val certainIndices = mutableListOf<Int>()
            val choices = mutableListOf<Leftovers.Choice>()
            for (group in elements.indices.filter { reached[it] }.groupBy { groups.findGroup(it) }.values) {
                val leftOut = group.filter { isUnmatched[it] }
                if (group.all { elements[it] == elements[group.first()] }) {
                    certainIndices += leftOut
                } else {
                    choices += Leftovers.Choice(leftOut.size, group)
                }
            }
            return Leftovers(certainIndices.sorted(), choices)
        }

        // Returns the expected index each actual element is matched with, or -1
        private fun <A, E> matchGreedily(
            actual: List<A>,
            expected: List<E>,
            comparison: ElementComparison<A, E>,
        ): IntArray {
            val matchedExpected = IntArray(actual.size) { -1 }
            expected.indices.forEach { e ->
                actual.indices
                    .firstOrNull { matchedExpected[it] == -1 && comparison.matches(actual[it], expected[e]) }
                    ?.let { a -> matchedExpected[a] = e }
            }
            return matchedExpected
        }

        // Returns the expected index each actual element is matched with, or -1. `candidates` lists the actual indices
        // each expected element matches.
        private fun matchBySearching(actualSize: Int, candidates: List<List<Int>>): IntArray {
            val matchedExpected = IntArray(actualSize) { -1 }

            // Matches expected element `start` with an actual one. If every actual element it matches is taken, frees
            // one up by moving that element's partner to another actual element the partner matches, which may bump
            // another match in turn, until some element in the chain lands on a free actual element. This is a
            // standard way to solve "bipartite matching". If no chain works, `start` stays unmatched. The chain is
            // tracked in a list instead of by recursing, to avoid long collections overflowing the call stack.
            fun tryMatch(start: Int) {
                // Matching with a free candidate right away, when there is one, avoids most searches
                candidates[start].firstOrNull { matchedExpected[it] == -1 }?.let { a ->
                    matchedExpected[a] = start
                    return
                }

                val visited = BooleanArray(actualSize)
                // Each step of the chain: an expected element, how many of its candidates were tried, and the actual
                // element it's currently matched with, which the previous step wants to take from it (-1 for `start`)
                val chain = mutableListOf(intArrayOf(start, 0, -1))
                while (chain.isNotEmpty()) {
                    val step = chain.last()
                    val e = step[0]
                    if (step[1] == candidates[e].size) {
                        chain.removeAt(chain.lastIndex)
                        continue
                    }
                    val a = candidates[e][step[1]++]
                    if (visited[a]) continue
                    visited[a] = true

                    val owner = matchedExpected[a]
                    if (owner != -1) {
                        chain.add(intArrayOf(owner, 0, a))
                        continue
                    }

                    // `a` is free, so each step takes the next step's actual element, and the last step takes `a`
                    matchedExpected[a] = e
                    for (i in chain.lastIndex downTo 1) {
                        matchedExpected[chain[i][2]] = chain[i - 1][0]
                    }
                    return
                }
            }

            candidates.indices.forEach { tryMatch(it) }
            return matchedExpected
        }
    }
}

/**
 * Creates a context centered on the element at [index], or one that keeps both ends if it's `null`.
 *
 * If that element appears more than once in this list, any copy could be the one that matters (e.g. an unmatched
 * duplicate), so the context shows the first two copies instead.
 */
private fun <T> List<T>.anchorOnCopiesOf(index: Int?): StringifierContext {
    if (index == null) return StringifierContext.Default
    val copyIndices = indices.filter { this[it] == this[index] }
    if (copyIndices.size < 2) return index.toCenteredOnContext()
    return StringifierContext(Truncation.Anchored(Anchor.CenteredOn(copyIndices[0]), Anchor.CenteredOn(copyIndices[1])))
}
