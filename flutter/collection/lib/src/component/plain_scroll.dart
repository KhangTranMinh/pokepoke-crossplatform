import 'package:flutter/widgets.dart';

/// Không kéo giãn hay quầng sáng kiểu Material: nảy như nhau trên hai nền tảng.
class PlainScroll extends ScrollBehavior {
  const PlainScroll();

  @override
  Widget buildOverscrollIndicator(BuildContext context, Widget child, ScrollableDetails details) => child;

  @override
  ScrollPhysics getScrollPhysics(BuildContext context) =>
      const BouncingScrollPhysics(parent: AlwaysScrollableScrollPhysics());
}
