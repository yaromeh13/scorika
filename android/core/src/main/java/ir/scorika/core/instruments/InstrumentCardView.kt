package ir.scorika.core.instruments

import android.content.Context
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Reusable, background-free instrument tile.
 *
 * The English instrument name is always shown first. A localized name is shown
 * underneath only when the active app/system locale resolves to a different value.
 */
class InstrumentCardView(
    context: Context,
    info: InstrumentInfo,
) : LinearLayout(context) {

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        isClickable = true
        isFocusable = true
        background = null

        val density = resources.displayMetrics.density
        val iconSize = (72 * density).toInt()

        addView(ImageView(context).apply {
            layoutParams = LayoutParams(iconSize, iconSize)
            setImageResource(info.iconRes)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = context.getString(info.titleEnRes)
        })

        val englishName = context.getString(info.titleEnRes)
        addView(TextView(context).apply {
            layoutParams = LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = (8 * density).toInt()
            }
            text = englishName
            setTextColor(0xFFDDDDDD.toInt())
            textSize = 14f
            gravity = Gravity.CENTER
        })

        val localizedName = context.getString(info.titleRes)
        if (localizedName != englishName) {
            addView(TextView(context).apply {
                layoutParams = LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT
                )
                text = localizedName
                setTextColor(0xFF999999.toInt())
                textSize = 12f
                gravity = Gravity.CENTER
            })
        }
    }
}
