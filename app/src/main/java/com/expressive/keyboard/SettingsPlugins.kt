package com.expressive.keyboard

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun PluginsPage(settings: KeyboardSettings) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val list = PluginRepository.plugins
    val disabled = PluginRepository.disabled
    val importFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        PluginRepository.importFrom(context, uri)
            .onSuccess { Toast.makeText(context, tr("Плагин «{0}» установлен", it.name), Toast.LENGTH_SHORT).show() }
            .onFailure { Toast.makeText(context, it.message ?: tr("Не удалось загрузить плагин"), Toast.LENGTH_LONG).show() }
    }

    SettingsSection("Добавить") {
        ActionItem(Icons.Rounded.FileOpen, "Импорт из файла", "JSON-плагин или оформление", onClick = {
            importFile.launch(arrayOf("application/json", "text/plain", "*/*"))
        })
    }

    SettingsSection("Установленные") {
        list.forEach { p ->
            val enabled = p.id !in disabled
            GroupItem {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(cs.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        SpecIcon(p.icon, cs.onSecondaryContainer, 20.dp)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(tr(p.name), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        if (p.description.isNotBlank()) {
                            Text(tr(p.description), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 2)
                        }
                    }
                    if (p.hasLook) {
                        IconButton(onClick = { PluginRepository.applyLook(context, p) }) {
                            Icon(Icons.Rounded.Palette, tr("Применить оформление"))
                        }
                    }
                    if (!p.builtIn) {
                        IconButton(onClick = { PluginRepository.delete(context, p.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, tr("Удалить"))
                        }
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { PluginRepository.setEnabled(context, p.id, it) }
                    )
                }
            }
        }
    }
}
