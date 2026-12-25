# CLAUDE.md

- Remote: `https://github.com/KhangTranMinh/pokepoke-crossplatform.git`, branch chính `main`. Repo **public**: không bao giờ commit bí mật.
- **Chỉ dùng token trong `configs/credentials/.env` (biến `GITHUB_TOKEN`)** cho git và `gh`; không dùng credential global. Không in token, không commit file này, không nhúng vào remote URL.
- Mỗi lần một task trong [docs/tasks.md](docs/tasks.md): branch `task/Cxx-<slug>` (hoặc `task/Fxx-<slug>`) từ `main` mới nhất, đúng 1 commit, một PR. **Chỉ user merge.** Sau commit khởi tạo, không push thẳng `main`.
- Hợp đồng với app chính: [docs/host-api.md](docs/host-api.md). Đổi hợp đồng trước, code sau.
- Chỗ chưa rõ: chọn phương án đơn giản nhất, ghi `docs/decisions.md`.
