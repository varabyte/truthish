package com.varabyte.truthish.subjects

import com.varabyte.truthish.Correspondence
import com.varabyte.truthish.failure.Reportable

/**
 * Assertions about a map whose values are compared using a [Correspondence] (while its keys are still compared with
 * direct equality).
 *
 * Like [MapSubject], mismatched entries are paired by key by default.
 */
class MapCorrespondenceSubject<K, V, E> internal constructor(
    parent: Reportable,
    actual: IterableSnapshot<Pair<K, V>>,
    correspondence: Correspondence<V, E>,
) : CorrespondenceSubject<Pair<K, V>, Pair<K, E>>(
    parent,
    actual,
    Correspondence(correspondence.description) { actual, expected ->
        actual.first == expected.first && correspondence.compare(actual.second, expected.second)
    },
    pairing = { actual, expected -> actual.first == expected.first },
)
