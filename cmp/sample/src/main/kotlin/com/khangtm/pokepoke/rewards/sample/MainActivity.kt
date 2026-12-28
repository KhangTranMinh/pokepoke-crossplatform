package com.khangtm.pokepoke.rewards.sample

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.khangtm.pokepoke.rewards.HostCallbacks
import com.khangtm.pokepoke.rewards.HostConfig
import com.khangtm.pokepoke.rewards.RewardsPage

private val THEMES = listOf(null, "fire", "water", "grass", "electric", "psychic", "dragon")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var open by rememberSaveable { mutableStateOf(false) }
            var vietnamese by rememberSaveable { mutableStateOf(false) }
            var dark by rememberSaveable { mutableStateOf(false) }
            var mode by rememberSaveable { mutableStateOf(FakeHostApi.mode) }
            var discount by rememberSaveable { mutableStateOf(0) }
            var theme by rememberSaveable { mutableStateOf(0) }
            var startCart by rememberSaveable { mutableStateOf(false) }
            FakeHostApi.mode = mode
            FakeHostApi.discountPercent = discount
            val callbacks = remember {
                object : HostCallbacks {
                    override fun onClose() {
                        open = false
                    }

                    override fun onOpenTopup() = log("onOpenTopup")
                    override fun onCreditChanged(balance: Int) = log("onCreditChanged $balance")
                    override fun onScreenViewed(screen: String) = log("onScreenViewed $screen")
                }
            }

            if (open) {
                BackHandler { open = false }
                RewardsPage(
                    hostApi = FakeHostApi,
                    config = HostConfig(
                        showBadge = true,
                        language = if (vietnamese) "vi" else "en",
                        darkTheme = dark,
                        themeId = THEMES[theme],
                        startPath = if (startCart) "rewards/cart" else "rewards",
                    ),
                    callbacks = callbacks,
                )
            } else {
                MaterialTheme {
                    Surface {
                        Column(Modifier.safeDrawingPadding()) {
                            Button(onClick = { vietnamese = !vietnamese }) { Text("Language: ${if (vietnamese) "vi" else "en"}") }
                            Button(onClick = { dark = !dark }) { Text("Dark: $dark") }
                            Button(onClick = { mode = FakeMode.entries[(mode.ordinal + 1) % FakeMode.entries.size] }) {
                                Text("Backend: $mode")
                            }
                            Button(onClick = { discount = (discount + 5) % 15 }) { Text("Discount: $discount%") }
                            Button(onClick = { theme = (theme + 1) % THEMES.size }) { Text("Theme: ${THEMES[theme]}") }
                            Button(onClick = { startCart = !startCart }) { Text("Start in cart: $startCart") }
                            Button(onClick = { open = true }) { Text("Open rewards") }
                        }
                    }
                }
            }
        }
    }

    private fun log(message: String) {
        Log.i("RewardsSample", message)
    }
}
