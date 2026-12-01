package com.varabyte.truthish.subjects

/**
 * A subject for a value of container type [C], e.g. a map or an iterable, that holds elements of type [T].
 *
 * This class is extended with assertions about which elements it holds, e.g. `contains` or `containsExactly`.
 *
 * The passed in collection is snapshotted, meaning they are read only once, which is important since some collections
 * can't be read twice (e.g. a sequence).
 *
 * @param pairing How mismatched elements are paired by default, if at all. See [ContainmentAsserter].
 */
abstract class ContainmentSubject<C, T> internal constructor(
    actual: C,
    pairing: ((actual: T, expected: T) -> Boolean)?,
) : Subject<C>(actual) {
    /**
     * The elements of this container, as the checks see them.
     *
     * IMPORTANT: This method is called while this base class is being constructed, before any subclass state is
     * initialized, so it should only use its receiver.
     */
    protected abstract fun C.toIterable(): Iterable<T>

    internal val actualSnapshot = IterableSnapshot(actual.toIterable())

    internal val asserter = ContainmentAsserter<T, T>(
        this,
        actualSnapshot,
        ElementComparison.Equality,
        pairer = pairing?.let { ContainmentAsserter.MismatchPairer(it) },
    )
}
