TRƯỜNG KỸ THUẬT VÀ CÔNG NGHỆ

KHOA CÔNG NGHỆ THÔNG TIN

Thực tập đồ án chuyên ngành

Thời gian theo đề cương: 19/10/2026 – 25/10/2026

Đề tài: Xây dựng ứng dụng học lập trình trên hệ điều hành Android tích hợp trợ lý AI

Sinh viên: Trần Nhật Duy | MSSV: 110123008 | Lớp: DA23TTA

Giảng viên hướng dẫn: ThS. Nguyễn Hoàng Duy Thiện

### 1. Mục tiêu tuần 1

Hoàn thành bộ tài liệu khảo sát, học liệu và phân tích yêu cầu làm cơ sở thiết kế CodeLingo; có bản thảo phần đầu, Chương 1 và Chương 2 của báo cáo đồ án.

### 2. Nội dung và sản phẩm bàn giao

| Công việc | Sản phẩm | Vị trí |
| --- | --- | --- |
| Khảo sát nền tảng học lập trình | Bảng so sánh Sololearn, Mimo và W3Schools; rút ra yêu cầu cho CodeLingo | SP01, mục 1 |
| Biên soạn kiến thức Python và C | 6 chủ đề cho mỗi ngôn ngữ; ví dụ, bài tập, đáp án và lỗi thường gặp | SP02, mục 2 |
| Phân tích yêu cầu hệ thống | 14 yêu cầu chức năng, 8 yêu cầu phi chức năng và tiêu chí nghiệm thu | SP03, mục 3 |
| Mô hình hóa luồng sử dụng | 2 sơ đồ use case; 4 sơ đồ hoạt động; mô tả use case trọng tâm | SP04, mục 4 |
| Soạn bản thảo báo cáo | Phần đầu; Chương 1–2; khung Chương 3–5 và phụ lục | SP05, bản thảo riêng |

Bộ sản phẩm được đóng gói trong tài liệu 02_San_pham_tuan_1 và bản thảo 03_Ban_thao_bao_cao_do_an. Các sơ đồ có kèm ảnh PNG và nguồn PlantUML.


---

## 3. Kết quả của đợt báo cáo

- Xác định người dùng chính: người mới học Python/C; phân biệt chế độ khách, học viên đăng nhập và quản trị viên.
- Chốt luồng học: đọc lý thuyết, trả lời câu hỏi, xem giải thích, ôn lại câu sai và thực hành trên Terminal.
- Xác định các nhóm chức năng hỗ trợ: AI Tutor, tiến độ, radar kỹ năng, nhiệm vụ, phần thưởng, Boss battle và OTA giáo trình.
- Chọn kiến trúc MVVM cho Android; Kotlin, Jetpack Compose và Room; backend Node.js/Express; PostgreSQL, định hướng triển khai trên Supabase.
- Xác định AI Tutor và chạy mã là chức năng cần mạng; dữ liệu khách lưu cục bộ; tiến độ tài khoản dùng hàng đợi sự kiện để đồng bộ.

### 4. Phạm vi đánh giá và điểm cần hoàn thiện

- Khảo sát thực hiện qua tài liệu công khai. Chưa có số liệu khảo sát người dùng hoặc đo hiệu quả học tập.
- Các đầu ra tuần 1 là tài liệu phân tích và bản thảo. Việc có thành phần tương ứng trong mã nguồn không đồng nghĩa với nghiệm thu sản phẩm.
- Đề cương chọn Android 8.0 trở lên; cấu hình hiện tại dùng minSdk 24. Cần thống nhất cấu hình và phạm vi kiểm thử ở giai đoạn triển khai.
- Terminal chạy mã độc lập đã có luồng gọi API. Dạng câu hỏi CODE_RUN có cấu trúc ở backend; model Question phía Android hiện mới thể hiện trắc nghiệm và điền đáp án. Cần kiểm chứng tích hợp trước khi báo cáo hoàn thành dạng bài này.
- Biểu đồ radar được tính bằng quy tắc trong ứng dụng; chưa có đánh giá độ chính xác như một thang đo năng lực chuẩn hóa.

### 5. Khó khăn và hướng xử lý

| Vấn đề | Hướng xử lý |
| --- | --- |
| Học liệu phải phù hợp màn hình nhỏ | Chia mỗi bài thành lý thuyết ngắn, ví dụ chạy được và câu hỏi kiểm tra. |
| AI và dịch vụ thực thi phụ thuộc bên ngoài | Đặc tả trạng thái chờ, timeout, lỗi cấu hình và thao tác thử lại. |
| Dữ liệu cục bộ và Cloud cần nhất quán | Tách dữ liệu theo tài khoản; mô tả hàng đợi đồng bộ và chống ghi nhận lặp. |


---

## 6. Kế hoạch đợt báo cáo tiếp theo

Theo đề cương, tuần báo cáo 2 diễn ra từ ngày 09/11/2026 đến ngày 15/11/2026.

| Nội dung cần làm | Đầu ra cần có |
| --- | --- |
| Thiết kế ERD và mô tả dữ liệu | ERD; danh mục bảng; khóa chính, khóa ngoại và ràng buộc. |
| Chuẩn bị PostgreSQL trên Supabase | Cơ sở dữ liệu thử nghiệm; cấu hình kết nối; biên bản kiểm tra kết nối. |
| Thiết kế dữ liệu Android | Các Entity, DAO, quy tắc cache và hàng đợi đồng bộ. |
| Thiết kế giao diện chính | Bộ mẫu màn hình và luồng điều hướng; cập nhật theo phản hồi GVHD. |
| Soạn prompt AI Tutor | Mẫu giải thích kiến thức, phân tích lỗi và gợi ý theo ngữ cảnh. |
| Viết Chương 3 | Bản thảo phân tích, thiết kế và kế hoạch cài đặt. |

### 7. Nội dung đề nghị giảng viên góp ý

- Phạm vi kiến thức Python/C và thứ tự các bài học cơ bản.
- Danh mục yêu cầu, các luồng use case và tiêu chí nghiệm thu.
- Bố cục Chương 1–2 và mức độ chi tiết của các sơ đồ.

Vĩnh Long, ngày 27 tháng 10 năm 2026

| Giảng viên hướng dẫn | Sinh viên thực hiện |
| --- | --- |
| (Nhận xét, ký và ghi rõ họ tên) | (Ký và ghi rõ họ tên) |
| ; ; ; Nguyễn Hoàng Duy Thiện | ; ; ; Trần Nhật Duy |
