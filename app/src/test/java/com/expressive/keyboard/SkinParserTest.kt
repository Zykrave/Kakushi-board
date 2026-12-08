package com.expressive.keyboard

import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkinParserTest {

    @Test
    fun parsesShadowOffsetBlurAndInnerShadow() {
        val json = JSONObject(
            """
            {
              "keys": {
                "*": {
                  "background": "#FFFFFF",
                  "shadow": 0,
                  "shadowX": 4.0,
                  "shadowY": 4.0,
                  "shadowBlur": 0.0,
                  "shadowColor": "#1A1714",
                  "innerShadow": 6.0,
                  "innerShadowColor": "#33000000",
                  "innerShadowX": 2.0,
                  "innerShadowY": 3.0
                }
              }
            }
            """.trimIndent()
        )
        val skin = SkinParser.parse(json)
        val st = requireNotNull(skin.styles["*"])
        assertEquals(0f, st.shadow)
        assertEquals(4f, st.shadowX)
        assertEquals(4f, st.shadowY)
        assertEquals(0f, st.shadowBlur)
        assertEquals(Color(0xFF1A1714), st.shadowColor)
        assertEquals(6f, st.innerShadow)
        assertEquals(Color(0x33000000), st.innerShadowColor)
        assertEquals(2f, st.innerShadowX)
        assertEquals(3f, st.innerShadowY)
    }

    @Test
    fun parsesNewPatternsAndFontChoices() {
        val patterns = listOf("grain", "grid", "stripes", "scanlines")
        for (p in patterns) {
            val fill = SkinParser.fill(
                JSONObject().apply {
                    put("pattern", p)
                    put("colors", JSONArray(listOf("#F2EBDD", "#DDD3C2")))
                    put("cell", 4.0)
                    put("seed", 1)
                },
                "test"
            )
            assertTrue("Expected Pattern for $p", fill is SkinFill.Pattern)
            assertEquals(p, (fill as SkinFill.Pattern).kind)
        }

        for (font in listOf("typewriter", "editorial", "sketch", "pixel")) {
            val skin = SkinParser.parse(JSONObject("""{"keyboard":{"font":"$font"}}"""))
            assertEquals(font, skin.font)
        }
    }

    @Test
    fun legacySkinLeavesNewFieldsNull() {
        val json = JSONObject(
            """
            {
              "keys": {
                "*": {
                  "background": "#FFFFFF",
                  "shadow": 4.0,
                  "shadowY": 2.0
                }
              }
            }
            """.trimIndent()
        )
        val skin = SkinParser.parse(json)
        val st = requireNotNull(skin.styles["*"])
        assertEquals(4f, st.shadow)
        assertEquals(2f, st.shadowY)
        assertNull(st.shadowX)
        assertNull(st.shadowBlur)
        assertNull(st.innerShadow)
        assertNull(st.innerShadowColor)
        assertNull(st.innerShadowX)
        assertNull(st.innerShadowY)
    }
}
