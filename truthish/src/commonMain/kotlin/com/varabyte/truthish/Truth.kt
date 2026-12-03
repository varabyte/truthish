package com.varabyte.truthish

import com.varabyte.truthish.failure.*

/**
 * Starts an assertion chain about the value [actual].
 */
fun <T> assertThat(actual: T) = AssertionEntryPoint.that(actual)

/**
 * Starts an assertion chain about the iterable [actual].
 */
fun <T> assertThat(actual: Iterable<T>) = AssertionEntryPoint.that(actual)

/**
 * Starts an assertion chain about the map [actual].
 */
fun <K, V> assertThat(actual: Map<K, V>) = AssertionEntryPoint.that(actual)

/**
 * Starts an assertion chain about the sequence [actual].
 */
fun <T> assertThat(actual: Sequence<T>) = AssertionEntryPoint.that(actual)

/**
 * Starts an assertion chain about the array [actual].
 */
fun <T> assertThat(actual: Array<T>) = AssertionEntryPoint.that(actual)

/**
 * Starts an assertion chain about the array [actual].
 */
fun assertThat(actual: BooleanArray) = AssertionEntryPoint.that(actual)

/**
 * Starts an assertion chain about the array [actual].
 */
fun assertThat(actual: ByteArray) = AssertionEntryPoint.that(actual)

/**
 * Starts an assertion chain about the array [actual].
 */
fun assertThat(actual: CharArray) = AssertionEntryPoint.that(actual)

/**
 * Starts an assertion chain about the array [actual].
 */
fun assertThat(actual: ShortArray) = AssertionEntryPoint.that(actual)

/**
 * Starts an assertion chain about the array [actual].
 */
fun assertThat(actual: IntArray) = AssertionEntryPoint.that(actual)

/**
 * Starts an assertion chain about the array [actual].
 */
fun assertThat(actual: LongArray) = AssertionEntryPoint.that(actual)

/**
 * Starts an assertion chain about the array [actual].
 */
fun assertThat(actual: FloatArray) = AssertionEntryPoint.that(actual)

/**
 * Starts an assertion chain about the array [actual].
 */
fun assertThat(actual: DoubleArray) = AssertionEntryPoint.that(actual)
// Keep in sync with AssertionEntryPoint.kt. Validated by EntryPointsKeptInSyncTest.

/**
 * Creates a block of grouped assertions.
 *
 * Within an `assertAll` block, all assertions are run, and if any fail, all failures are deferred to the end of the
 * block and reported all at once.
 *
 * For example, a test like:
 * ```
 * val person = personDatabase.query(id = 123)
 * assertAll {
 *   that(person.name).isEqualTo("Bob")
 *   that(person.age).isEqualTo(45)
 *   that(person.id).isEqualTo(123)
 * }
 * ```
 *
 * could output something like:
 *
 * ```
 * Grouped assertions had 2 failure(s)
 *
 * Failure 1:
 * Two objects were not equal
 *
 * Expected: "Bob"
 * But was : "Alice"
 * At      : org.example.DatabaseTest.queryPerson$lambda$0(DatabaseTest.kt:47)
 *
 * Failure 2:
 * Two objects were not equal
 *
 * Expected: 45
 * But was : 30
 * At      : org.example.DatabaseTest.queryPerson$lambda$0(DatabaseTest.kt:48)
 * ```
 *
 * WARNING: Only failed assertions are deferred: if [block] throws, the exception propagates as usual, and the failures
 * collected before it are not reported. Inside the block, prefer safe calls (`?.`) to `!!`, so a missing value won't
 * end the block with an NPE, e.g. `that(person.address?.city).isEqualTo("Paris")`.
 */
fun assertAll(summary: String? = null, block: AssertAllScope.() -> Unit) {
    val assertAllScope = AssertAllScope(summary)
    assertAllScope.block()
    assertAllScope.strategy.handleNow()
}

/**
 * The receiver of an [assertAll] block.
 *
 * You can start multiple assertion chains within it, e.g. using `that(...)`, and if any of them trigger a failure,
 * their report will be deferred until the block ends (instead of throwing right away).
 */
class AssertAllScope internal constructor(summary: String?) : AssertionEntryPoint {
    internal val strategy = AssertAllStrategy(summary)

    override fun <S : Reportable> prepare(subject: S): S {
        subject.strategy = strategy
        return subject
    }

    /**
     * Create an assertion chain that includes [message] in its failure reports, e.g.
     * `withMessage("IDs should match").that(item1.id).isEqualTo(item2.id)`.
     *
     * @see assertWithMessage
     */
    fun withMessage(message: String) = MessageEntryPoint(message, strategy)

    // region prevent calling methods invalid in assertAll scope

