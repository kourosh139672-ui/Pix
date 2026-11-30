package org.pixpc.s100.runtime

/**
 * PixPC Windows compatibility runtime abstraction.
 * The Android/Linux kernel is the host; this interface will bridge to a
 * compatible user-space runtime (for example a Wine-based layer) later.
 * This is scaffolding only: it does not execute Windows binaries yet.
 */
interface WindowsRuntime {
    fun initialize(): RuntimeResult
    fun launch(appPath: String, arguments: List<String> = emptyList()): RuntimeResult
    fun shutdown()
}

sealed class RuntimeResult {
    data object Ready : RuntimeResult()
    data class Unsupported(val reason: String) : RuntimeResult()
    data class Failed(val message: String) : RuntimeResult()
}
