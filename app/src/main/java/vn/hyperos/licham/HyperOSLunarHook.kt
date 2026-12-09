package vn.hyperos.licham

import android.widget.TextView
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XSharedPreferences
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

class HyperOSLunarHook : IXposedHookLoadPackage {

    companion object {
        private const val PKG_NAME = "vn.hyperos.licham"
        private const val PREF_NAME = "prefs"
        private const val MARKER = "ÂL"

        private val DATE_VIEW_ID_KEYWORDS = listOf(
            "date", "miui_date", "keyguard_date", "status_bar_date",
            "qs_date", "header_date", "clock_date", "big_date",
            "calendar_date", "lunar", "date_time"
        )

        private val DATE_TEXT_REGEX = Regex(
            """(\d{1,2}月\d{1,2}日)|(thg\s*\d{1,2})|((Mon|Tue|Wed|Thu|Fri|Sat|Sun),\s+[A-Za-z]+\s+\d{1,2})|((Th\s*\d|CN),\s*\d{1,2})""",
            RegexOption.IGNORE_CASE
        )

        private val CN_LUNAR_REGEX = Regex(
            """[正一二三四五六七八九十冬腊闰]{1,2}月[初十廿卅一二三四五六七八九]{1,3}"""
        )
    }

    private var prefs: XSharedPreferences? = null

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != "com.android.systemui") return

        prefs = XSharedPreferences(PKG_NAME, PREF_NAME).apply {
            makeWorldReadable()
        }

        try {
            XposedHelpers.findAndHookMethod(
                TextView::class.java,
                "setText",
                CharSequence::class.java,
                TextView.BufferType::class.java,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val tv = param.thisObject as? TextView ?: return
                        val raw = param.args[0] ?: return
                        val text = raw.toString()
                        if (text.isBlank() || text.contains(MARKER)) return

                        prefs?.reload()
                        val enabled = prefs?.getBoolean("enabled", true) ?: true
                        if (!enabled) return

                        if (!isTargetDateView(tv, text)) return

                        val stripCn = prefs?.getBoolean("strip_cn_lunar", true) ?: true
                        val mode = prefs?.getInt("display_mode", 0) ?: 0
                        val lunarStr = LunarCalendar.formatLunar(LunarCalendar.todayLunar(), mode)

                        var updated = text
                        if (stripCn) {
                            updated = CN_LUNAR_REGEX.replace(updated, "").trim()
                                .trimEnd('·', '|', '-', ' ', '\n')
                        }
                        param.args[0] = "$updated · $lunarStr"
                    }
                }
            )
            XposedBridge.log("HyperOSLichAm: Hooked com.android.systemui successfully")
        } catch (t: Throwable) {
            XposedBridge.log("HyperOSLichAm: Hook failed: ${t.message}")
        }
    }

    private fun isTargetDateView(tv: TextView, text: String): Boolean {
        if (text.trim().matches(Regex("""^\d{1,2}:\d{2}(:\d{2})?$"""))) {
            return false
        }
        val id = tv.id
        if (id > 0) {
            try {
                val entryName = tv.resources.getResourceEntryName(id).lowercase()
                if (DATE_VIEW_ID_KEYWORDS.any { entryName.contains(it) }) {
                    return true
                }
            } catch (_: Throwable) {
            }
        }
        return DATE_TEXT_REGEX.containsMatchIn(text)
    }
}
