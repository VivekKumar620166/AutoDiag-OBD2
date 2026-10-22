package com.vivek.autodiag.core.common

class RingBuffer<T>(val capacity: Int) {
    init {
        require(capacity > 0) { "Capacity must be positive" }
    }

    @Suppress("UNCHECKED_CAST")
    private val storage: Array<Any?> = arrayOfNulls(capacity)
    private var head = 0
    private var count = 0

    val size: Int get() = count

    fun add(item: T) {
        val tail = (head + count) % capacity
        storage[tail] = item
        if (count == capacity) {
            head = (head + 1) % capacity
        } else {
            count++
        }
    }

    fun snapshot(): List<T> {
        if (count == 0) return emptyList()
        val out = ArrayList<T>(count)
        for (i in 0 until count) {
            @Suppress("UNCHECKED_CAST")
            out.add(storage[(head + i) % capacity] as T)
        }
        return out
    }
}
