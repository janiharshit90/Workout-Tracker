@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mentzertracker.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.mentzertracker.WorkoutViewModel
import com.example.mentzertracker.reminder.ReadyReminder
import com.example.mentzertracker.update.UpdateState
import com.example.mentzertracker.update.UpdateViewModel
import com.example.mentzertracker.util.*
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    vm: WorkoutViewModel,
    updateVm: UpdateViewModel,
    onManageExercises: () -> Unit,
    onManageTemplates: () -> Unit,
    onOpenPrinciples: () -> Unit
) {
    val unit by vm.weightUnit.collectAsState()
    val keepOn by vm.keepScreenOn.collectAsState()
    val trackFailure by vm.trackFailure.collectAsState()
    val recoveryDays by vm.recoveryDays.collectAsState()
    val repRange by vm.repRange.collectAsState()
    val timerMinutes by vm.timerMinutes.collectAsState()
    val autoCheck by updateVm.autoCheck.collectAsState()
    val lastChecked by updateVm.lastChecked.collectAsState()
    val updateState by updateVm.state.collectAsState()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var confirmRestore by remember { mutableStateOf(false) }
    val isPro by com.example.mentzertracker.billing.ProAccess.isPro.collectAsState()
    var showPro by remember { mutableStateOf(false) }
    if (showPro) ProDialog(onDismiss = { showPro = false })
    var crashLog by remember { mutableStateOf(CrashLog.read(ctx)) }

    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(vm::exportBackup) }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(vm::importBackup) }

    if (confirmRestore) {
        ConfirmDialog(
            title = "Restore from backup?",
            message = "This REPLACES all current exercises, templates and history with the backup's contents.",
            confirmLabel = "Choose file",
            onDismiss = { confirmRestore = false },
            onConfirm = {
                confirmRestore = false
                restoreLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain", "*/*"))
            }
        )
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { ScreenTitle("Settings") }

        if (com.example.mentzertracker.billing.ProAccess.SOLD_HERE) item {
            SettingsSection("Rarelift Pro") {
                SettingsRow(
                    Icons.Filled.WorkspacePremium,
                    if (isPro) "Pro is unlocked" else "Unlock Rarelift Pro",
                    if (isPro) "Thanks for supporting the app" else "Stats, routines, sharing. One payment, no subscription"
                ) { showPro = true }
            }
        }

        item {
            SettingsSection("Units") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = unit == WeightUnit.LBS, onClick = { vm.setWeightUnit(WeightUnit.LBS) },
                        label = { Text("lbs") })
                    FilterChip(selected = unit == WeightUnit.KG, onClick = { vm.setWeightUnit(WeightUnit.KG) },
                        label = { Text("kg") })
                }
                Text("History is stored precisely; switching only changes how it's shown.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        item {
            SettingsSection("Workout") {
                SwitchRow("Keep screen on", "While on Today or while the rest timer runs", keepOn, vm::setKeepScreenOn)
                Spacer(Modifier.height(10.dp))
                Text("Rest timer length", style = MaterialTheme.typography.bodyMedium)
                Text("Used by the Start rest button during a workout",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2, 3, 4, 5).forEach { m ->
                        FilterChip(
                            selected = timerMinutes == m,
                            onClick = { vm.setTimerMinutes(m) },
                            label = { Text("$m min") }
                        )
                    }
                }
            }
        }

        item {
            SettingsSection("Training style") {
                SwitchRow(
                    "Track training to failure",
                    "Optional: adds a per-set \"to failure\" toggle, plus forced reps, negatives, rest-pause and holds",
                    trackFailure, vm::setTrackFailure
                )
                Spacer(Modifier.height(10.dp))
                Text("Recovery target", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Days of rest Today's \"recovering / ready\" badge expects before hitting " +
                    "the same exercise again. About 3 days (72 hours) suits most people",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2, 3, 4, 5, 7).forEach { d ->
                        FilterChip(
                            selected = recoveryDays == d,
                            onClick = { vm.setRecoveryDays(d) },
                            label = { Text("${d}d") }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Target rep range", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Drives Today's progression hint: hit the top of the range, then add weight " +
                    "and work back up from the bottom",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(4 to 8, 6 to 10, 8 to 12).forEach { (lo, hi) ->
                        FilterChip(
                            selected = repRange.first == lo && repRange.last == hi,
                            onClick = { vm.setRepRange(lo, hi) },
                            label = { Text("$lo\u2013$hi") }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                SettingsRow(Icons.Filled.MenuBook, "Training principles", "What this app is built around", onOpenPrinciples)
            }
        }

        item {
            SettingsSection("Workout data") {
                SettingsRow(Icons.Filled.FitnessCenter, "Manage exercises", null, onManageExercises)
                SettingsRow(Icons.Filled.ListAlt, "Manage templates", null, onManageTemplates)
            }
        }

        item {
            SettingsSection("Reminders") {
                val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
                var remindOn by remember { mutableStateOf(ReadyReminder.isEnabled(ctx)) }
                var remindHour by remember { mutableIntStateOf(ReadyReminder.hour(ctx)) }
                SwitchRow(
                    "Remind me when I'm ready to train",
                    "One notification when your recovery is up and a workout is ready. " +
                        "It stops after 3 unanswered nudges, until you train again",
                    remindOn
                ) { on ->
                    remindOn = on
                    ReadyReminder.setEnabled(ctx, on)
                    if (on && Build.VERSION.SDK_INT >= 33 &&
                        ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                if (remindOn) {
                    Spacer(Modifier.height(8.dp))
                    Text("Time of day", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(7 to "7 am", 12 to "12 pm", 18 to "6 pm", 20 to "8 pm").forEach { (h, label) ->
                            FilterChip(
                                selected = remindHour == h,
                                onClick = { remindHour = h; ReadyReminder.setHour(ctx, h) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        item {
            SettingsSection("Backup & export") {
                SettingsRow(Icons.Filled.Backup, "Back up data",
                    "Save everything to a file (do this before reinstalling)") {
                    backupLauncher.launch("rarelift-backup-${formatDate(System.currentTimeMillis(), "yyyy-MM-dd")}.json")
                }
                SettingsRow(Icons.Filled.Restore, "Restore from backup", "Replace current data with a backup file") {
                    confirmRestore = true
                }
                SettingsRow(Icons.Filled.Share, "Export history as CSV", "Open in Sheets/Excel") {
                    scope.launch {
                        vm.exportCsvFile()?.let { shareFile(ctx, it, "text/csv", "Share workout history") }
                    }
                }
            }
        }

        if (com.example.mentzertracker.BuildConfig.SELF_UPDATE) item {
            SettingsSection("Updates") {
                SwitchRow("Check automatically", "On app start, at most every 6 hours", autoCheck, updateVm::setAutoCheck)
                Spacer(Modifier.height(4.dp))
                val checking = updateState is UpdateState.Checking
                Button(onClick = { updateVm.checkNow() }, enabled = !checking) {
                    Icon(Icons.Filled.SystemUpdate, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (checking) "Checking\u2026" else "Check for updates")
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    buildString {
                        append("Installed: v${updateVm.currentVersion}")
                        if (lastChecked > 0) append(" \u00b7 last checked ${relativeDay(lastChecked)}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    if (updateVm.isConfigured) "Source: github.com/${updateVm.repo}"
                    else "No update source configured in this build (see README).",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (updateVm.isConfigured) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.error
                )
            }
        }

        item {
            SettingsSection("Feedback") {
                SettingsRow(Icons.Filled.Feedback, "Send feedback",
                    "Share a note with the app version attached") {
                    shareText(
                        ctx, "Rarelift feedback",
                        "What happened / what would help:\n\n\n\u2014\n" + CrashLog.header(),
                        "Send feedback"
                    )
                }
                if (crashLog != null) {
                    SettingsRow(Icons.Filled.BugReport, "Share crash log",
                        "The app closed unexpectedly last time \u2014 send the details") {
                        shareText(ctx, "Rarelift crash log", crashLog!!, "Share crash log")
                    }
                    SettingsRow(Icons.Filled.Delete, "Clear crash log", null) {
                        CrashLog.clear(ctx); crashLog = null
                    }
                }
            }
        }

        item {
            Text("Rarelift v${updateVm.currentVersion}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        SectionLabel(title)
        Spacer(Modifier.height(8.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), content = content)
        }
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, label: String, subtitle: String?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SwitchRow(label: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, fontWeight = FontWeight.Normal)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
