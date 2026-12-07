package com.expressive.keyboard

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import kotlin.math.roundToInt

// Страницы «Новое» и «Энергосбережение».

/** Размер клавиатуры в альбомной: и в «Клавишах», и в «Новом». */
@Composable
internal fun LandscapeScaleItem(settings: KeyboardSettings) {
    val context = LocalContext.current
    SliderItem(
        icon = Icons.Rounded.ScreenRotation, title = "Размер клавиатуры в альбомной",
        value = settings.landscapeScale, range = 0.7f..1.8f,
        format = { "${(it * 100).roundToInt()}%" },
        onCommit = { v -> KeyboardPrefs.edit(context) { putFloat("landscape_scale", v) } }
    )
}

@Composable
internal fun WhatsNewPage(onNavigate: (SettingsPage) -> Unit) {
    InfoCard(Icons.Rounded.NewReleases, tr("В версии {0}", BuildConfig.VERSION_NAME.substringBefore('-')))
    SettingsSection("В этом обновлении") {
        ActionItem(
            Icons.Rounded.Palette,
            "Тема Cream Ink и шрифт Manrope",
            "Новый стиль по умолчанию (светлый, тёмный и AMOLED) с тёплой бумажной палитрой и шрифтом Manrope.",
            onClick = { onNavigate(SettingsPage.THEMES) }
        )
        ActionItem(
            Icons.Rounded.AutoAwesome,
            "Анимированные фоны клавиатуры",
            "Четыре живых фона (Лепестки, Дождь, Луна и Чернила), которые автоматически ставятся на паузу в фоне и в режиме экономии заряда.",
            onClick = { onNavigate(SettingsPage.BACKGROUND) }
        )
        ActionItem(
            Icons.Rounded.Tune,
            "Меню инструментов, редактор панели и размер",
            "Закрепляйте до 5 инструментов в верхней панели, открывайте полный список по кнопке и меняйте размер прямо поверх клавиатуры.",
            onClick = { onNavigate(SettingsPage.TOOLBAR) }
        )
        ActionItem(
            Icons.Rounded.Language,
            "Фонетическая раскладка বাংলা (ফোনেটিক)",
            "Ввод на бенгальском в стиле Avro, а также объединённая раскладка বাংলা (bn-bd).",
            onClick = { onNavigate(SettingsPage.LANGUAGES) }
        )
        ActionItem(
            Icons.Rounded.EmojiObjects,
            "Подсказки на клавишах, сетка символов и стикеры",
            "Подсказки символов на кнопках, сетка 2×8 по удержанию точки, быстрые действия на запятой и поиск стикеров GIPHY.",
            onClick = { onNavigate(SettingsPage.CLIPBOARD) }
        )
    }
}

@Composable
private fun EcoWhenItem(settings: KeyboardSettings) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { PowerState.update(context) }
    val on = when (settings.ecoWhen) {
        "ALWAYS" -> true
        "NEVER" -> false
        else -> PowerState.saver
    }
    ChoiceItem(
        Icons.Rounded.BatterySaver, "Когда включать", if (on) "Сейчас включено" else "Сейчас выключено",
        listOf("SYSTEM" to "Вместе с системой", "ALWAYS" to "Всегда", "NEVER" to "Никогда"), settings.ecoWhen
    ) { v -> KeyboardPrefs.edit(context) { putString("eco_when", v) } }
}

@Composable
internal fun PowerPage(settings: KeyboardSettings) {
    val context = LocalContext.current
    fun set(key: String, v: Boolean) = KeyboardPrefs.edit(context) { putBoolean(key, v) }
    SettingsSection(null) { EcoWhenItem(settings) }
    SettingsSection("Что выключается") {
        ToggleItem(Icons.Rounded.BlurOn, "Размытие и жидкое стекло", "Заметнее всего на заряде: размытие приложения и линзы на клавишах", settings.ecoBlur) { set("eco_blur", it) }
        ToggleItem(Icons.Rounded.Animation, "Анимация нажатия клавиш", null, settings.ecoPress) { set("eco_press", it) }
        ToggleItem(Icons.Rounded.Animation, "Анимация панелей", null, settings.ecoPanels) { set("eco_panels", it) }
        ToggleItem(Icons.Rounded.Gesture, "След при свайп-наборе", null, settings.ecoTrail) { set("eco_trail", it) }
        ToggleItem(Icons.Rounded.TouchApp, "Всплывающая буква при нажатии", null, settings.ecoPreview) { set("eco_preview", it) }
        ToggleItem(Icons.Rounded.Vibration, "Вибрация", null, settings.ecoHaptics) { set("eco_haptics", it) }
        ToggleItem(Icons.Rounded.VolumeUp, "Звук нажатия клавиш", null, settings.ecoSound) { set("eco_sound", it) }
        ToggleItem(Icons.Rounded.Spellcheck, "Подсказки слов", null, settings.ecoSuggestions) { set("eco_suggestions", it) }
    }
}
