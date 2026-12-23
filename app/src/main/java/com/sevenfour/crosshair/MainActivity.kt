package com.sevenfour.crosshair

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private lateinit var preview: CrosshairView
    private lateinit var shapeSpinner: Spinner
    private lateinit var sizeBar: SeekBar
    private lateinit var thicknessBar: SeekBar
    private lateinit var gapBar: SeekBar
    private lateinit var opacityBar: SeekBar
    private var config = CrosshairConfig()
    private val colors = intArrayOf(
        Color.RED, 0xFFFF3B4F.toInt(), Color.GREEN, Color.CYAN,
        Color.YELLOW, Color.WHITE, 0xFFB66BFF.toInt(), Color.BLACK
    )
    private val bg = 0xFF10141B.toInt()
    private val panel = 0xFF1A222D.toInt()
    private val mint = 0xFF00D9A6.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        config = CrosshairConfig.load(this)
        buildUi()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(20))
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val title = TextView(this).apply {
            text = "7i4 Crosshair"
            textSize = 27f; setTextColor(Color.WHITE); typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        val subtitle = TextView(this).apply {
            text = "صمّم نقطة تصويبك بطريقتك"
            textSize = 14f; setTextColor(0xFF9EABB9.toInt())
        }
        content.addView(title)
        content.addView(subtitle, marginParams(0, 4, 0, 18))

        val previewPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12)); setBackgroundColor(panel)
        }
        preview = CrosshairView(this, config).apply { setBackgroundColor(0xFF26313F.toInt()) }
        previewPanel.addView(preview, LinearLayout.LayoutParams(-1, dp(180)))
        val previewLabel = TextView(this).apply {
            text = "معاينة مباشرة"; textSize = 12f; setTextColor(0xFFB8C4D1.toInt())
            gravity = Gravity.CENTER
        }
        previewPanel.addView(previewLabel, marginParams(0, 8, 0, 0))
        content.addView(previewPanel, marginParams(0, 0, 0, 18))

        section(content, "شكل التصويب")
        shapeSpinner = Spinner(this)
        val shapes = arrayOf("نقطة", "علامة +", "دائرة", "دائرة مع نقطة", "تصميم مخصص")
        shapeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, shapes)
        shapeSpinner.setSelection(config.shape.coerceIn(0, 4))
        content.addView(shapeSpinner, marginParams(0, 5, 0, 12))
        shapeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                config = config.copy(shape = position); refresh()
            }
        }

        section(content, "اللون")
        val colorRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        colors.forEach { color ->
            val b = View(this).apply {
                background = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.OVAL
                    setColor(color); setStroke(dp(2), if (config.color == color) mint else 0xFF536171.toInt())
                }
                setOnClickListener { config = config.copy(color = color); refresh(); buildUi() }
            }
            colorRow.addView(b, LinearLayout.LayoutParams(dp(31), dp(31)).apply { marginEnd = dp(9) })
        }
        content.addView(colorRow, marginParams(0, 7, 0, 14))

        sizeBar = addSlider(content, "الحجم", 8, 70, config.size.toInt())
        thicknessBar = addSlider(content, "السماكة", 1, 12, config.thickness.toInt())
        gapBar = addSlider(content, "المسافة الوسطية", 0, 25, config.gap.toInt())
        opacityBar = addSlider(content, "الشفافية", 10, 100, (config.opacity * 100).toInt())

        val save = button("حفظ التصميم", mint, bg) {
            config = readConfig(); config.save(this); toast("تم حفظ التصميم")
        }
        content.addView(save, marginParams(0, 12, 0, 8))
        val start = button("تشغيل النقطة العائمة", 0xFF2767D8.toInt(), Color.WHITE) {
            config = readConfig(); config.save(this)
            if (!Settings.canDrawOverlays(this)) {
                val i = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                startActivity(i)
                toast("فعّل السماح بالظهور فوق التطبيقات ثم ارجع واضغط تشغيل")
            } else startOverlay()
        }
        content.addView(start, marginParams(0, 0, 0, 8))
        val stop = button("إيقاف النقطة العائمة", 0xFF344253.toInt(), Color.WHITE) {
            stopService(Intent(this, CrosshairOverlayService::class.java))
            toast("تم إيقاف النقطة العائمة")
        }
        content.addView(stop, marginParams(0, 0, 0, 12))
        val note = TextView(this).apply {
            text = "ملاحظة: هذه علامة مرئية عائمة فقط؛ لا تغيّر ملفات اللعبة ولا تضمن تحسين التصويب. قد تختلف طريقة عملها حسب إصدار Android واللعبة."
            textSize = 12f; setTextColor(0xFF9EABB9.toInt())
        }
        content.addView(note)
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun addSlider(parent: LinearLayout, label: String, min: Int, max: Int, value: Int): SeekBar {
        val wrapper = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val text = TextView(this).apply { setTextColor(Color.WHITE); textSize = 13f; this.text = "$label: $value" }
        val bar = SeekBar(this).apply { this.max = max - min; progress = (value - min).coerceIn(0, max-min) }
        wrapper.addView(text); wrapper.addView(bar)
        parent.addView(wrapper, marginParams(0, 2, 0, 7))
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                text.text = "$label: ${p + min}"
                config = when (label) {
                    "الحجم" -> config.copy(size = (p + min).toFloat())
                    "السماكة" -> config.copy(thickness = (p + min).toFloat())
                    "المسافة الوسطية" -> config.copy(gap = (p + min).toFloat())
                    else -> config.copy(opacity = (p + min) / 100f)
                }
                refresh()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        return bar
    }

    private fun readConfig() = config.copy(
        size = sizeBar.progress + 8f,
        thickness = thicknessBar.progress + 1f,
        gap = gapBar.progress.toFloat(),
        opacity = (opacityBar.progress + 10) / 100f
    )

    private fun refresh() {
        if (::preview.isInitialized) preview.update(config)
        if (::preview.isInitialized) {
            config.save(this)
            val running = getSharedPreferences("crosshair", MODE_PRIVATE).getBoolean("overlay_running", false)
            if (running && Settings.canDrawOverlays(this)) {
                try { startService(Intent(this, CrosshairOverlayService::class.java).setAction(CrosshairOverlayService.ACTION_UPDATE)) } catch (_: Exception) {}
            }
        }
    }

    private fun startOverlay() {
        val i = Intent(this, CrosshairOverlayService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
        toast("تم تشغيل النقطة العائمة")
    }

    private fun section(parent: LinearLayout, text: String) {
        parent.addView(TextView(this).apply {
            this.text = text; textSize = 16f; setTextColor(mint)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }, marginParams(0, 5, 0, 2))
    }

    private fun button(text: String, color: Int, textColor: Int, action: () -> Unit) =
        Button(this).apply {
            this.text = text; setTextColor(textColor); setBackgroundColor(color)
            setOnClickListener { action() }
        }

    private fun marginParams(w: Int, top: Int, bottom: Int, unused: Int) =
        LinearLayout.LayoutParams(if (w == 0) -1 else w, -2).apply {
            topMargin = dp(top); bottomMargin = dp(bottom)
        }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
}