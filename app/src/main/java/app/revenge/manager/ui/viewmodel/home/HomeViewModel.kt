package app.revenge.manager.ui.viewmodel.home

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.Settings
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.revenge.manager.BuildConfig
import app.revenge.manager.R
import app.revenge.manager.domain.manager.DownloadManager
import app.revenge.manager.domain.manager.DownloadResult
import app.revenge.manager.domain.manager.InstallManager
import app.revenge.manager.domain.manager.InstallMethod
import app.revenge.manager.domain.manager.PreferenceManager
import app.revenge.manager.domain.repository.RestRepository
import app.revenge.manager.installer.Installer
import app.revenge.manager.installer.session.SessionInstaller
import app.revenge.manager.installer.shizuku.ShizukuInstaller
import app.revenge.manager.installer.shizuku.ShizukuPermissions
import app.revenge.manager.network.dto.Release
import app.revenge.manager.network.utils.dataOrNull
import app.revenge.manager.utils.comparePayloadVersions
import app.revenge.manager.utils.isMiui
import app.revenge.manager.utils.showToast
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.coroutines.launch
import java.io.File

class HomeViewModel(
    private val repo: RestRepository,
    val context: Context,
    val prefs: PreferenceManager,
    val installManager: InstallManager,
    private val downloadManager: DownloadManager
) : ScreenModel {

    private val cacheDir = context.externalCacheDir ?: File(
        Environment.getExternalStorageDirectory(),
        Environment.DIRECTORY_DOWNLOADS
    ).resolve(BuildConfig.MANAGER_NAME).also { it.mkdirs() }

    /** Latest Barecord payload release from GitHub, null until fetched / on failure. */
    var latestPayload by mutableStateOf<Release?>(null)
        private set

    val payloadAsset get() = latestPayload?.assets?.firstOrNull { it.name == "barecord-payload.apk" }

    /**
     * True when Barecord is installed but its payload is not the latest.
     * Installs from before payload tracking have a blank version; those count
     * as needing an update instead of falling back to Reinstall.
     */
    val payloadUpdateAvailable: Boolean
        get() {
            val latest = latestPayload?.tagName ?: return false
            if (installManager.current == null) return false
            val installed = prefs.moduleVersion
            if (installed.isBlank()) return true
            return comparePayloadVersions(latest, installed)?.let { it != 0 }
                ?: !latest.equals(installed, ignoreCase = true)
        }

    /** Latest Barecord Manager release, only from thsnek/barecord-manager. */
    var managerRelease by mutableStateOf<Release?>(null)
        private set
    var showManagerUpdateDialog by mutableStateOf(false)
    var isUpdatingManager by mutableStateOf(false)

    val managerAsset get() = managerRelease?.assets?.firstOrNull {
        it.name.startsWith("Barecord-Manager") && it.name.endsWith(".apk")
    } ?: managerRelease?.assets?.firstOrNull { it.name.endsWith(".apk") }

    init {
        refreshPayloadRelease()
        checkForManagerUpdate()
    }

    fun refreshPayloadRelease() {
        installManager.getInstalled()
        screenModelScope.launch {
            repo.getLatestRelease(BuildConfig.REPO).dataOrNull?.let { latestPayload = it }
        }
    }

    private fun checkForManagerUpdate() {
        if (BuildConfig.DEBUG) return
        screenModelScope.launch {
            val release = repo.getLatestRelease(BuildConfig.MANAGER_REPO).dataOrNull ?: return@launch
            val newer = comparePayloadVersions(release.tagName, BuildConfig.VERSION_NAME)
                ?.let { it > 0 } ?: false
            if (newer) {
                managerRelease = release
                showManagerUpdateDialog = true
            }
        }
    }

    /** Only runs after the user taps Update in the dialog. */
    fun downloadAndInstallManagerUpdate(onProgressUpdate: (Float?) -> Unit) {
        val url = managerAsset?.browserDownloadUrl ?: return
        if (isUpdatingManager) return
        screenModelScope.launch {
            val update = File(cacheDir, "barecord-manager-update.apk")
            if (update.exists()) update.delete()
            isUpdatingManager = true
            val result = downloadManager.downloadUpdate(url, update, onProgressUpdate)
            isUpdatingManager = false
            if (result !is DownloadResult.Success) {
                if (result is DownloadResult.Error) {
                    Log.e("HomeViewModel", "Manager update download failed: ${result.debugReason}")
                    context.showToast(R.string.msg_download_failed)
                }
                return@launch
            }
            val installMethod = if (prefs.installMethod == InstallMethod.SHIZUKU &&
                !ShizukuPermissions.waitShizukuPermissions()
            ) {
                context.showToast(R.string.msg_shizuku_denied)
                InstallMethod.DEFAULT
            } else prefs.installMethod
            val installer: Installer = when (installMethod) {
                InstallMethod.DEFAULT -> SessionInstaller(context)
                InstallMethod.SHIZUKU -> ShizukuInstaller(context)
            }
            installer.installApks(silent = !isMiui, update)
        }
    }

    /** Call right before opening the installer so success can record this version. */
    fun markInstallStarted() {
        prefs.pendingModuleVersion = latestPayload?.tagName ?: ""
    }

    fun launchMod() {
        installManager.current?.let {
            val intent = context.packageManager.getLaunchIntentForPackage(it.packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun uninstallMod() {
        installManager.uninstall()
    }

    fun launchModInfo() {
        installManager.current?.let {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                data = Uri.parse("package:${it.packageName}")
                context.startActivity(this)
            }
        }
    }


}
