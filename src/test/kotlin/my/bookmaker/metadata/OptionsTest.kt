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

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class OptionsTest {

    companion object {

        val OPTIONS1 = object: Options {
            override val toc = false
            override val simplex = false
            override val pageNumberStyle = null
            override val pageNumberStyleToC = null
        }

        val OPTIONS2 = object: Options {
            override val toc = true
            override val simplex = true
            override val pageNumberStyle = "counter(page)"
            override val pageNumberStyleToC = "counter(page)"
        }
    }

    @Test
    fun mergeToCAndToC() {
        assertTrue(OPTIONS2.merge(OPTIONS2).toc)
    }

    @Test
    fun mergeToCAndNoToC() {
        assertTrue(OPTIONS2.merge(OPTIONS1).toc)
    }

    @Test
    fun mergeNoToCAndToC() {
        assertTrue(OPTIONS1.merge(OPTIONS2).toc)
    }

    @Test
    fun mergeNoToCAndNoToC() {
        assertFalse(OPTIONS1.merge(OPTIONS1).toc)
    }

    @Test
    fun mergeSimplexAndSimplex() {
        assertTrue(OPTIONS2.merge(OPTIONS2).simplex)
    }

    @Test
    fun mergeSimplexAndNonSimplex() {
        assertFalse(OPTIONS2.merge(OPTIONS1).simplex)
    }

    @Test
    fun mergeNonSimplexAndSimplex() {
        assertFalse(OPTIONS1.merge(OPTIONS2).simplex)
    }

    @Test
    fun mergeNonSimplexAndNonSimplex() {
        assertFalse(OPTIONS1.merge(OPTIONS1).simplex)
    }

    @Test
    fun mergePageNumberStyleAndPageNumberStyle() {
        assertEquals("counter(page)", OPTIONS2.merge(OPTIONS2).pageNumberStyle)
    }

    @Test
    fun mergePageNumberStyleAndNoPageNumberStyle() {
        assertEquals("counter(page)", OPTIONS2.merge(OPTIONS1).pageNumberStyle)
    }

    @Test
    fun mergeNoPageNumberStyleAndPageNumberStyle() {
        assertEquals("counter(page)", OPTIONS1.merge(OPTIONS2).pageNumberStyle)
    }

    @Test
    fun mergeNoPageNumberStyleAndNoPageNumberStyle() {
        assertNull(OPTIONS1.merge(OPTIONS1).pageNumberStyle)
    }

    @Test
    fun mergePageNumberStyleToCAndPageNumberStyleToC() {
        assertEquals("counter(page)", OPTIONS2.merge(OPTIONS2).pageNumberStyleToC)
    }

    @Test
    fun mergePageNumberStyleToCAndNoPageNumberStyleToC() {
        assertEquals("counter(page)", OPTIONS2.merge(OPTIONS1).pageNumberStyleToC)
    }

    @Test
    fun mergeNoPageNumberStyleToCAndPageNumberStyleToC() {
        assertEquals("counter(page)", OPTIONS1.merge(OPTIONS2).pageNumberStyleToC)
    }

    @Test
    fun mergeNoPageNumberStyleToCAndNoPageNumberStyleToC() {
        assertNull(OPTIONS1.merge(OPTIONS1).pageNumberStyleToC)
    }
}
