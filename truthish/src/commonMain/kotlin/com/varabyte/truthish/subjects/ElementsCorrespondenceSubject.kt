package com.varabyte.truthish.subjects

import com.varabyte.truthish.Correspondence

/**
 * Assertions about an [ElementsSubject]'s elements, e.g. an iterable's, compared using a [Correspondence].
 *
 * @param C The type of the container the elements came from, so extensions can apply to one kind of container only.
 */
class ElementsCorrespondenceSubject<C, A, E> internal constructor(
    parent: ElementsSubject<C, A>,
    correspondence: Correspondence<A, E>,
) : CorrespondenceSubject<A, E>(parent, correspondence)
