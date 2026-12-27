/*
 * Copyright (c) 2025 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.infrastructure.service.article.finder

import org.apache.lucene.analysis.standard.StandardAnalyzer
import org.apache.lucene.document.Document
import org.apache.lucene.document.Field
import org.apache.lucene.document.StringField
import org.apache.lucene.document.TextField
import org.apache.lucene.index.IndexFormatTooOldException
import org.apache.lucene.index.IndexWriter
import org.apache.lucene.index.IndexWriterConfig
import org.apache.lucene.index.Term
import org.apache.lucene.store.Directory
import org.apache.lucene.store.FSDirectory
import org.slf4j.LoggerFactory
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.atomic.AtomicReference
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.name
import kotlin.io.path.nameWithoutExtension
import kotlin.io.path.pathString

class FullTextSearchIndexer(private val indexDirectoryPath: Path) {


    @OptIn(ExperimentalPathApi::class)
    private val writer by lazy {
        val directoryReference: AtomicReference<Directory> = AtomicReference()
        try {
            val directory: Directory = FSDirectory.open(indexDirectoryPath)
            directoryReference.set(directory)

            IndexWriter(directory, IndexWriterConfig(StandardAnalyzer()))
        } catch (_: IndexFormatTooOldException) {
            directoryReference.get()?.close()

            FinderIndexFolder.deleteRecursively()

            val d = FSDirectory.open(indexDirectoryPath)
            IndexWriter(d, IndexWriterConfig(StandardAnalyzer()))
        }
    }

    @Throws(IOException::class)
    private fun getDocument(path: Path): Result<Document> {
        val document = Document()
        val readString = try {
            Files.readString(path)
        } catch (e: IOException) {
            return Result.failure(e)
        }
        val contentField = TextField("content", readString, Field.Store.YES)
        val fileNameField = StringField("name", path.nameWithoutExtension, Field.Store.YES)
        val filePathField = StringField("path", path.pathString, Field.Store.YES)
        document.add(contentField)
        document.add(fileNameField)
        document.add(filePathField)
        return Result.success(document)
    }

    @Throws(IOException::class)
    private fun indexFile(path: Path) {
        val result = getDocument(path)
        if (result.isFailure) {
            LoggerFactory.getLogger(javaClass).warn("Failure on ${path.name}", result.exceptionOrNull())
            return
        }
        writer.updateDocument(Term("path", path.pathString), result.getOrNull())
    }

    @Throws(IOException::class)
    fun createIndex(dataDirPath: Path): Int {
        val indexTargetFilter = IndexTargetFilter(indexDirectoryPath)
        Files.list(dataDirPath)
            .filter(indexTargetFilter::invoke)
            .forEach(::indexFile)
        writer.commit()
        return writer.numRamDocs()
    }

    fun close() {
        writer.close()
    }

}