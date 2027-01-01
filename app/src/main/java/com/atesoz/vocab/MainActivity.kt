package com.atesoz.vocab

import android.app.AlertDialog
import android.content.ClipData
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.media.AudioAttributes
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.speech.tts.TextToSpeech
import android.view.View
import android.view.WindowManager
import android.webkit.*
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.exifinterface.media.ExifInterface
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    private lateinit var web: WebView
    private lateinit var root: FrameLayout
    private lateinit var webContext: android.view.ContextThemeWrapper
    private lateinit var errorView: TextView
    private lateinit var launchGate: LaunchGate
    private var visualRequestPending = false
    private var launchTimeout: Runnable? = null
    private var windowColor: Int? = null
    private var ready = false
    private var english = true
    private var theme = "light"
    private val io = Executors.newSingleThreadExecutor()
    private var exportID: String? = null
    private var exportFile: File? = null
    private var fileBusy = false
    private var importing = false
    private var ocrID: String? = null
    private var cameraFile: File? = null
    private var sharedURI: Uri? = null
    private var tts: TextToSpeech? = null
    private var speechReady = false
    private var pendingSpeech: Pair<String,String>? = null
    private val recognizerLazy = lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    private val recognizer by recognizerLazy
    private var keyboardVisible: Boolean? = null
    private val prefs by lazy { getSharedPreferences("vocab_native", MODE_PRIVATE) }

    private val exportPicker = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val file=exportFile
        if(uri==null || file==null){finishExport(false);return@registerForActivityResult}
        io.execute {
            val success=runCatching { contentResolver.openOutputStream(uri,"wt")?.use { out -> file.inputStream().use { it.copyTo(out) };out.flush() } ?: error("No output");true }.getOrDefault(false)
            runOnUiThread { finishExport(success) }
        }
    }
    private val importPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if(uri==null){importing=false;deliverSharedDocument();return@registerForActivityResult};readDocument(uri,false)
    }
    private val photoPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if(uri==null){completeOCR("",false);return@registerForActivityResult};readImage(uri)
    }
    private val cameraPicker = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file=cameraFile
        if(success && file!=null)readImage(Uri.fromFile(file)) else { file?.delete();cameraFile=null;completeOCR("",false) }
    }

    override fun onCreate(saved: Bundle?) {
        super.onCreate(saved)
        theme=prefs.getString("theme","light")?:"light";english=prefs.getString("ui",if(Locale.getDefault().language=="tr")"tr" else "en")!="tr"
        exportID=saved?.getString("exportID");exportFile=saved?.getString("exportPath")?.let(::File)
        ocrID=saved?.getString("ocrID");cameraFile=saved?.getString("cameraPath")?.let(::File)
        sharedURI=saved?.getString("sharedURI")?.let(Uri::parse)?:documentURI(intent)
        WindowCompat.setDecorFitsSystemWindows(window,false)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        root=FrameLayout(this)
        launchGate=LaunchGate(root)
        // The starting window stays visible until the first complete WebView frame.
        if(Build.VERSION.SDK_INT>=31)splashScreen.setOnExitAnimationListener { it.remove() }
        launchTimeout=Runnable { if(!launchGate.isOpen)showError(text("Uygulama açılamadı. Tekrar denemek için dokunun.","Unable to open the app. Tap to retry.")) }
        root.postDelayed(launchTimeout!!,15_000)
        webContext=android.view.ContextThemeWrapper(this,if(theme=="dark")R.style.Theme_Vocab_Web_Dark else R.style.Theme_Vocab_Web_Light)
        web=WebView(webContext)
        errorView=TextView(this).apply { textSize=17f;gravity=android.view.Gravity.CENTER;visibility=View.GONE;setOnClickListener { visibility=View.GONE;web.loadUrl(APP_URL) } }
        root.addView(web,FrameLayout.LayoutParams(-1,-1));root.addView(errorView,FrameLayout.LayoutParams(-1,-1));setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(root){view,insets ->
            val bars=insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val ime=insets.getInsets(WindowInsetsCompat.Type.ime())
            syncKeyboardState(insets.isVisible(WindowInsetsCompat.Type.ime()))
            view.setPadding(bars.left,bars.top,bars.right,maxOf(bars.bottom,ime.bottom))
            WindowInsetsCompat.CONSUMED
        }
        applyTheme()
        @Suppress("SetJavaScriptEnabled")
        web.settings.apply { javaScriptEnabled=true;domStorageEnabled=true;allowFileAccess=false;allowContentAccess=false;mixedContentMode=WebSettings.MIXED_CONTENT_NEVER_ALLOW;setSupportZoom(false);builtInZoomControls=false;displayZoomControls=false;javaScriptCanOpenWindowsAutomatically=false;mediaPlaybackRequiresUserGesture=true }
        CookieManager.getInstance().setAcceptThirdPartyCookies(web,false)
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
        web.overScrollMode=View.OVER_SCROLL_NEVER
        if(!WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)){showError(text("Android System WebView uygulamasını güncelleyin.","Please update Android System WebView."));return}
        WebViewCompat.addWebMessageListener(web,"AndroidVocab",setOf(APP_ORIGIN)){_,message,origin,isMainFrame,_ ->
            if(isMainFrame&&origin.toString().trimEnd('/')==APP_ORIGIN){val raw=message.data?:return@addWebMessageListener;if(raw.length<=MAX_FILE*2+8192)runCatching { bridge(JSONObject(raw)) }.onFailure { nativeError() }}
        }
        val loader=WebViewAssetLoader.Builder().addPathHandler("/assets/"){path -> when(path){
            "vocab.html" -> {
                val source=assets.open(path).bufferedReader().use { it.readText() }.replace(Regex("env\\(safe-area-inset-(?:top|right|bottom|left)\\)"),"0px")
                val html=source.replaceFirst("<head>","<head><script src=\"/assets/android-bridge.js\"></script>")
                WebResourceResponse("text/html","UTF-8",ByteArrayInputStream(html.toByteArray()))
            }
            "android-bridge.js" -> WebResourceResponse("application/javascript","UTF-8",assets.open(path))
            else -> null
        }}.build()
        web.webViewClient=object:WebViewClient(){
            override fun shouldInterceptRequest(view:WebView,request:WebResourceRequest):WebResourceResponse = loader.shouldInterceptRequest(request.url)?:WebResourceResponse("text/plain","UTF-8",403,"Blocked",emptyMap(),ByteArrayInputStream(ByteArray(0)))
            override fun shouldOverrideUrlLoading(view:WebView,request:WebResourceRequest):Boolean{if(request.isForMainFrame&&request.url.toString()==APP_URL)return false;if(request.isForMainFrame)openExternal(request.url);return true}
            override fun onPageStarted(view:WebView?,url:String?,icon:android.graphics.Bitmap?){ready=false}
            override fun onPageFinished(view:WebView?,url:String?){if(url==APP_URL){
                syncKeyboardState(ViewCompat.getRootWindowInsets(root)?.isVisible(WindowInsetsCompat.Type.ime())==true,force=true)
                pageReady();requestContentReveal()
            }}
            override fun onReceivedError(view:WebView,request:WebResourceRequest,error:WebResourceError){if(request.isForMainFrame)showError(text("Uygulama açılamadı. Tekrar denemek için dokunun.","Unable to open the app. Tap to retry."))}
            override fun onRenderProcessGone(view:WebView,detail:RenderProcessGoneDetail):Boolean{ready=false;view.destroy();recreate();return true}
        }
        web.webChromeClient=object:WebChromeClient(){
            override fun onJsAlert(view:WebView?,url:String?,message:String?,result:JsResult):Boolean{AlertDialog.Builder(this@MainActivity).setMessage(message).setPositiveButton(android.R.string.ok){_,_->result.confirm()}.setOnCancelListener{result.cancel()}.show();return true}
            override fun onJsConfirm(view:WebView?,url:String?,message:String?,result:JsResult):Boolean{AlertDialog.Builder(this@MainActivity).setMessage(message).setPositiveButton(android.R.string.ok){_,_->result.confirm()}.setNegativeButton(android.R.string.cancel){_,_->result.cancel()}.setOnCancelListener{result.cancel()}.show();return true}
        }
        onBackPressedDispatcher.addCallback(this){
            if(!ready){finish();return@addCallback}
            val ime=ViewCompat.getRootWindowInsets(root)?.isVisible(WindowInsetsCompat.Type.ime())==true
            if(ime){WindowCompat.getInsetsController(window,root).hide(WindowInsetsCompat.Type.ime());return@addCallback}
            web.evaluateJavascript("window.VocabAndroidBack?.()") { value -> if(value!="true")finish() }
        }
        web.loadUrl(APP_URL)
        tts=TextToSpeech(this){status -> speechReady=status==TextToSpeech.SUCCESS;if(speechReady){tts?.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());pendingSpeech?.let{pendingSpeech=null;speak(it.first,it.second)}}}
    }
    // A dismissed Android IME can leave its input focused; native visibility owns the keyboard class.
    private fun syncKeyboardState(visible:Boolean,force:Boolean=false){
        if(!force&&keyboardVisible==visible)return
        keyboardVisible=visible
        web.evaluateJavascript("document.documentElement.classList.toggle('keyboard-open', $visible);",null)
    }
    private fun text(tr:String,en:String)=if(english)en else tr
    private fun showError(message:String){errorView.text=message;errorView.visibility=View.VISIBLE;revealContent()}
    private fun requestContentReveal(){
        if(launchGate.isOpen||visualRequestPending||isFinishing||isDestroyed)return
        if(!ViewCompat.isLaidOut(web)||web.width==0||web.height==0){web.postOnAnimation { requestContentReveal() };return}
        visualRequestPending=true
        web.postVisualStateCallback(1L,object:WebView.VisualStateCallback(){
            override fun onComplete(requestId:Long){
                if(!isFinishing&&!isDestroyed)revealContent()
            }
        })
    }
    private fun revealContent(){
        if(launchGate.isOpen)return
        launchTimeout?.let { root.removeCallbacks(it) };launchTimeout=null
        launchGate.open()
        applyTheme()
    }
    private fun call(function:String,vararg args:Any?){if(isFinishing||isDestroyed||!ready)return;val data=args.joinToString(","){when(it){null->"null";is String->JSONObject.quote(it);is Boolean,is Number->it.toString();else->JSONObject.quote(it.toString())}};web.evaluateJavascript("window.$function?.($data)",null)}
    private fun nativeError(){call("VocabNativeError")}
    private fun pageReady(){if(ready)return;ready=true;errorView.visibility=View.GONE;deliverSharedDocument()}
    private fun bridge(m:JSONObject){when(m.optString("action")){
        "ready" -> pageReady()
        "painted" -> requestContentReveal()
        "appearance" -> {theme=m.optString("theme","light").takeIf{it in setOf("light","white","dark")}?:"light";val ui=m.optString("ui","en");english=ui!="tr";prefs.edit().putString("theme",theme).putString("ui",ui).apply();applyTheme()}
        "speakWord" -> speak(m.optString("text"),m.optString("language"))
        "import" -> if(!busy()){importing=true;runCatching{importPicker.launch(arrayOf("application/json","application/vnd.atesoz.vocab+json","application/octet-stream","text/plain"))}.onFailure{importing=false;nativeError()}}
        "export" -> export(m)
        "recognizeText" -> startOCR(m)
        "openExternal" -> openExternal(Uri.parse(m.optString("url")))
    }}
    private fun applyTheme(){
        if(!::web.isInitialized)return
        val dark=theme=="dark";val color=Color.parseColor(if(dark)"#181a1e" else if(theme=="white")"#fefeff" else "#f4efe6")
        val chromeColor=if(launchGate.isOpen)color else Color.parseColor("#2a4368")
        if(windowColor != chromeColor){window.setBackgroundDrawable(ColorDrawable(chromeColor));windowColor=chromeColor}
        webContext.setTheme(if(dark)R.style.Theme_Vocab_Web_Dark else R.style.Theme_Vocab_Web_Light)
        root.setBackgroundColor(color);web.setBackgroundColor(color);errorView.setBackgroundColor(color);errorView.setTextColor(if(dark)Color.WHITE else Color.BLACK)
        window.statusBarColor=chromeColor;window.navigationBarColor=chromeColor
        WindowCompat.getInsetsController(window,root).apply{isAppearanceLightStatusBars=launchGate.isOpen&&!dark;isAppearanceLightNavigationBars=launchGate.isOpen&&!dark}
    }
    private fun busy()=fileBusy||importing||exportID!=null||ocrID!=null
    private fun openExternal(uri:Uri){if(uri.scheme!="mailto"||uri.schemeSpecificPart!="vocabkisiselsozluk@outlook.com")return;runCatching{startActivity(Intent(Intent.ACTION_VIEW,uri))}.onFailure{nativeError()}}
    private fun export(m:JSONObject){
        val id=m.optString("requestID");if(id.isBlank())return
        if(busy()){call("VocabNativeExportCompleted",id,false);return}
        val content=m.optString("content")
        if(!VocabRules.validDocument(content)){call("VocabNativeExportCompleted",id,false);return}
        val name=VocabRules.safeFilename(m.optString("filename"));exportID=id;fileBusy=true
        io.execute { try{
            val exportRoot=File(cacheDir,"exports").apply{mkdirs()};exportRoot.listFiles()?.filter{System.currentTimeMillis()-it.lastModified()>86400000}?.forEach{it.deleteRecursively()};val dir=File(exportRoot,UUID.randomUUID().toString()).apply{mkdirs()}
            val file=File(dir,name);file.writeText(content,Charsets.UTF_8)
            runOnUiThread { exportFile=file;fileBusy=false
                if(m.optBoolean("share")){
                    val uri=FileProvider.getUriForFile(this,"$packageName.files",file)
                    val intent=Intent(Intent.ACTION_SEND).setType("application/vnd.atesoz.vocab+json").putExtra(Intent.EXTRA_STREAM,uri).apply{clipData=ClipData.newRawUri(name,uri);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)}
                    runCatching{startActivity(Intent.createChooser(intent,null));val request=exportID;exportID=null;exportFile=null;call("VocabNativeExportCompleted",request,true)}.onFailure{finishExport(false)}
                }else runCatching{exportPicker.launch(name)}.onFailure{finishExport(false)}
            }
        }catch(_:Exception){runOnUiThread{fileBusy=false;finishExport(false)}} }
    }
    private fun finishExport(success:Boolean){val id=exportID;exportID=null;fileBusy=false;exportFile?.delete();exportFile=null;if(id!=null)call("VocabNativeExportCompleted",id,success);deliverSharedDocument()}
    private fun readDocument(uri:Uri,shared:Boolean){
        importing=true;io.execute{try{require(uri.scheme=="content");val content=contentResolver.openInputStream(uri)?.use{VocabRules.readBounded(it,MAX_FILE).toString(Charsets.UTF_8)}?:error("No file");require(VocabRules.validDocument(content));runOnUiThread{importing=false;if(shared)call("VocabOpenSharedFile",content,UUID.randomUUID().toString())else call("VocabNativeFileReceived",content);deliverSharedDocument()}}catch(_:Exception){runOnUiThread{importing=false;nativeError()}}}
    }
    @Suppress("DEPRECATION") private fun documentURI(intent:Intent?):Uri?{val uri=when(intent?.action){Intent.ACTION_VIEW->intent.data;Intent.ACTION_SEND->intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM);else->null};return uri?.takeIf{it.scheme=="content"}}
    private fun deliverSharedDocument(){val uri=sharedURI?:return;if(busy())return;sharedURI=null;readDocument(uri,true)}
    override fun onNewIntent(intent:Intent){super.onNewIntent(intent);setIntent(intent);sharedURI=documentURI(intent);if(ready)deliverSharedDocument()}
    private fun speak(text:String,code:String){
        val tag=mapOf("en" to "en-US","de" to "de-DE","fr" to "fr-FR","es" to "es-ES","it" to "it-IT","tr" to "tr-TR")[code]?:return
        if(text.isBlank()||text.length>4000)return
        if(!speechReady){pendingSpeech=text to code;return}
        val synth=tts?:return;val locale=Locale.forLanguageTag(tag);val availability=synth.setLanguage(locale)
        if(availability<0){android.widget.Toast.makeText(this,this.text("Bu dil için cihazınıza bir ses yükleyin.","Install a voice for this language on your device."),android.widget.Toast.LENGTH_LONG).show();return}
        val voice=synth.voices?.filter{it.locale.language==locale.language&&!it.isNetworkConnectionRequired}?.maxByOrNull{(if(it.locale==locale)10000 else 0)+it.quality}
        if(voice!=null)synth.voice=voice
        synth.stop();synth.setSpeechRate(0.9f)
        text.split(Regex("\\s*/\\s*")).filter{it.isNotBlank()}.forEachIndexed{index,word->if(index>0)synth.playSilentUtterance(350,TextToSpeech.QUEUE_ADD,"pause-$index");synth.speak(word,TextToSpeech.QUEUE_ADD,null,"word-$index")}
    }
    private fun startOCR(m:JSONObject){
        val id=m.optString("requestID");if(id.isBlank())return
        if(busy()){call("VocabNativeTextRecognized",id,"",true);return}
        ocrID=id
        if(m.optString("source")=="camera"){
            runCatching{val dir=File(cacheDir,"images").apply{mkdirs()};val file=File(dir,"camera-${UUID.randomUUID()}.jpg");cameraFile=file;val uri=FileProvider.getUriForFile(this,"$packageName.files",file);cameraPicker.launch(uri)}.onFailure{cameraFile?.delete();cameraFile=null;val request=ocrID;ocrID=null;call("VocabNativeCameraIssue",request,"unavailable")}
        }else runCatching{photoPicker.launch("image/*")}.onFailure{completeOCR("",true)}
    }
    private fun readImage(uri:Uri){
        io.execute{var file:File?=null;try{
            val dir=File(cacheDir,"images").apply{mkdirs()};val localFile=File(dir,"ocr-${UUID.randomUUID()}.jpg");file=localFile
            val input=if(uri.scheme=="file"&&cameraFile?.absolutePath==uri.path)cameraFile!!.inputStream()else{require(uri.scheme=="content");contentResolver.openInputStream(uri)?:error("No image")}
            input.use{localFile.writeBytes(VocabRules.readBounded(it,MAX_FILE))}
            val bounds=BitmapFactory.Options().apply{inJustDecodeBounds=true};BitmapFactory.decodeFile(localFile.absolutePath,bounds);require(bounds.outWidth>0&&bounds.outHeight>0)
            var sample=1;while(maxOf(bounds.outWidth,bounds.outHeight)/sample>2048)sample*=2
            val bitmap=BitmapFactory.decodeFile(localFile.absolutePath,BitmapFactory.Options().apply{inSampleSize=sample})?:error("No bitmap")
            val orientation=ExifInterface(localFile).getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL)
            val rotation=when(orientation){ExifInterface.ORIENTATION_ROTATE_90->90;ExifInterface.ORIENTATION_ROTATE_180->180;ExifInterface.ORIENTATION_ROTATE_270->270;else->0}
            val image=InputImage.fromBitmap(bitmap,rotation);val imageFile=localFile
            recognizer.process(image).addOnSuccessListener{completeOCR(it.text,false)}.addOnFailureListener{completeOCR("",true)}.addOnCompleteListener{bitmap.recycle();imageFile.delete();cameraFile?.delete();cameraFile=null}
        }catch(_:Exception){file?.delete();cameraFile?.delete();cameraFile=null;runOnUiThread{completeOCR("",true)}}}
    }
    private fun completeOCR(text:String,error:Boolean){val id=ocrID?:return;ocrID=null;call("VocabNativeTextRecognized",id,text,error);deliverSharedDocument()}
    override fun onSaveInstanceState(out:Bundle){super.onSaveInstanceState(out);out.putString("exportID",exportID);out.putString("exportPath",exportFile?.absolutePath);out.putString("ocrID",ocrID);out.putString("cameraPath",cameraFile?.absolutePath);out.putString("sharedURI",sharedURI?.toString())}
    override fun onPause(){if(::web.isInitialized)web.onPause();tts?.stop();super.onPause()}
    override fun onResume(){super.onResume();if(::web.isInitialized){web.onResume();if(ready)deliverSharedDocument()}}
    override fun onDestroy(){launchTimeout?.let{if(::root.isInitialized)root.removeCallbacks(it)};ready=false;if(::web.isInitialized)web.destroy();tts?.stop();tts?.shutdown();if(recognizerLazy.isInitialized())recognizer.close();io.shutdown();super.onDestroy()}
    companion object{const val APP_ORIGIN="https://appassets.androidplatform.net";const val APP_URL="$APP_ORIGIN/assets/vocab.html";const val MAX_FILE=25*1024*1024}
}
