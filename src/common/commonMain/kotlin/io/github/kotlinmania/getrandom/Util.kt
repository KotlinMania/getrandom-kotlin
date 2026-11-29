// port-lint: source util.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmWriteBytes
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.read

/**
 * Buffer and slice utilities mirroring upstream `util.rs`.
 */
public object Util {
    /**
     * Fills the provided [buffer] with zero bytes.
     */
    public fun uninitSliceFillZero(buffer: ByteArray): ByteArray {
        val uninit = sliceAsUninitMutRust(buffer)
        val initialized = uninitSliceFillZeroRust(uninit)
        for (idx in buffer.indices) {
            buffer[idx] = initialized[idx].toByte()
        }
        return buffer
    }

    /**
     * Slices the byte array as an initialized buffer.
     */
    public fun sliceAssumeInitMut(buffer: ByteArray): ByteArray = buffer

    /**
     * Returns the buffer viewed as uninitialized storage.
     */
    public fun sliceAsUninit(buffer: ByteArray): ByteArray = buffer

    /**
     * Returns the mutable buffer viewed as uninitialized storage.
     */
    public fun sliceAsUninitMut(buffer: ByteArray): ByteArray = buffer

    internal fun <T> sliceAssumeInitMutRust(slice: MutableList<MaybeUninit<T>>): MutableList<T> {
        val result = ArrayList<T>(slice.size)
        for (item in slice) {
            result.add(item.assumeInit())
        }
        return result
    }

    internal fun uninitSliceFillZeroRust(slice: MutableList<MaybeUninit<UByte>>): MutableList<UByte> {
        if (slice.isEmpty()) {
            return mutableListOf()
        }
        val byteLen = slice.size.toLong()
        val nativeAddr = kmAlloc(byteLen, 1L)
        try {
            kmWriteBytes(nativeAddr, 0u, byteLen)
            for (idx in slice.indices) {
                val zeroByte = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                slice[idx] = MaybeUninit.new(zeroByte, PrimitiveLayouts.U8)
            }
        } finally {
            kmDealloc(nativeAddr, byteLen, 1L)
        }
        return sliceAssumeInitMutRust(slice)
    }

    internal fun <T> sliceAsUninitRust(slice: List<T>): List<MaybeUninit<T>> {
        val result = ArrayList<MaybeUninit<T>>(slice.size)
        for (item in slice) {
            result.add(MaybeUninit.new(item))
        }
        return result
    }

    internal fun sliceAsUninitMutRust(slice: ByteArray): MutableList<MaybeUninit<UByte>> {
        val result = ArrayList<MaybeUninit<UByte>>(slice.size)
        for (byteVal in slice) {
            result.add(MaybeUninit.new(byteVal.toUByte(), PrimitiveLayouts.U8))
        }
        return result
    }

    internal fun writeInitializedBytes(
        src: List<MaybeUninit<UByte>>,
        dest: ByteArray,
    ) {
        val count = minOf(src.size, dest.size)
        for (idx in 0 until count) {
            dest[idx] = src[idx].assumeInit().toByte()
        }
    }
}
