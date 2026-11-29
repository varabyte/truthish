package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.derivedFrom
import com.varabyte.truthish.subjects.Subject

// Shorts do not have their own range type (`1.toShort()..10.toShort()` is an `IntRange`), so check as an int
fun Subject<Short>.isIn(range: IntRange) = Subject(actual.toInt()).derivedFrom(this).isIn(range)
fun Subject<Short>.isNotIn(range: IntRange) = Subject(actual.toInt()).derivedFrom(this).isNotIn(range)
