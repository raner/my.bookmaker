//                                                                            //
// My Bookmaker - Markdown-based creation of printed books                    //
// Copyright (C) 2023 - 2026 Mirko Raner                                      //
//                                                                            //
// This program is free software: you can redistribute it and/or modify       //
// it under the terms of the GNU Affero General Public License as             //
// published by the Free Software Foundation, either version 3 of the         //
// License, or (at your option) any later version.                            //
//                                                                            //
// This program is distributed in the hope that it will be useful,            //
// but WITHOUT ANY WARRANTY; without even the implied warranty of             //
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the               //
// GNU Affero General Public License for more details.                        //
//                                                                            //
// You should have received a copy of the GNU Affero General Public License   //
// along with this program. If not, see <https://www.gnu.org/licenses/>.      //
//                                                                            //
package my.bookmaker.metadata

import com.fasterxml.jackson.dataformat.yaml.YAMLMapper
import com.itextpdf.kernel.geom.AffineTransform
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfReader
import com.itextpdf.text.pdf.PdfConcatenate
import com.itextpdf.text.pdf.PdfPageLabels
import my.bookmaker.processor.Processor
import my.bookmaker.renderer.Renderer
import my.bookmaker.source.Loader
import my.bookmaker.source.Source
import my.bookmaker.source.UrlSource
import my.bookmaker.toc.TableOfContents
import my.bookmaker.utilities.CSSUtilities
import my.bookmaker.utilities.DefaultTitleProcessor
import my.bookmaker.utilities.OptionsUtilities
import my.bookmaker.utilities.TitleProcessor
import org.xhtmlrenderer.css.parser.CSSErrorHandler
import java.io.FileOutputStream
import java.math.BigInteger
import java.net.URI
import java.net.URL
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.Path
import java.security.DigestException
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.logging.Logger
import kotlin.io.path.toPath

/**
 * The (poorly named) {@link Metadata} class currently drives most of the high-level
 * workflow in My Bookmaker.
 *
 * @author Mirko Raner
 */
class Metadata {

    private val titleProcessor: TitleProcessor = DefaultTitleProcessor()
	private val mapper: YAMLMapper = YAMLMapper().apply{findAndRegisterModules()}
    private val logger: Logger

    private val pageLabeling: Map<String, Int> = mapOf(
        "decimal" to PdfPageLabels.DECIMAL_ARABIC_NUMERALS,
        "lower-roman" to PdfPageLabels.LOWERCASE_ROMAN_NUMERALS,
        "upper-roman" to PdfPageLabels.UPPERCASE_ROMAN_NUMERALS,
        "lower-alpha" to PdfPageLabels.LOWERCASE_LETTERS,
        "upper-alpha" to PdfPageLabels.UPPERCASE_LETTERS
    )

    constructor(): this(Logger.getLogger("my.bookmaker.metadata.Metadata"))

    constructor(logger: Logger) {
        this.logger = logger
    }

	fun book(source: Source): Book {
        return mapper.readValue(source.reader, Book::class.java)
    }

    /**
     * Performs all processing steps from Markdown to final PDFs.
     *
     * @param source the {@link Source} for a {@link Book}, which contains all metadata for rendering a book
     */
    fun make(source: Source): TableOfContents {
        return make(book(source), source.loader)
    }

