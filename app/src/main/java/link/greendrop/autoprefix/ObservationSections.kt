package link.greendrop.autoprefix

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import link.greendrop.autoprefix.log.CallLogInspector
import link.greendrop.autoprefix.log.EventLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatTime(millis: Long): String =
    SimpleDateFormat("MM/dd HH:mm:ss", Locale.JAPAN).format(Date(millis))

/** `onPlaceCall` の記録（番号は下 4 桁以外を伏せてある）。 */
@Composable
fun EventLogSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val eventLog = remember { EventLog(context) }
    var entries by remember { mutableStateOf(eventLog.read().take(20)) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("イベントログ", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { entries = eventLog.read().take(20) }) { Text("更新") }
            OutlinedButton(onClick = { eventLog.clear(); entries = emptyList() }) { Text("消去") }
        }
        if (entries.isEmpty()) {
            Text("記録なし", style = MaterialTheme.typography.bodySmall)
        }
        for (e in entries) {
            Text("${formatTime(e.timeMillis)}  ${e.message}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** 直近の通話履歴（番号は先頭 4 桁と下 4 桁以外を伏せてある）。 */
@Composable
fun CallLogSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(hasCallLogPermission(context)) }
    var items by remember { mutableStateOf<List<CallLogInspector.Item>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    fun load() {
        try {
            items = CallLogInspector(context).recent()
            error = null
        } catch (e: Exception) {
            error = e.javaClass.simpleName
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        if (it) load()
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("通話履歴（直近10件）", style = MaterialTheme.typography.titleMedium)
        if (!granted) {
            Button(onClick = { permissionLauncher.launch(Manifest.permission.READ_CALL_LOG) }) {
                Text("通話履歴の権限を許可する")
            }
        } else {
            Button(onClick = { load() }) { Text("更新") }
        }
        error?.let { Text("読み取りに失敗: $it", style = MaterialTheme.typography.bodySmall) }
        for (i in items) {
            Text(
                "${formatTime(i.dateMillis)}  ${i.type}  ${i.maskedNumber}  " +
                    "名前:${if (i.hasName) "あり" else "なし"}  SIM:…${i.accountSuffix}  ${i.durationSec}秒",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

private fun hasCallLogPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) ==
        PackageManager.PERMISSION_GRANTED
