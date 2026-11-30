package com.varabyte.truthish.failure

import com.varabyte.truthish.MismatchExplainer
import com.varabyte.truthish.invokeSafely
import com.varabyte.truthish.util.diff.LineDiff
import com.varabyte.truthish.util.truncate.Truncation

/**
 * Create a report which consists of a single summary line and an optional list of details.
 *
 * The report's [toString] is overloaded so it can be used directly in [println] calls.
 *
 * Use a [FailureStrategy] to handle a report.
 *
 * A sample report's output might look something like
 *
 * ```
 Two values did not equal each other
 *
 * Expected: 25
 * But was : 24
 * ```
 *
 * or
 *
 * ```
 * A collection was missing at least one item
 *
 * Missing : [ GREEN ]
 * Expected: [ RED, GREEN, BLUE ]
 * But was : [ RED, BLUE ]
 * ```
 *
 * @param summary A one-line summary of this report. This should be a generic, re-usable message,
 * and any specific details for this particular report should be specified in the [details] parameter.
 *
 * @see FailureStrategy
 */
class Report(private val summary: String, details: Details? = null) {
    internal val details = details ?: Details()
    override fun toString(): String {
        val builder = StringBuilder(summary)
        val detailItems = details.items
        if (detailItems.isNotEmpty()) {
            builder.append("\n\n")
            val longestKey = detailItems.maxOf { it.first.length }
            // A multi-line value's later lines line up with its first one, so the table keeps its shape
            val valueIndent = " ".repeat(longestKey + ": ".length)

            detailItems.forEachIndexed { index, pair ->
                if (index > 0) {
                    builder.append("\n")
                }
                builder.append(pair.first)
                builder.append(" ".repeat(longestKey - pair.first.length)).append(": ")
                details.render(pair).lines().forEachIndexed { lineIndex, line ->
                    if (lineIndex > 0) {
                        builder.append("\n")
                        // Leave blank lines empty instead of filling them with trailing spaces
                        if (line.isNotEmpty()) builder.append(valueIndent)
                    }
                    builder.append(line)
                }
            }
        }
        builder.append("\n")
        return builder.toString()
    }
}

/** Two rendered values that were expected to be equal, which a test runner can show as a diff. */
internal class ComparedValues(val expected: String, val actual: String)

/**
 * The "Expected" and "But was" values as rendered in this report, if it has both.
 *
 * Multi-line strings are an exception: they're passed as is, unescaped, so a diff view can compare them line by line.
 *
 * Expected labels with a suffix (e.g. "Expected greater than") describe a relation rather than an expected value, so
 * they don't count. Values that render identically (e.g. two equal but distinct instances) don't either, since a diff
 * between them would show nothing.
 */
private fun Report.findComparedValues(): ComparedValues? {
    details.items.firstNotNullOfOrNull { it.second as? LineDiff }?.let { diff ->
        return ComparedValues(diff.expected, diff.actual)
    }
    val expected = details.items.find { it.first == DetailsFor.EXPECTED } ?: return null
    val actual = details.items.find { it.first == DetailsFor.BUT_WAS } ?: return null
    val expectedValue = expected.second
    val actualValue = actual.second
    if (expectedValue is CharSequence && actualValue is CharSequence &&
        (expectedValue.contains('\n') || actualValue.contains('\n'))
    ) {
        // Pass the text as is. The IDE's diff viewer can handle whatever you throw at it.
        return ComparedValues(expectedValue.toString(), actualValue.toString())
            .takeIf { it.expected != it.actual }
    }
    return ComparedValues(
        details.render(expected, details.context(expected.first).copy(truncation = Truncation.None)),
        details.render(actual, details.context(actual.first).copy(truncation = Truncation.None)),
    )
        .takeIf { it.expected != it.actual }
}

internal fun Report.toAssertionError(): AssertionError = createAssertionError(findComparedValues())

/**
 * Renders [item] the way the report shows it, or with [context] instead, e.g. to show it in full.
 */
