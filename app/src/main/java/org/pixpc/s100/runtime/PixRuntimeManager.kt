package org.pixpc.s100.runtime

/** Coordinates the future compatibility runtime without exposing VM controls. */
class PixRuntimeManager {
    private var runtime: WindowsRuntime? = null

    fun status(): String =
        if (runtime == null) "Runtime engine not connected" else "Runtime connected"

    fun connect(candidate: WindowsRuntime): RuntimeResult {
        val result = candidate.initialize()
        if (result == RuntimeResult.Ready) runtime = candidate
        return result
    }

    fun launch(path: String, args: List<String> = emptyList()): RuntimeResult =
        runtime?.launch(path, args) ?: RuntimeResult.Unsupported(
            "No Windows compatibility runtime is installed."
        )

    fun disconnect() {
        runtime?.shutdown()
        runtime = null
    }
}
