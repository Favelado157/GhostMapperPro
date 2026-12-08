package com.zyonmouse.pro

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.pm.ActivityInfo

class MainActivity : Activity() {
    private val bg = Color.rgb(5, 10, 20)
    private val panel = Color.rgb(12, 24, 42)
    private val cyan = Color.rgb(0, 205, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(bg)
            setPadding(22, 18, 22, 18)
        }
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(panel)
        }
        nav.addView(label("ZYON\nMOUSE PRO", 23f, cyan))
        nav.addView(label("ANDROID MAPPER • v0.2.0", 10f, Color.LTGRAY))
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 8, 8)
        }
        content.addView(label("PAINEL DE CONTROLE", 25f, Color.WHITE))
        content.addView(label("Mapeamento externo de teclado e mouse • Android 8+", 13f, Color.LTGRAY))
        val status = ActivationManager.inspect(this)
        val summary = "Acessibilidade: ${if (MapperService.instance != null) "ATIVA" else "verificar"}   •   Root: ${status.root}   •   Shizuku: ${status.shizuku}"
        content.addView(card(summary))
        content.addView(label("MÉTODOS DE ATIVAÇÃO", 16f, cyan))
        val methods = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(
            "USB / COMPUTER" to "Requer ADB por computador; a conexão ADB não pode ser confirmada diretamente pelo app.",
            "WIRELESS" to "Use Depuração sem fio e pareamento ADB do Android; Shizuku pode fornecer a sessão autorizada.",
            "ROOT" to "Verifica su real e solicita autorização ao gerenciador de superusuário.",
            "DEVICE-BY-DEVICE" to "Identifica fabricante/modelo/Android; compatibilidade ainda precisa de teste por aparelho.",
            "SHIZUKU" to "Verifica serviço e solicita permissão oficial ao Shizuku."
        ).forEach { (name, detail) ->
            val c = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(12, 10, 12, 10)
                setBackgroundColor(panel)
            }
            c.addView(label(name, 13f, cyan))
            c.addView(label(detail, 10f, Color.LTGRAY))
            val b = Button(this).apply {
                text = if (name == "ROOT") "VERIFICAR ROOT" else if (name == "SHIZUKU") "CONECTAR SHIZUKU" else "INSTRUÇÕES"
                setOnClickListener {
                    when (name) {
                        "ROOT" -> Toast.makeText(this@MainActivity, ActivationManager.checkRoot(), Toast.LENGTH_LONG).show()
                        "SHIZUKU" -> ActivationManager.requestShizuku(this@MainActivity) { msg -> Toast.makeText(this@MainActivity, msg, Toast.LENGTH_LONG).show() }
                        "DEVICE-BY-DEVICE" -> android.app.AlertDialog.Builder(this@MainActivity)
                            .setTitle("Diagnóstico do dispositivo")
                            .setMessage(DeviceCompatibility.describe())
                            .setPositiveButton("OK", null).show()
                        else -> showMethodInfo(name, detail)
                    }
                }
            }
            c.addView(b)
            methods.addView(c, LinearLayout.LayoutParams(0, -1, 1f).apply { setMargins(4, 4, 4, 4) })
        }
        content.addView(methods, LinearLayout.LayoutParams(-1, 0, 1f))
        content.addView(label("MAPEAMENTO", 16f, cyan))
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(actionButton("AUTORIZAR ACESSIBILIDADE") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        actions.addView(actionButton("AUTORIZAR SOBREPOSIÇÃO") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        })
        actions.addView(actionButton("ABRIR EDITOR") {
            if (!Settings.canDrawOverlays(this@MainActivity)) {
                Toast.makeText(this@MainActivity, "Autorize a sobreposição primeiro.", Toast.LENGTH_LONG).show()
            } else MapperService.instance?.showEditor()
                ?: Toast.makeText(this@MainActivity, "Ative o serviço Zyon nas configurações de acessibilidade.", Toast.LENGTH_LONG).show()
        })
        actions.addView(actionButton("PERFIS / CONFIG.") { showProfiles() })
        content.addView(actions)
        content.addView(label("Nota: a versão inicial mapeia teclas físicas para toques pontuais via AccessibilityService. Captura de mouse relativo, WASD simultâneo e câmera FPS ainda não estão implementados.", 10f, Color.LTGRAY))
        root.addView(nav, LinearLayout.LayoutParams(210, -1))
        root.addView(content, LinearLayout.LayoutParams(0, -1, 1f))
        setContentView(root)
    }

    private fun label(text: String, size: Float, color: Int) = TextView(this).apply {
        this.text = text; textSize = size; setTextColor(color); setPadding(4, 7, 4, 7)
    }

    private fun card(text: String) = TextView(this).apply {
        this.text = text; textSize = 13f; setTextColor(Color.WHITE); setPadding(14, 12, 14, 12)
        setBackgroundColor(panel)
    }

    private fun actionButton(text: String, run: () -> Unit) = Button(this).apply {
        this.text = text; setOnClickListener { run() }
    }

    private fun showMethodInfo(title: String, detail: String) {
        android.app.AlertDialog.Builder(this).setTitle(title).setMessage(detail + "\n\nNenhum estado será marcado como ativo sem uma verificação real.")
            .setPositiveButton("ENTENDI", null).show()
    }

    private fun showProfiles() {
        val prefs = getSharedPreferences("zyon_profiles", MODE_PRIVATE)
        val current = prefs.getString("active_profile", "Free Fire") ?: "Free Fire"
        val input = EditText(this).apply { setText(current); hint = "Nome do perfil" }
        android.app.AlertDialog.Builder(this).setTitle("Perfil ativo").setView(input)
            .setPositiveButton("SALVAR") { _, _ ->
                prefs.edit().putString("active_profile", input.text.toString().ifBlank { "Padrão" }).apply()
                Toast.makeText(this, "Perfil salvo neste dispositivo.", Toast.LENGTH_SHORT).show()
            }.setNegativeButton("CANCELAR", null).show()
    }
}
