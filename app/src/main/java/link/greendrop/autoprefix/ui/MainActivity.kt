package link.greendrop.autoprefix.ui

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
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
import link.greendrop.autoprefix.settings.SharedPreferencesSettingsRepository
import link.greendrop.autoprefix.telecom.roleState
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme

/**
 * 画面の行き先。Navigation Compose は使わず、状態で切り替える（画面が 3 つで、行き来が単純なため。依存を増やさない）。
 * 回転しても残せるように [Serializable] にする。
 */
private sealed interface Route : Serializable {
    data object Main : Route

    data object Add : Route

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
class MainActivity : ComponentActivity() {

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

    private val settings by lazy { SharedPreferencesSettingsRepository(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AutoPrefixTheme {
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
                            onEdit = { id -> route = Route.Edit(id, null, "", "", fromAdd = false, nonce = System.nanoTime()) },
                        )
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
}
