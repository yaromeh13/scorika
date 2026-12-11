package ir.scorika.app.ui

import android.content.Context
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat

/** Mobile renderer for shared Core dialog resources. */
object AppDialogStyle {
    fun apply(
        dialog: AlertDialog,
        context: Context,
        positiveColor: Int? = null
    ) {
        dialog.setOnShowListener {
            dialog.window?.setBackgroundDrawableResource(ir.scorika.core.R.drawable.bg_dialog)

            dialog.findViewById<TextView>(androidx.appcompat.R.id.alertTitle)
                ?.setTextAppearance(context, ir.scorika.core.R.style.ScorikaDialogTitle)
            dialog.findViewById<TextView>(android.R.id.message)
                ?.setTextAppearance(context, ir.scorika.core.R.style.ScorikaDialogMessage)

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.apply {
                setTextAppearance(context, ir.scorika.core.R.style.ScorikaDialogNegativeButton)
                setTextColor(ContextCompat.getColor(context, ir.scorika.core.R.color.dialog_negative))
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.apply {
                setTextAppearance(context, ir.scorika.core.R.style.ScorikaDialogPositiveButton)
                setTextColor(
                    positiveColor ?: ContextCompat.getColor(context, ir.scorika.core.R.color.dialog_positive)
                )
            }
        }
    }
}
