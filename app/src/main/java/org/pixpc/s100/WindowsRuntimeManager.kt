package org.pixpc.s100

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/** PixPC's handoff bridge to a separately installed Winlator-compatible runtime.
 * This is app-to-app handoff, not an embedded Wine/Box64 runtime.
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
        try { activity.startActivityForResult(intent, REQUEST_WINDOWS_APP) }
        catch (_: Exception) { Toast.makeText(activity, "File picker unavailable", Toast.LENGTH_SHORT).show() }
    }

    fun handoff(uri: Uri) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        // Try the commonly used Winlator package first, then let Android route it.
        val explicit = Intent(send).setPackage(WINLATOR_PACKAGE)
        try {
            activity.startActivity(explicit)
        } catch (_: Exception) {
            try { activity.startActivity(Intent.createChooser(send, "Send to Windows compatibility runtime")) }
            catch (_: Exception) { Toast.makeText(activity, "No compatible runtime is available", Toast.LENGTH_LONG).show() }
        }
    }

    companion object {
        const val REQUEST_WINDOWS_APP = 701
        const val WINLATOR_PACKAGE = "com.winlator"
    }
}
