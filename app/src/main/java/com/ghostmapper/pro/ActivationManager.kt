package com.zyonmouse.pro

import android.content.Context
import rikka.shizuku.Shizuku

data class ActivationStatus(val root: String, val shizuku: String)

object ActivationManager {
    private const val REQUEST_CODE = 7401

    fun inspect(context: Context): ActivationStatus {
        val root = checkRoot()
        val shizuku = when {
            !Shizuku.pingBinder() -> "não iniciado"
            Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED -> "autorizado"
            else -> "aguardando permissão"
        }
        return ActivationStatus(root, shizuku)
    }

    fun checkRoot(): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            val output = process.inputStream.bufferedReader().use { it.readText() }
            val code = process.waitFor()
            if (code == 0 && output.contains("uid=0")) "disponível" else "não autorizado"
        } catch (_: Exception) {
            "não disponível"
        }
    }

    fun requestShizuku(context: Context, result: (String) -> Unit) {
        if (!Shizuku.pingBinder()) {
            result("Shizuku não está iniciado. Abra o app Shizuku e inicie o serviço.")
            return
        }
        if (Shizuku.isPreV11()) {
            result("Versão do Shizuku incompatível. Atualize o Shizuku.")
            return
        }
        if (Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            result("Permissão Shizuku já concedida.")
            return
        }
        try {
            Shizuku.addRequestPermissionResultListener { requestCode, grantResult ->
                if (requestCode == REQUEST_CODE) {
                    result(if (grantResult == android.content.pm.PackageManager.PERMISSION_GRANTED)
                        "Permissão Shizuku concedida." else "Permissão Shizuku negada.")
                }
            }
            Shizuku.requestPermission(REQUEST_CODE)
        } catch (e: Exception) {
            result("Não foi possível solicitar Shizuku: ${e.message ?: "erro desconhecido"}")
        }
    }
}
