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
import com.khangtm.pokepoke.rewards.HostApi
import com.khangtm.pokepoke.rewards.HostCallbacks
import com.khangtm.pokepoke.rewards.HostConfig
import com.khangtm.pokepoke.rewards.HostNetworkException
import com.khangtm.pokepoke.rewards.HostResponse
import com.khangtm.pokepoke.rewards.RewardsPage
import kotlinx.coroutines.delay

/** Giả lập app chính: trả lời sau 1 giây, không gọi mạng. */
private class FakeHostApi(private val offline: () -> Boolean) : HostApi {
    override suspend fun send(method: String, path: String, body: String?): HostResponse {
        delay(1_000)
        if (offline()) throw HostNetworkException()
        return if (path == "v1/features") HostResponse(200, "{}") else HostResponse(404, null)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var open by rememberSaveable { mutableStateOf(false) }
            var vietnamese by rememberSaveable { mutableStateOf(false) }
            var dark by rememberSaveable { mutableStateOf(false) }
            var offline by rememberSaveable { mutableStateOf(false) }
            val hostApi = remember { FakeHostApi { offline } }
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
                    hostApi = hostApi,
                    config = HostConfig(if (vietnamese) "vi" else "en", dark, themeId = null, startPath = "rewards"),
                    callbacks = callbacks,
                )
            } else {
                MaterialTheme {
                    Surface {
                        Column(Modifier.safeDrawingPadding()) {
                            Button(onClick = { vietnamese = !vietnamese }) { Text("Language: ${if (vietnamese) "vi" else "en"}") }
                            Button(onClick = { dark = !dark }) { Text("Dark: $dark") }
                            Button(onClick = { offline = !offline }) { Text("Offline: $offline") }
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
