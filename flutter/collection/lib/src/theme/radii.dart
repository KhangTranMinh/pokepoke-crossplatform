import 'package:flutter/widgets.dart';

abstract final class Radii {
  static const card = BorderRadius.all(Radius.circular(16));
  static const button = BorderRadius.all(Radius.circular(12));
  static const banner = BorderRadius.all(Radius.circular(12));
  static const chip = BorderRadius.all(Radius.circular(10));

  /// Thẻ xem lớn.
  static const panel = BorderRadius.all(Radius.circular(20));
}
