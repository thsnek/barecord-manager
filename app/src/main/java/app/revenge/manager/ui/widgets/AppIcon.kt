package app.revenge.manager.ui.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import app.revenge.manager.R
import app.revenge.manager.utils.DiscordVersion

@Composable
fun AppIcon(
    customIcon: Boolean,
    releaseChannel: DiscordVersion.Type,
    modifier: Modifier = Modifier
) {
    // One brown icon. No channel variants, no customization.
    // Raster PNG, not the adaptive-icon XML: Compose painterResource
    // cannot load AdaptiveIconDrawable and crashes on it.
    Image(
        painter = painterResource(id = R.drawable.barecord_logo),
        contentDescription = null,
        modifier = modifier.clip(CircleShape)
    )
}
