import 'package:flutter/widgets.dart';

import '../theme/page_theme.dart';
import '../theme/space.dart';
import '../theme/type.dart';
import 'poke_button.dart';

/// Trống hoặc lỗi khi chưa có gì để hiện: tiêu đề, một câu, nút thử lại.
class StateMessage extends StatelessWidget {
  const StateMessage({super.key, required this.title, required this.body, this.action, this.onAction});

  final String title;
  final String body;
  final String? action;
  final VoidCallback? onAction;

  @override
  Widget build(BuildContext context) => Semantics(
    liveRegion: true,
    child: Padding(
      padding: const EdgeInsets.all(Space.xl),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Text(title, textAlign: TextAlign.center, style: Type.heading),
          const SizedBox(height: Space.s),
          Text(
            body,
            textAlign: TextAlign.center,
            style: Type.body.copyWith(color: PageTheme.of(context).muted),
          ),
          if (action != null) ...[
            const SizedBox(height: Space.l),
            PokeButton(text: action!, onTap: onAction!),
          ],
        ],
      ),
    ),
  );
}
