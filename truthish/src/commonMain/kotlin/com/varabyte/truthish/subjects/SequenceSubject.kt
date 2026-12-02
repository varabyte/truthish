package com.varabyte.truthish.subjects

/**
 * A sequence under test.
 */
class SequenceSubject<T>(actual: Sequence<T>) : ElementsSubject<Sequence<T>, T>(actual) {
    override fun Sequence<T>.toIterable() = asIterable()
}
