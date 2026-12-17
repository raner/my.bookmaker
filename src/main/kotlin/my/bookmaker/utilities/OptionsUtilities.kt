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

import my.bookmaker.metadata.Numbering
import my.bookmaker.metadata.Options
import my.bookmaker.utilities.CSSUtilities.getMarginBoxProperties
import my.bookmaker.utilities.CSSUtilities.getNamedPageRules
import my.bookmaker.utilities.CSSUtilities.getPropertyValue
import my.bookmaker.utilities.CSSUtilities.hasClassCondition
import my.bookmaker.utilities.CSSUtilities.hasPseudoPage
import org.xhtmlrenderer.css.sheet.Stylesheet

/**
 * The {@link OptionsUtilities} singleton extracts certain rendering options from
 * a CSS {@link Stylesheet}.
 *
 * @author Mirko Raner
 */
object OptionsUtilities {

    fun options(stylesheet: Stylesheet): Options {

        val tocRule = stylesheet.hasClassCondition("toc")
        val noLeftOrRightPages = !stylesheet.hasPseudoPage("left") && !stylesheet.hasPseudoPage("right")
        val regex = """counter\(page,?([a-z-]*)\)?""".toRegex()
        val numbering: List<String> = listOf("toc", null).map { name ->
            val pageRules = stylesheet.getNamedPageRules(name)
            val contents: List<String> = pageRules
                .flatMap{it.getMarginBoxProperties().values}
                .flatten()
                .filter{it.propertyName == "content"}
                .flatMap{getPropertyValue(it)}
            val pageCounters = contents
                .filter{it.startsWith("counter(page")}
                .map{regex.find(it)?.groupValues?.get(1)?:""}
            pageCounters.firstOrNull()?:""
        }
        return object: Options {
            override val toc = tocRule
            override val simplex = noLeftOrRightPages
            override val numbering = object: Numbering {
                override val toc = numbering[0]
                override val body = numbering[1]
            }
        }
    }
}