package io.github.kotlinmania.getrandom

import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import kotlin.test.Test
import kotlin.test.assertTrue

class JvmMultithreadingTest {
    @Test
    fun testMultithreading() {
        val threadCount = 20
        val startGate = CountDownLatch(1)
        val readyGate = CountDownLatch(threadCount)
        val failures = ConcurrentLinkedQueue<String>()
        val threads =
            List(threadCount) { workerIdx ->
                Thread {
                    readyGate.countDown()
                    startGate.await()
                    val v = ByteArray(1000)
                    repeat(100) { iter ->
                        val res = getrandom(v)
                        if (!res.isOk) {
                            failures.add("worker=$workerIdx iter=$iter res=$res")
                        }
                        Thread.yield()
                    }
                }
            }
        threads.forEach(Thread::start)
        readyGate.await()
        startGate.countDown()
        threads.forEach(Thread::join)
        assertTrue(failures.isEmpty(), "multithreaded getrandom failures: $failures")
    }
}
