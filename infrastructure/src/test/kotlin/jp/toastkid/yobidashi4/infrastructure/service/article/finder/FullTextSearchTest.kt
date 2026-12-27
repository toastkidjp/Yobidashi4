/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.infrastructure.service.article.finder

import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import org.apache.lucene.analysis.standard.StandardAnalyzer
import org.apache.lucene.document.Document
import org.apache.lucene.document.Field
import org.apache.lucene.document.StringField
import org.apache.lucene.document.TextField
import org.apache.lucene.index.DirectoryReader
import org.apache.lucene.index.IndexFormatTooOldException
import org.apache.lucene.index.IndexNotFoundException
import org.apache.lucene.index.IndexWriter
import org.apache.lucene.index.IndexWriterConfig
import org.apache.lucene.search.IndexSearcher
import org.apache.lucene.search.Query
import org.apache.lucene.search.ScoreDoc
import org.apache.lucene.search.SearcherManager
import org.apache.lucene.search.TopDocs
import org.apache.lucene.search.TotalHits
import org.apache.lucene.store.ByteBuffersDirectory
import org.apache.lucene.store.FSDirectory
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.MethodSource
import java.io.IOException
import java.nio.file.Files
import java.util.stream.Stream

class FullTextSearchTest {

    private lateinit var searcherManager: SearcherManager

    private lateinit var indexSearcher: IndexSearcher

    private lateinit var fullTextSearch: FullTextSearch

    @BeforeEach
    fun setUp() {
        searcherManager = mockk(relaxed = true)
        indexSearcher = mockk(relaxed = true)

        every { searcherManager.acquire() } returns indexSearcher

        fullTextSearch = FullTextSearch(searcherManager)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @ParameterizedTest
    @CsvSource(
        "Kotlin",
        "?Kotlin",
        "*Kotlin"
    )
    fun testSearchShouldReturnTopDocsWhenMatchExists(searchQueryInput: String) {
        val expectedTopDocs = TopDocs(
            TotalHits(1, TotalHits.Relation.EQUAL_TO),
            arrayOf(ScoreDoc(0, 1.0f))
        )

        every { indexSearcher.search(any<Query>(), 300) } returns expectedTopDocs

        val result = fullTextSearch.search(searchQueryInput)

        assertNotNull(result)
        assertEquals(1, result?.totalHits?.value)

        verify(exactly = 1) { searcherManager.maybeRefresh() }
        verify(exactly = 1) { searcherManager.acquire() }
        verify(exactly = 1) { searcherManager.release(indexSearcher) }
    }

    @Test
    fun testGetDocumentShouldReturnDocumentForGivenScoreDoc() {
        val scoreDoc = ScoreDoc(0, 1.0f)
        val expectedDocument = Document().apply {
            add(StringField("name", "doc1", Field.Store.YES))
            add(TextField("content", "Kotlin content", Field.Store.YES))
        }

        every { indexSearcher.storedFields().document(scoreDoc.doc) } returns expectedDocument

        val document = fullTextSearch.getDocument(scoreDoc)

        assertNotNull(document)
        assertEquals("doc1", document?.get("name"))

        verify(exactly = 1) { searcherManager.acquire() }
        verify(exactly = 1) { searcherManager.release(indexSearcher) }
    }

    @Test
    fun testCloseShouldCloseSearcherManager() {
        fullTextSearch.close()

        verify(exactly = 1) { searcherManager.close() }
    }

    @Test
    fun testMake() {
        val tempDir = Files.createTempDirectory("lucene-test")

        val config = IndexWriterConfig(StandardAnalyzer())
        FSDirectory.open(tempDir).use { realDir ->
            IndexWriter(realDir, config).use { writer ->
                val doc = Document()
                doc.add(TextField("content", "test", Field.Store.YES))
                writer.addDocument(doc)
            }
        }

        mockkStatic(FSDirectory::class, DirectoryReader::class)

        val fsDirectory = mockk<FSDirectory>()
        every { FSDirectory.open(any<java.nio.file.Path>()) } returns fsDirectory
        every { FSDirectory.open(any<java.nio.file.Path>(), any()) } returns fsDirectory

        val directory = ByteBuffersDirectory()
        val writer = IndexWriter(directory, IndexWriterConfig())
        writer.addDocument(Document())
        writer.commit()
        writer.close()

        val directoryReader = DirectoryReader.open(directory)
        every { DirectoryReader.open(any<org.apache.lucene.store.Directory>()) } returns directoryReader

        FullTextSearch.make(tempDir)

        verify { FSDirectory.open(tempDir) }
    }

    @ParameterizedTest
    @MethodSource("provideExceptions")
    fun testMakeWithExceptionCase(exception: Exception) {
        val tempDir = Files.createTempDirectory("lucene-test")

        val config = IndexWriterConfig(StandardAnalyzer())
        FSDirectory.open(tempDir).use { realDir ->
            IndexWriter(realDir, config).use { writer ->
                val doc = Document()
                doc.add(TextField("content", "test", Field.Store.YES))
                writer.addDocument(doc)
            }
        }

        mockkStatic(FSDirectory::class, DirectoryReader::class)
        mockkObject(FinderIndexFolder)
        every { FinderIndexFolder.deleteRecursively() } just Runs

        //val fsDirectory = mockk<FSDirectory>()
        val fsDirectory = mockk<FSDirectory>()
        every { FSDirectory.open(any<java.nio.file.Path>()) } returns fsDirectory
        every { FSDirectory.open(any<java.nio.file.Path>(), any()) } returns fsDirectory
        every { fsDirectory.close() } just Runs

        val directory = ByteBuffersDirectory()
        val writer = IndexWriter(directory, IndexWriterConfig())
        writer.addDocument(Document())
        writer.commit()
        writer.close()

        every { DirectoryReader.open(any<org.apache.lucene.store.Directory>()) } throws exception

        try {
            FullTextSearch.make(tempDir)
        } catch (_: Exception) {
            // No-op
        }

        verify { FSDirectory.open(tempDir) }
        verify { fsDirectory.close() }
        verify { FinderIndexFolder.deleteRecursively() }
    }

    companion object {

        @JvmStatic
        fun provideExceptions(): Stream<IOException?> {
            return Stream.of(
                IndexFormatTooOldException("test", 9, 1, 8),
                IndexNotFoundException("no segments* file found")
            );
        }

    }

}