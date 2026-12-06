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
package my.bookmaker.renderer

import com.itextpdf.kernel.geom.AffineTransform
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfPage
import com.itextpdf.kernel.pdf.PdfReader
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.canvas.PdfCanvas
import com.itextpdf.kernel.pdf.xobject.PdfFormXObject
import my.bookmaker.toc.TableOfContents
import my.bookmaker.utilities.IndexedIterator
import org.xhtmlrenderer.pdf.DefaultPDFCreationListener
import org.xhtmlrenderer.pdf.ITextRenderer
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream

class Renderer(private val toc: TableOfContents)
{
    /**
     * Converts HTML into PDF.
     *
     * @param html the HTML content (including a {@code <style>} header)
     * @param simplex {@code true} for single-sided rendering, {@code false} for distinct left/right pages
     * @param pageNumber the page offset (optional, defaults to 1)
     * @return a pair consisting of binary PDF data and a page count
     */
    fun render(html: String, simplex: Boolean, pageNumber: Int = 1): Pair<ByteArray, Int> {
        val renderer = BookmakerITextRenderer(toc, pageNumber)
        val pageCount: Array<Int?> = arrayOfNulls(1)
        val pdf = ByteArrayOutputStream()

        // Remove trailing blank page if page number was already even and book is not in simplex mode:
        //
        if (!simplex) {
            renderer.listener = object : DefaultPDFCreationListener() {
                override fun preOpen(iTextRenderer: ITextRenderer?) {
                    val pages: List<Any?> = renderer.rootBox.layer.pages
                    pageCount[0] = pages.size.and(1.inv())
                    renderer.rootBox.layer.pages = pages.subList(0, pageCount[0] ?: 0)
                }
            }
        }

        // Render contents and create PDF:
        //
        renderer.setDocumentFromString(html)
        renderer.layout()
        renderer.createPDF(pdf, true, pageNumber)
        return Pair(pdf.toByteArray(), pageCount[0]?:0)
    }

    /**
     * Renders a styled HTML source and overlays a secondary PDF document.
     * The resulting output document will have as many pages as either the PDF output
     * produced by rendering the HTML or the secondary PDF document, whichever has
     * fewer pages. The output document will have the same page dimensions as the
     * document produced by rendering the styled HTML.
     *
     * @param html styled HTML content (possibly just empty pages)
     * @param pdfOverlay a secondary PDF document to be overlaid page by page
     * @param transformation an affine transformation for the overlay content
     * @param pageNumber the first page number (defaults to 1)
     * @return a tuple of a PDF input stream and a page count
     **/
    fun render(html: String, pdfOverlay: InputStream, transformation: AffineTransform, simplex: Boolean, pageNumber: Int = 1): Pair<ByteArray, Int> {
        val list: List<Float> = transformation.run {listOf(scaleX, shearY, shearX, scaleY, translateX, translateY)}.map{it.toFloat()}
        val (a, b, c, d, e, f) = list
        val pdf = ByteArrayOutputStream()
        PdfDocument(PdfReader(pdfOverlay)).use {
            overlay: PdfDocument ->
            val (input, pageCount) = render(html, simplex, pageNumber)
            PdfDocument(PdfReader(ByteArrayInputStream(input)), PdfWriter(pdf)).use {
                original: PdfDocument ->
                val iterator: Iterator<PdfPage> = IndexedIterator(original, { it.numberOfPages }, { it: PdfDocument, page -> it.getPage(page + 1) })
                Iterable {iterator}.forEachIndexed { number, page ->
                    if (number < overlay.numberOfPages) {
                        val canvas = PdfCanvas(page.newContentStreamBefore(), page.resources, original)
                        val content: PdfFormXObject = overlay.getPage(number + 1).copyAsFormXObject(original)
                        canvas.addXObjectWithTransformationMatrix(content, a, b, c, d, e, f)
                    }
                }
            }
            return Pair(pdf.toByteArray(), pageCount)
        }
    }

    operator fun <T> List<T>.component6(): T = get(5)
}