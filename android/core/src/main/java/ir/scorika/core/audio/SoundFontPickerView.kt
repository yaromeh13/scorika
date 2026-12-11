package ir.scorika.core.audio

import ir.scorika.core.R
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Reusable Core view that lists available SF2 files and loads the selected SoundFont.
 * It has no dependency on CPiano or any other instrument widget.
 */
class SoundFontPickerView(context: Context) : LinearLayout(context) {

    var onSelectionResult: ((SoundFontEntry, Boolean) -> Unit)? = null
    private var loading = false

    init {
        orientation = VERTICAL
        refresh()
    }

    fun refresh() {
        removeAllViews()
        val entries = SoundFontStore.listAll(context)
        if (entries.isEmpty()) {
            addView(TextView(context).apply {
                text = context.getString(R.string.soundfont_empty)
                textSize = 14f
                setTextColor(0xFFBFC0C8.toInt())
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(24), dp(12), dp(24))
            }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
            return
        }

        entries.forEach { entry ->
            val selected = SoundFontManager.currentDisplayName == entry.displayName
            val row = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPaddingRelative(dp(14), dp(12), dp(14), dp(12))
                background = GradientDrawable().apply {
                    cornerRadius = dp(12).toFloat()
                    setColor(if (selected) 0x2239C978 else 0x12FFFFFF)
                    setStroke(dp(1), if (selected) 0x8839C978.toInt() else 0x22FFFFFF)
                }
                isClickable = !loading
                isFocusable = !loading
                isEnabled = !loading
                alpha = if (loading) 0.55f else 1f
            }

            val details = LinearLayout(context).apply {
                orientation = VERTICAL
                layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
            }
            details.addView(TextView(context).apply {
                text = entry.displayName
                textSize = 14f
                setTextColor(0xFFF1F1F4.toInt())
                maxLines = 2
            })
            details.addView(TextView(context).apply {
                text = context.getString(
                    if (entry.isBundled) R.string.soundfont_bundled else R.string.soundfont_user
                )
                textSize = 11f
                setTextColor(0xFF9B9DA8.toInt())
                setPadding(0, dp(4), 0, 0)
            })
            row.addView(details)

            row.addView(TextView(context).apply {
                text = if (selected) "✓" else "›"
                textSize = 20f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setTextColor(if (selected) 0xFF39C978.toInt() else 0xFFBFC0C8.toInt())
                gravity = Gravity.CENTER
                minWidth = dp(28)
            })

            row.setOnClickListener {
                if (loading) return@setOnClickListener
                loading = true
                refresh()
                Thread {
                    val loaded = SoundFontManager.select(context.applicationContext, entry)
                    post {
                        loading = false
                        refresh()
                        onSelectionResult?.invoke(entry, loaded)
                    }
                }.apply {
                    name = "Scorika-SoundFont-Load"
                    isDaemon = true
                }.start()
            }
            addView(row, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(8)
            })
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
