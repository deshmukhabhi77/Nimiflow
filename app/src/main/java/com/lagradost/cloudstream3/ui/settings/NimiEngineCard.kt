package com.lagradost.cloudstream3.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lagradost.cloudstream3.R
import com.lagradost.cloudstream3.utils.NimiEngineSettings
import com.lagradost.cloudstream3.utils.NimiPerformanceMode
import com.lagradost.cloudstream4.compose.focusOutline

private val NimiPerformanceMode.titleRes: Int
    get() = when (this) {
        NimiPerformanceMode.ECO -> R.string.nimi_engine_eco
        NimiPerformanceMode.BALANCED -> R.string.nimi_engine_balanced
        NimiPerformanceMode.TURBO -> R.string.nimi_engine_turbo
    }

private val NimiPerformanceMode.descriptionRes: Int
    get() = when (this) {
        NimiPerformanceMode.ECO -> R.string.nimi_engine_eco_description
        NimiPerformanceMode.BALANCED -> R.string.nimi_engine_balanced_description
        NimiPerformanceMode.TURBO -> R.string.nimi_engine_turbo_description
    }

/** Same rounded surfaces and focus treatment as the existing settings dashboard. */
@Composable
internal fun NimiEngineCard() {
    val context = LocalContext.current
    var selected by remember(context) { mutableStateOf(NimiEngineSettings.mode(context)) }
    var dialogOpen by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf(selected) }
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val accent = if (dark) Color(0xFF67E8F9) else Color(0xFF166475)
    val shape = RoundedCornerShape(20.dp)

    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)
            .focusOutline(shape = shape)
            .clickable {
                pending = selected
                dialogOpen = true
            },
        shape = shape,
        color = if (dark) Color(0xFF171923) else MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_baseline_speed_24),
                modifier = Modifier.size(30.dp),
                contentDescription = null,
                tint = accent,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.nimi_engine_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.nimi_engine_mode_selected, stringResource(selected.titleRes)),
                    color = accent,
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    stringResource(R.string.nimi_engine_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_baseline_keyboard_arrow_right_24),
                contentDescription = null,
            )
        }
    }

    if (dialogOpen) {
        val preview = NimiEngineSettings.policyFor(context, pending)
        AlertDialog(
            onDismissRequest = { dialogOpen = false },
            title = { Text(stringResource(R.string.nimi_engine_title)) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()).selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NimiPerformanceMode.entries.forEach { mode ->
                        val optionShape = RoundedCornerShape(12.dp)
                        Surface(
                            color = if (pending == mode) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant,
                            shape = optionShape,
                            modifier = Modifier.fillMaxWidth().focusOutline(shape = optionShape)
                                .selectable(
                                    selected = pending == mode,
                                    onClick = { pending = mode },
                                    role = Role.RadioButton,
                                ),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                RadioButton(selected = pending == mode, onClick = null)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stringResource(mode.titleRes), style = MaterialTheme.typography.titleSmall)
                                    Text(stringResource(mode.descriptionRes), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    Text(
                        stringResource(
                            R.string.nimi_engine_effective_limits,
                            stringResource(preview.mode.titleRes),
                            (preview.memoryCacheFraction * 100).toInt(),
                            preview.searchConcurrency,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        stringResource(R.string.nimi_engine_restart_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    NimiEngineSettings.save(context, pending)
                    selected = pending
                    dialogOpen = false
                }) { Text(stringResource(R.string.nimi_engine_apply)) }
            },
            dismissButton = {
                TextButton(onClick = { dialogOpen = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        )
    }
}
