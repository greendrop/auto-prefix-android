package link.greendrop.autoprefix.ui

import android.app.role.RoleManager
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.ui.component.PrimaryButton
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/** 初回案内。「設定をはじめる」で、発信の転送アプリ（ロール）の要求を開く。 */
@Composable
fun OnboardingScreen(onRoleResult: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val roleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        onRoleResult()
    }
    OnboardingContent(
        onStart = {
            val rm = context.getSystemService(RoleManager::class.java)
            roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_REDIRECTION))
        },
        modifier = modifier,
    )
}

@Composable
internal fun OnboardingContent(onStart: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AutoPrefixTheme.colors
    Column(modifier = modifier.fillMaxSize().background(colors.bgPage)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AutoPrefixSpacing.space20, vertical = AutoPrefixSpacing.space24),
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space16),
        ) {
            Box(
                modifier = Modifier
                    .size(AppTileSize)
                    .background(colors.primary, AutoPrefixRadius.lg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_phone_line),
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(AppTileIconSize),
                )
            }
            Spacer(Modifier.size(AutoPrefixSpacing.space8))
            Text(
                text = stringResource(R.string.onboarding_title),
                style = AutoPrefixType.display,
                color = colors.ink,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.onboarding_lead),
                style = AutoPrefixType.body,
                color = colors.inkSecondary,
            )
            Spacer(Modifier.size(AutoPrefixSpacing.space4))
            StepCard(
                number = 1,
                title = stringResource(R.string.onboarding_step1_title),
                description = stringResource(R.string.onboarding_step1_description),
                notes = listOf(
                    stringResource(R.string.onboarding_step1_note1),
                    stringResource(R.string.onboarding_step1_note2),
                    stringResource(R.string.onboarding_step1_note3),
                ),
            )
            StepCard(
                number = 2,
                title = stringResource(R.string.onboarding_step2_title),
                description = stringResource(R.string.onboarding_step2_description),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AutoPrefixSpacing.space20)
                .padding(top = AutoPrefixSpacing.space8, bottom = AutoPrefixSpacing.space16),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12),
        ) {
            PrimaryButton(
                text = stringResource(R.string.onboarding_start),
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.onboarding_timeout),
                style = AutoPrefixType.caption,
                color = colors.inkMuted,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.onboarding_emergency),
                style = AutoPrefixType.caption,
                color = colors.inkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun StepCard(number: Int, title: String, description: String, notes: List<String> = emptyList()) {
    val colors = AutoPrefixTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, AutoPrefixRadius.lg)
            .padding(AutoPrefixSpacing.space16),
        horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12),
    ) {
        Box(
            modifier = Modifier
                .size(StepNumberSize)
                .background(colors.primaryContainer, AutoPrefixRadius.full)
                .clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
        ) {
            Text(text = number.toString(), style = AutoPrefixType.section, color = colors.primaryStrong)
        }
        Column(verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space4)) {
            Text(
                text = title,
                style = AutoPrefixType.titleCard,
                color = colors.ink,
            )
            Text(text = description, style = AutoPrefixType.bodySmall, color = colors.inkMuted)
            if (notes.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .padding(top = AutoPrefixSpacing.space8)
                        .fillMaxWidth()
                        .background(colors.bgPage, AutoPrefixRadius.inner)
                        .padding(AutoPrefixSpacing.space12),
                    verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
                ) {
                    notes.forEach { Text(text = "◦  $it", style = AutoPrefixType.bodySmall, color = colors.inkSecondary) }
                }
            }
        }
    }
}

private val AppTileSize = AutoPrefixSpacing.space40 + AutoPrefixSpacing.space40 / 2 + AutoPrefixSpacing.space16
private val AppTileIconSize = AutoPrefixSpacing.space28 + AutoPrefixSpacing.space4
private val StepNumberSize = AutoPrefixSpacing.space28

@Preview(name = "ライト", widthDp = 390, heightDp = 800)
@Preview(name = "ダーク", widthDp = 390, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OnboardingPreview() {
    AutoPrefixTheme { OnboardingContent(onStart = {}) }
}
