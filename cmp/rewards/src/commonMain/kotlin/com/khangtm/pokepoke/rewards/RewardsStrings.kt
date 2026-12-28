package com.khangtm.pokepoke.rewards

/** Ngôn ngữ theo [HostConfig.language] chứ không theo máy; ngôn ngữ lạ thì dùng tiếng Anh. */
internal class RewardsStrings private constructor(private val vietnamese: Boolean) {
    private fun pick(en: String, vi: String) = if (vietnamese) vi else en

    val shopTitle = pick("Rewards", "Kho quà")
    val cartTitle = pick("Cart", "Giỏ quà")
    val close = pick("Close", "Đóng")
    val back = pick("Back", "Quay lại")
    val topUp = pick("Top up", "Nạp credit")
    val add = pick("Add to cart", "Thêm vào giỏ")
    val remove = pick("Remove", "Bỏ ra")
    val updating = pick("Updating…", "Đang cập nhật…")
    val soldOut = pick("Sold out", "Hết hàng")
    val owned = pick("Owned", "Đã sở hữu")
    val unavailable = pick("Unavailable", "Không còn đổi được")
    val loading = pick("Loading…", "Đang tải…")
    val retry = pick("Try again", "Thử lại")
    val dismiss = pick("OK", "Đã hiểu")
    val offline = pick("You're offline", "Không có mạng")
    val failed = pick("Something went wrong.", "Đã có lỗi xảy ra.")
    val offlineBody = pick("Check your connection and try again.", "Kiểm tra kết nối rồi thử lại.")
    val failedTitle = pick("Couldn't load rewards", "Không tải được")
    val failedBody = pick("Please try again in a moment.", "Thử lại sau giây lát.")
    val emptyShopTitle = pick("No rewards yet", "Chưa có quà")
    val emptyShopBody = pick("Pull down to check again.", "Kéo xuống để xem lại.")
    val emptyCart = pick("Your cart is empty.", "Giỏ quà đang trống.")
    val notReserved = pick(
        "Nothing is reserved. Items in your cart can still be redeemed by someone else.",
        "Giỏ chưa giữ chỗ. Người khác vẫn có thể đổi mất món trong giỏ của bạn.",
    )
    val excluded = pick(
        "Items you cannot redeem are not in the total.",
        "Món không đổi được không tính vào tổng.",
    )
    val total = pick("Total", "Tổng")
    val balanceLabel = pick("Balance", "Số dư")
    val leftAfter = pick("Left after redeeming", "Còn lại sau khi đổi")
    val spentLabel = pick("Spent", "Đã dùng")
    val checkout = pick("Redeem", "Đổi quà")
    val confirmTitle = pick("Confirm order", "Xác nhận đổi quà")
    val confirmNote = pick("Credit is spent as soon as you confirm.", "Credit bị trừ ngay khi bạn xác nhận.")
    val sendingTitle = pick("Redeeming…", "Đang đổi quà…")
    val sendingNote = pick("Please keep this page open.", "Bạn đừng đóng trang này.")
    val unknownTitle = pick("Result unknown", "Chưa rõ kết quả")
    val unknownMessage = pick(
        "We could not confirm whether your order went through. Try again to check: the same order is sent, " +
            "so you will not be charged twice.",
        "Chưa biết đơn của bạn đã thành công hay chưa. Bấm Thử lại để kiểm tra: vẫn là đơn cũ được gửi đi, " +
            "nên bạn không bị trừ credit hai lần.",
    )
    val unknownLeave = pick(
        "If you close now, check your balance and cart later.",
        "Nếu đóng bây giờ, hãy xem lại số dư và giỏ quà sau.",
    )
    val doneTitle = pick("You got your cards", "Bạn đã nhận thẻ")
    val done = pick("Done", "Xong")

    fun redeemFor(amount: Int) = pick("Redeem for ${credits(amount)}", "Đổi với ${credits(amount)}")

    fun spent(amount: Int) = pick("Spent: ${credits(amount)}", "Đã dùng: ${credits(amount)}")

    fun marked(reason: RefusalReason) =
        if (reason == RefusalReason.PRICE_CHANGED) pick("New price", "Giá mới")
        else pick("Not redeemed", "Chưa đổi được")

