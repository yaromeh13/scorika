package ir.scorika.app.adaptive

import android.content.Context
import android.content.res.Configuration
import android.view.View
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Publishes adaptive window information for one Activity window.
 *
 * Attach it to the Activity content root. Layout-size changes, including
 * rotation, split-screen and resizable-window changes, are observed directly.
 */
class WindowInfoProvider(context: Context) {

    private val appContext = context
    private val mutableWindowInfo = MutableStateFlow(
        WindowInfo.fromBounds(
            widthPx = 0,
            heightPx = 0,
            density = appContext.resources.displayMetrics.density,
            configuration = appContext.resources.configuration
        )
    )

    val state: StateFlow<WindowInfo> = mutableWindowInfo.asStateFlow()
    val current: WindowInfo
        get() = mutableWindowInfo.value

    private var contentRoot: View? = null

    private val layoutChangeListener = View.OnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
        updateFromView(view)
    }

    fun attach(root: View) {
        if (contentRoot === root) {
            updateFromView(root)
            return
        }

        detach()
        contentRoot = root
        root.addOnLayoutChangeListener(layoutChangeListener)
        refresh(root.resources.configuration)
        root.post {
            if (contentRoot === root) updateFromView(root)
        }
    }

    /** Refresh after Activity.onConfigurationChanged; layout callbacks follow with measured bounds. */
    fun refresh(configuration: Configuration = appContext.resources.configuration) {
        val root = contentRoot
        if (root != null && root.width > 0 && root.height > 0) {
            updateFromView(root)
        } else {
            publish(
                WindowInfo.fromBounds(
                    widthPx = 0,
                    heightPx = 0,
                    density = appContext.resources.displayMetrics.density,
                    configuration = configuration
                )
            )
        }
    }

    fun detach() {
        contentRoot?.removeOnLayoutChangeListener(layoutChangeListener)
        contentRoot = null
    }

    private fun updateFromView(view: View) {
        publish(
            WindowInfo.fromBounds(
                widthPx = view.width,
                heightPx = view.height,
                density = view.resources.displayMetrics.density,
                configuration = view.resources.configuration
            )
        )
    }

    private fun publish(info: WindowInfo) {
        if (mutableWindowInfo.value != info) {
            mutableWindowInfo.value = info
        }
    }
}
