package ir.hamrahang.app.ui.instruments

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.fragment.app.Fragment

/** Displays the original CPiano SVG with touch feedback only; no audio integration. */
class InstrumentsFragment : Fragment() {
    private var instrumentView: WebView? = null

    override fun onCreateView(inflater: android.view.LayoutInflater, container: android.view.ViewGroup?, savedInstanceState: Bundle?): View {
        val webView = WebView(requireContext()).apply {
            setBackgroundColor(Color.TRANSPARENT)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            contentDescription = getString(ir.hamrahang.app.R.string.instrument_cpiano)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = false
            settings.allowFileAccess = true
            webViewClient = WebViewClient()
        }
        instrumentView = webView
        val svg = requireContext().assets.open("scorika/instruments/cpiano/cpiano.svg").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val page = """
            <!doctype html><html><head><meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no">
            <style>
              html, body { width:100%; height:100%; margin:0; padding:0; overflow:hidden; background:transparent; color:#fff; touch-action:none; -webkit-user-select:none; user-select:none; }
              #stage { width:100%; height:100%; display:flex; align-items:center; justify-content:center; overflow:hidden; touch-action:none; }
              #CPiano { display:block; width:min(96vw, 96vh); height:min(96vw, 96vh); max-width:100%; max-height:100%; touch-action:none; }
              #CPiano g.keys { cursor:pointer; touch-action:none; }
              #CPiano g.keys[data-pressed="true"] .petal { opacity:.72 !important; filter:drop-shadow(0 0 18px rgba(255,255,255,.9)) !important; }
              #CPiano g.keys[data-pressed="true"] .note circle { stroke:#fff; stroke-width:12; filter:drop-shadow(0 0 12px rgba(255,255,255,.9)); }
            </style></head><body><main id="stage">\${svg}</main>
            <script>(function(){var keys=document.querySelectorAll("#CPiano g.keys[data-note]");for(var i=0;i<keys.length;i++){(function(key){function release(){key.removeAttribute("data-pressed");}key.addEventListener("pointerdown",function(event){event.preventDefault();key.setAttribute("data-pressed","true");if(key.setPointerCapture){try{key.setPointerCapture(event.pointerId);}catch(ignore){}}});key.addEventListener("pointerup",release);key.addEventListener("pointercancel",release);key.addEventListener("lostpointercapture",release);})(keys[i]);}})();</script>
            </body></html>
        """.trimIndent()
        webView.loadDataWithBaseURL("file:///android_asset/scorika/instruments/cpiano/", page, "text/html", "UTF-8", null)
        return webView
    }

    override fun onDestroyView() {
        instrumentView?.apply { stopLoading(); loadUrl("about:blank"); destroy() }
        instrumentView = null
        super.onDestroyView()
    }
}
