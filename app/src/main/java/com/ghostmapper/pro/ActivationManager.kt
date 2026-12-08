package com.zyonmouse.pro

import android.content.Context
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.util.concurrent.TimeUnit

data class ActivationStatus(val root: String, val shizuku: String)

object ActivationManager {
    private const val REQUEST_CODE = 7401

    fun inspect(context: Context): ActivationStatus {
        val root = checkRoot()
        val shizuku = try {
            when {
                !Shizuku.pingBinder() -> "não iniciado"
                Shizuku.isPreV11() -> "versão incompatível"
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> "autorizado"
                else -> "aguardando permissão"
            }
        } catch (_: Exception) {
            "indisponível"
        }
        return ActivationStatus(root, shizuku)
    }

    fun checkRoot(): String {
        var process: Process? = null
        return try {
            process = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            val completed = process.waitFor(3, TimeUnit.SECONDS)
            if (!completed) {
                process.destroyForcibly()
                "tempo esgotado / sem resposta"
            } else {
                val output = process.inputStream.bufferedReader().use { it.readText() }
                if (process.exitValue() == 0 && output.contains("uid=0")) "disponível" else "não autorizado"
            }
        } catch (_: Exception) {
            process?.destroyForcibly()
            "não disponível"
        }
    }

    fun requestShizuku(context: Context, result: (String) -> Unit) {
        try {
            if (!Shizuku.pingBinder()) {
                result("Shizuku não está iniciado. Abra o app Shizuku e inicie o serviço.")
                return
            }
            if (Shizuku.isPreV11()) {
                result("Versão do Shizuku incompatível. Atualize o Shizuku.")
                return
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                result("Permissão Shizuku já concedida.")
                return
            }
            val listener = object : Shizuku.OnRequestPermissionResultListener {
                override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
                    if (requestCode != REQUEST_CODE) return
                    Shizuku.removeRequestPermissionResultListener(this)
                    result(if (grantResult == PackageManager.PERMISSION_GRANTED)
                        "Permissão Shizuku concedida." else "Permissão Shizuku negada.")
                }
            }
            Shizuku.addRequestPermissionResultListener(listener)
            Shizuku.requestPermission(REQUEST_CODE)
        } catch (e: Exception) {
            result("Não foi possível solicitar Shizuku: ${e.message ?: "erro desconhecido"}")
        }
    }
}
