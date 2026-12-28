import 'package:flutter/widgets.dart';

import '../icon/glyph.dart';
import '../theme/page_theme.dart';
import '../theme/sizes.dart';
import '../theme/space.dart';
import '../theme/type.dart';
import 'glyph_button.dart';

/// Thanh trên. Android: mũi tên, tiêu đề căn đầu. iOS: ✕ khi nút đóng cả trang ([closes]), còn lại
/// chevron; tiêu đề ở giữa.
class NavBar extends StatelessWidget {
  const NavBar({
    super.key,
    required this.title,
    required this.closes,
    required this.backLabel,
    required this.onBack,
    this.trailing,
  });

  final String title;
  final bool closes;
  final String backLabel;
  final VoidCallback onBack;
  final Widget? trailing;

  @override
  Widget build(BuildContext context) {
    final ios = PageTheme.isIos(context);
    final back = GlyphButton(
      glyph: !ios ? Glyph.arrow : (closes ? Glyph.close : Glyph.chevron),
      label: backLabel,
      onTap: onBack,
    );
    final text = Semantics(
      header: true,
      // Chữ to chỉ phóng tới 1,4 lần để thanh không cắt chữ và còn chỗ cho nội dung.
      child: MediaQuery.withClampedTextScaling(
        maxScaleFactor: 1.4,
        child: Text(
          title,
          maxLines: 1,
          overflow: TextOverflow.ellipsis,
          style: ios ? Type.navTitleCentred : Type.navTitle,
        ),
      ),
    );
    return ConstrainedBox(
      constraints: const BoxConstraints(minHeight: Sizes.navBar, maxWidth: Sizes.content),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: Space.xs),
        child: ios
            ? Stack(
                alignment: Alignment.center,
                children: [
                  // Chừa đều hai bên để tiêu đề nằm đúng giữa, không đè lên nút.
                  Padding(padding: const EdgeInsets.symmetric(horizontal: Sizes.touch + Space.s), child: text),
                  PositionedDirectional(start: 0, child: back),
                  if (trailing != null) PositionedDirectional(end: 0, child: trailing!),
                  // Giữ bề rộng cả thanh khi tiêu đề ngắn.
                  const SizedBox(width: double.infinity, height: Sizes.touch),
                ],
              )
            : Row(
                children: [
                  back,
                  Expanded(
                    child: Padding(padding: const EdgeInsets.symmetric(horizontal: Space.xs), child: text),
                  ),
                  ?trailing,
                ],
              ),
      ),
    );
  }
}
