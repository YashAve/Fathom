package com.development.playground

class Chat {
    private lateinit var title: String
    fun load() { title = "value" }
    fun describe() = if (::title.isInitialized) "loading $title" else "loading"
}