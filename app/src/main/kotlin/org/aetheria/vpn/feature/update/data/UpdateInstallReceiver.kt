package org.aetheria.vpn.feature.update.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.aetheria.vpn.di.appComponent

class UpdateInstallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        context.appComponent.apkInstaller.onInstallStatus(intent)
    }
}
