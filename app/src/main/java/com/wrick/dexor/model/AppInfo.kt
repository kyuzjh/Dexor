package com.wrick.dexor.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.wrick.dexor.R

enum class InstallSource {
    SYSTEM, GOOGLE_PLAY, USER
}

enum class AppFilter {
    USER, SYSTEM
}

enum class SortMode {
    NAME, DEX_STATUS, SOURCE
}

/** How Dexor obtains elevated (shell/root) privileges. */
enum class PrivilegeMethod {
    SHIZUKU,
    ROOT
}

/**
 * Unified privilege state used by the UI.
 * - [NOT_AVAILABLE]: the selected backend is not running/installed (Shizuku inactive, no su binary)
 * - [NO_PERMISSION]: the backend is present but permission/root access has not been granted yet
 * - [READY]: elevated command execution is available
 */
enum class PrivilegeState {
    NOT_AVAILABLE,
    NO_PERMISSION,
    READY
}

data class CompileMode(
    val id: String,
    val label: String,
    @StringRes val descriptionRes: Int,
    val estimatedSecondsPerApp: Int
)

val COMPILE_MODES = listOf(
    CompileMode(
        id = "verify",
        label = "verify",
        descriptionRes = R.string.mode_verify_desc,
        estimatedSecondsPerApp = 5
    ),
    CompileMode(
        id = "space",
        label = "space",
        descriptionRes = R.string.mode_space_desc,
        estimatedSecondsPerApp = 15
    ),
    CompileMode(
        id = "speed",
        label = "speed",
        descriptionRes = R.string.mode_speed_desc,
        estimatedSecondsPerApp = 30
    ),
    CompileMode(
        id = "everything",
        label = "everything",
        descriptionRes = R.string.mode_everything_desc,
        estimatedSecondsPerApp = 60
    )
)

@Immutable
data class AppInfo(
    val name: String,
    val packageName: String,
    val source: InstallSource,
    val dexStatus: String,
    val dexReason: String,
    val lastUpdateTime: Long,
    val lastStatusChangeTime: Long? = null,
    val lastCompilationTime: Long? = null,
    val versionName: String,
    val versionCode: Long,
    val targetSdk: Int,
    val minSdk: Int?,
    val codePath: String?,
    val dataDir: String?
)

