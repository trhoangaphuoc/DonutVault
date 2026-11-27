# AGENTS.md - Quy tắc phát triển DonutVault

## Giao tiếp & Ngôn ngữ
- **Luôn giao tiếp, giải thích và viết commit message bằng tiếng Việt** (giữ nguyên các thuật ngữ kỹ thuật Minecraft/Java như: `Chunk`, `Packet`, `Entity`, `BlockEntity`, `Mixin`, `Render`, `ESP`, `Seed`, `Tick`).
- Trả lời ngắn gọn, đi thẳng vào giải pháp code, hạn chế giải thích lý thuyết dài dòng.

## Bối cảnh & Danh sách Module của Dự án
- **Tên dự án:** DonutVault (Utility Client cho máy chủ Minecraft DonutSMP).
- **Nhóm Visuals & ESP:** `Night Vision`, `Freecam`, `Chest ESP`, `ESP Spawner`.
- **Nhóm Base & Entity Detection:** `Chunk Finder Base`, `Sus Finder Chunk`, `Artificial Light Detection`, `Redstone Sound Detection`, `Villager Detection`.
- **Nhóm Mining & X-Ray:** `Ancient Debris X-Ray`, `Seed X-Ray`.

## Quy tắc viết code & Tối ưu hiệu năng
- **Bảo vệ Render Thread (chống tụt FPS):** Mọi tác vụ quét block diện rộng (`Chunk Finder Base`, `Sus Finder Chunk`, `Artificial Light Detection`, `Seed X-Ray`) phải chạy bất đồng bộ (Async / Worker Thread) hoặc chia nhỏ theo từng tick, tuyệt đối không chạy trực tiếp trong vòng lặp render khung hình.
- **Tối ưu bộ nhớ:** Dùng cấu trúc dữ liệu nhẹ (như `LongOpenHashSet`, mảng nguyên thủy) khi lưu tọa độ block/chunk để tránh tràn RAM và giật lag.
- **Xử lý gói tin (Packet) an toàn:** Các module dò tín hiệu (`Redstone Sound Detection`, `Villager Detection`) phải lọc đúng loại gói tin từ server và luôn kiểm tra null (null-check) trước khi xử lý để tránh crash game.
- **Cấu trúc mô-đun:** Mỗi tính năng nằm ở một file/class độc lập, kế thừa từ lớp `Module` gốc và cho phép bật/tắt, chỉnh màu sắc, bán kính hoặc phím tắt qua hệ thống Config.

## Quy trình làm việc với Git
- Không tự ý sửa đổi các file cấu hình build (`build.gradle`, `gradle.properties`) nếu chưa được yêu cầu.
- Khi được yêu cầu commit, tự động gom thay đổi và dùng tiền tố rõ ràng (ví dụ: `feat: them module Chest ESP`, `perf: toi uu quet chunk`).
