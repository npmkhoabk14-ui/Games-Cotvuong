package vn.magictowerauto

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.ScreenshotResult
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.ByteArrayOutputStream
import java.util.Locale

class GameAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val recognizer by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    private var busy = false
    private var lastAction = 0L
    private var formationIndex = 0
    private var lastScreenText = ""
    private var state = "IDLE"

    override fun onServiceConnected() { super.onServiceConnected(); schedule() }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) { /* OCR là nguồn nhận diện chính */ }
    override fun onInterrupt() { stopLoop() }

    private fun schedule() {
        handler.postDelayed({
            val prefs = getSharedPreferences("config", MODE_PRIVATE)
            if (prefs.getBoolean("reset",false)) {
                formationIndex = 0
                prefs.edit().putBoolean("reset",false).apply()
            }
            if (prefs.getBoolean("running",false) && !busy && Build.VERSION.SDK_INT >= 30) capture()
            schedule()
        }, 2200)
    }

    private fun capture() {
        busy = true
        try {
            takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
                override fun onSuccess(screenshot: ScreenshotResult) {
                    val buffer = screenshot.hardwareBuffer
                    val bitmap = Bitmap.wrapHardwareBuffer(buffer, screenshot.colorSpace)
                    buffer.close()
                    if (bitmap == null) { busy=false; return }
                    val image = InputImage.fromBitmap(bitmap,0)
                    recognizer.process(image)
                        .addOnSuccessListener { result -> processText(result.text, bitmap.width, bitmap.height) }
                        .addOnFailureListener { busy=false }
                        .addOnCompleteListener { bitmap.recycle(); busy=false }
                }
                override fun onFailure(errorCode: Int) { busy=false }
            })
        } catch (_: Exception) { busy=false }
    }

    private fun processText(raw: String, width: Int, height: Int) {
        val t = raw.lowercase(Locale.ROOT).replace("\\s+".toRegex()," ")
        lastScreenText = t
        val prefs = getSharedPreferences("config", MODE_PRIVATE)
        if (!prefs.getBoolean("running",false)) return
        val now = System.currentTimeMillis()
        val wait = (prefs.getString("delay","2500")?.toLongOrNull() ?: 2500L).coerceIn(1000,10000)
        if (now-lastAction < wait) return

        val hasBattle = listOf("khiêu chiến","khieu chien","ra trận nhanh","ra tran nhanh").any { t.contains(it) }
        val hasWin = listOf("chiến thắng","chien thang","thắng","thang").any { t.contains(it) }
        val hasLose = listOf("thất bại","that bai","thua").any { t.contains(it) }
        val hasNext = listOf("tiếp tục","tiep tuc","tầng tiếp","tang tiep").any { t.contains(it) }

        when {
            hasLose && state != "LOSE" -> {
                state="LOSE"
                formationIndex = (formationIndex + 1) % 6
                chooseFormation(width,height,prefs)
                log("Thất bại → thử đội hình ${formationIndex+1}")
            }
            hasWin && state != "WIN" -> {
                state="WIN"
                if (hasNext) tapPercent(50f,90f,width,height)
                else tapPercent(50f,90f,width,height)
                log("Nhận diện màn hình thắng → tiếp tục")
            }
            hasBattle && state != "BATTLE" -> {
                state="READY"
                tapPercent(
                    (prefs.getString("battleX","50")?.toFloatOrNull() ?: 50f),
                    (prefs.getString("battleY","94")?.toFloatOrNull() ?: 94f), width,height
                )
                state="BATTLE"
                log("Đã nhấn khiêu chiến")
            }
        }
        lastAction=now
    }

    private fun chooseFormation(w:Int,h:Int,prefs: android.content.SharedPreferences) {
        val y=(prefs.getString("formationY","89")?.toFloatOrNull() ?: 89f)
        val xs=floatArrayOf(33f,44f,56f,67f,78f,89f)
        tapPercent(xs[formationIndex],y,w,h)
    }

    private fun tapPercent(x:Float,y:Float,w:Int,h:Int) {
        val px=(w*x/100f).coerceIn(1f,(w-1).toFloat())
        val py=(h*y/100f).coerceIn(1f,(h-1).toFloat())
        val path=android.graphics.Path().apply { moveTo(px,py) }
        val gesture=android.accessibilityservice.GestureDescription.Builder()
            .addStroke(android.accessibilityservice.GestureDescription.StrokeDescription(path,0,90)).build()
        dispatchGesture(gesture,null,null)
    }

    private fun log(message:String) {
        val p=getSharedPreferences("config",MODE_PRIVATE)
        val old=p.getString("logs","") ?: ""
        val line="${System.currentTimeMillis()}: $message"
        p.edit().putString("logs",(old+"\n"+line).takeLast(5000)).apply()
    }
    private fun stopLoop() { getSharedPreferences("config",MODE_PRIVATE).edit().putBoolean("running",false).apply() }
    override fun onDestroy() { handler.removeCallbacksAndMessages(null); recognizer.close(); super.onDestroy() }
}
