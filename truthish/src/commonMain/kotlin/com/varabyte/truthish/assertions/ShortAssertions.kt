package com.varabyte.truthish.assertions

import com.varabyte.truthish.subjects.Subject
import com.varabyte.truthish.subjects.derivedFrom

// Shorts do not have their own range type (`1.toShort()..10.toShort()` is an `IntRange`), so check as an int
/**
 * Asserts that the value is in [range] (inclusive).
 */
fun Subject<Short>.isIn(range: IntRange) = Subject(actual.toInt()).derivedFrom(this).isIn(range)

/**
 * Asserts that the value isn't in [range] (inclusive).
 */
fun Subject<Short>.isNotIn(range: IntRange) = Subject(actual.toInt()).derivedFrom(this).isNotIn(range)
