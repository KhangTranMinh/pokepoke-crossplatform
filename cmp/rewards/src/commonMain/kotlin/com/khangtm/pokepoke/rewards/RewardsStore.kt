package com.khangtm.pokepoke.rewards

import androidx.compose.runtime.retain.RetainObserver
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal enum class Screen(val route: String, val analyticsName: String) {
    SHOP("rewards", "rewards"),
    CART("rewards/cart", "cart"),
}

/** Đường dẫn lạ thì mở kho quà. */
internal fun startScreen(startPath: String): Screen = Screen.entries.firstOrNull { it.route == startPath } ?: Screen.SHOP

internal enum class LoadError { OFFLINE, FAILED }

/** Lỗi của một lần thêm / bỏ món, hiện thành thông báo trên màn. */
internal enum class Notice { OWNED, CART_FULL, NOT_FOUND, OFFLINE, FAILED }

internal data class Loadable<T>(val data: T? = null, val loading: Boolean = false, val error: LoadError? = null)

internal data class RewardsState(
    val screen: Screen,
    val shop: Loadable<Shop> = Loadable(),
    val cart: Loadable<Cart> = Loadable(),
    /** Số dư của response gần nhất, không tự tính. */
    val balance: Int? = null,
    /** Món đang chờ PUT / DELETE. */
    val pending: Set<Int> = emptySet(),
    val notice: Notice? = null,
    /** User đang kéo để làm mới. */
    val refreshing: Boolean = false,
) {
    val cartCount: Int get() = cart.data?.items?.size ?: shop.data?.items?.count { it.inCart } ?: 0
}

private sealed interface Reply<out T> {
    data class Success<T>(val value: T) : Reply<T>
    data class Rejected(val status: Int, val code: String?) : Reply<Nothing>
    data object Offline : Reply<Nothing>
    data object Failed : Reply<Nothing>

    /** 401, 426, `403 feature_disabled`: app chính đóng trang, trang không hiện lỗi. */
    data object HostHandles : Reply<Nothing>
}

/**
 * State và request của trang. Sống qua việc Android tạo lại màn hình (xoay máy, đổi ngôn ngữ) nhờ `retain`;
 * trang bị gỡ hẳn thì [onRetired] hủy mọi request.
 *
 * Mọi request xếp hàng chạy lần lượt ([queue]): response về đúng thứ tự gửi, nên response cũ không bao giờ
 * đè lên response mới hơn. Mọi hàm gọi trên main thread.
 */
