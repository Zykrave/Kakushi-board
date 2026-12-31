package com.expressive.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class KaomojiCategory(val id: String, val title: String, val items: List<String>)

object KaomojiCatalog {
    val categories = listOf(
        KaomojiCategory("happy", "Happy", listOf(
            "(＾▽＾)", "(*^▽^*)", "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧", "(o^▽^o)", "(⌒‿⌒)",
            "ヽ(´▽`)/", "(≧◡≦)", "(☆▽☆)", "(●'◡'●)", "ヾ(＾-＾)ノ",
            "(◠‿◠)", "(*≧ω≦*)"
        )),
        KaomojiCategory("love", "Love", listOf(
            "(♡˙︶˙♡)", "(´,,•ω•,,)♡", "(づ｡◕‿‿◕｡)づ", "(♥ω♥*)", "( ˘ ³˘)♥",
            "(◍•ᴗ•◍)❤", "(つ✧ω✧)つ", "♡(ŐωŐ人)", "(っ˘з(˘⌣˘ )", "(｡♥‿♥｡)",
            "(´∀｀)♡", "♥╣[-_-]╠♥"
        )),
        KaomojiCategory("shrug", "Shrug", listOf(
            "¯\\_(ツ)_/¯", "¯\\(°_o)/¯", "┐(￣∀￣)┌", "乁( •_• )ㄏ", "┐(︶▽︶)┌",
            "¯\\_(⊙_ʖ⊙)_/¯", "ʅ(́◡◝)ʃ", "╮(╯▽╰)╭", "乁( ⁰͡ Ĺ̯ ⁰͡ ) ㄏ", "┐(´ー｀)┌"
        )),
        KaomojiCategory("sad", "Sad", listOf(
            "(╥﹏╥)", "(つ﹏⊂)", "(ಥ﹏ಥ)", "(；へ：)", "(T_T)",
            "(´；ω；`)", "(っ˘̩╭╮˘̩)っ", "(μ_μ)", "(｡•́︿•̀｡)", "(｡╯︵╰｡)",
            "ಥ_ಥ", "(;´༎ຶД༎ຶ`)"
        )),
        KaomojiCategory("angry", "Angry", listOf(
            "(╯°□°)╯︵ ┻━┻", "┬─┬ノ( º _ ºノ)", "(ノಠ益ಠ)ノ", "(╬ಠ益ಠ)", "(¬_¬)",
            "(눈_눈)", "(ง •̀_•́)ง", "(҂` ﾛ ´)凸", "ಠ_ಠ", "(#`Д´)",
            "┻━┻ ︵ヽ(`Д´)ﾉ︵ ┻━┻", "(ಠ_ಠ)"
        )),
        KaomojiCategory("cute", "Cute", listOf(
            "(◕‿◕✿)", "(=^･ω･^=)", "ʕ•ᴥ•ʔ", "(ᵔᴥᵔ)", "(・∀・)",
            "UwU", "OwO", "(｡･ω･｡)", "(≧ω≦)", "(•ω•)",
            "(✿◠‿◠)", "૮ ˶ᵔ ᵕ ᵔ˶ ა"
        )),
        KaomojiCategory("action", "Action", listOf(
            "(ง'̀-'́)ง", "ε=ε=┌(;￣▽￣)┘", "(☞ﾟヮﾟ)☞", "☜(ﾟヮﾟ☜)", "(－_－) zzZ",
            "( •_•)>⌐■-■", "(⌐■_■)", "┬┴┬┴┤(･_├┬┴┬┴", "(づ￣ ³￣)づ", "＼(ﾟｰﾟ＼)",
            "(ﾉ´ヮ`)ﾉ*: ･ﾟ", "ヾ(⌐■_■)ノ♪"
        ))
    )
}

