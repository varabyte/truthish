package com.varabyte.truthish

import com.varabyte.truthish.assertions.comparingElementsUsing
import com.varabyte.truthish.assertions.explainingMismatchesWith
import com.varabyte.truthish.assertions.pairingMismatchesWhen
import com.varabyte.truthish.subjects.ElementsSubject
import com.varabyte.truthish.subjects.PairedSubject

/**
 * A [Correspondence] bundled with how to pair and explain its mismatches, so it can be shared across tests.
 *
 * For example, to check warnings against the fragments each one should contain:
 * ```
 * // With a plain Correspondence
 * val containsAll = Correspondence<String, List<String>>("contains every string in") { warning, fragments ->
 *     fragments.all { it in warning }
 * }
 *
 * assertThat(warnings)
 *     .comparingElementsUsing(containsAll)
 *     // Every other assertion using containsAll needs to also specify the pairing logic.
 *     .pairingMismatchesWhen { warning, fragments -> fragments.any { it in warning } }
 *     .explainingMismatchesWith { warning, fragments -> "is missing ${fragments.filterNot { it in warning }}" }
 *     .containsExactly(expectedFragments)
 *
 * // With a PairingCorrespondence
 * val containsAll = PairingCorrespondence(
 *     Correspondence<String, List<String>>("contains every string in") { warning, fragments ->
 *         fragments.all { it in warning }
 *     },
 *     pairer = { warning, fragments -> fragments.any { it in warning } },
 *     explainer = { warning, fragments -> "is missing ${fragments.filterNot { it in warning }}" },
 * )
 *
 * assertThat(warnings)
 *     .comparingElementsUsing(containsAll)
 *     .containsExactly(expectedFragments)
 * ```
 *
 * @param pairer See [ElementsSubject.pairingMismatchesWhen].
 * @param explainer See [PairedSubject.explainingMismatchesWith].
 *
 * @see ElementsSubject.comparingElementsUsing
 */
class PairingCorrespondence<in A, in E>(
    val correspondence: Correspondence<A, E>,
    val pairer: (actual: A, expected: E) -> Boolean,
    val explainer: MismatchExplainer<A, E>? = null,
)
