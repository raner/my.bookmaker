//                                                                            //
// My Bookmaker - Markdown-based creation of printed books                    //
// Copyright (C) 2026 Mirko Raner                                             //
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
package my.bookmaker.utilities

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.xhtmlrenderer.css.parser.CSSErrorHandler
import org.xhtmlrenderer.css.sheet.Stylesheet
import java.nio.file.Paths

class OptionsUtilitiesTest {

    @Test
    fun optionsPageNumberingStyleBody()
    {
        val cssPath = Paths.get("src/test/resources/css/page-number-style.css")
        val utilities = CSSUtilities
        val errorHandler: CSSErrorHandler = { uri, message -> println("$uri: $message")}
        val stylesheet: Stylesheet = utilities.stylesheet(cssPath, errorHandler)
        val options = OptionsUtilities.options(stylesheet)
        assertEquals("", options.numbering.body)
    }

    @Test
    fun optionsPageNumberingStyleToC()
    {
        val cssPath = Paths.get("src/test/resources/css/page-number-style.css")
        val utilities = CSSUtilities
        val errorHandler: CSSErrorHandler = { uri, message -> println("$uri: $message")}
        val stylesheet: Stylesheet = utilities.stylesheet(cssPath, errorHandler)
        val options = OptionsUtilities.options(stylesheet)
        assertEquals("lower-roman", options.numbering.toc)
    }
}