enum class FancyStyle(val id: String, val label: String, val sample: String) {
    NORMAL("normal", "Normal", "Normal"),
    BOLD("bold", "Bold", "𝐁𝐨𝐥𝐝"),
    ITALIC("italic", "Italic", "𝐼𝑡𝑎𝑙𝑖𝑐"),
    BOLD_ITALIC("bold_italic", "Bold Italic", "𝑩𝒐𝒍𝒅 𝑰𝒕𝒂𝒍𝒊𝒄"),
    MONO("mono", "Monospace", "𝙼𝚘𝚗𝚘"),
    SCRIPT("script", "Script", "𝒮𝒸𝓇𝒾𝓅𝓉"),
    FRAKTUR("fraktur", "Fraktur", "𝔉𝔯𝔞𝔨𝔱𝔲𝔯"),
    DOUBLE_STRUCK("double", "Double", "𝔻𝕠𝕦𝕓𝕝𝕖"),
    SMALL_CAPS("small_caps", "Small Caps", "Sᴍᴀʟʟ Cᴀᴘs"),
    CIRCLED("circled", "Circled", "Ⓒⓘⓡⓒⓛⓔⓓ"),
    FULLWIDTH("fullwidth", "Wide", "Ｗｉｄｅ"),
    UPSIDE_DOWN("upside", "Flipped", "pǝddᴉlℲ")
}

object FancyTextCatalog {
    private val SMALL_CAPS_MAP = "ᴀʙᴄᴅᴇғɢʜɪᴊᴋʟᴍɴᴏᴘǫʀsᴛᴜᴠᴡxʏᴢ"
    private val UPSIDE_LOWER = "ɐqɔpǝɟƃɥᴉɾʞlɯuodbɹsʇnʌʍxʎz"
    private val UPSIDE_UPPER = "∀qƆpƎℲפHIſʞ˥WNOԀQɹS┴∩ΛMX⅄Z"
    private val UPSIDE_DIGITS = "0ƖᄅƐㄣϛ9ㄥ86"

    private fun cp(codePoint: Int): String = String(Character.toChars(codePoint))

    fun transformChar(ch: Char, style: FancyStyle): String {
        if (style == FancyStyle.NORMAL) return ch.toString()
        val u = ch - 'A'
        val l = ch - 'a'
        val d = ch - '0'
        return when (style) {
            FancyStyle.NORMAL -> ch.toString()
            FancyStyle.BOLD -> when (ch) {
                in 'A'..'Z' -> cp(0x1D400 + u)
                in 'a'..'z' -> cp(0x1D41A + l)
                in '0'..'9' -> cp(0x1D7CE + d)
                else -> ch.toString()
            }
            FancyStyle.ITALIC -> when (ch) {
                'h' -> "\u210E"
                in 'A'..'Z' -> cp(0x1D434 + u)
                in 'a'..'z' -> cp(0x1D44E + l)
                else -> ch.toString()
            }
            FancyStyle.BOLD_ITALIC -> when (ch) {
                in 'A'..'Z' -> cp(0x1D468 + u)
                in 'a'..'z' -> cp(0x1D482 + l)
                else -> ch.toString()
            }
            FancyStyle.MONO -> when (ch) {
                in 'A'..'Z' -> cp(0x1D670 + u)
                in 'a'..'z' -> cp(0x1D68A + l)
                in '0'..'9' -> cp(0x1D7F6 + d)
                else -> ch.toString()
            }
            FancyStyle.SCRIPT -> when (ch) {
                in 'A'..'Z' -> cp(0x1D4D0 + u)
                in 'a'..'z' -> cp(0x1D4EA + l)
                else -> ch.toString()
            }
            FancyStyle.FRAKTUR -> when (ch) {
                'C' -> "\u212D"
                'H' -> "\u210C"
                'I' -> "\u2111"
                'R' -> "\u211C"
                'Z' -> "\u2128"
                in 'A'..'Z' -> cp(0x1D504 + u)
                in 'a'..'z' -> cp(0x1D51E + l)
                else -> ch.toString()
            }
            FancyStyle.DOUBLE_STRUCK -> when (ch) {
                'C' -> "\u2102"
                'H' -> "\u210D"
                'N' -> "\u2115"
                'P' -> "\u2119"
                'Q' -> "\u211A"
                'R' -> "\u211D"
                'Z' -> "\u2124"
                in 'A'..'Z' -> cp(0x1D538 + u)
                in 'a'..'z' -> cp(0x1D552 + l)
                in '0'..'9' -> cp(0x1D7D8 + d)
                else -> ch.toString()
            }
            FancyStyle.SMALL_CAPS -> when (ch) {
                in 'a'..'z' -> SMALL_CAPS_MAP[l].toString()
                else -> ch.toString()
            }
            FancyStyle.CIRCLED -> when (ch) {
                in 'A'..'Z' -> cp(0x24B6 + u)
                in 'a'..'z' -> cp(0x24D0 + l)
                '0' -> "\u24EA"
                in '1'..'9' -> cp(0x2460 + (ch - '1'))
                else -> ch.toString()
            }
            FancyStyle.FULLWIDTH -> when (ch) {
                ' ' -> "\u3000"
                in '!'..'~' -> cp(0xFF01 + (ch - '!'))
                else -> ch.toString()
            }
            FancyStyle.UPSIDE_DOWN -> when (ch) {
                in 'a'..'z' -> UPSIDE_LOWER[l].toString()
                in 'A'..'Z' -> UPSIDE_UPPER[u].toString()
                in '0'..'9' -> UPSIDE_DIGITS[d].toString()
                '?' -> "¿"
                '!' -> "¡"
                '.' -> "˙"
                ',' -> "'"
                else -> ch.toString()
            }
        }
    }

