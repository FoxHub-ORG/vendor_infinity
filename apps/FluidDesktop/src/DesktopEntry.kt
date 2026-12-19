// SPDX-License-Identifier: Apache-2.0
package com.android.axion.axpcmode.activities

import android.app.Activity
import android.app.ActivityOptions
import android.app.AlertDialog
import android.content.Intent
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.provider.Settings
import android.view.Display
import android.widget.Toast
import com.android.axion.axpcmode.R

/** Keep the tablet launcher as the system home. The desktop is an explicit session. */
class DesktopEntry : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val monitors = getSystemService(DisplayManager::class.java)!!
            .getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
            .filter { it.isValid && it.flags and Display.FLAG_PRIVATE == 0 }
        if (monitors.isEmpty()) {
            openDesktop(Display.DEFAULT_DISPLAY)
            return
        }
        val choices = listOf(getString(R.string.tablet_screen)) + monitors.map { it.name }
        AlertDialog.Builder(this).setTitle(R.string.app_name)
            .setItems(choices.toTypedArray()) { _, index ->
                openDesktop(if (index == 0) Display.DEFAULT_DISPLAY else monitors[index-1].displayId)
            }.setOnCancelListener { finish() }.show()
    }

    private fun openDesktop(id: Int) {
        val secondary = id != Display.DEFAULT_DISPLAY
        val target = if (secondary) SecondaryPcModeLauncherActivity::class.java
            else PcModeLauncherActivity::class.java
        val options = ActivityOptions.makeBasic().apply { launchDisplayId = id }
        try {
            Settings.Secure.putInt(contentResolver, "ax_pc_mode_target_display_id", id)
            Settings.Secure.putInt(contentResolver, "ax_pc_mode", 1)
            startActivity(Intent(this, target).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), options.toBundle())
        } catch (error: RuntimeException) {
            Settings.Secure.putInt(contentResolver, "ax_pc_mode", 0)
            Toast.makeText(this, R.string.display_unavailable, Toast.LENGTH_SHORT).show()
        } finally {
            finish()
        }
    }
}
