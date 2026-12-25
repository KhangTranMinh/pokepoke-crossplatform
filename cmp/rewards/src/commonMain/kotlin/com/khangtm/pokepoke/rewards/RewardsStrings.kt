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
    val inCart = pick("In cart", "Trong giỏ")
    val unavailable = pick("Unavailable", "Không còn đổi được")
    val loading = pick("Loading…", "Đang tải…")
    val retry = pick("Try again", "Thử lại")
    val dismiss = pick("OK", "Đã hiểu")
    val offline = pick("No network connection.", "Không có kết nối mạng.")
    val failed = pick("Something went wrong.", "Đã có lỗi xảy ra.")
    val emptyShop = pick("No rewards yet. Pull down to check again.", "Chưa có quà. Kéo xuống để xem lại.")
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
    val checkout = pick("Redeem", "Đổi quà")
    val checkoutSoon = pick("Redeeming is coming soon.", "Chức năng đổi quà sắp có.")

    fun cart(count: Int) = pick("Cart ($count)", "Giỏ ($count)")

    fun openCart(count: Int) = pick("Open cart, $count items", "Mở giỏ quà, $count món")

    fun balance(credits: Int) = pick("Your balance: ${credits(credits)}", "Số dư: ${credits(credits)}")

    fun credits(amount: Int) = pick(if (amount == 1) "1 credit" else "$amount credits", "$amount credit")

    fun discount(percent: Int) = pick("Plan discount $percent%", "Gói của bạn giảm $percent%")

    fun priceSpoken(final: Int, original: Int) =
        if (final == original) pick("Price ${credits(final)}", "Giá ${credits(final)}")
        else pick("Price ${credits(final)}, was ${credits(original)}", "Giá ${credits(final)}, giá gốc ${credits(original)}")

    fun left(stock: Int) = pick("$stock left", "Còn $stock")

    fun rarity(rarity: Rarity) = when (rarity) {
        Rarity.COMMON -> pick("Common", "Thường")
        Rarity.RARE -> pick("Rare", "Hiếm")
        Rarity.ULTRA_RARE -> pick("Ultra rare", "Rất hiếm")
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
    }

    companion object {
        fun of(language: String) = RewardsStrings(vietnamese = language == "vi")
    }
}
