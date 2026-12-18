// port-lint: source lazy.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicUsize
import io.github.kotlinmania.rustlang.core.sync.atomic.Ordering.Relaxed
import io.github.kotlinmania.rustlang.core.sync.atomic.load
import io.github.kotlinmania.rustlang.core.sync.atomic.new
import io.github.kotlinmania.rustlang.core.sync.atomic.store

/**
 * Lazily initialized atomic integer value backed by [AtomicUsize].
 *
 * Useful when rerunning initialization is preferable to locking.
 * [unsyncInit] invokes an init function until it returns a value other than
 * [UNINIT], then caches and returns that value on future calls.
 */
public class LazyUsize {
    private val atomic: AtomicUsize = AtomicUsize.new(UNINIT)

    /**
     * Runs [init] if uninitialized, caching any result other than [UNINIT].
     */
    public fun unsyncInit(init: () -> Usize): Usize {
        var current = atomic.load(Relaxed)
        if (current == UNINIT) {
            current = init()
            atomic.store(current, Relaxed)
        }
        return current
    }

    public companion object {
        /** Sentinel indicating initialization has not completed. */
        public val UNINIT: Usize = Usize.MAX

        internal fun new(): LazyUsize = LazyUsize()
    }
}

/**
 * Identical to [LazyUsize] except storing a boolean flag.
 */
public class LazyBool {
    private val inner: LazyUsize = LazyUsize.new()

    /**
     * Evaluates [init] lazily and caches the resulting boolean.
     */
    public fun unsyncInit(init: () -> Boolean): Boolean =
        inner.unsyncInit { if (init()) Usize.ONE else Usize.ZERO } != Usize.ZERO

    internal companion object {
        internal fun new(): LazyBool = LazyBool()
    }
}
