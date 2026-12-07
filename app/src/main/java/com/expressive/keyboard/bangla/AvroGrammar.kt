/*
 * Adapted from Jolpai Keyboard (Apache-2.0), https://github.com/Yeamin-Talukder/jolpai-keyboard, commit 1cdf4a0.
 * Modified for Kakushi-board: package name changed to com.expressive.keyboard.bangla,
 * replaced kotlinx.serialization.json with org.json.JSONObject/JSONArray, and added asset-text loader.
 */

package com.expressive.keyboard.bangla

import android.content.Context
import org.json.JSONObject

/**
 * Loads the Avro Phonetic grammar bundled at `assets/avro/AvroPhonetic.json`
 * (MPL-2.0, from OpenBangla's rupantor-rs — see `third_party/rupantor/NOTICE.txt`).
 */
object AvroGrammar {

    const val ASSET_PATH = "avro/AvroPhonetic.json"

    /** Parses the bundled grammar from Android assets. Call off the main/typing path when possible. */
    fun load(context: Context): PhoneticGrammar {
        val text = context.assets.open(ASSET_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parse(text)
    }

    /** Parses grammar JSON in the Avro / rupantor format. */
    fun parse(json: String): PhoneticGrammar {
        val root = JSONObject(json)
        val patternsArr = root.getJSONArray("patterns")
        val patterns = ArrayList<PhoneticPattern>(patternsArr.length())
        for (i in 0 until patternsArr.length()) {
            patterns.add(parsePattern(patternsArr.getJSONObject(i)))
        }
        return PhoneticGrammar(
            patterns = patterns,
            vowels = root.getString("vowel"),
            consonants = root.getString("consonant"),
            caseSensitive = root.getString("casesensitive"),
            numbers = if (root.has("number")) root.getString("number") else "1234567890",
        )
    }

    private fun parsePattern(o: JSONObject): PhoneticPattern {
        val rulesArr = o.optJSONArray("rules")
        val rules = if (rulesArr == null) emptyList() else List(rulesArr.length()) { idx ->
            val rule = rulesArr.getJSONObject(idx)
            val matchesArr = rule.getJSONArray("matches")
            val matches = List(matchesArr.length()) { mIdx -> parseMatch(matchesArr.getJSONObject(mIdx)) }
            PhoneticRule(matches = matches, replace = rule.getString("replace"))
        }
        return PhoneticPattern(
            find = o.getString("find"),
            replace = o.getString("replace"),
            rules = rules,
        )
    }

    private fun parseMatch(o: JSONObject): PhoneticMatch {
        val side = when (val t = o.getString("type")) {
            "prefix" -> PhoneticMatch.Side.PREFIX
            "suffix" -> PhoneticMatch.Side.SUFFIX
            else -> error("Unknown match type '$t'")
        }
        val rawScope = o.getString("scope")
        val negative = rawScope.startsWith("!")
        val scope = when (val s = rawScope.removePrefix("!")) {
            "vowel" -> PhoneticMatch.Scope.VOWEL
            "consonant" -> PhoneticMatch.Scope.CONSONANT
            "punctuation" -> PhoneticMatch.Scope.PUNCTUATION
            "number" -> PhoneticMatch.Scope.NUMBER
            "exact" -> PhoneticMatch.Scope.EXACT
            else -> error("Unknown match scope '$s'")
        }
        return PhoneticMatch(side, scope, negative, o.optString("value", ""))
    }
}
