package com.example.shapes

import com.example.shapes.clients.CatalogClient
import com.example.shapes.dependencies.AppState
import com.example.shapes.dependencies.Dependencies
import com.example.shapes.dependencies.Loan
import com.example.shapes.dependencies.Reader
import com.example.shapes.models.Book
import java.util.Optional
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import org.swift.swiftkit.core.SwiftErrorException

class DependenciesTest {
    @Test
    fun asyncFunctionsTakingEntities() {
        val state = AppState.init()
        val book = Book.getDefault()
        val error = assertFailsWith<ExecutionException> { state.borrow(book).get(5, TimeUnit.SECONDS) }
        assertIs<SwiftErrorException>(error.cause)

        state.connect(Optional.of(Reader.init("Ada"))).get(5, TimeUnit.SECONDS)
        assertEquals("Ada", state.reader.orElseThrow().name)
        assertEquals(14, state.borrow(book).get(5, TimeUnit.SECONDS).days)
        state.connect(Optional.empty()).get(5, TimeUnit.SECONDS)
        assertFalse(state.reader.isPresent)
    }

    @Test
    fun previewDependencies() {
        val dependencies = Dependencies.preview()
        assertFalse(dependencies.state.reader.isPresent)
        dependencies.state.load(CatalogClient.init(arrayOf()))

        val loan = Loan.init(Book.getDefault(), 7)
        assertEquals("Untitled", loan.book.title)
        assertEquals(7, loan.days)
    }
}
