# XÁC ĐỊNH YÊU CẦU CHỨC NĂNG VÀ YÊU CẦU PHI CHỨC NĂNG CỦA HỆ THỐNG

**Hệ thống:** CodeLingo – ứng dụng học lập trình Python/C trên Android, tích hợp trợ lý AI.

## 1. Phương pháp xác định yêu cầu

- **Khảo sát ứng dụng hiện có:** rút ra chức năng nên có và khoảng trống cần lấp (xem bảng khảo sát).
- **Phân tích người dùng:** người mới học lập trình cần bài ngắn, thực hành ngay, được giải thích khi sai.
- **Phân tích nghiệp vụ quản trị:** người biên soạn cần công cụ thêm, sửa, đăng nội dung mà không phải cài lại ứng dụng.
- **Ràng buộc kỹ thuật:** bảo mật khóa AI, chạy mã an toàn, dùng được khi mạng yếu.

**Các tác nhân của hệ thống**

| Tác nhân | Vai trò |
|---|---|
| Khách | Dùng thử, dữ liệu chỉ lưu trên máy |
| Người học | Có tài khoản, tiến độ được máy chủ xác nhận và đồng bộ |
| Quản trị viên (ADMIN) | Quản lý người dùng và nội dung học |
| Dịch vụ AI (Gemini) | Hệ thống ngoài, giải thích và sinh câu hỏi |
| Dịch vụ chạy mã (sandbox) | Hệ thống ngoài, biên dịch và chạy Python/C |

**Mức ưu tiên:** `Cao` là bắt buộc có trong bản nộp; `Trung bình` nên có; `Thấp` làm nếu còn thời gian.

---

## 2. Yêu cầu chức năng

### 2.1. Quản lý tài khoản

| Mã | Yêu cầu | Tác nhân | Ưu tiên | Tiêu chí chấp nhận |
|---|---|---|---|---|
| FR-01 | Đăng ký tài khoản mới | Người học | Cao | Tài khoản trùng bị từ chối; dữ liệu sai định dạng báo lỗi rõ |
| FR-02 | Đăng nhập, nhận token JWT | Người học | Cao | Đúng thông tin thì vào ứng dụng; sai thì báo lỗi, không lộ lý do cụ thể |
| FR-03 | Xem thông tin tài khoản hiện tại | Người học | Trung bình | Hiển thị đúng tên, vai trò |
| FR-04 | Dùng chế độ khách | Khách | Cao | Học được mà không cần đăng nhập, không ghi tiến độ lên máy chủ |
| FR-05 | Chọn địa chỉ máy chủ trong Cài đặt | Mọi người dùng | Trung bình | Đổi địa chỉ thì các yêu cầu sau dùng địa chỉ mới |

### 2.2. Học tập

| Mã | Yêu cầu | Tác nhân | Ưu tiên | Tiêu chí chấp nhận |
|---|---|---|---|---|
| FR-06 | Chọn ngôn ngữ học (Python hoặc C) | Người học, Khách | Cao | Lộ trình hiển thị đúng theo ngôn ngữ đã chọn |
| FR-07 | Xem lộ trình theo chương và bài; bài chưa đủ điều kiện bị khóa | Người học, Khách | Cao | Bài khóa không mở được; bài hoàn thành có thể luyện lại |
| FR-08 | Học bài và làm câu hỏi | Người học, Khách | Cao | Hệ thống báo đúng hoặc sai ngay sau khi trả lời |
| FR-09 | Xem giải thích đáp án | Người học, Khách | Cao | Mỗi câu hỏi có phần giải thích hiển thị sau khi trả lời |
| FR-10 | Tra cứu Cẩm nang lý thuyết | Người học, Khách | Trung bình | Xem được lý thuyết, đoạn mã, sao chép và chạy mã mẫu |
| FR-11 | Làm Boss battle cuối chặng | Người học, Khách | Trung bình | Có thử thách tổng hợp và hiển thị kết quả |

### 2.3. Thực hành chạy mã

