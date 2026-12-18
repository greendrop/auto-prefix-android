package link.greendrop.autoprefix.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import androidx.core.net.toUri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.log.FileEventLog
import androidx.activity.compose.BackHandler
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.io.Serializable
import link.greendrop.autoprefix.core.PrefixEntry
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import link.greendrop.autoprefix.settings.AppLanguage
import link.greendrop.autoprefix.settings.SharedPreferencesSettingsRepository
import link.greendrop.autoprefix.telecom.roleState
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.isDark

/**
 * 画面の行き先。Navigation Compose は使わず、状態で切り替える（画面が少なく、行き来が単純なため。依存を増やさない）。
 * 回転しても残せるように [Serializable] にする。
 */
private sealed interface Route : Serializable {
    data object Main : Route

    data object Add : Route

    data object Settings : Route

    data object Diagnostics : Route

    data object Language : Route

    data object Licenses : Route

    /** @param id 本文を見るライブラリの [LibraryLicense.id]。 */
    data class LicenseDetail(val id: String) : Route

    /**
     * @param id 編集する項目。追加なら null。
     * @param seedId 追加のとき、候補（184・186）から選んだ場合の、その候補の id。自分で入力するなら null。
     * @param seedName 候補から選んだ場合の、名前の初期値。
     * @param seedNumber 候補から選んだ場合の、番号の初期値。
     * @param fromAdd 追加画面から来た。戻るで追加画面へ返す。
     * @param nonce 開くたびに変える。ViewModel を使い回さないため。
     */
    data class Edit(
        val id: String?,
        val seedId: String?,
        val seedName: String,
        val seedNumber: String,
        val fromAdd: Boolean,
        val nonce: Long,
    ) : Route
}

