package app.revenge.manager.ui.screen.installer

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.revenge.manager.R
import app.revenge.manager.installer.step.Step
import app.revenge.manager.installer.step.StepStatus
import app.revenge.manager.ui.viewmodel.installer.InstallerViewModel
import app.revenge.manager.ui.widgets.AppIcon
import app.revenge.manager.ui.widgets.dialog.BackWarningDialog
import app.revenge.manager.ui.widgets.dialog.DownloadFailedDialog
import app.revenge.manager.ui.widgets.installer.FUN_FACTS
import app.revenge.manager.utils.DiscordVersion
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import cafe.adriel.voyager.koin.getScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import kotlinx.coroutines.delay
import okhttp3.internal.toImmutableList
import org.koin.core.parameter.parametersOf
import java.util.UUID
import kotlin.math.roundToInt

class InstallerScreen(
    val version: DiscordVersion
) : Screen {

    override val key: ScreenKey = "Installer-${UUID.randomUUID()}"

    @Composable
    override fun Content() {
        val nav = LocalNavigator.currentOrThrow
        val activity = LocalContext.current as? ComponentActivity
        val viewModel: InstallerViewModel = getScreenModel {
            parametersOf(version)
        }

        val intentListener: (Intent) -> Unit = remember {
            {
                val msg = it.getStringExtra("revenge.extras.EXTRA_MESSAGE")
                if (msg?.isNotBlank() == true) viewModel.logError(msg)
            }
        }

        DisposableEffect(Unit) {
            activity?.addOnNewIntentListener(intentListener)
            onDispose {
                activity?.removeOnNewIntentListener(intentListener)
            }
        }

        BackHandler(enabled = !viewModel.runner.completed) {
            viewModel.openBackDialog()
        }

        if (viewModel.backDialogOpened) {
            BackWarningDialog(
                onExitClick = {
                    viewModel.closeBackDialog()
                    viewModel.cancelInstall()
                    nav.pop()
                },
                onClose = { viewModel.closeBackDialog() }
            )
        }

        if (viewModel.runner.downloadErrored) {
            DownloadFailedDialog(
                onTryAgainClick = {
                    viewModel.dismissDownloadFailedDialog()
                    viewModel.cancelInstall()
                    nav.replace(InstallerScreen(version))
                },
                onDismiss = { viewModel.dismissDownloadFailedDialog() }
            )
        }

        val steps = viewModel.runner.steps
        val progress = overallProgress(steps)
        val installSuccessful = viewModel.runner.completed &&
            steps.all { it.status == StepStatus.SUCCESSFUL }

        Scaffold { padding ->
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                if (viewModel.runner.completed) {
                    IconButton(
                        onClick = {
                            nav.push(
                                LogViewerScreen(
                                    viewModel.runner.logger.logs.toImmutableList()
                                )
                            )
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Article,
                            contentDescription = stringResource(R.string.action_view_logs)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 32.dp)
                ) {
                    AppIcon(
                        customIcon = true,
                        releaseChannel = version.type,
                        modifier = Modifier.size(104.dp)
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = when {
                            installSuccessful -> stringResource(R.string.step_done)
                            viewModel.runner.completed -> stringResource(R.string.installer_aborted)
                            else -> stringResource(R.string.installer_title)
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(
                            R.string.installer_discord_version,
                            version.major,
                            version.minor
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "${(progress * 100).roundToInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    PhaseCard(viewModel)

                    Spacer(modifier = Modifier.height(36.dp))

                    var factIndex by remember { mutableIntStateOf(0) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            delay(5000)
                            factIndex = (factIndex + 1) % FUN_FACTS.size
                        }
                    }
                    Text(
                        text = stringResource(R.string.label_fun_fact),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = FUN_FACTS[factIndex],
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(48.dp))

                    if (!viewModel.runner.completed) {
                        OutlinedButton(
                            onClick = { viewModel.openBackDialog() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(stringResource(R.string.action_cancel))
                        }
                    } else {
                        if (installSuccessful) {
                            Button(
                                onClick = { viewModel.launchMod() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(stringResource(R.string.action_launch))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilledTonalButton(
                                onClick = { viewModel.shareLogs(activity!!) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.action_share_logs))
                            }
                            FilledTonalButton(
                                onClick = { viewModel.clearCache() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.action_clear_cache))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = { nav.pop() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(stringResource(R.string.action_back))
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun PhaseCard(viewModel: InstallerViewModel) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            val phases = viewModel.groupedSteps.entries.toList()
            phases.forEachIndexed { index, (group, steps) ->
                PhaseRow(
                    name = stringResource(group.nameRes),
                    status = phaseStatus(steps),
                    showConnector = index != phases.lastIndex
                )
            }
        }
    }

    @Composable
    private fun PhaseRow(
        name: String,
        status: StepStatus,
        showConnector: Boolean
    ) {
        val active = status == StepStatus.ONGOING
        val done = status == StepStatus.SUCCESSFUL
        val failed = status == StepStatus.UNSUCCESSFUL
        val accent = MaterialTheme.colorScheme.primary

        Row(verticalAlignment = Alignment.Top) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                done -> accent
                                active -> Color.Transparent
                                failed -> MaterialTheme.colorScheme.error
                                else -> Color.Transparent
                            }
                        )
                        .border(
                            width = 2.dp,
                            color = when {
                                done || active -> accent
                                failed -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            },
                            shape = CircleShape
                        )
                ) {
                    when {
                        done -> Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = stringResource(R.string.status_successful),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        failed -> Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.status_fail),
                            tint = MaterialTheme.colorScheme.onError,
                            modifier = Modifier.size(20.dp)
                        )
                        active -> Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                    }
                }
                if (showConnector) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(34.dp)
                            .background(
                                if (done) accent
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.width(18.dp))

            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                color = when {
                    active -> MaterialTheme.colorScheme.onSurface
                    done -> MaterialTheme.colorScheme.onSurfaceVariant
                    failed -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                },
                modifier = Modifier.padding(top = 3.dp)
            )
        }
    }

    private fun phaseStatus(steps: List<Step>): StepStatus = when {
        steps.any { it.status == StepStatus.UNSUCCESSFUL } -> StepStatus.UNSUCCESSFUL
        steps.all { it.status == StepStatus.SUCCESSFUL } -> StepStatus.SUCCESSFUL
        steps.any { it.status == StepStatus.ONGOING } -> StepStatus.ONGOING
        steps.any { it.status == StepStatus.SUCCESSFUL } -> StepStatus.ONGOING
        else -> StepStatus.QUEUED
    }

    private fun overallProgress(steps: List<Step>): Float {
        if (steps.isEmpty()) return 0f
        val completed = steps.sumOf { step ->
            when (step.status) {
                StepStatus.SUCCESSFUL -> 1.0
                StepStatus.ONGOING -> (step.progress ?: 0.5f).toDouble().coerceIn(0.0, 1.0)
                else -> 0.0
            }
        }
        return (completed / steps.size).toFloat().coerceIn(0f, 1f)
    }
}
