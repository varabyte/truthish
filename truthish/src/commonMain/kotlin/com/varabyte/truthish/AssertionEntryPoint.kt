package com.varabyte.truthish

import com.varabyte.truthish.failure.Reportable
import com.varabyte.truthish.subjects.*

/**
 * Where an assertion chain starts, via `that(...)`.
 *
 * This interface is shared by every different system for beginning a fluent assertion chain, e.g. all calls to
 * [assertThat], inside [assertAll], or after [assertWithMessage].
 *
 * Each entry point prepares its subjects with some shared setup, like a deferred failure strategy or a message, via
 * [prepare].
 *
 * To add support for a custom subject, write a `that` extension that passes it to [prepare]:
 * ```
 * fun AssertionEntryPoint.that(person: Person) = prepare(PersonSubject(person))
 * ```
 *
 * Then add a top-level `assertThat` that uses the [Default] entry point:
 * ```
 * fun assertThat(person: Person) = AssertionEntryPoint.that(person)
 * ```
 *
 * Your subject then works everywhere the built-in ones do:
 * ```
 * assertThat(alice).hasName("Alice")
 * assertAll {
 *     that(bob).hasName("Bob")
 *     that(bob.age).isAtLeast(18)
 * }
 * assertWithMessage("This user was renamed").that(charles).hasName("Charlie")
 * ```
 */
interface AssertionEntryPoint {
    /** The entry point behind the top-level `assertThat` functions. */
    companion object Default : AssertionEntryPoint {
        override fun <S : Reportable> prepare(subject: S) = subject
    }

    /** Applies this entry point's setup to [subject] and returns it. */
    fun <S : Reportable> prepare(subject: S): S
}

/**
 * Starts an assertion chain about the value [actual] from [this entry point][AssertionEntryPoint].
 */
fun <T> AssertionEntryPoint.that(actual: T) = prepare(Subject(actual))

/**
 * Starts an assertion chain about the iterable [actual] from [this entry point][AssertionEntryPoint].
 */
fun <T> AssertionEntryPoint.that(actual: Iterable<T>) = prepare(IterableSubject(actual))

/**
 * Starts an assertion chain about the map [actual] from [this entry point][AssertionEntryPoint].
 */
fun <K, V> AssertionEntryPoint.that(actual: Map<K, V>) = prepare(MapSubject(actual))

/**
 * Starts an assertion chain about the sequence [actual] from [this entry point][AssertionEntryPoint].
 */
fun <T> AssertionEntryPoint.that(actual: Sequence<T>) = prepare(SequenceSubject(actual))

/**
 * Starts an assertion chain about the array [actual] from [this entry point][AssertionEntryPoint].
 */
fun <T> AssertionEntryPoint.that(actual: Array<T>) = prepare(ArraySubject(actual))

/**
 * Starts an assertion chain about the array [actual] from [this entry point][AssertionEntryPoint].
 */
fun AssertionEntryPoint.that(actual: BooleanArray) = prepare(BooleanArraySubject(actual))

/**
 * Starts an assertion chain about the array [actual] from [this entry point][AssertionEntryPoint].
 */
fun AssertionEntryPoint.that(actual: ByteArray) = prepare(ByteArraySubject(actual))

/**
 * Starts an assertion chain about the array [actual] from [this entry point][AssertionEntryPoint].
 */
fun AssertionEntryPoint.that(actual: CharArray) = prepare(CharArraySubject(actual))

/**
 * Starts an assertion chain about the array [actual] from [this entry point][AssertionEntryPoint].
 */
fun AssertionEntryPoint.that(actual: ShortArray) = prepare(ShortArraySubject(actual))

/**
 * Starts an assertion chain about the array [actual] from [this entry point][AssertionEntryPoint].
 */
fun AssertionEntryPoint.that(actual: IntArray) = prepare(IntArraySubject(actual))

/**
 * Starts an assertion chain about the array [actual] from [this entry point][AssertionEntryPoint].
 */
fun AssertionEntryPoint.that(actual: LongArray) = prepare(LongArraySubject(actual))

/**
 * Starts an assertion chain about the array [actual] from [this entry point][AssertionEntryPoint].
 */
fun AssertionEntryPoint.that(actual: FloatArray) = prepare(FloatArraySubject(actual))

/**
 * Starts an assertion chain about the array [actual] from [this entry point][AssertionEntryPoint].
 */
fun AssertionEntryPoint.that(actual: DoubleArray) = prepare(DoubleArraySubject(actual))
// Keep in sync with Truth.kt. Validated by EntryPointsKeptInSyncTest.
