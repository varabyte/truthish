package com.varabyte.truthish

import com.varabyte.truthish.failure.FailureStrategy
import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Reportable

/**
 * Adds a name to a value, which can be useful for providing more context to a failure.
 *
 * For example:
 *
 * ```
 * val voters = personDb.queryVoters()
 * for (voter in voters) {
 *    assertThat(voter.age).named("Age of ${voter.name}").isAtLeast(18)
 * }
 * ```
 *
 * This is very similar to [withMessage], but there is a subtle difference. An assertion's message should describe the
 * overall check itself, while the name should describe the value being checked. It can even make sense to set both
 * values.
 *
 * @see withMessage
 */
fun <R : Reportable> R.named(name: String?): R {
    this.name = name
    return this
}

/**
 * Adds a message that describes the assertion, which can be useful for providing more context to a failure.
 *
 * @see assertWithMessage
 * @see named
 */
fun <R : Reportable> R.withMessage(message: String?): R {
    this.message = message
    return this
}

/**
 * Overrides the [FailureStrategy] used by the assertion.
 *
 * Most users will never need to use this, but if you need custom [Report] handling that doesn't simply throw an
 * [AssertionError] on failure, this is how you can override the default behavior.
 */
fun <R : Reportable> R.withStrategy(strategy: FailureStrategy): R {
    this.strategy = strategy
    return this
}

/**
 * Adds context about where a value comes from, e.g. `ParseException.message` for an exception's message.
 *
 * This is especially useful to tell a derived subject apart from its source, and we expect it to commonly follow a
 * call to [com.varabyte.truthish.subjects.derivedFrom].
 */
fun <R : Reportable> R.valueOf(valueOf: String): R {
    this.valueOf = valueOf
    return this
}
