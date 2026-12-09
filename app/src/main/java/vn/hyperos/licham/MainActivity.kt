package vn.hyperos.licham

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    @SuppressLint("WorldReadableFiles")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = try {
            @Suppress("DEPRECATION")
            getSharedPreferences("prefs", Context.MODE_WORLD_READABLE)
        } catch (_: SecurityException) {
            getSharedPreferences("prefs", Context.MODE_PRIVATE)
        }

        val root = ScrollView(this).apply {
            setPadding(48, 64, 48, 64)
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        root.addView(container)

        val title = TextView(this).apply {
            text = "Lịch Âm HyperOS (Nội địa)"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 16)
        }
        container.addView(title)

        val lunar = LunarCalendar.todayLunar()
        val solarStr = SimpleDateFormat("EEEE, dd/MM/yyyy", Locale("vi", "VN")).format(Date())
        val previewCard = TextView(this).apply {
            text = buildString {
                append("Dương lịch: $solarStr\n")
                append("Âm lịch: ${LunarCalendar.formatLunar(lunar, 1)}\n")
                append("Năm: ${LunarCalendar.getYearCanChi(lunar.year)} · Ngày: ${LunarCalendar.getDayCanChi(lunar.jd)}")
            }
            textSize = 15f
            setBackgroundColor(Color.parseColor("#182196F3"))
            setPadding(32, 28, 32, 28)
        }
        container.addView(previewCard)

        val switchEnable = Switch(this).apply {
            text = "Bật hiển thị Âm lịch trên SystemUI"
            isChecked = prefs.getBoolean("enabled", true)
            setPadding(0, 36, 0, 16)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean("enabled", isChecked).commit()
            }
        }
        container.addView(switchEnable)

        val switchViSolar = Switch(this).apply {
            text = "Việt hóa Thứ, ngày tháng dương lịch (${LunarCalendar.formatVietnameseSolarDate()})"
            isChecked = prefs.getBoolean("vi_solar_date", true)
            setPadding(0, 16, 0, 16)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean("vi_solar_date", isChecked).commit()
            }
        }
        container.addView(switchViSolar)

        val switchStripCn = Switch(this).apply {
            text = "Ẩn / thay thế Âm lịch tiếng Trung có sẵn"
            isChecked = prefs.getBoolean("strip_cn_lunar", true)
            setPadding(0, 16, 0, 28)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean("strip_cn_lunar", isChecked).commit()
            }
        }
        container.addView(switchStripCn)

        val modeLabel = TextView(this).apply {
            text = "Định dạng hiển thị:"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 8, 0, 12)
        }
        container.addView(modeLabel)

        val radioGroup = RadioGroup(this)
        val modes = listOf(
            "Ngắn gọn (${LunarCalendar.formatLunar(lunar, 0)})",
            "Đầy đủ (${LunarCalendar.formatLunar(lunar, 1)})",
            "Kèm Can Chi (${LunarCalendar.formatLunar(lunar, 2)})"
        )
        val savedMode = prefs.getInt("display_mode", 0)
        modes.forEachIndexed { idx, label ->
            val rb = RadioButton(this).apply {
                text = label
                id = idx + 100
                setPadding(12, 12, 12, 12)
            }
            radioGroup.addView(rb)
            if (idx == savedMode) radioGroup.check(rb.id)
        }
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            prefs.edit().putInt("display_mode", checkedId - 100).commit()
        }
        container.addView(radioGroup)

        val btnRestart = Button(this).apply {
            text = "Khởi động lại SystemUI (Áp dụng ngay)"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1976D2"))
            setPadding(32, 28, 32, 28)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 40
            }
            layoutParams = lp
            setOnClickListener {
                isEnabled = false
                text = "Đang khởi động lại SystemUI..."
                Thread {
                    val ok = try {
                        val p = Runtime.getRuntime().exec(
                            arrayOf("su", "-c", "killall com.android.systemui || pkill -f com.android.systemui")
                        )
                        p.waitFor() == 0
                    } catch (_: Throwable) {
                        false
                    }
                    runOnUiThread {
                        isEnabled = true
                        text = "Khởi động lại SystemUI (Áp dụng ngay)"
                        if (!ok) {
                            Toast.makeText(
                                this@MainActivity,
                                "Chưa có quyền Root! Hãy cấp quyền Root cho Lịch Âm HyperOS trong KernelSU/Magisk.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }.start()
            }
        }
        container.addView(btnRestart)

        val btn = Button(this).apply {
            text = "Khởi động lại SystemUI"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1976D2"))
            setOnClickListener {
                Thread { try { Runtime.getRuntime().exec(arrayOf("su", "-c", "killall com.android.systemui || pkill -f com.android.systemui")).waitFor() } catch (_: Throwable) {} }.start()
            }
        }
        container.addView(btn)
        val note = TextView(this).apply {
            text = "\nLưu ý: Lần đầu bấm nút Khởi động lại SystemUI, hãy cấp quyền Root (su) cho ứng dụng trong KernelSU / Magisk / APatch."
            textSize = 13f
            gravity = Gravity.START
            setPadding(0, 20, 0, 0)
        }
        container.addView(note)

        setContentView(root)
    }
}
