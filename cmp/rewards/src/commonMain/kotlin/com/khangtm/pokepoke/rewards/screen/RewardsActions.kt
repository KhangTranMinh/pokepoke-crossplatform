package com.khangtm.pokepoke.rewards.screen

internal class RewardsActions(
    val back: () -> Unit,
    val openCart: () -> Unit,
    val openTopup: () -> Unit,
    val add: (Int) -> Unit,
    val remove: (Int) -> Unit,
    val retry: () -> Unit,
    val refresh: () -> Unit,
    val dismissNotice: () -> Unit,
    val dismissRefusal: () -> Unit,
    val checkout: () -> Unit,
    val confirm: () -> Unit,
    val retryCheckout: () -> Unit,
    val finishCheckout: () -> Unit,
)
