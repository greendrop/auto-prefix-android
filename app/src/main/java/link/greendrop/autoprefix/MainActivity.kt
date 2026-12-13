package link.greendrop.autoprefix

import android.app.role.RoleManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import link.greendrop.autoprefix.redirect.PocSettings
import link.greendrop.autoprefix.redirect.RedirectMode
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme

/** PoC の操作画面（使い捨て）。ロールの取得・状態表示と、検証設定の切り替え。 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AutoPrefixTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PocScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

private enum class RoleState { HELD, NOT_HELD, UNAVAILABLE }

private fun roleState(context: Context): RoleState {
    val rm = context.getSystemService(RoleManager::class.java)
    return when {
        !rm.isRoleAvailable(RoleManager.ROLE_CALL_REDIRECTION) -> RoleState.UNAVAILABLE
        rm.isRoleHeld(RoleManager.ROLE_CALL_REDIRECTION) -> RoleState.HELD
        else -> RoleState.NOT_HELD
    }
}

@Composable
private fun PocScreen(modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val settings = remember { PocSettings(context) }

    var role by remember { mutableStateOf(roleState(context)) }
    var mode by remember { mutableStateOf(settings.mode) }
    var confirmFirst by remember { mutableStateOf(settings.confirmFirst) }
    var prefix by remember { mutableStateOf(settings.prefix) }

    // 設定アプリなどから戻ったときにロールの状態を取り直す。
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) role = roleState(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val roleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        role = roleState(context)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("AutoPrefix PoC", style = MaterialTheme.typography.headlineSmall)
        Text(
            "検証用の使い捨てアプリです。緊急番号（110・118・119）には発信しないでください。",
            style = MaterialTheme.typography.bodyMedium,
        )

        HorizontalDivider()

        Text("通話リダイレクトのロール", style = MaterialTheme.typography.titleMedium)
        Text(
            when (role) {
                RoleState.HELD -> "状態: 取得済み"
                RoleState.NOT_HELD -> "状態: 未取得"
                RoleState.UNAVAILABLE -> "状態: この端末では利用できません"
            }
        )
        if (role == RoleState.NOT_HELD) {
            Button(onClick = {
                val rm = context.getSystemService(RoleManager::class.java)
                roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_REDIRECTION))
            }) { Text("ロールを取得する") }
        }

        HorizontalDivider()

        Text("検証モード", style = MaterialTheme.typography.titleMedium)
        Column(Modifier.fillMaxWidth()) {
            for (m in RedirectMode.entries) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = mode == m,
                            role = Role.RadioButton,
                            onClick = { mode = m; settings.mode = m },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = mode == m, onClick = null)
                    Column(Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp)) {
                        Text(m.name)
                        Text(m.description(), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text("確認ダイアログを出す（confirmFirst）")
                Text(
                    if (confirmFirst) "true: Telecom が確認ダイアログを出す" else "false: 確認なしで発信",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Switch(checked = confirmFirst, onCheckedChange = { confirmFirst = it; settings.confirmFirst = it })
        }

        OutlinedTextField(
            value = prefix,
            onValueChange = { v ->
                val digits = v.filter { it.isDigit() }
                prefix = digits
                settings.prefix = digits
            },
            label = { Text("プレフィックス（数字のみ）") },
            supportingText = { Text("空のときは何も付与しません") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        HorizontalDivider()
        EventLogSection()

        HorizontalDivider()
        CallLogSection()
    }
}

private fun RedirectMode.description(): String = when (this) {
    RedirectMode.PASS -> "placeCallUnmodified()：発信の捕捉だけ確認（Q1）"
    RedirectMode.GATEWAY -> "redirectCall()：ゲートウェイ経由（Q2）"
    RedirectMode.ALTERNATE -> "placeCallToAlternateNumber()：別番号で発信（Q3）"
    RedirectMode.CANCEL -> "cancelCall()：発信をキャンセル（経路確認用）"
}
