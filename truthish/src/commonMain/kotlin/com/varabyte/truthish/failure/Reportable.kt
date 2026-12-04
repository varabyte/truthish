// ReplaceWith's quick fix adds the new import but keeps the old one, which still wins
@file:Suppress("DeprecatedCallableAddReplaceWith")

package com.varabyte.truthish.failure

import com.varabyte.truthish.named as namedImpl
import com.varabyte.truthish.valueOf as valueOfImpl
import com.varabyte.truthish.withMessage as withMessageImpl
import com.varabyte.truthish.withStrategy as withStrategyImpl

/**
 * Adds a custom message, provided by the user when making an assertion, to these details.
 *
 * The message is inserted first, since the user wrote it to explain the failure, so it's usually the most important
 * detail.
 */
@PublishedApi
internal fun Details.addMessage(message: String) {
    add(0, DetailsFor.MESSAGE to AnyStringifier(message))
}

/**
 * Base class for any object that may want to send a failure report.
 */
abstract class Reportable {
    // These are internal so they won't leak into an assertion chain, e.g. `assertThat(x).name`.

    /** Handles each failure report, by default by throwing an [AssertionError]. */
    internal var strategy: FailureStrategy = AssertionStrategy()
    /** A message that describes the assertion, shown first if set. */
    internal var message: String? = null
    /** A name for the value being checked, e.g. "Age of Alice", shown only if set. */
    internal var name: String? = null
    /** Context about where this value comes from, shown only if set. */
    internal var valueOf: String? = null

    /**
     * Modifies [report] with this reportable's values before handing it off to [strategy] to handle.
     */
    fun report(report: Report) {
        // Note: The following lines are in reverse order, since each add to the 0th element
        valueOf?.let { report.details.add(0, DetailsFor.VALUE_OF to AnyStringifier(it)) }
        name?.let { report.details.add(0, DetailsFor.NAME to AnyStringifier(it)) }
        message?.let { report.details.addMessage(it) }

        strategy.handle(report)
    }
}

/**
 * Adds a name to a value, which can be useful for providing more context to a failure.
 */
@Suppress("unused")
@Deprecated("This function has moved. Replace your `com.varabyte.truthish.failure.named` import with `com.varabyte.truthish.named`.")
inline fun <reified R : Reportable> R.named(name: String): R = namedImpl(name)

/**
 * Adds a message that describes the assertion, which can be useful for providing more context to a failure.
 */
@Suppress("unused")
@Deprecated("This function has moved. Replace your `com.varabyte.truthish.failure.withMessage` import with `com.varabyte.truthish.withMessage`.")
inline fun <reified R : Reportable> R.withMessage(message: String): R = withMessageImpl(message)

/**
 * Overrides the [FailureStrategy] used by the assertion.
 */
@Suppress("unused")
@Deprecated("This function has moved. Replace your `com.varabyte.truthish.failure.withStrategy` import with `com.varabyte.truthish.withStrategy`.")
inline fun <reified R : Reportable> R.withStrategy(strategy: FailureStrategy): R = withStrategyImpl(strategy)

/**
 * Adds context about where a value comes from, e.g. `ParseException.message` for an exception's message.
 */
@Suppress("unused")
@Deprecated("This function has moved. Replace your `com.varabyte.truthish.failure.valueOf` import with `com.varabyte.truthish.valueOf`.")
fun <R : Reportable> R.valueOf(valueOf: String): R = valueOfImpl(valueOf)

/**
 * Copies [other]'s message, name and failure strategy, so this subject reports failures like it would.
 */
@Suppress("unused")
@Deprecated("This function has moved. Replace your `com.varabyte.truthish.failure.derivedFrom` import with `com.varabyte.truthish.subjects.derivedFrom`.")
fun <R : Reportable> R.derivedFrom(other: Reportable): R {
    name = other.name
    message = other.message
    strategy = other.strategy
    return this
}
