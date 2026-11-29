package com.varabyte.truthish.subjects

/**
 * Assertions about a collection whose mismatched elements are paired with the expected elements they were meant to be,
 * so failures show each wrong element next to its expected one.
 *
 * Failures are reported through the collection's subject, so any message, name and failure strategy (e.g. inside
 * `assertAll`) applied to the parent still apply here.
 */
class PairedSubject<A, E> internal constructor(internal val asserter: ContainmentAsserter<A, E>)