    fun refusal(refusal: Refusal): String {
        val shown = refusal.names.take(3).joinToString(", ")
        val more = refusal.names.size - 3
        val names = if (more > 0) pick("$shown and $more more", "$shown và $more món khác") else shown
        fun about(en: String, vi: String) = if (names.isEmpty()) pick(en, vi) else "${pick(en, vi)}: $names"
        val cause = when (refusal.reason) {
            RefusalReason.OUT_OF_STOCK -> about("Sold out", "Đã hết hàng")
            RefusalReason.UNAVAILABLE -> about("No longer offered", "Không còn đổi được")
            RefusalReason.OWNED -> about("You already own", "Bạn đã có")
            RefusalReason.PRICE_CHANGED -> about("The price changed", "Giá đã đổi")
            RefusalReason.INSUFFICIENT_CREDIT -> {
                val required = refusal.required
                val balance = refusal.balance
                if (required == null || balance == null) pick("Not enough credit", "Không đủ credit")
                else pick(
                    "Not enough credit: this order needs ${credits(required)}, you have ${credits(balance)}",
                    "Không đủ credit: đơn này cần ${credits(required)}, bạn có ${credits(balance)}",
                )
            }
            RefusalReason.OTHER -> pick("Could not redeem", "Chưa đổi được quà")
        }
        val next =
            if (refusal.reason == RefusalReason.PRICE_CHANGED) {
                pick(" Check the new price, then redeem again.", " Xem giá mới rồi đổi lại.")
            } else {
                ""
            }
        return "$cause. " + pick("Nothing was charged.", "Bạn chưa bị trừ credit.") + next
    }

    fun openCart(count: Int) = pick("Open cart, $count items", "Mở giỏ quà, $count món")

    fun balance(credits: Int) = pick("Your balance: ${credits(credits)}", "Số dư: ${credits(credits)}")

    fun credits(amount: Int) = pick(if (amount == 1) "1 credit" else "$amount credits", "$amount credit")

    fun discount(percent: Int) = pick("Plan discount $percent%", "Gói của bạn giảm $percent%")

    fun priceSpoken(final: Int, original: Int) =
        if (final == original) pick("Price ${credits(final)}", "Giá ${credits(final)}")
        else pick("Price ${credits(final)}, was ${credits(original)}", "Giá ${credits(final)}, giá gốc ${credits(original)}")

    fun totalSpoken(final: Int, original: Int) =
        if (final == original) pick("Total ${credits(final)}", "Tổng ${credits(final)}")
        else pick("Total ${credits(final)}, was ${credits(original)}", "Tổng ${credits(final)}, giá gốc ${credits(original)}")

    fun leftAfterSpoken(amount: Int) =
        pick("Left after redeeming: ${credits(amount)}", "Còn lại sau khi đổi: ${credits(amount)}")

    fun left(stock: Int) = pick("$stock left", "Còn $stock")

    fun rarity(rarity: Rarity) = when (rarity) {
        Rarity.COMMON -> pick("Common", "Thường")
        Rarity.RARE -> pick("Rare", "Hiếm")
        Rarity.ULTRA_RARE -> pick("Ultra rare", "Siêu hiếm")
    }

    fun addSpoken(name: String) = pick("Add $name to cart", "Thêm $name vào giỏ")

    fun removeSpoken(name: String) = pick("Remove $name from cart", "Bỏ $name khỏi giỏ")

    fun loadError(error: LoadError) = if (error == LoadError.OFFLINE) offline else failed

    fun notice(notice: Notice) = when (notice) {
        Notice.OWNED -> pick("You already own this card.", "Bạn đã có thẻ này.")
        Notice.CART_FULL -> pick("Your cart is full (20 items).", "Giỏ quà đã đầy (20 món).")
        Notice.NOT_FOUND -> pick("This reward is no longer offered.", "Món quà này không còn nữa.")
        Notice.OFFLINE -> pick("No network. Your cart was not changed.", "Không có mạng. Giỏ chưa thay đổi.")
        Notice.FAILED -> pick("Could not update your cart.", "Chưa cập nhật được giỏ.")
        Notice.CART_CHANGED -> pick("Your cart changed. Check it and redeem again.", "Giỏ quà vừa thay đổi. Xem lại rồi đổi.")
    }

    companion object {
        fun of(language: String) = RewardsStrings(vietnamese = language == "vi")
    }
}
