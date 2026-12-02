package com.varabyte.truthish.subjects

/**
 * An array under test.
 */
class ArraySubject<T>(actual: Array<T>) : ElementsSubject<Array<T>, T>(actual) {
    override fun Array<T>.toIterable() = asList()
}

/**
 * A `BooleanArray` under test.
 */
class BooleanArraySubject(actual: BooleanArray) : ElementsSubject<BooleanArray, Boolean>(actual) {
    override fun BooleanArray.toIterable() = asList()
}

/**
 * A `ByteArray` under test.
 */
class ByteArraySubject(actual: ByteArray) : ElementsSubject<ByteArray, Byte>(actual) {
    override fun ByteArray.toIterable() = asList()
}

/**
 * A `CharArray` under test.
 */
class CharArraySubject(actual: CharArray) : ElementsSubject<CharArray, Char>(actual) {
    override fun CharArray.toIterable() = asList()
}

/**
 * A `ShortArray` under test.
 */
class ShortArraySubject(actual: ShortArray) : ElementsSubject<ShortArray, Short>(actual) {
    override fun ShortArray.toIterable() = asList()
}

/**
 * An `IntArray` under test.
 */
class IntArraySubject(actual: IntArray) : ElementsSubject<IntArray, Int>(actual) {
    override fun IntArray.toIterable() = asList()
}

/**
 * A `LongArray` under test.
 */
class LongArraySubject(actual: LongArray) : ElementsSubject<LongArray, Long>(actual) {
    override fun LongArray.toIterable() = asList()
}

/**
 * A `FloatArray` under test.
 */
class FloatArraySubject(actual: FloatArray) : ElementsSubject<FloatArray, Float>(actual) {
    override fun FloatArray.toIterable() = asList()
}

/**
 * A `DoubleArray` under test.
 */
class DoubleArraySubject(actual: DoubleArray) : ElementsSubject<DoubleArray, Double>(actual) {
    override fun DoubleArray.toIterable() = asList()
}