    fun make(book: Book, loader: Loader): TableOfContents {
        val result: Pair<List<ByteArray>, Int> = Pair(listOf(), 1)
        val toc = TableOfContents()
        val renderer = Renderer(toc)
        val processor = Processor()
        val styleSource: Source = loader.source(book.style)
        val errorHandler: CSSErrorHandler = { uri, message -> logger.severe("$uri: $message")}
        val stylesheet = CSSUtilities.stylesheet(styleSource.reader, styleSource.url.toURI(), errorHandler)
        val options = OptionsUtilities.options(stylesheet)
        val chapters = (book.manuscript.chapters?:arrayOf()) + (book.manuscript.appendix?.flatMap{it.chapters.toList()}?: listOf())
        val sections: Pair<List<ByteArray>, Int> = chapters.foldIndexed(result) { index, accumulator, chapter ->
            val chapterSource: Source = if (chapter.url != null) UrlSource(URI(chapter.url!!).toURL()) else loader.source(chapter.file!!)
            val url: URL = chapterSource.url
            val target: Path = loader.source("target").url.toURI().toPath()
            logger.info("Loading chapter content from $url (${chapterSource.contentType})")
            when (chapterSource.contentType) {
                "application/pdf" -> {
                    val digestName = if (chapter.sha256 != null) "SHA-256" else "MD5"
                    val digest: MessageDigest = MessageDigest.getInstance(digestName)
                    val inputStream = DigestInputStream(url.openStream(), digest)
                    val (pageCount, title) = url.openStream().use {
                        PdfDocument(PdfReader(it)).run{
                            Pair(numberOfPages, documentInfo.title)
                        }
                    }
                    val html = processor.blank(pageCount + pageCount.and(1), book, loader)
                    val transform: DoubleArray = (chapter.transformation?:arrayOf(1.0, 0.0, 0.0, 1.0)).toDoubleArray()
                    val transformation = AffineTransform(transform)
                    val (pdf, pages) = renderer.render(html, inputStream, transformation, book.simplex, accumulator.second)
                    val path = target.resolve("$title.pdf")
                    checkContentHash(inputStream.messageDigest, chapter.sha256, chapter.md5)
                    toc.addEntry(titleProcessor.processTitle(title), accumulator.second)
                    Files.createDirectories(path.parent)
                    Files.write(path, pdf)
                    Pair(accumulator.first+pdf, accumulator.second+pages)
                }
                "text/markdown" -> {
                    val output = chapter.file?.replace(Regex("\\.md"), ".pdf")
                    val html = processor.process(loader.source(chapter.file!!).reader, book, loader, index+1)
                    val (pdf, pageCount) = renderer.render(html, book.simplex, accumulator.second)
                    val path = target.resolve(output!!)
                    Files.createDirectories(path.parent)
                    Files.write(path, pdf)
                    Pair(accumulator.first+pdf, accumulator.second+pageCount)
                }
                else -> throw IllegalArgumentException(chapter.file)
            }
        }

        // Create table of contents:
        //
        val noToC: Pair<List<ByteArray>, Int> = listOf<ByteArray>() to 0
        val pdfToC: Pair<List<ByteArray>, Int> = if (book.manuscript.toc != true) noToC else {
            val htmlToC = processor.process(toc.styledToC(5), book, loader, 1, "page: toc;")
            val (pdf, pages) = renderer.render(htmlToC, book.simplex)
            val path = FileSystems.getDefault().getPath("target", "toc.pdf")
            Files.createDirectories(path.parent)
            Files.write(path, pdf)
            listOf(pdf) to pages
        }

        // Combine all section PDFs into a single output PDF:
        //
        val numbering: Numbering = book.numbering?:options.numbering
        val labels = PdfPageLabels().apply {
            if (book.manuscript.toc?:false) {
                addPageLabel(1, pdfPageLabel(numbering.toc))
            }
            addPageLabel(pdfToC.second+1, pdfPageLabel(numbering.body))
        }
        val concatenation = PdfConcatenate(FileOutputStream("target/${book.title}.pdf"), true).apply {
            writer.setPageLabels(labels)
        }
        (pdfToC.first + sections.first).fold(concatenation, ::concatenate).close()
        return toc
    }

    private fun concatenate(concatenate: PdfConcatenate, bytearray: ByteArray): PdfConcatenate =
        concatenate.apply{addPages(com.itextpdf.text.pdf.PdfReader(bytearray.inputStream()))}

    private fun pdfPageLabel(cssCounterStyle: String?): Int {
        return pageLabeling.getOrDefault(cssCounterStyle, PdfPageLabels.DECIMAL_ARABIC_NUMERALS)
    }

    private fun checkContentHash(digest: MessageDigest, sha256: String?, md5: String?) {
        val md: ByteArray = digest.digest()
        val messageDigest = String.format("%0${md.size shl 1}x", BigInteger(1, md))
        if (sha256 != null) {
            checkContentHash("SHA-256", sha256, messageDigest)
            if (md5 != null) {
                logger.warning("Both SHA-256 and MD5 checksums are present - ignoring MD5")
            }
        }
        else if (md5 != null) {
            checkContentHash("MD5", md5, messageDigest)
        }
        else {
            logger.warning("No checksums provided for external sources - build may be nondeterministic!")
        }
    }

    private fun checkContentHash(digestName: String, expected: String, actual: String) {
        if (actual == expected) {
            logger.info("$digestName checksum: $actual\u001b[32m\u2714\u001b[0m")
        }
        else {
            logger.severe("$digestName checksum mismatch: source document has changed")
            logger.severe("expected: $expected")
            logger.severe("actual:   $actual")
            throw DigestException("$digestName checksum mismatch")
        }
    }
}
