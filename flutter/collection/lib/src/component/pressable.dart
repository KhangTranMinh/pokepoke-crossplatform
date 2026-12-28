import 'package:flutter/widgets.dart';

/// Nút bấm của trang: nhấn thì mờ đi, không ripple.
class Pressable extends StatefulWidget {
  const Pressable({super.key, required this.onTap, required this.child, this.label});

  final VoidCallback onTap;
  final Widget child;

  /// Đọc thay cho nội dung.
  final String? label;

  @override
  State<Pressable> createState() => _PressableState();
}

class _PressableState extends State<Pressable> {
  bool _pressed = false;

  void _press(bool value) => setState(() => _pressed = value);

  @override
  Widget build(BuildContext context) => Semantics(
    button: true,
    container: true,
    label: widget.label,
    excludeSemantics: widget.label != null,
    onTap: widget.onTap,
    child: GestureDetector(
      behavior: HitTestBehavior.opaque,
      onTap: widget.onTap,
      onTapDown: (_) => _press(true),
      onTapUp: (_) => _press(false),
      onTapCancel: () => _press(false),
      child: Opacity(opacity: _pressed ? 0.6 : 1, child: widget.child),
    ),
  );
}