    fun transform(text: String, style: FancyStyle): String {
        if (style == FancyStyle.NORMAL || text.isEmpty()) return text
        val sb = StringBuilder(text.length * 2)
        for (ch in text) sb.append(transformChar(ch, style))
        return if (style == FancyStyle.UPSIDE_DOWN) sb.reverse().toString() else sb.toString()
    }
}

@Composable
internal fun KaomojiPanel(actions: KeyboardActions, palette: KeyPalette, font: FontFamily) {
    var selectedCat by remember { mutableStateOf(0) }
    val cats = KaomojiCatalog.categories
    val current = cats.getOrElse(selectedCat) { cats.first() }
    Column(Modifier.fillMaxSize().panelSurface(palette)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            cats.forEachIndexed { idx, cat ->
                val sel = idx == selectedCat
                Box(
                    modifier = Modifier
                        .height(32.dp)
                        .clip(CircleShape)
                        .background(if (sel) palette.accentSoft else palette.func)
                        .clickable { selectedCat = idx }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        tr(cat.title),
                        color = if (sel) palette.onAccentSoft else palette.onFunc,
                        fontFamily = font,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 108.dp),
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(current.items) { kaomoji ->
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.letter)
                        .clickable { actions.commitText(kaomoji) }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        kaomoji,
                        color = palette.onLetter,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        MediaBottomBar(ActivePanel.KAOMOJI, actions, palette, font)
    }
}

@Composable
internal fun FancyTextPanel(
    state: KeyboardState,
    actions: KeyboardActions,
    palette: KeyPalette,
    font: FontFamily
) {
    Column(Modifier.fillMaxSize().panelSurface(palette)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    tr("Fancy Text"),
                    color = palette.onLetter,
                    fontFamily = font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    if (state.fancyStyle == FancyStyle.NORMAL) tr("Pick a style to type in Unicode fonts")
                    else "${tr("Active")}: ${state.fancyStyle.sample}",
                    color = palette.muted,
                    fontFamily = font,
                    fontSize = 11.sp
                )
            }
            if (state.fancyStyle != FancyStyle.NORMAL) {
                PillButton(tr("Reset"), palette.func, palette.onFunc, font) {
                    state.fancyStyle = FancyStyle.NORMAL
                }
                Spacer(Modifier.width(6.dp))
            }
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(palette.func)
                    .clickable { actions.togglePanel(ActivePanel.KEYBOARD) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, tr("Close"), tint = palette.onFunc, modifier = Modifier.size(18.dp))
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(FancyStyle.entries) { style ->
                val sel = state.fancyStyle == style
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (sel) palette.accentSoft else palette.letter)
                        .then(
                            if (sel) Modifier.border(1.5.dp, palette.accent, RoundedCornerShape(14.dp))
                            else Modifier
                        )
                        .clickable {
                            state.fancyStyle = style
                            actions.togglePanel(ActivePanel.KEYBOARD)
                        }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        style.sample,
                        color = if (sel) palette.onAccentSoft else palette.onLetter,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (sel) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
