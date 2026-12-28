import 'dart:math' as math;

import 'package:flutter/widgets.dart';

import '../theme/page_theme.dart';

/// Ảnh trên nền inset, co vừa khung và không cắt: cả ảnh thẻ 600 × 825 lẫn ảnh giữ chỗ vuông của server.
/// Đang tải, lỗi, không có URL: chỉ còn nền. Lấp đầy khung của nơi đặt.
class CardImage extends StatelessWidget {
  const CardImage({super.key, required this.url, required this.width, required this.inner, this.provider});

  final String? url;

  /// Bề rộng hiển thị, để giải mã đúng cỡ.
  final double width;

  /// Lề quanh ảnh.
  final double inner;

  /// Test thay ảnh mạng.
  final ImageProvider Function(String url)? provider;

  @override
  Widget build(BuildContext context) {
    final url = this.url;
    final pixels = (width * MediaQuery.devicePixelRatioOf(context)).round();
    return ColoredBox(
      color: PageTheme.of(context).inset,
      child: url == null
          ? const SizedBox.expand()
          : Padding(
              padding: EdgeInsets.all(inner),
              child: Image(
                // Giải mã đúng cỡ hiển thị cho nhẹ bộ nhớ.
                image: provider?.call(url) ?? ResizeImage(NetworkImage(url), width: math.max(pixels, 1)),
                width: double.infinity,
                height: double.infinity,
                fit: BoxFit.contain,
                excludeFromSemantics: true,
                gaplessPlayback: true,
                errorBuilder: (_, _, _) => const SizedBox.expand(),
              ),
            ),
    );
  }
}
