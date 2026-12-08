package com.zyonmouse.pro

import android.os.Build

data class DeviceReport(
    val manufacturer: String,
    val model: String,
    val androidRelease: String,
    val sdk: Int,
    val baselineSupported: Boolean
)

object DeviceCompatibility {
    fun inspect(): DeviceReport = DeviceReport(
        manufacturer = Build.MANUFACTURER.orEmpty(),
        model = Build.MODEL.orEmpty(),
        androidRelease = Build.VERSION.RELEASE.orEmpty(),
        sdk = Build.VERSION.SDK_INT,
        baselineSupported = Build.VERSION.SDK_INT >= 26
    )

    fun describe(): String {
        val d = inspect()
        return "Fabricante: ${d.manufacturer}\nModelo: ${d.model}\nAndroid: ${d.androidRelease} (API ${d.sdk})\n" +
            if (d.baselineSupported) "Base do app: compatível. Isso não garante que o jogo aceite os gestos." 
            else "Não compatível: requer Android 8.0 (API 26) ou superior."
    }
}
