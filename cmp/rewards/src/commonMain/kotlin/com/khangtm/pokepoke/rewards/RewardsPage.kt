package com.khangtm.pokepoke.rewards

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Trang kho quà để app chính nhúng: kho và giỏ, mở theo [HostConfig.startPath].
 *
 * Nút back hệ thống (Android) ở giỏ quay về kho; ở kho thì app chính xử lý (đóng trang).
 * App chính tự ẩn trang khi nhận [HostCallbacks.onClose]. Trang bị gỡ thì request đang chạy bị hủy;
 * Android tạo lại màn hình thì state và request được giữ.
 */
@Composable
fun RewardsPage(
    hostApi: HostApi,
    config: HostConfig,
    callbacks: HostCallbacks,
    modifier: Modifier = Modifier,
) {
    // Màn đang xem còn được lưu cho lúc store mất (tiến trình bị hủy, app chính đè màn khác lên rồi quay lại).
    var savedRoute by rememberSaveable { mutableStateOf(config.startPath) }
    val store = rememberRewardsStore(hostApi, callbacks, startScreen(savedRoute)) {
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    }
    val state by store.state.collectAsState()
    val strings = remember(config.language) { RewardsStrings.of(config.language) }

    LaunchedEffect(store, state.screen) {
        savedRoute = state.screen.route
        store.onShown()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { store.reload() }
    PlatformBackHandler(enabled = state.screen != Screen.SHOP) { store.back() }

    RewardsTheme(config.darkTheme, config.themeId) {
        RewardsContent(state, strings, store.actions(), modifier)
    }
}

@Composable
internal fun rememberRewardsStore(
    hostApi: HostApi,
    callbacks: HostCallbacks,
    initialScreen: Screen,
    scope: () -> CoroutineScope,
): RewardsStore {
    val store = retain { RewardsStore(hostApi, callbacks, initialScreen, scope()) }
    // Sau khi tạo lại màn hình, app chính đưa object mới. Gán ngay lúc compose chứ không dùng SideEffect:
    // effect theo vòng đời (tải lại khi resume) chạy trước SideEffect.
    store.hostApi = hostApi
    store.callbacks = callbacks
    return store
}

private fun RewardsStore.actions() = RewardsActions(
    back = { if (!back()) close() },
    openCart = ::openCart,
    openTopup = ::openTopup,
    add = ::add,
    remove = ::remove,
    retry = ::reload,
    refresh = ::pullToRefresh,
    dismissNotice = ::dismissNotice,
)
