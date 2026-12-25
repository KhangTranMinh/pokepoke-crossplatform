package com.khangtm.pokepoke.rewards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

private const val ITEM_COUNT = 200
private const val IMAGE_URL = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/"

/**
 * Trang kho quà để app chính nhúng (C01: màn thử). Trang rời composition thì request đang chạy bị hủy.
 * App chính tự ẩn trang khi nhận [HostCallbacks.onClose] và tự xử lý nút back của hệ thống.
 */
@Composable
fun RewardsPage(
    hostApi: HostApi,
    config: HostConfig,
    callbacks: HostCallbacks,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val controller = remember(hostApi) { TrialController(hostApi, scope) }
    val features by controller.features.collectAsState()
    val strings = remember(config.language) { TrialStrings.of(config.language) }

    LaunchedEffect(config.startPath) { callbacks.onScreenViewed(screenName(config.startPath)) }

    MaterialTheme(colorScheme = if (config.darkTheme) darkColorScheme() else lightColorScheme()) {
        Surface(modifier.fillMaxSize()) {
            Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { controller.close(callbacks) }) { Text(strings.close) }
                    }
                    Text(strings.language)
                    Text(strings.theme(config.darkTheme))
                    Button(onClick = controller::loadFeatures) { Text(strings.load) }
                    Text(strings.features(features))
                }
                LazyColumn(Modifier.fillMaxSize()) {
                    items(ITEM_COUNT) { index -> TrialRow(number = index + 1, label = strings.item(index + 1)) }
                }
            }
        }
    }
}

@Composable
private fun TrialRow(number: Int, label: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = "$IMAGE_URL$number.png",
            contentDescription = null,
            modifier = Modifier.size(64.dp).background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Text(label)
    }
}
