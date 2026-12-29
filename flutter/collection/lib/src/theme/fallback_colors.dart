import 'package:flutter/widgets.dart';

import 'page_colors.dart';

// Chỉ dùng khi app chính đưa cấu hình hỏng (lỗi của app chính): bộ xám trung tính để trang vẫn đọc được.

const fallbackLight = PageColors(
  background: Color(0xFFF4F5F7),
  surface: Color(0xFFFFFFFF),
  inset: Color(0xFFECEDEF),
  text: Color(0xFF1B1C1E),
  muted: Color(0xFF4A4C51),
  outline: Color(0xFFD0D2D6),
  accent: Color(0xFF3A3D44),
  onAccent: Color(0xFFFFFFFF),
  container: Color(0xFFE1E3E7),
  onContainer: Color(0xFF1B1C1E),
  gold: Color(0xFFA87200),
  error: Color(0xFFBA1A1A),
);

const fallbackDark = PageColors(
  background: Color(0xFF111214),
  surface: Color(0xFF1B1C1F),
  inset: Color(0xFF26282C),
  text: Color(0xFFE6E7E9),
  muted: Color(0xFFBFC1C6),
  outline: Color(0xFF44464C),
  accent: Color(0xFFC9CBD1),
  onAccent: Color(0xFF1B1C1E),
  container: Color(0xFF393B41),
  onContainer: Color(0xFFE6E7E9),
  gold: Color(0xFFFFC72C),
  error: Color(0xFFFFB4AB),
);
