package com.example.shapes

import com.example.shapes.clients.CatalogClient
import com.example.shapes.clients.DownloadProgress
import com.example.shapes.clients.SearchClient
import com.example.shapes.clients.SearchClientMock
import com.example.shapes.models.Book
import java.util.concurrent.CancellationException
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.future.await
import kotlinx.coroutines.runBlocking
import org.swift.swiftkit.core.SwiftErrorException

class ClientsTest {
    private val books = arrayOf(Book.getDefault())

    @Test
    fun asyncRequirementsReturnFutures() {
        val search: SearchClient = SearchClientMock.init("mock", books)
        assertEquals("search mock", search.name)
        assertEquals("mock", search.id)
        assertEquals(1, search.search("untitled").get(5, TimeUnit.SECONDS).size)
        assertEquals(0, runBlocking { search.search("cosmos").await() }.size)
    }

    @Test
    fun swiftErrorsArriveWrapped() {
        val search: SearchClient = SearchClientMock.init("mock", books)
        val error = assertFailsWith<ExecutionException> { search.search("").get(5, TimeUnit.SECONDS) }
        // `LibraryError` isn't extracted, so the error is a generic Swift error.
        assertIs<SwiftErrorException>(error.cause)
    }

    @Test
    fun combineBackedState() {
        val progress = DownloadProgress.init()
        assertEquals(0.0, progress.current)
        progress.advance(0.25)
        progress.advance(0.25)
        assertEquals(0.5, progress.current)
        progress.advance(2.0)
        assertEquals(1.0, progress.current)
    }

    @Test
    fun futuresCompleteWhenSwiftDoes() {
        val progress = DownloadProgress.init()
        val waiting = progress.waitUntilComplete()
        progress.advance(1.0)
        waiting.get(5, TimeUnit.SECONDS)
        assertEquals(0, progress.cancellations)
    }

    @Test
    fun cancellingAFutureCancelsTheSwiftTask() {
        val progress = DownloadProgress.init()
        val waiting = progress.waitUntilComplete()
        assertTrue(waiting.cancel(true))
        assertFailsWith<CancellationException> { waiting.get() }
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (progress.cancellations == 0L && System.nanoTime() < deadline) {
            Thread.sleep(10)
        }
        assertEquals(1, progress.cancellations)
    }

    @Test
    fun catalogFromKotlin() {
        // Kotlin can't create a `Shelf` (its initializer takes a `[Book]?`), so the catalog is empty.
        val catalog = CatalogClient.init(arrayOf())
        assertTrue(catalog.toDebugString().contains("CatalogClient"))
    }
}
