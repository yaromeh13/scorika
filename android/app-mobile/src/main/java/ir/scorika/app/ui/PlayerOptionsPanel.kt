package ir.scorika.app.ui

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.FragmentActivity

/**
 * Reusable themed panel for player-specific options.
 * The caller supplies the title and content; the header owns the dismiss action.
 */
object PlayerOptionsPanel {
    fun show(
        activity: FragmentActivity,
        title: CharSequence,
        content: View,
    ): AlertDialog {
        val density = activity.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val titleView = TextView(activity).apply {
            text = title
            setTextAppearance(activity, ir.scorika.core.R.style.ScorikaDialogTitle)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        lateinit var dialog: AlertDialog
        val cancel = TextView(activity).apply {
            text = activity.getString(android.R.string.cancel)
            setTextAppearance(activity, ir.scorika.core.R.style.ScorikaDialogNegativeButton)
            setTextColor(androidx.core.content.ContextCompat.getColor(
                activity, ir.scorika.core.R.color.dialog_negative
            ))
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            setPadding(dp(12), dp(8), 0, dp(8))
            setOnClickListener { dialog.dismiss() }
        }
        val header = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(16), dp(24), dp(8))
            addView(titleView)
            addView(cancel, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        dialog = AlertDialog.Builder(activity)
            .setCustomTitle(header)
            .setView(content)
            .create()
        AppDialogStyle.apply(dialog, activity)
        dialog.show()
        return dialog
    }
}
