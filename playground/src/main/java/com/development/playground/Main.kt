package com.development.playground

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.measureTimeMillis
import kotlin.time.Duration.Companion.milliseconds

private const val VALUE = 1
lateinit var value: String

suspend fun doSomethingUsefulOne(): Int {
    delay(1000.milliseconds)
    return 13
}

suspend fun doSomethingUsefulTwo(): Int {
    delay(1000.milliseconds)
    return 29
}

suspend fun main() {
    coroutineScope {
        launch {
            delay(100.milliseconds)
            println("notify")
        }
        launch {
            delay(150.milliseconds)
            println("error")
        }
        val time = measureTimeMillis {
            val one = async(start = CoroutineStart.LAZY) { doSomethingUsefulOne() }
            val two = async(start = CoroutineStart.LAZY) { doSomethingUsefulTwo() }
            one.start()
            two.start()
            println("the answer is ${one.await() + two.await()}")
        }
        println("completed in $time milliseconds")
    }
    GlobalScope.launch { }
    println("coroutine has finished")
}

fun maxProfitA(prices: IntArray): Int {
    var best = 0
    for (buy in prices.indices) {
        for (sell in buy + 1 until prices.size) {
            val profit = prices[sell] - prices[buy]
            if (profit > best) best = profit
        }
    }
    return best
}