internal class RewardsStore(
    var hostApi: HostApi,
    var callbacks: HostCallbacks,
    initialScreen: Screen,
    private val scope: CoroutineScope,
) : RetainObserver {
    private val _state = MutableStateFlow(RewardsState(initialScreen))
    val state: StateFlow<RewardsState> = _state.asStateFlow()

    private val queue = Mutex()
    private val loads = mutableMapOf<Screen, Job>()
    /** Tăng khi đóng trang: request đang chờ tới lượt thì không gửi nữa. */
    private var closeCount = 0
    private var reportedScreen: Screen? = null
    private var reportedBalance: Int? = null

    /** Màn hiện tại vừa được hiện (hoặc hiện lại): báo app chính nếu là màn khác, rồi tải lại. */
    fun onShown() {
        val screen = _state.value.screen
        if (screen != reportedScreen) {
            reportedScreen = screen
            callbacks.onScreenViewed(screen.analyticsName)
        }
        load(screen)
    }

    fun openCart() = navigate(Screen.CART)

    /** Trả `false` khi không còn màn nào để lùi: nơi gọi đóng trang. */
    fun back(): Boolean {
        if (_state.value.screen == Screen.SHOP) return false
        navigate(Screen.SHOP)
        return true
    }

    fun close() {
        closeCount++
        scope.coroutineContext.cancelChildren()
        callbacks.onClose()
    }

    fun openTopup() = callbacks.onOpenTopup()

    /** Tải lại màn hiện tại (vào màn, quay lại app, thử lại). */
    fun reload() = load(_state.value.screen)

    fun pullToRefresh() {
        _state.update { it.copy(refreshing = true, notice = null) }
        reload()
    }

    fun dismissNotice() = _state.update { it.copy(notice = null) }

    fun add(rewardId: Int) = change("PUT", rewardId)

    fun remove(rewardId: Int) = change("DELETE", rewardId)

    private fun navigate(screen: Screen) {
        _state.update { it.copy(screen = screen, notice = null, refreshing = false) }
    }

    private fun load(screen: Screen) {
        if (loads[screen]?.isActive == true) return
        when (screen) {
            Screen.SHOP -> loads[screen] = load("v1/rewards", ::parseShop, ::applyShop) { change ->
                _state.update { it.copy(shop = it.shop.change()) }
            }
            Screen.CART -> loads[screen] = load("v1/me/cart", ::parseCart, ::applyCart) { change ->
                _state.update { it.copy(cart = it.cart.change()) }
            }
        }
    }

    private fun <T> load(
        path: String,
        parse: (String?) -> T?,
        apply: (T) -> Unit,
        updateSlot: (Loadable<T>.() -> Loadable<T>) -> Unit,
    ): Job {
        updateSlot { copy(loading = true, error = null) }
        return launchQueued {
            try {
                it {
                    when (val reply = request("GET", path, parse)) {
                        is Reply.Success -> apply(reply.value)
                        Reply.Offline -> updateSlot { copy(error = LoadError.OFFLINE) }
                        Reply.Failed, is Reply.Rejected -> updateSlot { copy(error = LoadError.FAILED) }
                        Reply.HostHandles -> Unit
                    }
                }
            } finally {
                updateSlot { copy(loading = false) }
                _state.update { it.copy(refreshing = false) }
            }
        }
    }

    private fun change(method: String, rewardId: Int) {
        if (rewardId in _state.value.pending) return
        _state.update { it.copy(pending = it.pending + rewardId, notice = null) }
        launchQueued {
            try {
                it {
                    when (val reply = request(method, "v1/me/cart/items/$rewardId", ::parseCart)) {
                        is Reply.Success -> applyCart(reply.value)
                        is Reply.Rejected -> rejected(reply)
                        Reply.Offline -> notify(Notice.OFFLINE)
                        Reply.Failed -> notify(Notice.FAILED)
                        Reply.HostHandles -> Unit
                    }
                }
            } finally {
                _state.update { it.copy(pending = it.pending - rewardId) }
            }
        }
    }

    /**
     * Chạy [block] trong scope của trang; phần đưa vào `queued` đợi tới lượt. Đang chờ mà trang đóng thì bỏ:
     * hủy request đang chạy sẽ mở khóa trước khi các job đang chờ kịp bị hủy.
     */
    private fun launchQueued(block: suspend (queued: suspend (suspend () -> Unit) -> Unit) -> Unit): Job {
        val openedAt = closeCount
        return scope.launch {
            block { send -> queue.withLock { if (scope.isActive && closeCount == openedAt) send() } }
        }
    }

    private fun rejected(reply: Reply.Rejected) {
        val notice = when {
            reply.status == 404 -> Notice.NOT_FOUND
            reply.code == "reward_owned" -> Notice.OWNED
            reply.code == "cart_full" -> Notice.CART_FULL
            else -> Notice.FAILED
        }
        notify(notice)
        // Món đã đổi hoặc không còn: danh sách đang hiện đã cũ.
        if (notice == Notice.NOT_FOUND || notice == Notice.OWNED) {
            load(Screen.SHOP)
            if (_state.value.cart.data != null) load(Screen.CART)
        }
    }

    private fun notify(notice: Notice) = _state.update { it.copy(notice = notice) }

    private fun applyShop(shop: Shop) {
        _state.update { it.copy(shop = it.shop.copy(data = shop, error = null), balance = shop.creditBalance) }
        reportBalance(shop.creditBalance)
    }

    /** Giỏ từ server cũng cập nhật danh sách: món nào đang trong giỏ, còn bao nhiêu, giá mới. */
    private fun applyCart(cart: Cart) {
        _state.update { state ->
            val inCart = cart.items.associateBy { it.id }
            val shop = state.shop.data?.let { shop ->
                shop.copy(
                    items = shop.items.map { inCart[it.id] ?: it.copy(inCart = false) },
                    discountPercent = cart.discountPercent,
                    creditBalance = cart.creditBalance,
                )
            }
            state.copy(
                cart = state.cart.copy(data = cart, error = null),
                shop = state.shop.copy(data = shop),
                balance = cart.creditBalance,
            )
        }
        reportBalance(cart.creditBalance)
    }

    private fun reportBalance(balance: Int) {
        if (balance == reportedBalance) return
        reportedBalance = balance
        callbacks.onCreditChanged(balance)
    }

    private suspend fun <T> request(method: String, path: String, parse: (String?) -> T?): Reply<T> {
        val response = try {
            hostApi.send(method, path, null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HostNetworkException) {
            return Reply.Offline
        } catch (e: Exception) {
            return Reply.Failed
        }
        if (response.status == 200) return parse(response.body)?.let { Reply.Success(it) } ?: Reply.Failed
        val code = parseErrorCode(response.body)
        return when {
            response.status == 401 || response.status == 426 -> Reply.HostHandles
            response.status == 403 && code == "feature_disabled" -> Reply.HostHandles
            else -> Reply.Rejected(response.status, code)
        }
    }

    override fun onRetained() = Unit

    override fun onEnteredComposition() = Unit

    override fun onExitedComposition() = Unit

    override fun onRetired() = scope.cancel()

    override fun onUnused() = scope.cancel()
}
