# Test giao diện Thân thiện

- Cài APK debug tại `app/build/outputs/apk/debug/app-debug.apk`, hoặc chạy app từ Android Studio.
- Tài khoản đã chọn chế độ tối vẫn giữ lựa chọn. Đổi sang giao diện sáng trong **Khác → Cài đặt** để xem nền xanh nhạt.
- Bản cài mới mặc định dùng giao diện sáng.
- Xem ảnh 10 màn hình sáng/tối tại `work/design/codelingo-full-app-preview.html`. Ảnh dùng dữ liệu kiểm tra, không phải dữ liệu tài khoản thật.

## Các thao tác cần thử

1. Trang Học: xem thẻ bài tiếp theo, tiến độ và lộ trình; bấm **Tiếp tục học**.
2. Lộ trình: mở bài sẵn sàng, luyện lại bài đã hoàn thành; bài khóa không mở được.
3. Cẩm nang: mở lý thuyết, đọc đoạn code, thử sao chép và chạy code mẫu.
4. Bài học: chọn hoặc gõ đáp án, kiểm tra đúng/sai, đọc giải thích, tiếp tục đến kết quả.
5. Thanh dưới chỉ có icon: **Học**, **Sổ lỗi**, **Cửa hàng**, **Xếp hạng**, **Khác** theo thứ tự trái sang phải. Kiểm tra mục đang chọn có nền xanh; dùng TalkBack để nghe tên icon. Mở **Khác** để vào Nhiệm vụ, Terminal, Boss battle hoặc Cài đặt; thử vuốt xuống và chạm ngoài để đóng menu.
6. Thanh trên: đổi Python/C; bấm từng chỉ số Tim, Chuỗi ngày, Gems, XP trong thẻ chung; bấm biểu tượng Cài đặt. Chỉ số chỉ hiện icon và giá trị để tiết kiệm chiều cao. Ở cỡ chữ lớn hoặc số dài, các chỉ số chuyển sang hai cột để vẫn đọc đủ giá trị.
7. Cài đặt: đổi sáng/tối, đóng rồi mở app để kiểm tra lựa chọn được lưu.
8. Thử màn hình nhỏ và tăng cỡ chữ hệ thống: kiểm tra chữ, nút và nội dung cuộn không bị che.
9. Đăng nhập/Đăng ký: mở bàn phím, đổi chế độ đăng ký, hiện/ẩn mật khẩu; kiểm tra nút học thử và thông báo lỗi.
10. Sổ lỗi: chuyển giữa Lỗi sai và Ghi chú; nội dung bên dưới phải hiện và cuộn được.
11. Khung code: đổi sáng/tối trong Terminal, AI Tutor và Cẩm nang; kiểm tra tô màu, soạn code, sao chép và chạy code.
12. Admin: đổi sáng/tối; mở Giáo trình, xem trước câu hỏi, Người dùng và Trạng thái hệ thống. Kiểm tra màu xanh, chữ và các biểu mẫu ở màn hình nhỏ.

## Kiểm tra tự động

```powershell
./gradlew.bat :app:testDebugUnitTest :app:assembleDebug --offline
```

Để xuất ảnh, thêm tham số `'-Proborazzi.test.record=true'` vào lệnh trên. Roborazzi dùng bộ render JVM có sẵn trong dự án ([tài liệu](https://github.com/takahirom/roborazzi)).

- `FriendlyUiTest`: kiểm tra bài bị khóa, mở bài sẵn sàng, mở Cẩm nang và điều hướng qua menu Khác.
- Test xuất ảnh sáng/tối từ Compose vào `work/design/android-preview/` với dữ liệu mô phỏng.
- `FullAppAppearanceTest`: render 10 màn hình thật ở hai chế độ; kiểm tra nội dung Sổ lỗi vẫn nhìn thấy.
- `FriendlyUiTest`: kiểm tra thống kê ở màn hình 320dp với font scale 1.3 và giữ code đang soạn khi đổi theme.
- Admin/backend: chạy `npm.cmd test` tại `server/`.
- Không dùng ADB và không thao tác tự động lên thiết bị thật.
