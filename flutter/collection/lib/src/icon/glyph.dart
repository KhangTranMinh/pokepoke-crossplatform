/// Hình vẽ tay trên lưới 24 × 24, giống bản CMP. Mỗi đường là dãy x, y.
enum Glyph {
  arrow([
    [20, 12, 5, 12],
    [11, 5, 4, 12, 11, 19],
  ]),
  chevron([
    [15, 4, 7, 12, 15, 20],
  ]),
  close([
    [5, 5, 19, 19],
    [19, 5, 5, 19],
  ]),

  /// Cung tròn vẽ riêng, đây là đầu mũi tên.
  reload([
    [21, 4, 19.5, 9.5, 14.5, 8],
  ]);

  const Glyph(this.lines);

  final List<List<double>> lines;
}
