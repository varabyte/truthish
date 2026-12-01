package com.varabyte.truthish.subjects

/**
 * Assertions about a collection whose mismatched elements are paired with the expected elements they were meant to be,
 * so failures show each wrong element next to its expected one.
 *
 * Failures are reported through the collection's subject, so any message, name and failure strategy (e.g. inside
 * `assertAll`) applied to the parent still apply here.
 *
 * @param C The type of the container the elements came from, so extensions can apply to one kind of container only,
 *   e.g. `containsExactly(mapOf(...))` after pairing a map's entries.
 */
@Suppress("unused") // `C` is only used by extensions, see the KDoc
class PairedSubject<C, A, E> internal constructor(internal val asserter: ContainmentAsserter<A, E>)
