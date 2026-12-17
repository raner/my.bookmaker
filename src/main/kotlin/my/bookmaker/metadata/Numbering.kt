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
 * The {@link Numbering} interface captures page numbering styles for the table
 * of contents and the main body. The interface is intended to be used with
 * CSS-style counter names according to
 * <a href="https://www.w3.org/TR/css-counter-styles-3/#predefined-counters">section
 * 6 of the W3C recommendation</a>.
 *
 * For example:
 * <ul>
 *  <li>decimal</li>
 *  <li>decimal-leading-zero</li>
 *  <li>arabic-indic</li>
 *  <li>telugu</li>
 *  <li>lower-roman</li>
 *  <li>upper-roman</li>
 *  <li>lower-alpha</li>
 *  <li>upper-alpha</li>
 * </ul>
 *
 * @author Mirko Raner
 */
interface Numbering {

  /** Page numbering style for the table of contents. **/
  val toc: String?

  /** Page numbering style for the body. **/
  val body: String?
}