| Mã | Yêu cầu | Tác nhân | Ưu tiên | Tiêu chí chấp nhận |
|---|---|---|---|---|
| FR-12 | Nhập mã Python/C và chạy ở Terminal | Người học, Khách | Cao | Mã hợp lệ chạy ra kết quả; có ô nhập dữ liệu (stdin) |
| FR-13 | Hiển thị kết quả chạy | Người học, Khách | Cao | Có đầu ra, lỗi, mã thoát, thời gian chạy |
| FR-14 | Phân loại trạng thái kết quả | Hệ thống | Cao | Phân biệt: hoàn thành, lỗi biên dịch, lỗi chạy, quá thời gian, dịch vụ không khả dụng |
| FR-15 | Kiểm tra đầu vào trước khi chạy | Hệ thống | Cao | Từ chối ngôn ngữ ngoài Python/C, mã rỗng, mã quá 50.000 ký tự, stdin quá 10.000 ký tự |

### 2.4. Trợ lý AI

| Mã | Yêu cầu | Tác nhân | Ưu tiên | Tiêu chí chấp nhận |
|---|---|---|---|---|
| FR-16 | Giải thích câu hỏi bằng AI Tutor | Người học | Cao | Trả lời tiếng Việt, có ví dụ mã và một mẹo ngắn |
| FR-17 | Hỏi thêm trong cùng ngữ cảnh | Người học | Trung bình | Câu trả lời bám theo câu hỏi gốc và câu hỏi thêm |
| FR-18 | Hiển thị câu trả lời dạng Markdown | Người học | Trung bình | Hiển thị đúng danh sách, chữ đậm, khối mã |
| FR-19 | Xử lý khi AI không khả dụng | Hệ thống | Cao | Báo lỗi rõ ràng, ứng dụng không dừng; thử model dự phòng khi một model lỗi |

### 2.5. Theo dõi tiến độ và tạo động lực

| Mã | Yêu cầu | Tác nhân | Ưu tiên | Tiêu chí chấp nhận |
|---|---|---|---|---|
| FR-20 | Tích lũy XP khi hoàn thành bài | Người học | Cao | XP tăng sau mỗi bài hoàn thành |
| FR-21 | Theo dõi chuỗi ngày học (streak) | Người học | Trung bình | Hiển thị số ngày học liên tiếp |
| FR-22 | Lưu câu sai vào Sổ lỗi | Người học | Cao | Câu trả lời sai được lưu; xem lại và đánh dấu đã giải quyết |
| FR-23 | Xem biểu đồ radar kỹ năng | Người học | Trung bình | Hiển thị mức thành thạo theo nhóm kỹ năng |
| FR-24 | Xem bảng xếp hạng | Người học | Trung bình | Hiển thị danh sách xếp hạng người học |
| FR-25 | Làm nhiệm vụ hằng ngày | Người học | Thấp | Xem và hoàn thành nhiệm vụ |
| FR-26 | Dùng cửa hàng vật phẩm | Người học | Thấp | Xem và mua vật phẩm ảo |

### 2.6. Đồng bộ dữ liệu và cập nhật nội dung

| Mã | Yêu cầu | Tác nhân | Ưu tiên | Tiêu chí chấp nhận |
|---|---|---|---|---|
| FR-27 | Lưu giao dịch vào Room khi mất mạng | Hệ thống | Cao | Tắt ứng dụng, mở lại vẫn còn giao dịch chờ |
| FR-28 | Tự đồng bộ giao dịch khi có mạng | Hệ thống | Cao | Máy chủ xác nhận, số dư và tiến độ trùng khớp giữa máy và máy chủ |
| FR-29 | Cập nhật giáo trình qua OTA | Hệ thống | Cao | So sánh phiên bản; chỉ tải khi máy chủ có bản mới hơn |
| FR-30 | Từ chối đồng bộ theo cách cũ | Hệ thống | Trung bình | API ghi số dư hoặc tiến độ kiểu cũ trả `409 CLIENT_UPDATE_REQUIRED` |

