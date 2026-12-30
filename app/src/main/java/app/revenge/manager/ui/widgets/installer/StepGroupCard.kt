package app.revenge.manager.ui.widgets.installer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.revenge.manager.R
import app.revenge.manager.installer.step.Step
import app.revenge.manager.installer.step.StepStatus
import app.revenge.manager.installer.step.download.base.DownloadStep
import app.revenge.manager.utils.thenIf

private val PATCHING_LABEL_ORDER = listOf(
    R.string.step_add_mod,
    R.string.step_delete_quests,
    R.string.step_delete_shop,
    R.string.step_delete_decorations,
    R.string.step_patch_manifests,
    R.string.step_delete_checkpoint,
    R.string.step_delete_activity,
    R.string.step_delete_promoted,
    R.string.step_delete_templates,
    R.string.step_delete_passkey,
    R.string.step_change_icon,
    R.string.step_delete_gift,
)

/**
 * Collapsable card containing a group of steps
 *
 * @param name The name of this group
 * @param isCurrent Whether this card is expanded
 * @param steps The steps belonging to this group
 * @param onClick Action taken when the header of the group is clicked
 */
@Composable
fun StepGroupCard(
    name: String,
    isCurrent: Boolean,
    steps: List<Step>,
    onClick: () -> Unit
) {
    val status = when {
        steps.all { it.status == StepStatus.QUEUED } -> StepStatus.QUEUED
        steps.all { it.status == StepStatus.SUCCESSFUL } -> StepStatus.SUCCESSFUL
        steps.any { it.status == StepStatus.ONGOING } -> StepStatus.ONGOING
        steps.any { it.status == StepStatus.UNSUCCESSFUL } -> StepStatus.UNSUCCESSFUL
        else -> StepStatus.ONGOING
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .thenIf(isCurrent) {
                background(MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .clickable(onClick = onClick)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            StepIcon(status, 24.dp, progress = null)

            Text(text = name)

            Spacer(modifier = Modifier.weight(1f))

            if (status != StepStatus.ONGOING && status != StepStatus.QUEUED) {
                Text(
                    text = "%.2fs".format(steps.sumOf { it.durationMs } / 1000f), // Displays the duration rounded to the hundredths place. ex. 10.13s
                    style = MaterialTheme.typography.labelMedium
                )
            }

            val (arrow, cd) = when {
                isCurrent -> Icons.Filled.KeyboardArrowUp to R.string.action_collapse
                else -> Icons.Filled.KeyboardArrowDown to R.string.action_expand
            }

            Icon(
                imageVector = arrow,
                contentDescription = stringResource(cd)
            )
        }

        AnimatedVisibility(visible = isCurrent) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background.copy(0.6f))
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(start = 4.dp)
            ) {
                // Display order is Snek's approved label order. Status, progress
                // and duration stay tied to the real step each label belongs to,
                // so a label only completes when its step actually completes.
                val rows = steps.flatMap { step ->
                    step.displayLabels.mapIndexed { index, labelRes -> Triple(step, index, labelRes) }
                }.sortedBy { (_, _, labelRes) ->
                    PATCHING_LABEL_ORDER.indexOf(labelRes).takeIf { it >= 0 } ?: Int.MAX_VALUE
                }
                rows.forEach { (step, index, labelRes) ->
                    StepRow(
                        name = stringResource(labelRes),
                        status = step.status,
                        progress = if (index == 0) step.progress else null,
                        cached = index == 0 && ((step as? DownloadStep)?.cached ?: false),
                        duration = if (index == step.displayLabels.lastIndex) step.durationMs / 1000f else -1f
                    )
                }
            }
        }
    }
}