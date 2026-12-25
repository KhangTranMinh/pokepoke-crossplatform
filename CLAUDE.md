# CLAUDE.md

- Remote: `https://github.com/KhangTranMinh/pokepoke-crossplatform.git`, branch chính `main`. Repo **public**: không bao giờ commit bí mật.
- **Chỉ dùng token trong `configs/credentials/.env` (biến `GITHUB_TOKEN`)** cho git và `gh`; không dùng credential global. Không in token, không commit file này, không nhúng vào remote URL.
- Mỗi lần một task trong [docs/tasks.md](docs/tasks.md): branch `task/Cxx-<slug>` (hoặc `task/Fxx-<slug>`) từ `main` mới nhất, đúng 1 commit, một PR. **Chỉ user merge.** Sau commit khởi tạo, không push thẳng `main`.
- Hợp đồng với app chính: [docs/host-api.md](docs/host-api.md). Đổi hợp đồng trước, code sau.
- Chỗ chưa rõ: chọn phương án đơn giản nhất, ghi `docs/decisions.md`.

## GitHub

Đủ ở đây, không cần mở GitHub. Đổi cài đặt thì sửa mục này cùng lúc.

| Nơi | Hiện tại (2026-12-25) |
|---|---|
| Ruleset `protect-main` (id `30478188`), áp dụng cho `main` và `release/**` | Bắt buộc PR (0 approval); cấm push thẳng, force push, xoá; không có bypass. Chưa bắt buộc check vì chưa có CI; có CI thì thêm |
| Cách merge | Chỉ **Create a merge commit**; tự xoá branch của PR sau khi merge |
| Workflow / CI | Chưa có. Kiểm ở máy, ghi kết quả vào body PR |
| Phát hành | Tag `cmp-vX.Y.Z`, `flutter-vX.Y.Z` do user tạo |
