package com.khangtm.pokepoke.rewards

import androidx.compose.runtime.retain.RetainObserver
import kotlin.coroutines.cancellation.CancellationException
import kotlin.uuid.Uuid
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
internal enum class Notice { OWNED, CART_FULL, NOT_FOUND, OFFLINE, FAILED, CART_CHANGED }

/** Bước đổi quà đang hiện đè lên giỏ. */
internal sealed interface Checkout {
    /** Chờ user xác nhận đúng các món và giá này. */
    data class Confirm(val items: List<Reward>) : Checkout

    data class Sending(val order: Order) : Checkout

    /** Không biết server đã nhận đơn chưa: chỉ được gửi lại đúng [order]. */
    data class Unknown(val order: Order, val offline: Boolean) : Checkout

    data class Done(val cards: List<Reward>, val totalFinalPrice: Int) : Checkout
}

internal enum class RefusalReason { OUT_OF_STOCK, UNAVAILABLE, OWNED, PRICE_CHANGED, INSUFFICIENT_CREDIT, OTHER }

/** Server từ chối đơn, chắc chắn chưa trừ gì. */
internal data class Refusal(
    val reason: RefusalReason,
    val rewardIds: Set<Int> = emptySet(),
    /** Tên các món đó, lấy từ đơn: món có thể không còn trong giỏ mới. */
    val names: List<String> = emptyList(),
    val balance: Int? = null,
    val required: Int? = null,
)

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
    val checkout: Checkout? = null,
    val refusal: Refusal? = null,
    /** Đơn vừa bị từ chối, giỏ mới chưa về: chưa cho đổi tiếp. */
    val cartStale: Boolean = false,
) {
    val cartCount: Int get() = cart.data?.items?.size ?: shop.data?.items?.count { it.inCart } ?: 0

    val canCheckout: Boolean
        get() = checkout == null && !cartStale && pending.isEmpty() && cart.data?.items?.any { it.redeemable } == true
}

