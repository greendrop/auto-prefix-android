package link.greendrop.autoprefix.ui

import android.app.role.RoleManager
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import link.greendrop.autoprefix.settings.SharedPreferencesSettingsRepository
import link.greendrop.autoprefix.telecom.RoleState
import link.greendrop.autoprefix.telecom.roleState
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme

/** 操作画面（M4 で作り直すまでの仮のもの）。ロールの取得・状態表示、有効/無効の切り替え、プレフィックスの入力。 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AutoPrefixTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
private fun MainScreen(modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val settings = remember { SharedPreferencesSettingsRepository(context) }

    var role by remember { mutableStateOf(roleState(context)) }
    var enabled by remember { mutableStateOf(settings.enabled) }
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
        Text("AutoPrefix", style = MaterialTheme.typography.headlineSmall)
        Text(
            "開発中のアプリです。緊急番号（110・118・119）には、確認の目的で発信しないでください。",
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = enabled, role = Role.Switch) {
                    enabled = it
                    settings.enabled = it
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("プレフィックスを付与する")
            Switch(checked = enabled, onCheckedChange = null)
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
    }
}
