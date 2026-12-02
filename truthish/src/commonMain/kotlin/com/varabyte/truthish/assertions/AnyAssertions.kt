package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.Subject
import com.varabyte.truthish.subjects.toCenteredOnContext
import kotlin.reflect.KClass

/**
 * Asserts that the value equals [expected], using `==`.
 */
fun <T> Subject<T>.isEqualTo(expected: T?) {
    if (actual != expected) {
        report(Report(Summaries.EXPECTED_EQUAL, DetailsFor.expectedActual(expected, actual)))
    }
}

/**
 * Asserts that the value doesn't equal [expected], using `!=`.
 */
fun <T> Subject<T>.isNotEqualTo(expected: T?) {
    if (actual == expected) {
        report(Report(Summaries.EXPECTED_NOT_EQUAL, DetailsFor.actual(actual)))
    }
}

/**
 * Asserts that the value is the same instance as [expected], using `===`.
 */
fun <T> Subject<T>.isSameAs(expected: T?) {
    if (actual !== expected) {
        report(Report(Summaries.EXPECTED_SAME, DetailsFor.expectedActual(expected, actual)))
    }
}

/**
 * Asserts that the value isn't the same instance as [expected], using `!==`.
 */
fun <T> Subject<T>.isNotSameAs(expected: T?) {
    if (actual === expected) {
        report(Report(Summaries.EXPECTED_NOT_SAME, DetailsFor.actual(actual)))
    }
}

/**
 * Asserts that the value equals at least one of the given values.
 *
 * At least two values are required, since one value is just [isEqualTo]. This also stops a collection from being
 * passed in by mistake, which would be compared as a single value.
 *
 * To check against values in a collection, make the collection the subject instead,
 * e.g. `assertThat(collection).contains(item)`.
 */
fun <T> Subject<T>.isAnyOf(first: T?, second: T?, vararg rest: T?) {
    val expected = listOf(first, second) + rest
    if (actual !in expected) {
        report(Report(Summaries.EXPECTED_ANY_OF, DetailsFor.expectedActual("any of", expected, actual)))
    }
}

/**
 * Asserts that the value equals none of the given values.
 *
 * At least two values are required, since one value is just [isNotEqualTo]. This also stops a collection from being
 * passed in by mistake, which would be compared as a single value (and so would always pass).
 *
 * To check against values in a collection, make the collection the subject instead,
 * e.g. `assertThat(collection).doesNotContain(item)`.
 */
fun <T> Subject<T>.isNoneOf(first: T?, second: T?, vararg rest: T?) {
    val unexpected = listOf(first, second) + rest
    val index = unexpected.indexOf(actual).takeIf { it >= 0 } ?: return
    report(
        Report(
            Summaries.EXPECTED_NONE_OF,
            DetailsFor.expectedActual(
                "none of",
                unexpected,
                actual,
                expectedContext = index.toCenteredOnContext(),
            ),
        )
    )
}

/**
 * Asserts that the value is an instance of [expected], like Kotlin's `is` check.
 *
 * In other words, the value's class must be [expected] or a subtype of it.
 */
fun Subject<*>.isInstanceOf(expected: KClass<*>) {
    if (!expected.isInstance(actual)) {
        val kClass = actual?.let { it::class }
        report(Report(Summaries.EXPECTED_INSTANCE, DetailsFor.expectedActual(expected, kClass)))
    }
}

/**
 * Asserts that the value isn't an instance of [expected], like Kotlin's `!is` check.
 *
 * In other words, the value's class must not be [expected] or a subtype of it.
 */
fun Subject<*>.isNotInstanceOf(expected: KClass<*>) {
    if (expected.isInstance(actual)) {
        val kClass = actual!!::class
        report(Report(Summaries.EXPECTED_NOT_INSTANCE, DetailsFor.actual(kClass)))
    }
}

/**
 * Asserts that the value is an instance of [T], like Kotlin's `is` check.
 *
 * In other words, the value's class must be [T] or a subtype of it.
 */
inline fun <reified T : Any> Subject<*>.isInstanceOf() = isInstanceOf(T::class)

/**
 * Asserts that the value isn't an instance of [T], like Kotlin's `!is` check.
 *
 * In other words, the value's class must not be [T] or a subtype of it.
 */
inline fun <reified T : Any> Subject<*>.isNotInstanceOf() = isNotInstanceOf(T::class)

/**
 * Asserts that the value is `null`.
 */
fun <T : Any> Subject<T?>.isNull() {
    if (actual != null) {
        report(Report(Summaries.EXPECTED_NULL, DetailsFor.actual(actual)))
    }
}

/**
 * Asserts that the value isn't `null`.
 */
fun <T : Any> Subject<T?>.isNotNull() {
    if (actual == null) {
        report(Report(Summaries.EXPECTED_NOT_NULL))
    }
}
