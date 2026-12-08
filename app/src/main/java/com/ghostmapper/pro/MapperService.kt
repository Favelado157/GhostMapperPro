package com.zyonmouse.pro

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Color
import android.content.Context
import android.view.*
import android.view.accessibility.AccessibilityEvent
import android.widget.*
import org.json.JSONObject

class MapperService : AccessibilityService() {
    companion object { @Volatile var instance: MapperService? = null }
    private var wm: WindowManager? = null
    private var overlay: View? = null
    private val mappings = mutableMapOf<Int, Pair<Float, Float>>()

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        load()
    }

    override fun onDestroy() {
        hideEditor()
        instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount > 0) return false
        val target = mappings[event.keyCode] ?: return false
        val metrics = resources.displayMetrics
        val x = metrics.widthPixels * target.first
        val y = metrics.heightPixels * target.second
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 70))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    private fun load() {
        mappings.clear()
        val raw = getSharedPreferences("zyon_maps", MODE_PRIVATE).getString("keys", "{}") ?: "{}"
        val data = JSONObject(raw)
        for (key in data.keys()) {
            val point = data.getJSONArray(key)
            mappings[key.toInt()] = Pair(point.getDouble(0).toFloat(), point.getDouble(1).toFloat())
        }
    }

    private fun save() {
        val data = JSONObject()
        mappings.forEach { (key, point) ->
            data.put(key.toString(), org.json.JSONArray().put(point.first.toDouble()).put(point.second.toDouble()))
        }
        getSharedPreferences("zyon_maps", MODE_PRIVATE).edit().putString("keys", data.toString()).apply()
    }

    fun showEditor() {
        if (overlay != null) return
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(Color.rgb(9, 23, 42))
        }
        fun field(hintText: String) = EditText(this).apply {
            hint = hintText; setSingleLine(true); setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY)
            box.addView(this)
        }
        box.addView(TextView(this).apply { text = "ZYON MOUSE PRO • EDITOR"; textSize = 18f; setTextColor(Color.CYAN) })
        val key = field("Tecla (ex.: J, SPACE, W)")
        val x = field("Posição X em % (0–100)")
        val y = field("Posição Y em % (0–100)")
        box.addView(Button(this).apply {
            text = "SALVAR MAPEAMENTO"
            setOnClickListener {
                val code = parseKey(key.text.toString())
                val px = x.text.toString().toFloatOrNull()
                val py = y.text.toString().toFloatOrNull()
                if (code == KeyEvent.KEYCODE_UNKNOWN || px == null || py == null || px !in 0f..100f || py !in 0f..100f) {
                    Toast.makeText(this@MapperService, "Informe tecla válida e coordenadas entre 0 e 100.", Toast.LENGTH_LONG).show()
                } else {
                    mappings[code] = Pair(px / 100f, py / 100f)
                    save()
                    Toast.makeText(this@MapperService, "Mapeamento salvo.", Toast.LENGTH_SHORT).show()
                }
            }
        })
        box.addView(Button(this).apply { text = "FECHAR"; setOnClickListener { hideEditor() } })
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL; y = 70 }
        try { wm?.addView(box, params); overlay = box }
        catch (_: Exception) { Toast.makeText(this, "Falha ao abrir editor flutuante.", Toast.LENGTH_LONG).show() }
    }

    private fun parseKey(raw: String): Int {
        val value = raw.trim().uppercase()
        val name = when (value) {
            "SPACE", "ESPAÇO" -> "SPACE"
            "CTRL" -> "CTRL_LEFT"
            "SHIFT" -> "SHIFT_LEFT"
            "ALT" -> "ALT_LEFT"
            else -> value
        }
        return KeyEvent.keyCodeFromString("KEYCODE_$name")
    }

    fun hideEditor() {
        overlay?.let { try { wm?.removeView(it) } catch (_: Exception) {} }
        overlay = null
    }
}