private fun Details.render(
    item: Pair<String, Any?>,
    context: StringifierContext = context(item.first),
): String {
    val (label, value) = item
    val rendered = ValueStringifier.createFor(value, context).render()
    val extra = extras[label] ?: return rendered
    // After a multi-line value, an extra on the last line would read as part of it
    return if (rendered.contains('\n')) "$rendered\n($extra)" else "$rendered ($extra)"
}

/**
 * A collection of key/value pairs which should be included in a table-like report.
 *
 * @property extras Optional additional information which, if specified, should be appended after the value
 *   somehow. The key for the extra information should be the same as the key for the details item. For example,
 *   the detail ("Expected" to "xyz") can be decorated with extra information by adding the extra entry
 *   ("Expected" to "Type is `ClassXyz`").
 * @property contexts Optional extra information about how to render values, keyed like [extras], e.g. where to
 *   truncate a long list.
 */
class Details internal constructor(
    items: List<Pair<String, Any?>>,
    internal val extras: Map<String, String>,
    contexts: Map<String, StringifierContext> = emptyMap(),
) {
    constructor(items: List<Pair<String, Any?>> = emptyList()) : this(items, emptyMap())

    private val _items = items.toMutableList()
    private val notes = mutableListOf<String>()
    private val shownMismatches = mutableListOf<String>()
    private var hiddenMismatchCount = 0

    /**
     * All rows, followed by a single Mismatch row that holds every mismatch added via [addMismatches] and a single Note
     * row that holds every note added via [addNote], if any.
     */
    val items: List<Pair<String, Any?>>
        get() = buildList {
            addAll(_items)
            if (shownMismatches.isNotEmpty()) {
                add(DetailsFor.MISMATCH to AnyStringifier(renderMismatches()))
            }
            if (notes.isNotEmpty()) {
                val noteText = notes.map { note -> note.replaceFirstChar { it.uppercase() } }.joinAsBlocks()
                add(DetailsFor.NOTE to AnyStringifier(noteText))
            }
        }

    private val _contexts = contexts.toMutableMap()
    internal val contexts: Map<String, StringifierContext> = _contexts

    /**
     * Adds a note, which reports show in a single Note row at the end, e.g. "Line endings also differ". Several notes
     * are listed in that row as bullet points.
     *
     * Write [note] in lowercase; the row capitalizes its first letter. Use this rather than adding a [DetailsFor.NOTE]
     * row directly.
     */
    fun addNote(note: String) {
        notes.add(note)
    }

    /**
     * Adds a Mismatch row, showing each expected value next to the actual value it was meant to be, e.g.
     *
     * ```
     * Mismatch: expected User(id=2, name=Bob, age=40)
     *           but was  User(id=2, name=Bob, age=41)
     *           → age is off by 1
     * ```
     *
     * A single mismatch is rendered as above, while several pairs are listed with bullet points. And if there are too
     * many, the list is cut short, ending with e.g. `… (19 more mismatches)`. Mismatches from every call share one row,
     * shown after the other rows.
     *
     * The `→ age is off by 1` above would have come from a passed-in `explainer`; otherwise, nothing would have been
     * shown.
     *
     * @param pairs Each actual value, paired with the expected value it was meant to be, as `actual to expected`.
     * @param explainer Explains how the two values of a pair differ, shown after them. See [MismatchExplainer].
     */
    fun <A, E> addMismatches(pairs: List<Pair<A, E>>, explainer: MismatchExplainer<A, E>? = null) {
        addMismatches(pairs.map { (a, e) -> Mismatch(listOf(e), listOf(a)) }, explainer)
    }

    /**
     * See the docs for the [addMismatches] that takes pairs.
     */
    internal fun <A, E> addMismatches(mismatches: List<Mismatch<A, E>>, explainer: MismatchExplainer<A, E>?) {
        mismatches.forEach { mismatch ->
            // Only the shown mismatches are rendered, so hidden ones never call the explainer
            if (shownMismatches.size < Truncators.forCollections.maxElements) {
                shownMismatches.add(mismatch.render(explainer))
            } else {
                hiddenMismatchCount++
            }
        }
    }

    private fun renderMismatches(): String = buildString {
        append(shownMismatches.joinAsBlocks())
        if (hiddenMismatchCount > 0) {
            append("\n… ($hiddenMismatchCount more ${if (hiddenMismatchCount == 1) "mismatch" else "mismatches"})")
        }
    }

    /**
     * @param context Optional [StringifierContext] associated with the value.
     */
    fun add(index: Int, element: Pair<String, Any?>, context: StringifierContext = StringifierContext.Default) {
        _items.add(index, element)
        _contexts[element.first] = context
    }

    /**
     * @param context Optional [StringifierContext] associated with the value.
     */
    fun add(element: Pair<String, Any?>, context: StringifierContext = StringifierContext.Default) {
        _items.add(element)
        _contexts[element.first] = context
    }
}

