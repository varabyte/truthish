package com.varabyte.truthish

import com.varabyte.truthish.failure.findSimpleName

/**
 * A function that explains how two values differ, in case it can provide interesting information that a report doesn't
 * show. For example, imagine a class's `toString` leaves out a field that is the source of a difference:
 * ```
 * assertThat(tokens)
 *     .pairingMismatchesWhen { actual, expected -> actual.text == expected.text }
 *     .explainingMismatchesWith { actual, expected ->
 *         if (actual.line != expected.line) "line is ${actual.line}, expected ${expected.line}" else null
 *     }
 *     .containsExactly(expectedTokens)
 * ```
 *
 * which could report:
 * ```
 * Mismatch: expected Token(foo)
 *           but was  Token(foo)
 *           → line is 4, expected 3
 * ```
 *
 * Return `null` to add nothing to the report, when there's nothing useful to say.
 *
 * If this function throws, the report says so in place of the explanation, so the failure itself isn't lost.
 */
typealias MismatchExplainer<A, E> = (actual: A, expected: E) -> String?

/**
 * Calls this explainer, or if it throws, describes the exception instead, without a stack trace.
 *
 * Exceptions are caught, rather than errors, which usually signal something more serious than a buggy explainer.
 */
internal fun <A, E> MismatchExplainer<A, E>.invokeSafely(actual: A, expected: E): String? {
    return try {
        this(actual, expected)
    } catch (e: Exception) {
        val name = e::class.findSimpleName() ?: "an exception"
        "explanation threw $name" + (e.message?.let { ": $it" } ?: "")
    }
}
