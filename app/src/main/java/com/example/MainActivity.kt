package com.example

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.DarkBg
import com.example.ui.theme.LightBg
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        ChartConverterHost()
      }
    }
  }
}

private class AndroidChartBridge(
  private val onRequestSave: (fileName: String, content: String) -> Unit
) {
  @JavascriptInterface
  fun saveJson(fileName: String, content: String) {
    onRequestSave(fileName, content)
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ChartConverterHost() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val isDark = isSystemInDarkTheme()
  val bgColor = if (isDark) DarkBg else LightBg

  var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
  var pendingSaveContent by remember { mutableStateOf<String?>(null) }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var canGoBack by remember { mutableStateOf(false) }

  val openDocumentLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      val callback = pendingFileCallback
      pendingFileCallback = null
      if (uri != null) {
        callback?.onReceiveValue(arrayOf(uri))
      } else {
        callback?.onReceiveValue(null)
      }
    }

  val createDocumentLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
      val contentToSave = pendingSaveContent
      pendingSaveContent = null
      if (uri != null && contentToSave != null) {
        scope.launch {
          val ok =
            withContext(Dispatchers.IO) {
              runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                  stream.write(contentToSave.toByteArray(Charsets.UTF_8))
                } ?: error("OutputStream is null")
              }.isSuccess
            }
          val msgRes = if (ok) R.string.file_saved_success else R.string.file_save_error
          Toast.makeText(context, context.getString(msgRes), Toast.LENGTH_SHORT).show()
        }
      }
    }

  BackHandler(enabled = canGoBack) {
    webViewRef?.goBack()
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(bgColor)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .imePadding()
  ) {
    AndroidView(
      modifier = Modifier.fillMaxSize().testTag("chart_webview"),
      factory = { ctx ->
        WebView(ctx).apply {
          setBackgroundColor(bgColor.toArgb())
          settings.javaScriptEnabled = true
          settings.domStorageEnabled = true
          settings.allowFileAccess = true
          settings.allowContentAccess = true
          @Suppress("DEPRECATION")
          settings.allowFileAccessFromFileURLs = false
          @Suppress("DEPRECATION")
          settings.allowUniversalAccessFromFileURLs = false

          addJavascriptInterface(
            AndroidChartBridge { fileName, content ->
              post {
                pendingSaveContent = content
                createDocumentLauncher.launch(fileName)
              }
            },
            "AndroidBridge",
          )

          webViewClient =
            object : WebViewClient() {
              override fun onPageFinished(view: WebView?, url: String?) {
                canGoBack = view?.canGoBack() == true
              }
            }

          webChromeClient =
            object : WebChromeClient() {
              override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?,
              ): Boolean {
                pendingFileCallback?.onReceiveValue(null)
                pendingFileCallback = filePathCallback
                openDocumentLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                return true
              }
            }

          loadUrl("file:///android_asset/index.html")
          webViewRef = this
        }
      },
      update = { webView ->
        webView.setBackgroundColor(bgColor.toArgb())
      },
    )
  }
}
