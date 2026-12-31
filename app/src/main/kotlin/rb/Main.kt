package rb

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.*
import org.mozilla.geckoview.*

class Main : Activity() {
    companion object {
        init { System.loadLibrary("browser") }
        @JvmStatic external fun toUrl(input: String): String
        var runtime: GeckoRuntime? = null
    }

    private val tabs = mutableListOf<GeckoSession>()
    private var current = 0
    private lateinit var view: GeckoView
    private lateinit var bar: EditText
    private val urls = mutableMapOf<GeckoSession, String>()

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val rt = runtime ?: GeckoRuntime.create(applicationContext).also { runtime = it }
        rt.webExtensionController.promptDelegate = object : WebExtensionController.PromptDelegate {
            override fun onInstallPromptRequest(
                extension: WebExtension, permissions: Array<String>,
                origins: Array<String>, dataCollectionPermissions: Array<String>
            ): GeckoResult<WebExtension.PermissionPromptResponse> {
                val result = GeckoResult<WebExtension.PermissionPromptResponse>()
                fun answer(ok: Boolean) { result.complete(WebExtension.PermissionPromptResponse(ok, false, false)) }
                AlertDialog.Builder(this@Main)
                    .setTitle("Install ${extension.metaData.name}?")
                    .setMessage((permissions + origins).joinToString("\n"))
                    .setPositiveButton("Install") { _, _ -> answer(true) }
                    .setNegativeButton("Cancel") { _, _ -> answer(false) }
                    .setOnCancelListener { answer(false) }
                    .show()
                return result
            }
        }

        view = GeckoView(this)
        bar = EditText(this).apply {
            setSingleLine()
            hint = "URL, search or ext:ublock-origin"
            imeOptions = EditorInfo.IME_ACTION_GO
            setOnEditorActionListener { _, _, _ -> go(toUrl(text.toString())); true }
        }
        fun button(label: String, action: () -> Unit) =
            Button(this).apply { text = label; minWidth = 0; minimumWidth = 0; setOnClickListener { action() } }
        val top = LinearLayout(this).apply {
            addView(button("←") { tabs[current].goBack() })
            addView(bar, LinearLayout.LayoutParams(0, -2, 1f))
            addView(button("↻") { tabs[current].reload() })
            addView(button("+") { newTab() })
            addView(button("⇄") { show((current + 1) % tabs.size) })
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(top)
            addView(view, LinearLayout.LayoutParams(-1, 0, 1f))
        })
        newTab()
    }

    private fun session() = GeckoSession().also { s ->
        s.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                urls[session] = url
                if (session == tabs.getOrNull(current)) bar.setText(url)
            }
        }
        s.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onNewSession(session: GeckoSession, uri: String): GeckoResult<GeckoSession> {
                val tab = session()  // GeckoView opens this one itself
                tabs.add(tab)
                view.post { show(tabs.indexOf(tab)) }
                return GeckoResult.fromValue(tab)
            }
        }
    }

    private fun newTab() {
        val s = session()
        s.open(runtime!!)
        tabs.add(s)
        show(tabs.lastIndex)
        s.loadUri("https://duckduckgo.com")
    }

    private fun show(index: Int) {
        current = index
        view.releaseSession()
        view.setSession(tabs[index])
        bar.setText(urls[tabs[index]] ?: "")
    }

    private fun go(url: String) {
        if (!url.endsWith(".xpi")) return tabs[current].loadUri(url)
        runtime!!.webExtensionController.install(url).accept(
            { toast("Extension installed") },
            { e -> toast("Install failed: $e") })
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}
