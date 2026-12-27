# CLAUDE.md

- Remote: `https://github.com/KhangTranMinh/pokepoke-crossplatform.git`, branch chính `main`. Repo **public**: không bao giờ commit bí mật.
- **Chỉ dùng token trong `configs/credentials/.env` (biến `GITHUB_TOKEN`)** cho git và `gh`; không dùng credential global. Không in token, không commit file này, không nhúng vào remote URL.
- Mỗi lần một task trong [docs/tasks.md](docs/tasks.md), mỗi task một branch `task/Cxx-<slug>` (hoặc `task/Fxx-<slug>`), đúng 1 commit, một PR. Các task làm **liền nhau, không chờ merge**: task trước chưa merge thì tạo branch từ branch của nó (xếp chồng), đã merge hết thì từ `main` mới nhất.
- Review commit ở local **trước khi** mở PR; sửa theo review vẫn trong commit đó. User merge các PR **theo đúng thứ tự**. **Chỉ user merge.** Sau commit khởi tạo, không push thẳng `main`.
- Hợp đồng với app chính: [docs/host-api.md](docs/host-api.md). Đổi hợp đồng trước, code sau.
- Chỗ chưa rõ: chọn phương án đơn giản nhất, ghi `docs/decisions.md`.
- **Đang trong giai đoạn phát triển, chưa có người dùng:** không cần quan tâm tương thích bản cũ hay chuyển đổi dữ liệu. Đổi thẳng, không giữ tên cũ song song; app chính cập nhật thư viện cùng lúc. Bỏ quy tắc này khi phát hành prod lần đầu.

## GitHub

Đủ ở đây, không cần mở GitHub. Đổi cài đặt thì sửa mục này cùng lúc.

| Nơi | Hiện tại (2026-12-25) |
|---|---|
| Ruleset `protect-main` (id `30478188`), áp dụng cho `main` và `release/**` | Bắt buộc PR (0 approval); cấm push thẳng, force push, xoá; không có bypass. Chưa bắt buộc check vì chưa có CI; có CI thì thêm |
| Cách merge | Chỉ **Create a merge commit**; tự xoá branch của PR sau khi merge |
| Workflow / CI | Chưa có. Kiểm ở máy, ghi kết quả vào body PR |
| Phát hành | Tag `cmp-vX.Y.Z`, `flutter-vX.Y.Z` do user tạo |