private sealed interface Reply<out T> {
    data class Success<T>(val value: T) : Reply<T>
    data class Rejected(val status: Int, val error: ApiError) : Reply<Nothing>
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
    /** Đơn đã gửi mà chưa biết kết quả từ lần chạy trước (tiến trình bị hủy). */
    restoredOrder: Order? = null,
    private val newCheckoutId: () -> String = { Uuid.random().toString() },
) : RetainObserver {
    private val _state = MutableStateFlow(
        if (restoredOrder == null) {
            RewardsState(initialScreen)
        } else {
            RewardsState(Screen.CART, checkout = Checkout.Unknown(restoredOrder, offline = false))
        },
    )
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

    /**
     * Trả `false` khi không còn chỗ để lùi: nơi gọi đóng trang. Đang gửi đơn thì không lùi được;
     * đơn chưa rõ kết quả thì chỉ còn đóng trang.
     */
    fun back(): Boolean {
        when (_state.value.checkout) {
            is Checkout.Confirm, is Checkout.Done -> dismissCheckout()
            is Checkout.Sending -> Unit
            is Checkout.Unknown -> return false
            null -> {
                if (_state.value.screen == Screen.SHOP) return false
                navigate(Screen.SHOP)
            }
        }
        return true
    }

    /** Mở bước xác nhận với các món đổi được và giá đang hiện. */
    fun startCheckout() {
        val state = _state.value
        if (state.screen != Screen.CART || !state.canCheckout) return
        val items = state.cart.data?.items?.filter { it.redeemable } ?: return
        _state.update { it.copy(checkout = Checkout.Confirm(items), notice = null, refusal = null) }
    }

    /** Mỗi lần xác nhận một mã mới. Bấm hai lần chỉ gửi một: lần sau state đã là [Checkout.Sending]. */
    fun confirmCheckout() {
        val confirm = _state.value.checkout as? Checkout.Confirm ?: return
        send(Order(newCheckoutId(), confirm.items), resend = false)
    }

    /** Gửi lại đúng đơn cũ: server trả đơn đã tạo nếu có, nên không trừ hai lần. */
    fun retryCheckout() {
        val unknown = _state.value.checkout as? Checkout.Unknown ?: return
        send(unknown.order, resend = true)
    }

    /** Bỏ bước xác nhận hoặc đóng màn kết quả. */
    fun dismissCheckout() = _state.update {
        if (it.checkout is Checkout.Confirm || it.checkout is Checkout.Done) it.copy(checkout = null) else it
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

    fun dismissRefusal() = _state.update { it.copy(refusal = null) }

    fun add(rewardId: Int) = change("PUT", rewardId)

    fun remove(rewardId: Int) = change("DELETE", rewardId)

    private fun navigate(screen: Screen) {
        _state.update { it.copy(screen = screen, notice = null, refusal = null, refreshing = false) }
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
        // Đang đổi quà thì giỏ không được đổi.
        if (_state.value.checkout != null || rewardId in _state.value.pending) return
        _state.update { it.copy(pending = it.pending + rewardId, notice = null, refusal = null) }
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

    private fun send(order: Order, resend: Boolean) {
        _state.update { it.copy(checkout = Checkout.Sending(order), notice = null, refusal = null) }
        launchQueued {
            it {
                when (val reply = request("POST", "v1/me/checkout", ::parseReceipt, checkoutBody(order))) {
                    is Reply.Success -> succeeded(order, reply.value)
                    is Reply.Rejected -> if (reply.meansNotCharged(resend)) refused(order, reply) else unknown(order)
                    Reply.Offline -> unknown(order, offline = true)
                    Reply.Failed -> unknown(order)
                    // App chính đóng trang. Lần gửi đầu chắc chắn chưa được nhận; gửi lại thì lần trước vẫn chưa rõ.
                    Reply.HostHandles -> if (resend) unknown(order) else _state.update { it.copy(checkout = null) }
                }
            }
        }
    }

    /**
     * Chỉ 4xx mới chắc chắn server không tạo đơn (đơn đã tạo thì cùng mã luôn trả `200`). 408 là chưa rõ;
     * 429 khi gửi lại không nói gì về lần gửi trước.
     */
    private fun Reply.Rejected.meansNotCharged(resend: Boolean) =
        status in 400..499 && status != 408 && !(status == 429 && resend)

    private fun unknown(order: Order, offline: Boolean = false) =
        _state.update { it.copy(checkout = Checkout.Unknown(order, offline)) }

    private fun succeeded(order: Order, receipt: Receipt) {
        val prices = receipt.items.associate { it.rewardId to it.finalPrice }
        val cards = order.items.filter { it.id in prices }.map { it.copy(finalPrice = prices.getValue(it.id)) }
        _state.update { state ->
            val shop = state.shop.data?.let { shop ->
                shop.copy(
                    items = shop.items.map { if (it.id in prices) it.copy(owned = true, inCart = false) else it },
                    creditBalance = receipt.creditBalance,
                )
            }
            state.copy(
                checkout = Checkout.Done(cards, receipt.totalFinalPrice),
                // Giỏ cũ còn món vừa đổi: bỏ, tải lại.
                cart = Loadable(),
                shop = state.shop.copy(data = shop),
                balance = receipt.creditBalance,
                cartStale = false,
            )
        }
        reportBalance(receipt.creditBalance)
        load(Screen.CART)
        load(Screen.SHOP)
    }

    private fun refused(order: Order, reply: Reply.Rejected) {
        val error = reply.error
        val reason = when (error.code) {
            "reward_out_of_stock" -> RefusalReason.OUT_OF_STOCK
            "reward_unavailable" -> RefusalReason.UNAVAILABLE
            "reward_owned" -> RefusalReason.OWNED
            "price_changed" -> RefusalReason.PRICE_CHANGED
            "insufficient_credit" -> RefusalReason.INSUFFICIENT_CREDIT
            else -> RefusalReason.OTHER
        }
        val ids = error.rewardIds.toSet()
        val refusal = Refusal(
            reason = reason,
            rewardIds = ids,
            names = order.items.filter { it.id in ids }.map { it.name },
            balance = error.balance,
            required = error.required,
        )
        _state.update {
            it.copy(checkout = null, refusal = refusal, cartStale = true, balance = error.balance ?: it.balance)
        }
        load(Screen.CART)
        load(Screen.SHOP)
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
            reply.error.code == "reward_owned" -> Notice.OWNED
            reply.error.code == "cart_full" -> Notice.CART_FULL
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
            // Giỏ đổi trong lúc đang hỏi xác nhận: hỏi lại từ giỏ mới, không gửi giá user chưa thấy.
            val confirm = state.checkout as? Checkout.Confirm
            val changed = confirm != null && cart.items.filter { it.redeemable }.lines() != confirm.items.lines()
            state.copy(
                cart = state.cart.copy(data = cart, error = null),
                shop = state.shop.copy(data = shop),
                balance = cart.creditBalance,
                cartStale = false,
                checkout = if (changed) null else state.checkout,
                notice = if (changed) Notice.CART_CHANGED else state.notice,
            )
        }
        reportBalance(cart.creditBalance)
    }

    private fun List<Reward>.lines() = associate { it.id to it.finalPrice }

    private fun reportBalance(balance: Int) {
        if (balance == reportedBalance) return
        reportedBalance = balance
        callbacks.onCreditChanged(balance)
    }

    private suspend fun <T> request(
        method: String,
        path: String,
        parse: (String?) -> T?,
        body: String? = null,
    ): Reply<T> {
        val response = try {
            hostApi.send(method, path, body)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HostNetworkException) {
            return Reply.Offline
        } catch (e: Exception) {
            return Reply.Failed
        }
        if (response.status == 200) return parse(response.body)?.let { Reply.Success(it) } ?: Reply.Failed
        val error = parseError(response.body)
        return when {
            response.status == 401 || response.status == 426 -> Reply.HostHandles
            response.status == 403 && error.code == "feature_disabled" -> Reply.HostHandles
            else -> Reply.Rejected(response.status, error)
        }
    }

    override fun onRetained() = Unit

    override fun onEnteredComposition() = Unit

    override fun onExitedComposition() = Unit

    override fun onRetired() = scope.cancel()

    override fun onUnused() = scope.cancel()
}
