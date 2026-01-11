package org.pafoid.kboggle.io

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ResourceService() {


    suspend fun loadWordsFromResources(fileName: String): List<String> = withContext(Dispatchers.IO) {
        val classLoader = this::class.java.classLoader
        val inputStream = classLoader.getResourceAsStream(fileName)
            ?: throw IllegalArgumentException("File not found: $fileName")
        println("Loading dictionary")
        inputStream.bufferedReader().readLines()
    }
}