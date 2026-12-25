package com.khangtm.pokepoke.collection_host

import io.flutter.embedding.engine.plugins.FlutterPlugin

/** Flutter đòi plugin có một lớp đăng ký; việc thật nằm ở [CollectionPage]. */
class CollectionHostPlugin : FlutterPlugin {
    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) = Unit

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) = Unit
}
