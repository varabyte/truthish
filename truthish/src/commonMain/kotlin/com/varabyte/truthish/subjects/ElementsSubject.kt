package com.varabyte.truthish.subjects

/**
 * A subject for a value of container type [C] that holds unkeyed elements of type [T], e.g. an iterable.
 *
 * On top of the [ContainmentSubject] checks, this class is extended with assertions that look at the elements one by
 * one.
 */
abstract class ElementsSubject<C, T> internal constructor(actual: C) : ContainmentSubject<C, T>(actual, pairing = null)
