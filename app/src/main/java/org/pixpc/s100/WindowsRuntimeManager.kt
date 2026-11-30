package org.pixpc.s100

import android.app.Activity
import android.content.Intent
import android.widget.Toast

/** Opens a document picker, then MainActivity shares the selected document
 * with Android's chooser so a compatible, separately installed runtime can receive it.
 * PixPC does not bundle or execute Wine/Box64 binaries in this scaffold.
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
        } catch (_: Exception) {
            Toast.makeText(activity, "File picker unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val REQUEST_WINDOWS_APP = 701
    }
}
