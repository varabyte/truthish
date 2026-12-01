package com.varabyte.truthish.subjects

/**
 * A subject for a value of container type [C], e.g. a map or an iterable, that holds elements of type [T].
 *
 * This class is extended with assertions about which elements it holds, e.g. `contains` or `containsExactly`.
 *
 * @param pairing Optional predicate for whether an actual element is probably the one a missing element was meant to
 *   be, e.g. map entries with the same key, so failure reports show the two together.
 */
// The constructor taking `pairing` is intentionally internal to prevent API misuse for third-party code. Biggest
// concern would be a Subject subclass with a default pairing without the ability to register mismatch explainers.
abstract class ContainmentSubject<C, T> internal constructor(
    actual: C,
    pairing: ((actual: T, expected: T) -> Boolean)?,
) : Subject<C>(actual) {
    protected constructor(actual: C) : this(actual, pairing = null)

    /**
     * Returns this container's elements as an iterable, the one form that every containment check works with.
     *
     * Subclasses should pick an element type that's easy to write expected values for, e.g. a map should convert into
     * an iterable of `key to value` pairs, so that a test can say `assertThat(map).contains('a' to 97)`.
     */
    protected abstract fun C.toIterable(): Iterable<T>

    // Lazy, so that `toIterable` only runs after subclasses finish initializing
    internal val actualSnapshot by lazy { IterableSnapshot(actual.toIterable()) }

    internal val asserter by lazy {
        ContainmentAsserter<T, T>(
            this,
            actualSnapshot,
            ElementComparison.Equality,
            pairer = pairing?.let { ContainmentAsserter.MismatchPairer(it) },
        )
    }
}
