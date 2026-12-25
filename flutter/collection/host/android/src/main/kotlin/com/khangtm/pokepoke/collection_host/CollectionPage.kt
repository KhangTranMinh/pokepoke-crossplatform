package com.khangtm.pokepoke.collection_host

import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.findViewTreeLifecycleOwner
import io.flutter.embedding.android.FlutterTextureView
import io.flutter.embedding.android.FlutterView
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.dart.DartExecutor
import io.flutter.plugin.common.MethodChannel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Một lần mở trang bộ sưu tập: một Flutter engine riêng, giữ được qua việc Activity tạo lại.
 * Tạo và gọi trên main thread; bỏ trang thì gọi [close].
 */
class CollectionPage(
    context: Context,
    hostApi: CollectionHostApi,
    config: CollectionConfig,
    var callbacks: CollectionCallbacks,
) : AutoCloseable {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val backState = MutableStateFlow(false)
    private var closed = false

    private val engine = FlutterEngine(context.applicationContext)
    private val channel = MethodChannel(engine.dartExecutor.binaryMessenger, CHANNEL_NAME)

    /** Đang xem một thẻ: chặn back hệ thống và gọi [back]. */
    val canGoBack: StateFlow<Boolean> = backState.asStateFlow()

    var config: CollectionConfig = config
        set(value) {
            if (field == value) return
            field = value
            if (!closed) channel.invokeMethod("config", value.toMap())
        }

    init {
        channel.setMethodCallHandler(
            CollectionBridge(scope, hostApi, { this.config }, { callbacks }) { backState.value = it },
        )
        engine.dartExecutor.executeDartEntrypoint(DartExecutor.DartEntrypoint.createDefault())
    }

    /** [context] là context của Activity. View cho trọn màn hình, không thêm padding inset. */
    fun createView(context: Context): View {
        check(!closed) { "CollectionPage is closed" }
        return PageView(context, engine, if (config.darkTheme) DARK else LIGHT)
    }

    fun back() {
        if (!closed) channel.invokeMethod("back", null)
    }

    override fun close() {
        if (closed) return
        closed = true
        backState.value = false
        scope.cancel()
        channel.setMethodCallHandler(null)
        engine.destroy()
    }

    private companion object {
        // Nền trước khung hình đầu tiên, như PageColors.background.
        val DARK = Color.rgb(0x0F, 0x11, 0x14)
        val LIGHT = Color.rgb(0xF4, 0xF5, 0xF7)
    }
}

/** FlutterView gắn vào engine khi ở trên cửa sổ, và báo lifecycle của màn chứa nó. */
private class PageView(context: Context, private val engine: FlutterEngine, background: Int) : FrameLayout(context) {

    // TextureView để chuyển cảnh và xếp lớp đúng trong Compose / View.
    private val flutterView = FlutterView(context, FlutterTextureView(context).apply { isOpaque = false })
    private var lifecycle: Lifecycle? = null

    private val observer = LifecycleEventObserver { _, event ->
        when (event) {
            Lifecycle.Event.ON_RESUME -> engine.lifecycleChannel.appIsResumed()
            Lifecycle.Event.ON_PAUSE -> engine.lifecycleChannel.appIsInactive()
            Lifecycle.Event.ON_STOP -> engine.lifecycleChannel.appIsPaused()
            else -> Unit
        }
    }

    init {
        setBackgroundColor(background)
        addView(flutterView, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        flutterView.attachToFlutterEngine(engine)
        // View thêm vào sau khi cửa sổ đã phát inset (vd. AndroidView của Compose): xin phát lại.
        requestApplyInsets()
        lifecycle = findViewTreeLifecycleOwner()?.lifecycle
        lifecycle?.addObserver(observer) ?: engine.lifecycleChannel.appIsResumed()
    }

    override fun onDetachedFromWindow() {
        lifecycle?.removeObserver(observer)
        lifecycle = null
        engine.lifecycleChannel.appIsPaused()
        flutterView.detachFromFlutterEngine()
        super.onDetachedFromWindow()
    }
}
