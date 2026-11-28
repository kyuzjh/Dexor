package com.wrick.dexor.privilege

import android.content.Context
import com.wrick.dexor.model.PrivilegeMethod
import com.wrick.dexor.model.PrivilegeState
import com.wrick.dexor.shizuku.ShizukuHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

/**
 * Central entry point for elevated command execution.
 *
 * Dexor supports two interchangeable privilege backends:
 *  - [PrivilegeMethod.SHIZUKU] : shell commands executed through Shizuku's binder.
 *  - [PrivilegeMethod.ROOT]    : shell commands executed through `su`.
 *
 * Every consumer (DexManager, repository, view model) talks to this object instead of
 * a specific backend, so the selected method is transparent to the rest of the app.
 */
object PrivilegeManager {

    private const val PREFS_NAME = "dexor_privilege"
    private const val KEY_METHOD = "privilege_method"
    private const val KEY_ROOT_GRANTED = "root_granted"

    private val SU_LOCATIONS = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/su/bin/su",
        "/debug_ramdisk/su"
    )

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var cachedMethod: PrivilegeMethod? = null

    @Volatile
    private var rootAccessGranted: Boolean = false

    @Volatile
    private var rootAvailable: Boolean? = null

    fun init(context: Context) {
        appContext = context.applicationContext
        cachedMethod = null
        rootAvailable = null
        rootAccessGranted = prefs()?.getBoolean(KEY_ROOT_GRANTED, false) ?: false
    }

    private fun prefs() = appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // --- Selected method ---

    fun getMethod(): PrivilegeMethod {
        cachedMethod?.let { return it }
        val stored = prefs()?.getString(KEY_METHOD, PrivilegeMethod.SHIZUKU.name)
        val method = runCatching { PrivilegeMethod.valueOf(stored ?: "") }
            .getOrDefault(PrivilegeMethod.SHIZUKU)
        cachedMethod = method
        return method
    }

    fun setMethod(method: PrivilegeMethod) {
        cachedMethod = method
        prefs()?.edit()?.putString(KEY_METHOD, method.name)?.apply()
    }

    // --- Shizuku ---

    fun isShizukuAvailable(): Boolean = ShizukuHelper.isShizukuAvailable()

    fun hasShizukuPermission(): Boolean = ShizukuHelper.hasPermission()

    fun requestShizukuPermission() = ShizukuHelper.requestPermission()

    // --- Root ---

    /** Clears cached availability so probes run again (e.g. user installed root / started Shizuku). */
    fun refreshAvailability() {
        rootAvailable = null
    }

    /** True when a `su` binary is present on the device. Does not trigger a prompt. */
    fun isRootAvailable(): Boolean {
        rootAvailable?.let { return it }
        val available = detectRootBinary()
        rootAvailable = available
        return available
    }

    private fun detectRootBinary(): Boolean {
        for (path in SU_LOCATIONS) {
            try {
                if (File(path).exists()) return true
            } catch (_: Exception) {
                // ignore and keep probing
            }
        }
        return try {
            val process = ProcessBuilder("sh", "-c", "command -v su").start()
            val exit = process.waitFor()
            process.destroy()
            exit == 0
        } catch (_: Exception) {
            false
        }
    }

    /** True when root was previously granted and `su` is still available. */
    fun hasRootAccess(): Boolean = rootAccessGranted && isRootAvailable()

    /**
     * Ask `su` for root access. This is what triggers the Magisk / KernelSU / SuperSU prompt.
     * Returns true when the command executed as uid 0.
     */
    suspend fun requestRootAccess(): Boolean = withContext(Dispatchers.IO) {
        if (!isRootAvailable()) {
            setRootGranted(false)
            return@withContext false
        }
        val result = runRootCommand("id")
        val granted = result.first && result.second.contains("uid=0")
        setRootGranted(granted)
        granted
    }

    private fun setRootGranted(granted: Boolean) {
        rootAccessGranted = granted
        prefs()?.edit()?.putBoolean(KEY_ROOT_GRANTED, granted)?.apply()
    }

    // --- Unified state ---

    fun getState(): PrivilegeState = when (getMethod()) {
        PrivilegeMethod.SHIZUKU -> when {
            !isShizukuAvailable() -> PrivilegeState.NOT_AVAILABLE
            !hasShizukuPermission() -> PrivilegeState.NO_PERMISSION
            else -> PrivilegeState.READY
        }
        PrivilegeMethod.ROOT -> when {
            !isRootAvailable() -> PrivilegeState.NOT_AVAILABLE
            !hasRootAccess() -> PrivilegeState.NO_PERMISSION
            else -> PrivilegeState.READY
        }
    }

    fun isReady(): Boolean = getState() == PrivilegeState.READY

    // --- Command execution ---

    suspend fun exec(command: String): Result<String> = when (getMethod()) {
        PrivilegeMethod.SHIZUKU -> ShizukuHelper.exec(command)
        PrivilegeMethod.ROOT -> execRoot(command)
    }

    suspend fun execOrEmpty(command: String): String = exec(command).getOrDefault("")

    private suspend fun execRoot(command: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!isRootAvailable()) {
                return@withContext Result.failure(
                    IllegalStateException("Root is not available on this device")
                )
            }
            if (!rootAccessGranted) {
                val granted = requestRootAccess()
                if (!granted) {
                    return@withContext Result.failure(
                        SecurityException("Root access not granted")
                    )
                }
            }
            val (success, output) = runRootCommand(command)
            if (success) {
                Result.success(output)
            } else {
                Result.failure(Exception(output.ifBlank { "Root command failed" }))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Runs `su -c <command>` and returns (exitCode == 0, merged output).
     * stderr is merged into stdout to avoid pipe-buffer deadlocks.
     */
    private fun runRootCommand(command: String): Pair<Boolean, String> {
        var process: Process? = null
        return try {
            val proc = ProcessBuilder("su", "-c", command)
                .redirectErrorStream(true)
                .start()
            process = proc
            val output = BufferedReader(InputStreamReader(proc.inputStream)).use { it.readText() }
            val exitCode = proc.waitFor()
            Pair(exitCode == 0, output.trim())
        } catch (e: Exception) {
            Pair(false, e.message ?: "Failed to execute root command")
        } finally {
            try {
                process?.destroy()
            } catch (_: Exception) {
                // ignore
            }
        }
    }
}
