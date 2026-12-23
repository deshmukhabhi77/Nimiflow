package com.lagradost.cloudstream3.ui.settings

import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lagradost.cloudstream3.APIHolder.apis
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.R
import com.lagradost.cloudstream3.ui.APIRepository
import com.lagradost.cloudstream3.ui.ExtensionHealth
import com.lagradost.cloudstream3.ui.ExtensionHealthStore
import com.lagradost.cloudstream3.utils.NimiEngineSettings
import com.lagradost.cloudstream4.compose.focusOutline
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private fun MainAPI.healthKey() = ExtensionHealth.key(name, mainUrl, lang)

@Composable
internal fun ExtensionHealthCard() {
    var open by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(20.dp)
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val accent = if (dark) Color(0xFF9DBAFF) else Color(0xFF34558E)
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)
            .focusOutline(shape = shape).clickable { open = true },
        shape = shape,
        color = if (dark) Color(0xFF171923) else MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(painterResource(R.drawable.extension_24px), null, Modifier.size(30.dp), tint = accent)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.extension_health_title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.extension_health_card_status), color = accent, style = MaterialTheme.typography.labelLarge)
                Text(stringResource(R.string.extension_health_summary), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(painterResource(R.drawable.ic_baseline_keyboard_arrow_right_24), null)
        }
    }
    if (open) ExtensionHealthDialog { open = false }
}

@Composable
private fun ExtensionHealthDialog(onDismiss: () -> Unit) {
    // Capture currently loaded providers each time the dialog opens, not plugin repository URLs.
    val providers = remember {
        apis.withLock { apis.toList() }.filter { it !== APIRepository.noneApi && it !== APIRepository.randomApi }
            .distinctBy { it.healthKey() }.sortedBy { it.name.lowercase() }
    }
    val observations by ExtensionHealth.store.observations.collectAsState()
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var running by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(emptySet<String>()) }
    var job by remember { mutableStateOf<Job?>(null) }

    fun check(targets: List<MainAPI>) {
        val text = query.trim()
        if (running || text.length < 2) return
        running = true
        job = scope.launch {
            try {
                val permits = Semaphore(NimiEngineSettings.policy().searchConcurrency.coerceIn(1, 2))
                coroutineScope {
                    targets.forEach { api -> launch {
                        permits.withPermit {
                            val key = api.healthKey()
                            checking = checking + key
                            try {
                                withContext(Dispatchers.IO) {
                                    // Diagnostics have a short budget; normal search timeouts remain unchanged.
                                    withTimeoutOrNull(15_000L) { APIRepository(api).search(text, 1) }
                                }
                                ensureActive()
                            } finally { checking = checking - key }
                        }
                    } }
                }
            } finally { running = false; checking = emptySet() }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.extension_health_title)) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(stringResource(R.string.extension_health_note), style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = query, onValueChange = { query = it.take(200) }, enabled = !running,
                    label = { Text(stringResource(R.string.extension_health_query)) },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
                if (providers.isEmpty()) Text(stringResource(R.string.extension_health_empty))
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(providers, key = { it.healthKey() }) { api ->
                        val key = api.healthKey()
                        val observation = observations[key]
                        val status = when {
                            key in checking -> R.string.extension_health_checking
                            observation == null -> R.string.extension_health_not_checked
                            else -> when (observation.status) {
                                ExtensionHealthStore.Status.RESPONDED -> R.string.extension_health_responded
                                ExtensionHealthStore.Status.NO_RESULTS -> R.string.extension_health_no_results
                                ExtensionHealthStore.Status.TIMED_OUT -> R.string.extension_health_timeout
                                ExtensionHealthStore.Status.ERROR -> R.string.extension_health_error
                            }
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(api.name, style = MaterialTheme.typography.titleSmall)
                                    Text(api.lang, style = MaterialTheme.typography.labelSmall)
                                    Text(stringResource(status), color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.bodyMedium)
                                    observation?.let {
                                        Text(DateUtils.getRelativeTimeSpanString(it.checkedAt, System.currentTimeMillis(),
                                            DateUtils.MINUTE_IN_MILLIS).toString(), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                TextButton(onClick = { check(listOf(api)) }, enabled = !running && query.trim().length >= 2) {
                                    Text(stringResource(if (observation == null) R.string.extension_health_check else R.string.extension_health_retry))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (running) job?.cancel() else check(providers) },
                enabled = running || (providers.isNotEmpty() && query.trim().length >= 2)) {
                Text(stringResource(if (running) R.string.extension_health_stop else R.string.extension_health_check_all))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.extension_health_close)) } },
    )
}
