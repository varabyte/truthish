package com.varabyte.truthish.subjects

import com.varabyte.truthish.Correspondence
import com.varabyte.truthish.failure.Reportable

/**
 * Assertions about an [ElementsSubject]'s elements, e.g. an iterable's, compared using a [Correspondence].
 */
class ElementsCorrespondenceSubject<A, E> internal constructor(
    parent: Reportable,
    actual: IterableSnapshot<A>,
    correspondence: Correspondence<A, E>,
) : CorrespondenceSubject<A, E>(parent, actual, correspondence, pairing = null)
