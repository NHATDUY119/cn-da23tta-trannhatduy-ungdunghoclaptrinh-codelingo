# Hướng dẫn Cài đặt & Triển khai Hệ thống CodeLingo (`setup/`)

Thư mục này chứa kịch bản khởi tạo cơ sở dữ liệu (`schema.sql`), hướng dẫn cài đặt và nơi đặt tệp cài đặt `.apk` phát hành của ứng dụng Android CodeLingo.

## 1. Cài đặt ứng dụng Android (APK)
- Nếu có sẵn tệp `CodeLingo.apk` trong thư mục `setup/`, chép tệp sang thiết bị Android (Android 8.0+ / `minSdk 24`), bật quyền cài đặt từ nguồn tin cậy và tiến hành cài đặt.
- Ứng dụng mặc định kết nối tới máy chủ triển khai trực tuyến tại `https://codelingo-server.vercel.app` (có thể chuyển sang máy chủ cục bộ trong mục **Cài đặt** nếu chạy local).
- Hoặc tự biên dịch từ mã nguồn tại thư mục `src/`:
  ```powershell
  cd src
  .\gradlew.bat :app:assembleDebug
  ```
  Tệp APK sau khi build nằm tại `src/app/build/outputs/apk/debug/app-debug.apk`.

## 2. Khởi tạo Cơ sở dữ liệu PostgreSQL
1. Tạo một database PostgreSQL 15+ (cục bộ hoặc trên Supabase).
2. Thực thi tệp `setup/schema.sql` (đồng bộ với `src/server/database/schema.sql`) để tạo cấu trúc bảng và nạp dữ liệu khởi tạo (khóa học Python & C, nhiệm vụ hằng ngày, cửa hàng 5 vật phẩm).
3. Chạy các tệp migration trong `src/server/database/` nếu nâng cấp từ phiên bản cũ.

## 3. Cấu hình & Chạy Máy chủ Backend + Web Admin
1. Cài đặt gói phụ thuộc (yêu cầu Node.js 20+):
   ```powershell
   npm --prefix src/server ci
   ```
2. Tạo tệp `src/server/.env` dựa trên `src/server/.env.example` với các biến môi trường:
   - `DATABASE_URL`: chuỗi kết nối PostgreSQL.
   - `JWT_SECRET`: chuỗi ký mã xác thực ngẫu nhiên (tối thiểu 32 ký tự).
   - `GEMINI_API_KEY`: khóa gọi Google Gemini API (chỉ lưu ở máy chủ, tuyệt đối không nhúng vào APK).
   - `PORT`: cổng chạy cục bộ (mặc định `3000`).
3. Chạy máy chủ:
   ```powershell
   npm start
   ```
4. Mở trình duyệt truy cập Web Admin tại `http://localhost:3000/admin`.
   - Kiểm tra trạng thái hoạt động máy chủ: `GET /api/status`.
   - Lưu ý: không lưu khóa bí mật thật (`.env`) lên GitHub; mọi khóa sản phẩm được cấu hình qua Environment Variables trên Vercel.
