# Triển khai bản sửa CodeLingo

## Điều kiện

- Node.js 22+, PostgreSQL, JDK 17 và Android SDK 36.
- Sao lưu PostgreSQL trước migration. Không suy lại hoặc reset số dư lịch sử nếu thiếu bằng chứng.
- Bản sửa chưa được đưa lên Cloud. Các lệnh bên dưới dành cho người triển khai chọn đúng môi trường.

## Backend và database

1. Cài dependency: `npm --prefix server ci`.
2. Tạo `server/.env` theo mẫu. Đổi JWT secret và Gemini key từng lưu trong mã nguồn. Đổi JWT secret sẽ làm token cũ hết hiệu lực.
3. Database mới: chạy `server/database/schema.sql` bằng công cụ PostgreSQL. Database đã có dữ liệu: giữ schema hiện tại và chạy migration.
4. Từ thư mục dự án: `npm --prefix server run migrate`.
5. Kiểm tra migration `001_integrity.sql` và `002_demo_accounts.sql` đã áp dụng. Lệnh chạy lại được; không tự chạy khi server khởi động.
6. Đăng ký tài khoản riêng qua API. Cấu hình `ADMIN_EMAIL`, rồi chạy `npm --prefix server run admin:grant`. Script chỉ cấp quyền cho tài khoản hoạt động đã tồn tại.
7. Khởi động: `npm --prefix server start`. Trên Vercel, cấu hình biến môi trường tương ứng và giữ entrypoint `api/index.js`.

Migration bổ sung giao dịch, snapshot giáo trình, revision, nhiệm vụ, nguồn thưởng và giới hạn request. Migration 002 chỉ khóa hai fixture có đúng email **và hash mặc định**; tài khoản đã đổi mật khẩu được giữ nguyên.

Kết nối PostgreSQL local tắt SSL. Kết nối remote dùng xác thực chứng chỉ; cấu hình `DATABASE_CA_CERT` nếu nhà cung cấp yêu cầu CA riêng. Cần thử kết nối trên staging trước khi phát hành.

## Giáo trình

- Database mới: tạm đặt `ENABLE_CURRICULUM_SEED=true`, khởi động lại server, gọi `POST /api/curriculum/seed-assets` với token ADMIN. Sau đó đặt lại `false`.
- Seed xuất bản lại toàn bộ giáo trình từ APK. Với CMS đã có nội dung riêng, sao lưu và đối chiếu trước khi chọn seed; có thể cập nhật qua CMS thay thế.
- Seed giữ snapshot APK revision 1 khi phù hợp. Mỗi lần publish có `expectedRevision`; xung đột trả 409 và yêu cầu tải lại.
- Lượt offline phải tham chiếu revision có trên server. Revision không khả dụng được đưa vào danh sách thao tác bị từ chối; không tự cộng bù.
- CODE_RUN/MATCHING chưa có pipeline chấm bài Android. Server chặn xuất bản; giáo trình cũ chứa loại này cần biên tập lại. Terminal vẫn là luồng thực thi riêng.

## Android và thứ tự phát hành

1. Kiểm thử backend mới trên staging cùng APK mới; xác nhận giáo trình/snapshot, quyền ADMIN, mua vật phẩm và retry.
2. Build APK: `.\gradlew.bat :app:assembleDebug`. Bản phát hành cần cấu hình signing riêng.
3. Room nâng cấp v1–v6 lên v7, giữ dữ liệu theo tài khoản; không dùng destructive migration.
4. Phát hành phối hợp backend/APK. Backend mới chặn các API ghi cũ bằng 409; APK cũ cần cập nhật mới có thể đồng bộ.
5. Kiểm tra trên emulator: Khách → A → B → A, tắt/mở mạng, khởi động lại, hoàn thành bài, Sổ lỗi, Shop, nhiệm vụ, Boss, AI Tutor và OTA.
6. Theo dõi giao dịch bị từ chối, token hết hạn và lỗi dịch vụ thực thi. Rollback phải giữ schema/dữ liệu mới; không mở lại API tự đặt số dư.

Dữ liệu Room cũ không xác định được tài khoản sở hữu được giữ dưới `legacy_unassigned`; cần đối chiếu để gán lại, không tự gộp vào tài khoản đang đăng nhập.

## Thực thi và kiểm tra

```powershell
npm --prefix server test
npm --prefix server audit
node server/scripts/check-secrets.js
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug --no-configuration-cache
```

Kiểm tra Wandbox thật có gửi hai mẫu Python/C ra ngoài:

```powershell
node server/scripts/check-compiler.js --remote
```

Rương và Booster của tài khoản đăng nhập cần kết nối để server xác nhận. Các thao tác còn lại giữ định danh trong Room để retry. Khi token hết hạn, đăng nhập lại cùng tài khoản; thao tác chờ vẫn được giữ. Cài đặt hiển thị lỗi và cho bỏ các thao tác server đã từ chối.
