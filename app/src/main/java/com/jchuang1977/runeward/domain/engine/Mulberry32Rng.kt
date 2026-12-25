package com.jchuang1977.runeward.domain.engine

import kotlin.math.floor

/**
 * Deterministic Mulberry32 PRNG matching the original Runeward JS implementation.
 */
class Mulberry32Rng(var seed: UInt) {
    fun nextDouble(): Double {
        seed += 0x6d2b79f5u
        var t = seed
        t = (t xor (t shr 15)) * (t or 1u)
        t = t xor (t + ((t xor (t shr 7)) * (t or 61u)))
        return (t xor (t shr 14)).toDouble() / 4294967296.0
    }

    fun nextInt(bound: Int): Int {
        require(bound > 0) { "bound must be positive" }
        return floor(nextDouble() * bound).toInt().coerceIn(0, bound - 1)
    }

    fun <T> pick(items: List<T>): T = items[nextInt(items.size)]

    fun <T> shuffle(items: List<T>): List<T> {
        val result = items.toMutableList()
        for (i in result.lastIndex downTo 1) {
            val j = nextInt(i + 1)
            val tmp = result[i]
            result[i] = result[j]
            result[j] = tmp
        }
        return result
    }
}
