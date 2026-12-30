package app.revenge.manager.installer.step.patching

import app.revenge.manager.BuildConfig
import app.revenge.manager.R
import app.revenge.manager.installer.step.Step
import app.revenge.manager.installer.step.StepGroup
import app.revenge.manager.installer.step.StepRunner
import app.revenge.manager.installer.step.download.DownloadModStep
import java.io.File

/**
 * Uses LSPatch to inject the Barecord payload into Discord
 *
 * @param signedDir The signed apks to patch
 * @param lspatchedDir Output directory for LSPatch
 */
class AddModStep(
    private val signedDir: File,
    private val lspatchedDir: File
) : Step() {

    override val group = StepGroup.PATCHING
    override val nameRes = R.string.step_add_mod

    // The payload does these deletions at runtime. They complete together
    // when the payload is injected, not before.
    override val displayLabels = listOf(
        R.string.step_add_mod,
        R.string.step_delete_quests,
        R.string.step_delete_shop,
        R.string.step_delete_decorations,
        R.string.step_delete_checkpoint,
        R.string.step_delete_activity,
        R.string.step_delete_promoted,
        R.string.step_delete_templates,
        R.string.step_delete_passkey,
        R.string.step_delete_gift,
    )

    override suspend fun run(runner: StepRunner) {
        val mod = runner.getCompletedStep<DownloadModStep>().workingCopy

        runner.logger.i("Adding ${BuildConfig.MOD_NAME} payload with LSPatch")
        val files = signedDir.listFiles()
            ?.takeIf { it.isNotEmpty() }
            ?: throw Error("Missing APKs from signing step")

        app.revenge.manager.installer.util.Patcher.patch(
            runner.logger,
            outputDir = lspatchedDir,
            apkPaths = files.map { it.absolutePath },
            embeddedModules = listOf(mod.absolutePath)
        )
    }

}