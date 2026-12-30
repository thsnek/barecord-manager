package app.revenge.manager.installer.step.download

import androidx.compose.runtime.Stable
import app.revenge.manager.BuildConfig
import app.revenge.manager.R
import app.revenge.manager.installer.step.download.base.DownloadStep
import java.io.File

/**
 * Downloads the Barecord payload.
 *
 * PLACEHOLDER: the payload is phase 2 and does not exist yet.
 * BuildConfig.PAYLOAD_URL points at where it will live. Until then
 * this step fails on purpose instead of downloading someone else's mod
 * and calling it Barecord.
 */
@Stable
class DownloadModStep(
    workingDir: File
): DownloadStep() {

    override val nameRes = R.string.step_dl_mod

    override val downloadFullUrl: String = BuildConfig.PAYLOAD_URL
    override val destination = preferenceManager.moduleLocation
    override val workingCopy = workingDir.resolve("barecord-payload.apk")

}
