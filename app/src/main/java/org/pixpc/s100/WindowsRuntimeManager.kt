package org.pixpc.s100

import android.app.Activity
import android.content.Intent
import android.widget.Toast

/**
 * PixPC Windows-app launcher.
 * The file picker and runtime contract are wired; a Wine/Box64 native backend
 * still needs to be built and packaged for supported Android architectures.
 */
class WindowsRuntimeManager(private val activity: Activity) {
    fun chooseWindowsApp() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                "application/vnd.microsoft.portable-executable",
                "application/x-msi",
                "application/octet-stream"
            ))
        }
        try {
            activity.startActivityForResult(intent, REQUEST_WINDOWS_APP)
            Toast.makeText(activity, "Choose a Windows .EXE or .MSI file", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(activity, "File picker unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val REQUEST_WINDOWS_APP = 701
    }
}
