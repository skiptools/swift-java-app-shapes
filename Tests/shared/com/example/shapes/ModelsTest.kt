package com.example.shapes

import com.example.shapes.models.Availability
import com.example.shapes.models.Book
import com.example.shapes.models.Cover
import com.example.shapes.models.Date
import com.example.shapes.models.Genre
import com.example.shapes.models.ImageCover
import com.example.shapes.models.Message
import com.example.shapes.models.Quantity
import com.example.shapes.models.Rating
import com.example.shapes.models.Scheme
import com.example.shapes.models.TextCover
import com.example.shapes.models.URL
import com.example.shapes.util.Formatting
import com.example.shapes.util.Platform
import com.example.shapes.util.Range64
import java.util.Optional
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import org.swift.swiftkit.core.SwiftArena

class ModelsTest {
    @Test
    fun entitiesAndFoundationValues() {
        // Kotlin can't create a `Book`: its initializer takes a `URL?`. `Book.default` is the only one.
        val book = Book.getDefault()
        assertEquals("0", book.id)
        assertEquals("Untitled", book.title)
        assertEquals(100, book.pages)
        assertTrue(book.genre.getAsFiction().isPresent)
        assertFalse(book.coverURL.isPresent)
        assertEquals(0.0, book.published.timeIntervalSince1970)
        assertFalse(book.rawPayload.isPresent)
    }

    @Test
    fun foundationValuesAreSwiftObjects() {
        val url = URL.init("https://example.com/c.png").orElseThrow()
        assertEquals("https://example.com/c.png", url.absoluteString)
        assertFalse(URL.init("").isPresent)
        assertEquals(java.time.Instant.ofEpochSecond(60), Date.init(60.0).toInstant())
    }

    @Test
    fun overloadsAndClashingNames() {
        val url = URL.init("https://example.com/c.png").orElseThrow()
        assertEquals("image https://example.com/c.png", Cover.init(ImageCover.init(url)).summary)
        assertEquals("https://example.com/c.png", ImageCover.init(url).url.absoluteString)
        assertEquals("Title", TextCover.init("Title").title)
        assertEquals("Untitled", Cover.getPlaceholderTitle())

        val availability = Availability.init(true, "Now")
        assertTrue(availability.isLive)
        assertEquals("Now", availability.title)
        availability.title = "Later"
        assertEquals("Later", availability.title)

        assertEquals(2.5, Quantity.init(2.5).value)
        assertEquals(5, Rating.init(5).stars)
    }

    @Test
    fun javaKeywordsAndObjectMethods() {
        val range = Range64.init(10, 3)
        assertEquals(10, range.long)
        assertEquals(3, range.short)
        assertEquals(7, range.wait_())
        assertEquals(2, Formatting.getDefaultPrecision())
        assertEquals(listOf(", ", " · "), Formatting.getSeparators().toList())
        // No default arguments: Kotlin passes every argument.
        assertEquals("50%", Formatting.percent(0.5, 0))
        assertEquals("12.3%", Formatting.percent(0.1234, 1))
    }

    @Test
    fun enumPayloads() {
        // Exhaustive: the Java `Case` is a sealed interface, so a missing case doesn't compile.
        fun describe(message: Message): String = when (val case = message.getCase(SwiftArena.ofAuto())) {
            is Message.StringCase -> case.arg0
            is Message.ClosedCase -> "closed ${case.code} ${case.reason.orElse("-")}"
            is Message.EventCase -> "${case.name} ${case.metadata.map { it.toString() }.orElse("-")}"
            else -> error("unreachable")
        }
        assertEquals("hello", describe(Message.string("hello")))
        assertEquals("closed 1000 bye", describe(Message.closed(1000, Optional.of("bye"))))
        assertEquals("closed 1001 -", describe(Message.closed(1001, Optional.empty())))
        assertEquals("closed 1000 bye", describe(Message.getGoodbye()))
        assertEquals(Message.Discriminator.CLOSED, Message.getGoodbye().discriminator)
        assertTrue(Message.string("hi").getAsString().isPresent)
    }

    @Test
    fun payloadlessEnums() {
        assertIs<Genre.FictionCase>(Genre.fiction().case)
        assertEquals(Genre.Discriminator.SCIENCE, Genre.science().discriminator)
        assertTrue(Genre.history().getAsHistory().isPresent)
        assertEquals("science", Genre.science().rawValue)
        assertTrue(Genre.init("history").orElseThrow().getAsHistory().isPresent)
        assertFalse(Genre.init("poetry").isPresent)
        assertIs<Scheme.ReleaseCase>(Scheme.release().case)
        assertEquals("debug", Scheme.debug().rawValue)
    }

    @Test
    fun staticHelpers() {
        // ART reports itself as Dalvik.
        assertEquals(if (System.getProperty("java.vm.name") == "Dalvik") "android" else "apple", Platform.name())
    }
}
