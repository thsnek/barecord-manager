package app.revenge.manager.installer.step.download

import androidx.compose.runtime.Stable
import app.revenge.manager.BuildConfig
import app.revenge.manager.R
import app.revenge.manager.installer.step.download.base.DownloadStep
import java.io.File

/**
 * Downloads the Barecord payload.
 *
 * BuildConfig.PAYLOAD_URL points at the Barecord release download.
 * If it cannot be downloaded, the install fails with a plain error
 * instead of downloading someone else's mod and calling it Barecord.
 */
@Stable
class DownloadModStep(
    workingDir: File
): DownloadStep() {

    override val nameRes = R.string.group_download

    override val downloadFullUrl: String = BuildConfig.PAYLOAD_URL
    override val destination = preferenceManager.moduleLocation
    override val workingCopy = workingDir.resolve("barecord-payload.apk")

}
