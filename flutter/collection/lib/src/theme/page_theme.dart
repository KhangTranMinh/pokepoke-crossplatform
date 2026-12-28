import 'package:flutter/widgets.dart';

import 'page_colors.dart';

class PageTheme extends InheritedWidget {
  const PageTheme({super.key, required this.colors, required this.ios, required super.child});

  final PageColors colors;

  /// Chỉ đổi hình nút và chỗ đặt tiêu đề của thanh trên.
  final bool ios;

  static PageTheme _theme(BuildContext context) => context.dependOnInheritedWidgetOfExactType<PageTheme>()!;

  static PageColors of(BuildContext context) => _theme(context).colors;

  static bool isIos(BuildContext context) => _theme(context).ios;

  @override
  bool updateShouldNotify(PageTheme oldWidget) => colors != oldWidget.colors || ios != oldWidget.ios;
}
