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
package my.bookmaker.metadata

/**
 * The {@link Options} interface captures flags and other configuration values
 * that are typically derived from CSS content.
 *
 * @author Mirko Raner
 */
interface Options {

  /** Generate a table of contents (ToC). **/
  val toc: Boolean

  /** Generate a single-sided (simplex) document without dedicated recto and verso pages. **/
  val simplex: Boolean

  /** Page numbering style for regular pages (e.g., {@code "counter(page)"}). **/
  val pageNumberStyle: String?

  /** Page numbering style for ToC pages (e.g., {@code "counter(page, lower-roman)"}). **/
  val pageNumberStyleToC: String?

  /**
   * Merges another {@link Options} object into an existing one.
   * The different attributes are merged differently, according to rules that make sense
   * for the individual attributes.
   *
   * @param options the new {@link Options} object to be merged into the existing one.
   * @return the result of the merge
   */
  fun merge(options: Options): Options {
    val original = this
    return object: Options {
      override val toc = original.toc.or(options.toc)
      override val simplex = original.simplex.and(options.simplex)
      override val pageNumberStyle: String? = options.pageNumberStyle ?: original.pageNumberStyle
      override val pageNumberStyleToC: String? = options.pageNumberStyleToC ?: original.pageNumberStyleToC
    }
  }
}