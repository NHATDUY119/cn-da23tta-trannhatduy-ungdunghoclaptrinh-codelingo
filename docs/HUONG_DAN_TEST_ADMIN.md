# Test giao diện admin mới

## Xem thử ngay

- Chạy từ thư mục dự án: `npm.cmd --prefix server run preview:admin`.
- Mở `http://127.0.0.1:3211/admin/`.
- Email: `admin@example.test`. Mật khẩu: `preview`.
- Đây là dữ liệu mô phỏng. Không đọc `.env`, không dùng database hoặc Gemini thật.
- Chỉnh sửa chỉ nằm trong bộ nhớ và được reset khi khởi động lại bản xem thử.

## Thao tác cần thử

1. **Giáo trình:** chuyển Python/C, tìm bài học, đóng/mở chương, chọn câu trước/tiếp.
2. **Chỉnh sửa:** sửa nội dung, đánh dấu đáp án đúng, xem trước; kiểm tra trạng thái “Chưa lưu”.
3. **Điền đáp án:** sửa đáp án chữ, giữ hoa/thường và khoảng trắng; không dùng radio trắc nghiệm.
4. **Thêm nội dung:** thêm chương, thêm bài, thêm câu; sửa thông tin chương/bài bằng dialog.
5. **Xuất bản:** thử lưu câu thiếu nội dung; form phải báo câu cần sửa. Điền đủ rồi lưu; trạng thái chuyển “Đã lưu”.
6. **Bản nháp:** sửa rồi chuyển ngôn ngữ, tải lại hoặc đăng xuất; chọn Hủy để giữ thay đổi. Rời trang phải cảnh báo.
7. **Học viên:** tìm tên/email, lọc trạng thái, xác nhận khóa/mở khóa; tài khoản đang đăng nhập không có nút tự khóa.
8. **AI:** tạo câu trắc nghiệm/điền đáp án, xem trước rồi thêm vào đúng giáo trình; không chèn lại cùng bản nháp.
9. **Hiển thị:** kiểm tra sáng/tối, màn hình laptop và điện thoại; dùng Tab để di chuyển qua form.

## Test với backend thật

- Chuẩn bị backend và migration theo [hướng dẫn triển khai](HUONG_DAN_TRIEN_KHAI_BAN_SUA.md).
- Chạy `npm.cmd --prefix server start`, mở `http://localhost:3000/admin/` nếu PORT là 3000.
- Đăng nhập bằng tài khoản ADMIN thật. Dùng database test cho các thao tác chỉnh sửa và xuất bản.
- Nếu trình duyệt đang giữ CSS/JS cũ, tải lại bằng Ctrl+F5.

## Kiểm thử tự động

- `npm.cmd --prefix server test`: kiểm tra backend và 11 DOM test của giao diện admin.
- DOM test không thay thế nghiệm thu bố cục bằng trình duyệt.