/** メイン画面。依存を組み立てて [MainViewModel] に渡す。 */
class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels {
        viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                MainViewModel(
                    settings = SharedPreferencesSettingsRepository(app),
                    roleState = { roleState(app) },
                )
            }
        }
    }

    private val settingsViewModel: SettingsViewModel by viewModels {
        viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                SettingsViewModel(settings = SharedPreferencesSettingsRepository(app), version = versionText())
            }
        }
    }

    private val licensesViewModel: LicensesViewModel by viewModels {
        viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                // ビルド時に自動生成される一覧（res/raw/aboutlibraries.json）。
                LicensesViewModel { app.resources.openRawResource(R.raw.aboutlibraries).bufferedReader().use { it.readText() } }
            }
        }
    }

    private val settings by lazy { SharedPreferencesSettingsRepository(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = themeMode.themeMode.isDark()
            // 端末の設定と違うテーマを選んだとき、ステータスバーとナビゲーションバーの文字色も合わせる。
            DisposableEffect(darkTheme) {
                val bar = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                enableEdgeToEdge(statusBarStyle = bar, navigationBarStyle = bar)
                onDispose {}
            }
            AutoPrefixTheme(darkTheme = darkTheme) {
                var route by rememberSaveable { mutableStateOf<Route>(Route.Main) }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val screenModifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding()
                    val onboarding by viewModel.uiState.collectAsStateWithLifecycle()
                    LifecycleResumeEffect(viewModel) {
                        viewModel.refresh()
                        onPauseOrDispose {}
                    }
                    if (onboarding.showOnboarding) {
                        OnboardingScreen(onRoleResult = viewModel::refresh, modifier = screenModifier)
                        return@Scaffold
                    }
                    when (val current = route) {
                        Route.Main -> MainScreen(
                            viewModel = viewModel,
                            modifier = screenModifier,
                            onAdd = { route = Route.Add },
                            onOpenSettings = { route = Route.Settings },
                            onEdit = { id -> route = Route.Edit(id, null, "", "", fromAdd = false, nonce = System.nanoTime()) },
                        )
                        Route.Settings -> {
                            BackHandler { route = Route.Main }
                            SettingsScreen(
                                viewModel = settingsViewModel,
                                onBack = { route = Route.Main },
                                onOpenLink = ::openLink,
                                onOpenDiagnostics = { route = Route.Diagnostics },
                                onOpenLanguage = { route = Route.Language },
                                onOpenLicenses = { route = Route.Licenses },
                                modifier = screenModifier,
                            )
                        }
                        Route.Language -> {
                            BackHandler { route = Route.Settings }
                            LanguageScreen(
                                selected = AppLanguage.current(),
                                // 切り替えるとアクティビティが作り直される。いまの画面（言語）は route が覚えている。
                                onSelect = AppLanguage::apply,
                                onBack = { route = Route.Settings },
                                modifier = screenModifier,
                            )
                        }
                        Route.Licenses -> {
                            BackHandler { route = Route.Settings }
                            LicensesScreen(
                                viewModel = licensesViewModel,
                                onBack = { route = Route.Settings },
                                onSelect = { route = Route.LicenseDetail(it.id) },
                                onOpenSource = { openLink(ExternalLinks.SOURCE_CODE) },
                                modifier = screenModifier,
                            )
                        }
                        is Route.LicenseDetail -> {
                            BackHandler { route = Route.Licenses }
                            val libraries by licensesViewModel.uiState.collectAsStateWithLifecycle()
                            val library = libraries.libraries?.firstOrNull { it.id == current.id }
                            if (library == null) {
                                // 読み込み前に回転などで戻ってきたときは、一覧へ返す。
                                LaunchedEffect(Unit) { route = Route.Licenses }
                            } else {
                                LicenseDetailScreen(
                                    library = library,
                                    onBack = { route = Route.Licenses },
                                    modifier = screenModifier,
                                )
                            }
                        }
                        Route.Diagnostics -> {
                            BackHandler { route = Route.Settings }
                            val diagnosticsViewModel: DiagnosticsViewModel = viewModel {
                                DiagnosticsViewModel(settings = settings, log = FileEventLog(application))
                            }
                            DiagnosticsScreen(
                                viewModel = diagnosticsViewModel,
                                onBack = { route = Route.Settings },
                                modifier = screenModifier,
                            )
                        }
                        Route.Add -> {
                            BackHandler { route = Route.Main }
                            AddPrefixScreen(
                                registeredNumbers = remember { settings.prefixes.map { it.number }.toSet() },
                                onClose = { route = Route.Main },
                                onCustom = { route = Route.Edit(null, null, "", "", fromAdd = true, nonce = System.nanoTime()) },
                                onPickPreset = {
                                    route = Route.Edit(null, it.id, it.name, it.number, fromAdd = true, nonce = System.nanoTime())
                                },
                                modifier = screenModifier,
                            )
                        }
                        is Route.Edit -> {
                            val back = { route = if (current.fromAdd) Route.Add else Route.Main }
                            BackHandler(onBack = back)
                            val editViewModel: PrefixEditViewModel = viewModel(key = "edit-${current.nonce}") {
                                PrefixEditViewModel(
                                    settings = settings,
                                    editingId = current.id,
                                    seed = current.seedId?.let { PrefixEntry(it, current.seedName, current.seedNumber, true) },
                                    displayName = { id, name -> prefixDisplayName(this@MainActivity, id, name) },
                                )
                            }
                            EditPrefixScreen(
                                viewModel = editViewModel,
                                onBack = back,
                                onDone = { route = Route.Main },
                                modifier = screenModifier,
                            )
                        }
                    }
                }
            }
        }
    }

    /** 「バージョン」に出す `versionName (versionCode)`。読めないときは空にする。 */
    private fun versionText(): String = try {
        val info = packageManager.getPackageInfo(packageName, 0)
        getString(R.string.settings_version_value, info.versionName.orEmpty(), info.longVersionCode)
    } catch (_: PackageManager.NameNotFoundException) {
        ""
    }

    /** 外部リンクはブラウザで開く。開けるアプリがないときは知らせる。 */
    private fun openLink(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.settings_link_failed, Toast.LENGTH_SHORT).show()
        }
    }
}
