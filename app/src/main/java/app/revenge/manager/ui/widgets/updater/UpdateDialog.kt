package app.revenge.manager.ui.widgets.updater

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.revenge.manager.R
import app.revenge.manager.network.dto.Asset
import app.revenge.manager.network.dto.Release

@Composable
fun UpdateDialog(
    release: Release,
    asset: Asset?,
    isUpdating: Boolean,
    progress: Float?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isUpdating) onDismiss() },
        confirmButton = {
            FilledTonalButton(onClick = onConfirm, enabled = !isUpdating && asset != null) {
                Box {
                    Text(
                        text = stringResource(R.string.manager_update_action),
                        color = if (isUpdating) Color.Transparent else LocalContentColor.current
                    )
                    if (isUpdating) {
                        if (progress != null) {
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.size(24.dp).align(Alignment.Center),
                                strokeWidth = 3.dp
                            )
                        } else {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp).align(Alignment.Center),
                                strokeWidth = 3.dp
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isUpdating) {
                Text(stringResource(R.string.manager_update_later))
            }
        },
        title = { Text(stringResource(R.string.manager_update_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.manager_update_version, release.tagName),
                    style = MaterialTheme.typography.titleSmall
                )
                asset?.let {
                    Text(
                        text = stringResource(
                            R.string.manager_update_size,
                            String.format("%.1f", it.size / 1024.0 / 1024.0)
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                    )
                }
                release.body?.takeIf { it.isNotBlank() }?.let { body ->
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState())
                    )
                }
            }
        },
        icon = {
            Icon(imageVector = Icons.Filled.SystemUpdate, contentDescription = null)
        }
    )
}