### 2.7. Quản trị (Web Admin CMS)

| Mã | Yêu cầu | Tác nhân | Ưu tiên | Tiêu chí chấp nhận |
|---|---|---|---|---|
| FR-31 | Đăng nhập trang quản trị | Quản trị viên | Cao | Chỉ tài khoản ADMIN vào được |
| FR-32 | Xem danh sách người dùng, khóa hoặc mở khóa | Quản trị viên | Cao | Trạng thái tài khoản thay đổi và có hiệu lực |
| FR-33 | Quản lý giáo trình, bài học, câu hỏi | Quản trị viên | Cao | Thêm, sửa được nội dung; xem trước câu hỏi |
| FR-34 | Đăng giáo trình lên máy chủ | Quản trị viên | Cao | Phiên bản tăng, ứng dụng nhận bản mới qua OTA |
| FR-35 | Sinh câu hỏi bằng AI | Quản trị viên | Trung bình | Nhập chủ đề, độ khó, dạng câu hỏi; kết quả chỉnh sửa được trước khi lưu |
| FR-36 | Xem thống kê tổng quan và trạng thái hệ thống | Quản trị viên | Trung bình | Hiển thị số liệu người dùng và tình trạng dịch vụ |

**Tổng cộng:** 36 yêu cầu chức năng (Ưu tiên Cao: 21, Trung bình: 12, Thấp: 3).

---

## 3. Yêu cầu phi chức năng

### 3.1. Hiệu năng

| Mã | Yêu cầu | Cách đo hoặc kiểm tra |
|---|---|---|
| NFR-01 | Giao diện không bị treo khi gọi mạng hoặc truy vấn cơ sở dữ liệu | Dùng Coroutines; thao tác thử trong lúc đang chờ phản hồi |
| NFR-02 | Yêu cầu chạy mã chờ tối đa 10 giây, hết giờ báo `TIMEOUT` | Chạy mã vòng lặp vô hạn, kiểm tra trạng thái |
| NFR-03 | Kết quả từ dịch vụ chạy mã không vượt 1 MB | Kiểm tra giới hạn ở máy chủ |

### 3.2. Bảo mật

| Mã | Yêu cầu | Cách đo hoặc kiểm tra |
|---|---|---|
| NFR-04 | Mật khẩu băm bằng bcrypt, không lưu dạng rõ | Kiểm tra cột mật khẩu trong cơ sở dữ liệu |
| NFR-05 | API dữ liệu người dùng cần JWT; API quản trị chỉ cho vai trò ADMIN | Gọi API không token, token USER: phải bị từ chối |
| NFR-06 | Khóa Gemini và khóa JWT chỉ lưu ở máy chủ, không đưa vào APK hay kho mã | Chạy script `check-secrets.js`; tìm khóa trong APK |
| NFR-07 | Kiểm tra và giới hạn kích thước dữ liệu đầu vào ở máy chủ | Gửi dữ liệu quá lớn hoặc sai định dạng: nhận lỗi `400` |
| NFR-08 | Mã người học chạy trong sandbox bên ngoài, không chạy trên máy chủ ứng dụng | Xem luồng gọi trong dịch vụ chạy mã |

### 3.3. Độ tin cậy và dùng offline

| Mã | Yêu cầu | Cách đo hoặc kiểm tra |
|---|---|---|
| NFR-09 | Học được các phần cơ bản khi không có mạng | Bật chế độ máy bay, mở bài học đã có trên máy |
| NFR-10 | Giao dịch offline không mất khi tắt ứng dụng | Tạo giao dịch khi offline, tắt và mở lại ứng dụng |
| NFR-11 | Máy chủ là nguồn xác nhận số dư và tiến độ của tài khoản đăng nhập | So sánh dữ liệu trên máy và máy chủ sau đồng bộ |
| NFR-12 | Khi AI hoặc sandbox lỗi, trả thông báo rõ ràng, không làm ứng dụng dừng | Tắt mạng hoặc dùng khóa sai, kiểm tra thông báo |

