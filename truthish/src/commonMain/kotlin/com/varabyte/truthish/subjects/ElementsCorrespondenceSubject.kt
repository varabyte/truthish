package com.varabyte.truthish.subjects

import com.varabyte.truthish.Correspondence

/**
 * Assertions about an [ElementsSubject]'s elements, e.g. an iterable's, compared using a [Correspondence].
 */
class ElementsCorrespondenceSubject<A, E> internal constructor(
    parent: ElementsSubject<*, A>,
    correspondence: Correspondence<A, E>,
) : CorrespondenceSubject<A, E>(parent, correspondence)
