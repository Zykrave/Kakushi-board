package com.expressive.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModEffectsTest {
    private fun option(type: String) = ModOption("x", "x", type, null, min = 0f, max = 10f)

    @Test
    fun presetValuesFitTheOptionType() {
        val toggle = option("toggle")
        assertEquals(true, ModConfig.normalize(toggle, 1.0))
        assertEquals(false, ModConfig.normalize(toggle, 0))
        assertEquals(true, ModConfig.normalize(toggle, "true"))
        val slider = option("slider")
        assertEquals(5f, ModConfig.normalize(slider, 5.0))
        assertEquals(2.5f, ModConfig.normalize(slider, "2,5"))
        assertEquals(10f, ModConfig.normalize(slider, 99))
        assertEquals(null, ModConfig.normalize(slider, "мимо"))
        assertEquals("7", ModConfig.normalize(option("text"), 7))
    }

    @Test
    fun showIfRules() {
        val v = mapOf<String, Any?>("fire" to true, "off" to false, "style" to "cat", "n" to 0f)
        assertTrue(modOptionVisible("", v))
        assertTrue(modOptionVisible("fire", v))
        assertFalse(modOptionVisible("!fire", v))
        assertTrue(modOptionVisible("!off", v))
        assertTrue(modOptionVisible("style=cat", v))
        assertFalse(modOptionVisible("style=dog", v))
        assertFalse(modOptionVisible("n", v))
    }
}