### 3.4. Khả năng sử dụng

| Mã | Yêu cầu | Cách đo hoặc kiểm tra |
|---|---|---|
| NFR-13 | Giao diện 100% tiếng Việt, giữ nguyên thuật ngữ chuyên ngành | Rà soát các màn hình |
| NFR-14 | Hỗ trợ giao diện sáng và tối | Đổi chế độ trong Cài đặt, kiểm tra màu chữ và nền |
| NFR-15 | Mỗi bài học ngắn, thao tác chính dùng được bằng một tay | Thử trên thiết bị thật |
| NFR-16 | Thanh điều hướng dưới có icon dễ hiểu, hỗ trợ TalkBack đọc tên | Thử với TalkBack |

### 3.5. Tương thích

| Mã | Yêu cầu | Cách đo hoặc kiểm tra |
|---|---|---|
| NFR-17 | Chạy trên Android 7.0 trở lên (`minSdk = 24`), nhắm tới Android 16 (`targetSdk = 36`) | Cài thử trên thiết bị hoặc máy ảo ở các phiên bản khác nhau |
| NFR-18 | Trang quản trị chạy trên trình duyệt phổ biến và hiển thị được ở màn hình nhỏ | Thử trên Chrome, Edge |

### 3.6. Bảo trì và kiểm thử

| Mã | Yêu cầu | Cách đo hoặc kiểm tra |
|---|---|---|
| NFR-19 | Mã Android theo kiến trúc MVVM, tách View, ViewModel, Repository | Rà soát cấu trúc thư mục |
| NFR-20 | Có kiểm thử đơn vị cho Android và máy chủ | Chạy `gradlew :app:testDebugUnitTest` và `npm --prefix server test` |
| NFR-21 | Cơ sở dữ liệu thay đổi qua Migration có phiên bản | Chạy `npm run migrate` trên cơ sở dữ liệu mới |

**Tổng cộng:** 21 yêu cầu phi chức năng.

---

## 4. Ma trận truy vết: yêu cầu và sản phẩm

| Nhóm yêu cầu | Màn hình hoặc thành phần liên quan |
|---|---|
| Tài khoản (FR-01 đến FR-05) | Màn hình Đăng nhập, Cài đặt; `authRoutes.js` |
| Học tập (FR-06 đến FR-11) | Trang Học, Bài học, Cẩm nang, Boss battle; `curriculumRoutes.js` |
| Chạy mã (FR-12 đến FR-15) | Terminal (Playground); `compilerService.js` |
| AI (FR-16 đến FR-19) | Bài học, AI Tutor; `aiRoutes.js` |
| Tiến độ (FR-20 đến FR-26) | Sổ lỗi, Xếp hạng, Nhiệm vụ, Cửa hàng; `progressService.js` |
| Đồng bộ và OTA (FR-27 đến FR-30) | Room, hàng đợi giao dịch; `progressRoutes.js` |
| Quản trị (FR-31 đến FR-36) | Web Admin; `adminRoutes.js` |

---

## 5. Việc cần bạn kiểm tra trước khi nộp

- **Mức ưu tiên (Cao/Trung bình/Thấp):** do tôi đề xuất. Bạn có thể đổi theo kế hoạch của mình.
- **FR-20 đến FR-26:** XP, streak, radar, nhiệm vụ, cửa hàng lấy từ README. Quy tắc tính điểm cụ thể chưa ghi vì chưa kiểm chứng.
- **FR-36 và NFR-18:** thống kê và giao diện trình duyệt dựa trên tên route và tài liệu kiểm thử, chưa mở trang quản trị để đối chiếu.
- **NFR-17:** `minSdk = 24` và `targetSdk = 36` lấy trực tiếp từ `app/build.gradle.kts`.
- **Tiêu chí chấp nhận:** là mục tiêu kiểm thử. Kết quả đo thật sẽ điền ở giai đoạn kiểm thử tuần 4.
