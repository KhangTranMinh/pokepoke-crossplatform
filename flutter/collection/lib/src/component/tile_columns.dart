import 'dart:math' as math;

import '../theme/sizes.dart';
import '../theme/space.dart';

/// Số cột của lưới theo bề rộng và cỡ chữ, như bản CMP: điện thoại 2, rộng hơn thì nhiều hơn, rất hẹp
/// hoặc chữ to thì 1.
int tileColumns(double width, double textScale) {
  final minTile = Sizes.minTile * textScale.clamp(1.0, 2.0);
  return math.max(1, (width + Space.m) ~/ (minTile + Space.m));
}
