package com.varabyte.truthish.subjects

class ArraySubject<T>(actual: Array<T>) : ElementsSubject<Array<T>, T>(actual) {
    override fun Array<T>.toIterable() = asList()
}

class BooleanArraySubject(actual: BooleanArray) : ElementsSubject<BooleanArray, Boolean>(actual) {
    override fun BooleanArray.toIterable() = asList()
}

class ByteArraySubject(actual: ByteArray) : ElementsSubject<ByteArray, Byte>(actual) {
    override fun ByteArray.toIterable() = asList()
}

class CharArraySubject(actual: CharArray) : ElementsSubject<CharArray, Char>(actual) {
    override fun CharArray.toIterable() = asList()
}

class ShortArraySubject(actual: ShortArray) : ElementsSubject<ShortArray, Short>(actual) {
    override fun ShortArray.toIterable() = asList()
}

class IntArraySubject(actual: IntArray) : ElementsSubject<IntArray, Int>(actual) {
    override fun IntArray.toIterable() = asList()
}

class LongArraySubject(actual: LongArray) : ElementsSubject<LongArray, Long>(actual) {
    override fun LongArray.toIterable() = asList()
}

class FloatArraySubject(actual: FloatArray) : ElementsSubject<FloatArray, Float>(actual) {
    override fun FloatArray.toIterable() = asList()
}

class DoubleArraySubject(actual: DoubleArray) : ElementsSubject<DoubleArray, Double>(actual) {
    override fun DoubleArray.toIterable() = asList()
}