/**
 * Expected values shown together with the actual values they were meant to be, in a Mismatch row.
 *
 * If there is exactly one of each, that is considered a clean pairing. Any more than that on either side is ambiguous,
 * since any element in that case could be meant for any other.
 */
internal class Mismatch<A, E>(val expected: List<E>, val actual: List<A>) {
    val isAmbiguous get() = expected.size > 1 || actual.size > 1
}

/**
 * Renders this mismatch as lines of expected and actual values, e.g.
 *
 * ```
 * expected User(id=4, name=Diana, age=50)
 *          User(id=4, name=Dee, age=51)
 * but was  User(id=4, name=Diana, age=52)
 * ```
 *
 * followed, if a 1:1 match, by [explainer]'s explanation, if any, e.g. `→ age is off by 2`.
 */
private fun <A, E> Mismatch<A, E>.render(explainer: MismatchExplainer<A, E>?): String {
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
 * Joins entries that share one report row, e.g. notes. A single entry is shown as is. Several are each marked with a
 * leading bullet, and their later lines are indented to line up after it.
 */
internal fun List<String>.joinAsBlocks(): String {
    singleOrNull()?.let { return it }
    return joinToString("\n") { block -> block.withHangingIndent("• ") }
}

/**
 * Starts this text with [marker] and indents its later lines to line up after it, e.g. `"→ "` followed by a multi-line
 * explanation.
 */
internal fun String.withHangingIndent(marker: String): String {
    val indent = " ".repeat(marker.length)
    return lines().withIndex().joinToString("\n") { (index, line) ->
        when {
            index == 0 -> "$marker$line"
            // Leave blank lines empty instead of filling them with trailing spaces
            line.isEmpty() -> line
            else -> "$indent$line"
        }
    }
}

private fun Details.context(label: String) = contexts[label] ?: StringifierContext.Default

fun Details.find(key: String): Any? {
    return items.find { it.first == key }?.second
}

/**
 * Helpful utility methods providing detail lists for common scenarios.
 */
object DetailsFor {
    const val MESSAGE = "Message"
    const val NAME = "Name"
    const val VALUE_OF = "Value of"
    const val VALUE = "Value"
    const val EXPECTED = "Expected"
    const val BUT_WAS = "But was"
    const val AT = "At"
    const val MISSING = "Missing"
    const val EXTRANEOUS = "Extraneous"
    const val UNEXPECTED = "Unexpected"
    const val DUPLICATES = "Duplicates"
    const val OUT_OF_ORDER = "Out of order"
    const val TESTING_WHETHER = "Testing whether"
    const val POSSIBLY_MISSING = "Possibly missing"
    const val POSSIBLY_EXTRANEOUS = "Possibly extraneous"
    const val DIFF = "Diff"
    const val MISMATCH = "Mismatch"
    const val NOTE = "Note"

    /**
     * A detail list useful when asserting about the state of a single value, e.g. it was
     * expected to be `null` but instead it's *(some value)*.
     */
    fun actual(actual: Any?): Details {
        return Details(listOf(VALUE to actual))
    }

    /**
     * A detail list useful when asserting about something expected not happening, e.g.
     * it was expected that an IoException would be thrown but one wasn't.
     */
    fun expected(expected: Any?): Details {
        return Details(listOf(EXPECTED to expected))
    }

    /**
     * The shared implementation of both [expectedActual] methods.
     *
     * @param expectedSuffix Extra text for the "Expected" label, e.g. "greater than", or `null` for none.
     */
    private fun createExpectedActualDetails(
        expectedSuffix: String?,
        expected: Any?,
        actual: Any?,
        expectedContext: StringifierContext,
        actualContext: StringifierContext,
    ): Details {
        val expectedLabel = if (expectedSuffix != null) "$EXPECTED $expectedSuffix" else EXPECTED
        val contexts = mapOf(expectedLabel to expectedContext, BUT_WAS to actualContext)
        val extras = buildMap<String, String> {
            if (expected != null && actual != null) {
                // Compare full renderings, since otherwise different values might look the same after relevant elements
                // were elided.
                fun contextWithFullRender(label: String) =
                    (contexts[label] ?: StringifierContext.Default).copy(truncation = Truncation.None)
                val expectedStringifier = ValueStringifier.createFor(expected, contextWithFullRender(expectedLabel))
                val actualStringifier = ValueStringifier.createFor(actual, contextWithFullRender(BUT_WAS))
                val expectedString = expectedStringifier.render()
                val actualString = actualStringifier.render()

                var isOutputAmbiguous = expectedString == actualString

                // String output adds surrounding quotes, but that can still result in confusing error like
                // Expected: "x"    But was: x
                // so handle those cases too.
                if (!isOutputAmbiguous && expected is String && actual !is String && expected == actualString) {
                    isOutputAmbiguous = true
                }
                if (!isOutputAmbiguous && expected !is String && actual is String && expectedString == actual) {
                    isOutputAmbiguous = true
                }

                if (isOutputAmbiguous) {
                    val expectedDetail = expectedStringifier.toDetailString()
                    val actualDetail = actualStringifier.toDetailString()
                    if (expectedDetail != actualDetail) {
                        put(expectedLabel, expectedDetail)
                        put(BUT_WAS, actualDetail)
                    }
                    // If the values are equal, the failure is about something we can't show
                    else if (expected != actual) {
                        put(BUT_WAS, "a different value that prints the same")
                    }
                }
            }
        }
        return Details(listOf(expectedLabel to expected, BUT_WAS to actual), extras, contexts)
    }

    /**
     * A detail list useful when asserting about an expected value vs. an actual one.
     *
     * On platforms where the test runner supports it (e.g. IntelliJ on the JVM), failures with these details can be
     * shown as a diff between the two values.
     *
     * @param expectedContext Optional [StringifierContext] associated with [expected].
     * @param actualContext Optional [StringifierContext] associated with [actual].
     */
    fun expectedActual(
        expected: Any?,
        actual: Any?,
        expectedContext: StringifierContext = StringifierContext.Default,
        actualContext: StringifierContext = StringifierContext.Default,
    ): Details {
        return createExpectedActualDetails(expectedSuffix = null, expected, actual, expectedContext, actualContext)
    }

    /**
     * Like the other [expectedActual] method, except you can add more details to the "Expected"
     * label. For example, "Expected greater than:" vs just "Expected"
     *
     * For consistency / readability, [expectedSuffix] should be lower-case. A space will automatically be inserted
     *   between the "expected" label and the extra information.
     *
     * @param expectedContext Optional [StringifierContext] associated with [expected].
     * @param actualContext Optional [StringifierContext] associated with [actual].
     */
    fun expectedActual(
        expectedSuffix: String,
        expected: Any?,
        actual: Any?,
        expectedContext: StringifierContext = StringifierContext.Default,
        actualContext: StringifierContext = StringifierContext.Default,
    ): Details {
        return createExpectedActualDetails(expectedSuffix, expected, actual, expectedContext, actualContext)
    }
}
