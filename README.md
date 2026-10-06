# CodeLingo

Ứng dụng học Python/C bằng Kotlin, Jetpack Compose và Room. Backend dùng Node.js, Express và PostgreSQL; có Web Admin CMS.

- Android: bài học, Sổ lỗi, AI Tutor, Terminal, Boss battle, Shop, nhiệm vụ và giáo trình OTA.
- Tài khoản đăng nhập: server xác nhận giao dịch; Android giữ hàng đợi Room khi offline.
- Khách: dữ liệu riêng trên máy, không ghi tiến độ vào Cloud.
- Gemini key chỉ đặt trên backend. Không đặt secret vào APK.

## Chạy và kiểm tra

1. Mở dự án bằng Android Studio; dùng JDK 17 và Android SDK 36.
2. Cài dependency backend bằng `npm --prefix server ci`.
3. Tạo `server/.env` theo `server/.env.example`; cấu hình PostgreSQL và JWT secret ngẫu nhiên từ 32 ký tự.
4. Khởi tạo schema cho database mới, áp dụng migration và thiết lập ADMIN theo [hướng dẫn triển khai](docs/HUONG_DAN_TRIEN_KHAI_BAN_SUA.md).
5. Chạy backend bằng `npm --prefix server start`. Chọn URL backend trong Cài đặt Android.

```powershell
npm --prefix server test
node server/scripts/check-secrets.js
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug --no-configuration-cache
```

Bản sửa thay đổi hợp đồng đồng bộ. API ghi số dư/tiến độ cũ trả `409 CLIENT_UPDATE_REQUIRED`; cần cập nhật cả backend và APK. Xem [báo cáo sửa lỗi](docs/BAO_CAO_SUA_LOI_HE_THONG.md) để biết phạm vi đã kiểm chứng và phần triển khai còn lại.