    // The members in this region shadow the top-level functions of the same name inside an `assertAll` block, turning
    // calls to them into compile errors. Users trying to use them probably did it by accident out of habit, but if
    // done, each one would have thrown right away, ending the block and losing any other failures collected so far.

    /** Dummy function to protect against people calling the wrong method out of habit. */
    @Deprecated(
        "`assertThat` is not allowed inside `assertAll`. Use `that` instead.",
        ReplaceWith("that(actual)"),
        level = DeprecationLevel.ERROR,
    )
    fun assertThat(@Suppress("unused") actual: Any?): Nothing = throw UnsupportedOperationException()

    /** Dummy function to protect against people calling the wrong method out of habit. */
    @Deprecated(
        "`assertWithMessage` is not allowed inside `assertAll`. Use `withMessage` instead.",
        ReplaceWith("withMessage(message)"),
        level = DeprecationLevel.ERROR,
    )
    fun assertWithMessage(@Suppress("unused") message: String): Nothing = throw UnsupportedOperationException()

    /** Dummy function to protect against people calling the wrong method out of habit. */
    @Suppress("DeprecatedCallableAddReplaceWith") // No one-size-fits-all suggestion for this mistake
    @Deprecated(
        "`assertAll` blocks can't be nested. Put inner checks directly in the outer block instead.",
        level = DeprecationLevel.ERROR,
    )
    fun assertAll(
        @Suppress("unused") summary: String? = null,
        @Suppress("unused") block: AssertAllScope.() -> Unit,
    ): Nothing = throw UnsupportedOperationException()

    // endregion
}

/**
 * Creates an assertion with a message that describes it, which can be useful for providing more context to a failure.
 *
 * For example:
 *
 * ```
 * assertWithMessage("IDs should match").that(item1.id).isEqualTo(item2.id)
 * ```
 *
 * could generate output like:
 *
 * ```
 * Two objects were not equal
 *
 * Message : IDs should match
 * Expected: 672528
 * But was : 187974
 * ```
 *
 * Without that message, you might just see a test failure that showed two random numbers not being the same, which
 * would require the developer to dig into the test to understand what was being compared.
 *
 * Note that the example above is functionally identical to:
 *
 * ```
 * assertThat(item1.id).withMessage("IDs should match").isEqualTo(item2.id)
 * ```
 *
 * but the `assertWithMessage` approach is provided as it reads a lot more naturally and doesn't obscure the check by
 * jamming a long message in the middle of the assertion. In fact, despite being syntax sugar, you should prefer
 * using `assertWithMessage` over `withMessage` for this reason.
 */
fun assertWithMessage(message: String) = MessageEntryPoint(message)

/**
 * An entry point whose assertion chains include a message in their failure reports, as returned by
 * [assertWithMessage].
 */
class MessageEntryPoint internal constructor(
    private val message: String,
    private val strategyOverride: FailureStrategy? = null,
) : AssertionEntryPoint {
    override fun <S : Reportable> prepare(subject: S): S {
        subject.message = message
        strategyOverride?.let { subject.strategy = it }
        return subject
    }
}

/**
 * Asserts that [block] throws an exception of type [T], and returns it so further assertions can be made against it.
 *
 * A failure always throws an [AssertionError] right away, even inside [assertAll], since there's no exception to
 * return.
 *
 * @param message If set, include a custom message in the final assertion.
 */
// NOTE: `block` returns `Any?` and not `Unit` so that it will consume any intermediate value generated by any code it
// calls. This is useful because when a user calls a method expecting it to throw as a side effect, they often won't
// care about the resulting value because it will never actually get returned before crashing. Starting in Kotlin 2.3.0,
// users can start opting into warnings for code that doesn't use returned values, which would require ugly `val _ = `
// code (such as `assertThrows { val _ = explode() }`) to suppress it.
// See also: https://github.com/varabyte/truthish/issues/13
@IgnorableReturnValue
inline fun <reified T : Throwable> assertThrows(message: String? = null, block: () -> Any?): T {
    val unexpectedException = try {
        val _ = block()
        null
    }
    catch (t: Throwable) {
        if (t is T) return t
        t
    }

    val (summary, details) = if (unexpectedException == null) {
        Summaries.EXPECTED_EXCEPTION to DetailsFor.expected(T::class)
    }
    else {
        Summaries.EXPECTED_EXCEPTION_TYPE to DetailsFor.expectedActual(T::class, unexpectedException::class)
    }
    if (message != null) details.addMessage(message)
    val report = Report(summary, details)

    // Keep the unexpected exception as the cause, since its message and stack trace are usually what's needed to debug
    throw AssertionError(report.toString(), unexpectedException)
}
