/*
 * Adapted from Jolpai Keyboard (Apache-2.0), https://github.com/Yeamin-Talukder/jolpai-keyboard, commit 1cdf4a0.
 * Modified for Kakushi-board: package name changed to com.expressive.keyboard.bangla,
 * loads AvroPhonetic.json from app/src/main/assets/avro/AvroPhonetic.json, and added verified Kakushi-board pairs.
 */

package com.expressive.keyboard.bangla

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.text.Normalizer

/**
 * Runs the Avro grammar against:
 * 1. the 413 input/expected pairs from the reference parser's tests (rupantor-rs, MPL-2.0;
 *    see app/src/test/resources/avro/NOTICE.txt), and
 * 2. verified Kakushi-board pairs.
 */
class AvroCorpusTest {

    private val engine: PhoneticEngine by lazy {
        val candidates = listOf(
            File("src/main/assets/avro/AvroPhonetic.json"),
            File("app/src/main/assets/avro/AvroPhonetic.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("AvroPhonetic.json not found in src/main/assets/avro/")
        PhoneticEngine(AvroGrammar.parse(file.readText(Charsets.UTF_8)))
    }

    private fun nfc(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFC)

    private fun assertBanglaEquals(expected: String, actual: String) {
        assertEquals(nfc(expected), nfc(actual))
    }

    @Test fun `matches the reference parser on its whole test corpus`() {
        val lines = javaClass.getResourceAsStream("/avro/rupantor-corpus.tsv")!!
            .bufferedReader(Charsets.UTF_8).readLines().filter { it.isNotEmpty() }
        assertEquals(413, lines.size)
        val failures = lines.mapNotNull { line ->
            val (input, expected) = line.split('\t', limit = 2)
            val actual = engine.convert(input)
            if (nfc(actual) == nfc(expected)) null else "'$input' → '$actual' (expected '$expected')"
        }
        assertTrue("${failures.size} mismatches:\n" + failures.joinToString("\n"), failures.isEmpty())
    }

    @Test fun `verified Kakushi-board pairs`() {
        assertBanglaEquals("আমি বাংলায় গান গাই", engine.convert("ami banglay gan gai"))
        assertBanglaEquals("কর্ম", engine.convert("korrm"))
    }

    @Test fun `examples from Jolpai brief`() {
        assertEquals("আমি", engine.convert("ami"))
        assertEquals("বাংলা", engine.convert("bangla"))
        assertEquals("আমার", engine.convert("amar"))
        assertEquals("তুমি", engine.convert("tumi"))
        assertEquals("ভালবাশি", engine.convert("bhalobashi"))
        assertEquals("ভালোবাসি", engine.convert("bhalObasi"))
    }

    @Test fun `conjuncts, fola and reph`() {
        assertEquals("ক্ষ", engine.convert("kkh"))
        assertEquals("প্র", engine.convert("pr"))
        assertEquals("ব্য", engine.convert("by"))
        assertEquals("কর্ম", engine.convert("korrm"))
        assertEquals("করম", engine.convert("korm"))
    }

    @Test fun `digits and punctuation`() {
        assertEquals("২০২৬", engine.convert("2026"))
        assertEquals("।", engine.convert("."))
        assertEquals("৳", engine.convert("$"))
    }
}
