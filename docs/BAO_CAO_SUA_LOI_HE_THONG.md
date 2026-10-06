# Báo cáo sửa lỗi CodeLingo

Ngày kiểm tra: 06/10/2026. Phạm vi: mã nguồn và kiểm thử local; chưa triển khai Cloud.

## Thay đổi theo 10 gói

| Gói | Đã sửa trong mã nguồn |
|---|---|
| 01 — Seed | Xác thực ADMIN từ database, chặn tài khoản khóa, mặc định tắt seed, transaction và rollback. |
| 02 — Secret | Bỏ Gemini key hardcode/JWT fallback; thiếu cấu hình trả lỗi rõ; bỏ đóng gói `.env` vào APK; bỏ tài khoản mẫu khỏi schema/CMS. |
| 03 — XP trùng | UUID cho từng lượt/thao tác; khóa dòng người dùng; retry không cộng lại; bắt buộc đủ sự kiện trả lời; điểm 0 được giữ. |
| 04 — Số dư | Giá, thưởng, tim, Freeze, Booster, nhiệm vụ và Boss do server kiểm tra; API ghi số dư cũ trả 409. |
| 05 — Terminal | Chỉ nhận kết quả sandbox hợp lệ; giữ stdout/mã nguồn; phân biệt compile/runtime/timeout; bỏ kết quả AI giả và success mặc định. |
| 06 — Đồng bộ | Room theo tài khoản, hàng đợi bền vững, WorkManager retry, token gắn phiên; đồng bộ Sổ lỗi/nhiệm vụ/Boss; giữ snapshot lỗi sai; loại bỏ max-merge. |
| 07 — CMS | Publish toàn bộ trong transaction; lưu trữ nội dung bị xóa; cập nhật loại/thứ tự/parent/starter; revision và snapshot; cache OTA ghi nguyên tử. |
| 08 — Chấm bài | Đáp án đầy đủ, giữ hoa/thường và khoảng trắng literal; dùng chung evaluator; chặn CODE_RUN chưa có pipeline chấm. |
| 09 — Kiểm thử | Sửa 3 test cũ; thêm test migration, retry, rollback, tài khoản, compiler, CMS và HTTP; thêm CI và kiểm tra secret. |
| 10 — MVVM | Dùng lại Auth/Lesson/Leaderboard ViewModel; tách AI/Terminal, Shop, nhiệm vụ và ôn Sổ lỗi; thêm UseCase và AppContainer; AppViewModel không gọi DAO/Retrofit trực tiếp. |

Room v7 lưu riêng trạng thái server đã xác nhận. Phản hồi retry của giao dịch cũ không được hạ revision hoặc hoàn lại Gems khi request tải summary tiếp theo thất bại.

## Kết quả kiểm tra

- Backend: **31/31** kiểm thử đạt, gồm PostgreSQL trong bộ nhớ bằng PGlite và HTTP local. Không dùng database Cloud làm fixture.
- Android: **34/34** unit test đạt; `testDebugUnitTest`, `lintDebug` và `assembleDebug` đều **BUILD SUCCESSFUL**. Lint: **0 lỗi, 84 cảnh báo, 11 gợi ý**.
- `npm audit`: **0 lỗ hổng** tại thời điểm kiểm tra, sau cập nhật dependency tương thích.
- `check-secrets.js`: đạt. `BuildConfig` debug không chứa Gemini key.
- Các migration PostgreSQL chạy lại được; test Room kiểm tra dữ liệu và schema từ **v1–v6 lên v7**.
- `git diff --check`: đạt sau lượt kiểm tra cuối. APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

## Phần chưa nghiệm thu trên môi trường phát hành

- Chưa xoay JWT/Gemini key thực tế, chạy migration Cloud, phát hành APK hoặc deploy backend.
- Chưa kiểm thử giao diện trên emulator hoặc hai instance PostgreSQL backend thật. PGlite kiểm tra SQL/giao dịch, không thay thế kiểm thử hạ tầng triển khai.
- Thử Wandbox thật trả **TIMEOUT** cho Python; script dừng trước mẫu C. Chưa xác nhận thực thi trực tuyến thành công. Test phản hồi/error dùng stub đã đạt.
- Chưa gọi Gemini thật; cần kiểm tra cấu hình, quota và phản hồi trên staging.
- CODE_RUN bị chặn xuất bản; chưa bổ sung chức năng chấm code theo test case.
- CI đã có cấu hình, chưa chạy trên GitHub. Các cảnh báo lint/deprecation còn lại cần xử lý riêng.
- Số dư lịch sử được giữ làm mốc. Chưa có đủ dữ liệu để xác định hoặc sửa chính xác XP/Gems từng bị cộng sai.

Các bước phát hành và kiểm thử bổ sung nằm trong [hướng dẫn triển khai](HUONG_DAN_TRIEN_KHAI_BAN_SUA.md).
