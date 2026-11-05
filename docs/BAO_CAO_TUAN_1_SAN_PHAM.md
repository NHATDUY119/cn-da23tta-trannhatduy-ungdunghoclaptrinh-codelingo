# SẢN PHẨM TUẦN 1 – CHI TIẾT

Tài liệu gồm 4 sản phẩm dự kiến của tuần 1:
1. Bảng tổng hợp ưu điểm, hạn chế và các chức năng có thể tham khảo
2. Bộ nội dung kiến thức dự kiến sử dụng trong ứng dụng
3. Tài liệu đặc tả yêu cầu hệ thống
4. Bộ sơ đồ use case và sơ đồ hoạt động của hệ thống

> Ghi chú: Mục 1 dựa trên hiểu biết chung về các ứng dụng. Bạn cần dùng thử lại từng ứng dụng và sửa số liệu cho đúng với những gì bạn quan sát được trước khi nộp. Mục 2, 3, 4 bám theo mã nguồn CodeLingo hiện có.

---

# 1. BẢNG TỔNG HỢP ƯU ĐIỂM, HẠN CHẾ VÀ CHỨC NĂNG CÓ THỂ THAM KHẢO

## 1.1. Phạm vi và tiêu chí khảo sát

- Khảo sát 5 ứng dụng/nền tảng: Duolingo, SoloLearn, Mimo, Programiz, W3Schools.
- Tiêu chí đánh giá:
  - Nội dung: có dạy Python/C, mức độ phù hợp người mới.
  - Thực hành: có chạy mã trực tiếp trên điện thoại hay không.
  - Hỗ trợ lỗi: có giải thích lỗi hay trợ lý AI hay không.
  - Động lực: XP, streak, bảng xếp hạng, nhiệm vụ.
  - Học offline: có dùng được khi mất mạng hay không.
  - Chi phí: mức tính năng miễn phí.

## 1.2. Bảng tổng hợp ưu điểm và hạn chế

| Ứng dụng | Ưu điểm | Hạn chế | Chức năng có thể tham khảo |
|---|---|---|---|
| **Duolingo** (học ngôn ngữ) | - Gamification mạnh: streak, XP, bảng xếp hạng, nhiệm vụ ngày<br>- Bài học ngắn, giao diện rõ ràng | - Không dạy lập trình<br>- Mô hình học lặp lại không phù hợp bài toán code | - Streak, XP, nhiệm vụ hằng ngày<br>- Bảng xếp hạng<br>- Bài học ngắn theo chặng |
| **SoloLearn** | - Nhiều khóa lập trình, có Python và C<br>- Có trình chạy mã (Code Playground)<br>- Có cộng đồng | - Một số tính năng nằm ở gói trả phí<br>- Phần hỗ trợ AI nằm ở gói trả phí<br>- Phụ thuộc kết nối mạng | - Bài học dạng thẻ ngắn<br>- Playground chạy mã |
| **Mimo** | - Lộ trình rõ ràng theo khóa<br>- Bài học tương tác ngắn<br>- Có nhắc học hằng ngày | - Nội dung miễn phí giới hạn<br>- Chủ yếu tập trung web và Python | - Cấu trúc lộ trình theo chương<br>- Nhắc học đều |
| **Programiz** | - Cẩm nang lý thuyết rõ ràng, có ví dụ<br>- Có trình chạy mã trực tuyến | - Ít yếu tố tạo động lực<br>- Ít theo dõi tiến độ cá nhân | - Cẩm nang lý thuyết<br>- Ví dụ kèm kết quả chạy |
| **W3Schools** | - Nội dung tham khảo đầy đủ, dễ tra cứu<br>- Có "Try it Yourself" | - Chủ yếu là tài liệu đọc, ít bài tập có chấm điểm<br>- Không có cơ chế giữ động lực | - Ví dụ ngắn kèm nút chạy thử |

## 1.3. Nhận xét và khoảng trống tìm được

- Ứng dụng có gamification tốt (Duolingo) thì không dạy lập trình.
- Ứng dụng dạy lập trình (SoloLearn, Mimo) có tính năng nổi bật nằm ở gói trả phí.
- Nguồn tham khảo (Programiz, W3Schools) tốt về lý thuyết nhưng thiếu theo dõi tiến độ và động lực.
- Ít ứng dụng gom đủ trên cùng một ứng dụng di động: bài học, chạy mã thật, giải thích lỗi bằng AI tiếng Việt, và sổ lưu bài làm sai.

## 1.4. Chức năng được chọn tham khảo cho CodeLingo

| Nhóm | Chức năng đề xuất | Nguồn tham khảo |
|---|---|---|
| Học tập | Bài học theo chương, mỗi bài có thời lượng ước tính | Mimo, Duolingo |
| Thực hành | Terminal chạy mã Python/C ngay trong ứng dụng | SoloLearn, Programiz |
| Hỗ trợ | AI Tutor giải thích câu hỏi và mã nguồn bằng tiếng Việt | Điểm khác biệt của đề tài |
| Củng cố | Sổ lỗi lưu bài làm sai để xem lại | Điểm khác biệt của đề tài |
| Động lực | XP, streak, bảng xếp hạng, nhiệm vụ, cửa hàng | Duolingo |
| Tra cứu | Cẩm nang lý thuyết | Programiz, W3Schools |
| Thử thách | Boss battle cuối chặng | Điểm khác biệt của đề tài |
| Quản trị | Web Admin CMS để quản lý nội dung | Điểm khác biệt của đề tài |

## 1.5. Chức năng không đưa vào phạm vi

- Kéo thả khối lệnh.
- Thuật toán lặp lại ngắt quãng (Spaced Repetition).
- Cộng đồng thảo luận, chat giữa người học.
- Khóa học ngoài Python và C.

---

# 2. BỘ NỘI DUNG KIẾN THỨC DỰ KIẾN SỬ DỤNG TRONG ỨNG DỤNG

## 2.1. Nguyên tắc biên soạn

- Chỉ dạy kiến thức cơ bản, mỗi bài ngắn (vài phút).
- Mỗi bài gồm: mục tiêu, phần lý thuyết ngắn, ví dụ mã, bộ câu hỏi luyện tập.
- Câu hỏi có đáp án đúng và phần giải thích, để dùng cho AI Tutor và Sổ lỗi.
- Nội dung tiếng Việt, giữ nguyên thuật ngữ chuyên ngành.
- Dữ liệu lưu thành tệp JSON theo từng ngôn ngữ, đồng bộ lên máy chủ và đưa về ứng dụng qua OTA.

## 2.2. Cấu trúc dữ liệu một bài học

| Cấp | Thành phần | Trường dữ liệu |
|---|---|---|
| Ngôn ngữ | Python, C | `version`, `language`, `updatedAt` |
| Chương | Nhóm bài học | `chapters` |
| Bài học | Một đơn vị học | `id`, `title`, `description`, `estimatedMinutes` |
| Câu hỏi | Bài luyện tập | `id`, `questionText`, `codeSnippet`, `options`, `correctAnswerIdx`, `explanation` |

## 2.3. Nội dung hiện có trong giáo trình mẫu

Theo hai tệp dữ liệu của dự án:

**Python (8 bài, 66 câu hỏi)**

| Chương | Bài học |
|---|---|
| Chương 1: Biến số và Nhập xuất | 1.1 Hello World; 1.2 Biến số; 1.3 Ép kiểu (Type Casting) |
| Chương 2: Điều khiển luồng | 2.1 If-Else; 2.2 Phép toán so sánh logic |
| Chương 3: Vòng lặp | 3.1 Vòng lặp for; 3.2 Vòng lặp while |

**C (6 bài, 56 câu hỏi)**

| Chương | Bài học |
|---|---|
| Chương 1: Cú pháp và khai báo C | 1.1 Hello World; 1.2 Định dạng và kiểu số nguyên |
| Chương 2: Điều khiển luồng trong C | 2.1 Rẽ nhánh if-else; 2.2 Vòng lặp for và while |
| Chương 3: Mảng và Con trỏ | 3.1 Mảng một chiều; 3.2 Cơ bản về con trỏ |

> Lưu ý: file Python hiện có một bài tên "Bài 4: Bài học mới". Đây là bài tạm, nên đổi tên và nội dung hoặc bỏ đi trước khi nộp.

## 2.4. Danh mục kiến thức dự kiến mở rộng

| Nhóm kiến thức | Python | C |
|---|---|---|
| Cú pháp cơ bản | `print`, chú thích, thụt lề | `main`, `printf`, `#include`, dấu `;` |
| Biến và kiểu dữ liệu | int, float, str, bool | int, float, double, char |
| Nhập xuất | `input`, `print`, f-string | `scanf`, `printf`, định dạng `%d %f %s` |
| Toán tử | số học, so sánh, logic | số học, so sánh, logic, tăng giảm |
| Rẽ nhánh | `if / elif / else` | `if / else if / else`, `switch` |
| Vòng lặp | `for`, `while`, `range`, `break`, `continue` | `for`, `while`, `do-while` |
| Hàm | `def`, tham số, giá trị trả về | khai báo hàm, tham số, `return` |
| Cấu trúc dữ liệu | list, tuple, dict | mảng một chiều, chuỗi ký tự |
| Con trỏ | – | địa chỉ, toán tử `&` và `*`, con trỏ và mảng |

Các phần Hàm, danh sách, chuỗi mới nằm trong kế hoạch biên soạn, chưa có đủ trong giáo trình mẫu.

## 2.5. Dạng bài tập và mục tiêu học

| Dạng | Mô tả | Hiện trạng |
|---|---|---|
| Trắc nghiệm | 4 lựa chọn, có đáp án đúng và giải thích | Có trong giáo trình mẫu |
| Điền khuyết | Điền phần còn thiếu trong mã | Có trong luồng sinh câu hỏi |
| Viết và chạy mã | Nhập mã, chạy ở Terminal, so sánh test case | Có trong Terminal và luồng sinh câu hỏi |
| Boss battle | Thử thách tổng hợp cuối chặng | Có trong ứng dụng |

## 2.6. Quy trình biên soạn nội dung

1. Chọn chủ đề theo chương, viết mục tiêu bài học.
2. Viết lý thuyết ngắn và ví dụ mã đã chạy thử.
3. Soạn 8 đến 10 câu hỏi cho mỗi bài, kèm giải thích.
4. Quản trị viên nhập hoặc sinh câu hỏi bằng AI, rồi kiểm tra tay.
5. Xuất tệp JSON, đẩy lên máy chủ, ứng dụng nhận bản mới qua OTA.

---

# 3. TÀI LIỆU ĐẶC TẢ YÊU CẦU HỆ THỐNG

## 3.1. Giới thiệu

### 3.1.1. Mục đích
Mô tả yêu cầu chức năng và phi chức năng của ứng dụng CodeLingo để làm cơ sở thiết kế, lập trình và kiểm thử.

### 3.1.2. Phạm vi sản phẩm
- Ứng dụng Android học Python và C ở mức cơ bản.
- Máy chủ REST API và cơ sở dữ liệu.
- Web Admin CMS dành cho quản trị viên.

### 3.1.3. Định nghĩa và viết tắt

| Thuật ngữ | Ý nghĩa |
|---|---|
| XP | Điểm kinh nghiệm |
| Streak | Chuỗi ngày học liên tiếp |
| OTA | Cập nhật nội dung giáo trình qua mạng, không cần cài lại ứng dụng |
| JWT | Token xác thực |
| Sổ lỗi | Danh sách câu làm sai |
| AI Tutor | Trợ lý AI giải thích kiến thức |

## 3.2. Mô tả tổng quan

### 3.2.1. Người dùng

| Tác nhân | Mô tả |
|---|---|
| Khách | Dùng ứng dụng không đăng nhập, dữ liệu chỉ lưu trên máy, không ghi tiến độ lên máy chủ |
| Người học | Đã đăng nhập, tiến độ được xác nhận bởi máy chủ và đồng bộ |
| Quản trị viên (ADMIN) | Quản lý người dùng, giáo trình, câu hỏi |
| Dịch vụ AI (hệ thống ngoài) | Gemini API, tạo giải thích và sinh câu hỏi |
| Dịch vụ thực thi mã (hệ thống ngoài) | Sandbox biên dịch và chạy Python/C |

### 3.2.2. Môi trường vận hành
- Android (ứng dụng Kotlin/Jetpack Compose).
- Máy chủ Node.js/Express, PostgreSQL.
- Trang quản trị chạy trên trình duyệt.

### 3.2.3. Ràng buộc
- Khóa Gemini chỉ đặt trên máy chủ, không đặt trong APK.
- Chạy mã cần kết nối mạng đến dịch vụ sandbox.
- Giới hạn mã tối đa 50.000 ký tự và dữ liệu nhập 10.000 ký tự.
- Phạm vi chỉ gồm Python và C.

## 3.3. Yêu cầu chức năng

### 3.3.1. Nhóm tài khoản

| Mã | Yêu cầu | Tác nhân |
|---|---|---|
| FR-01 | Đăng ký tài khoản | Người học |
| FR-02 | Đăng nhập, nhận JWT | Người học |
| FR-03 | Xem thông tin tài khoản hiện tại | Người học |
| FR-04 | Dùng ứng dụng ở chế độ khách | Khách |
| FR-05 | Chọn địa chỉ máy chủ trong Cài đặt | Mọi người dùng |

### 3.3.2. Nhóm học tập

| Mã | Yêu cầu | Tác nhân |
|---|---|---|
| FR-06 | Chọn ngôn ngữ học (Python hoặc C) | Người học, Khách |
| FR-07 | Xem lộ trình theo chương và bài, bài chưa đủ điều kiện bị khóa | Người học, Khách |
| FR-08 | Học bài và làm câu hỏi, hệ thống báo đúng hoặc sai | Người học, Khách |
| FR-09 | Xem giải thích đáp án sau khi trả lời | Người học, Khách |
| FR-10 | Tra cứu Cẩm nang lý thuyết | Người học, Khách |
| FR-11 | Làm Boss battle cuối chặng | Người học, Khách |

### 3.3.3. Nhóm thực hành và AI

| Mã | Yêu cầu | Tác nhân |
|---|---|---|
| FR-12 | Nhập mã Python/C và chạy ở Terminal | Người học, Khách |
| FR-13 | Hiển thị kết quả chạy: đầu ra, lỗi, mã thoát, thời gian | Người học, Khách |
| FR-14 | Báo trạng thái rõ: hoàn thành, lỗi biên dịch, lỗi chạy, quá thời gian, dịch vụ không khả dụng | Hệ thống |
| FR-15 | Hỏi AI Tutor về câu hỏi hoặc đoạn mã, được giải thích tiếng Việt kèm ví dụ | Người học |
| FR-16 | Hỏi thêm (follow-up) trong cùng ngữ cảnh | Người học |

### 3.3.4. Nhóm theo dõi tiến độ và động lực

| Mã | Yêu cầu | Tác nhân |
|---|---|---|
| FR-17 | Tích lũy XP khi hoàn thành bài | Người học |
| FR-18 | Theo dõi chuỗi ngày học (streak) | Người học |
| FR-19 | Lưu câu trả lời sai vào Sổ lỗi, xem lại và đánh dấu đã giải quyết | Người học |
| FR-20 | Xem biểu đồ radar kỹ năng | Người học |
| FR-21 | Xem bảng xếp hạng | Người học |
| FR-22 | Xem và hoàn thành nhiệm vụ hằng ngày | Người học |
| FR-23 | Dùng cửa hàng với vật phẩm ảo | Người học |

### 3.3.5. Nhóm đồng bộ và cập nhật

| Mã | Yêu cầu | Tác nhân |
|---|---|---|
| FR-24 | Khi mất mạng, giao dịch của tài khoản đăng nhập được xếp hàng trong Room | Hệ thống |
| FR-25 | Tự đồng bộ giao dịch lên máy chủ khi có mạng, máy chủ xác nhận kết quả | Hệ thống |
| FR-26 | Kiểm tra phiên bản giáo trình và tải bản mới qua OTA | Hệ thống |

### 3.3.6. Nhóm quản trị (Web Admin)

| Mã | Yêu cầu | Tác nhân |
|---|---|---|
| FR-27 | Đăng nhập trang quản trị bằng tài khoản ADMIN | Quản trị viên |
| FR-28 | Xem danh sách người dùng, khóa hoặc mở khóa tài khoản | Quản trị viên |
| FR-29 | Quản lý giáo trình, bài học, câu hỏi, xem trước câu hỏi | Quản trị viên |
| FR-30 | Đăng giáo trình mới lên máy chủ để ứng dụng nhận qua OTA | Quản trị viên |
| FR-31 | Sinh câu hỏi bằng AI từ chủ đề, độ khó, dạng câu hỏi | Quản trị viên |
| FR-32 | Xem thống kê tổng quan và trạng thái hệ thống | Quản trị viên |

## 3.4. Yêu cầu phi chức năng

| Mã | Nhóm | Yêu cầu |
|---|---|---|
| NFR-01 | Hiệu năng | Màn hình chính và chuyển bài phản hồi mượt, không treo giao diện khi gọi mạng (dùng Coroutines) |
| NFR-02 | Hiệu năng | Yêu cầu chạy mã có thời gian chờ tối đa 10 giây, hết thời gian báo `TIMEOUT` |
| NFR-03 | Bảo mật | Mật khẩu được băm bằng bcrypt, không lưu dạng rõ |
| NFR-04 | Bảo mật | Mọi API ghi dữ liệu người dùng cần JWT; API quản trị chỉ cho vai trò ADMIN |
| NFR-05 | Bảo mật | Không đặt khóa Gemini, khóa JWT trong APK hoặc mã nguồn công khai |
| NFR-06 | Bảo mật | Kiểm tra và giới hạn kích thước dữ liệu đầu vào ở máy chủ |
| NFR-07 | Tin cậy | Dùng được các phần học cơ bản khi không có mạng |
| NFR-08 | Tin cậy | Giao dịch offline không mất khi tắt ứng dụng (lưu trong Room) |
| NFR-09 | Tin cậy | Dịch vụ AI hoặc sandbox lỗi thì trả thông báo rõ ràng, ứng dụng không dừng |
| NFR-10 | Khả dụng | Giao diện tiếng Việt, hỗ trợ chế độ sáng và tối |
| NFR-11 | Khả dụng | Mỗi bài học ngắn, thao tác chính dùng được bằng một tay |
| NFR-12 | Tương thích | Chạy trên các phiên bản Android phổ biến (cấu hình trong `build.gradle`) |
| NFR-13 | Bảo trì | Mã tuân theo MVVM, tách View, ViewModel, Repository |
| NFR-14 | Kiểm thử | Có kiểm thử đơn vị cho Android và máy chủ |

## 3.5. Đặc tả một số use case tiêu biểu

### UC-01: Làm bài học

| Mục | Nội dung |
|---|---|
| Tác nhân | Người học, Khách |
| Điều kiện trước | Đã chọn ngôn ngữ; bài học đã mở |
| Luồng chính | 1. Chọn bài trên lộ trình<br>2. Hệ thống hiển thị câu hỏi<br>3. Người học chọn đáp án<br>4. Hệ thống báo đúng hoặc sai kèm giải thích<br>5. Hết câu thì hiển thị kết quả, cộng XP |
| Luồng thay thế | Trả lời sai: câu hỏi được lưu vào Sổ lỗi |
| Điều kiện sau | Tiến độ được cập nhật; với tài khoản đăng nhập, giao dịch được gửi hoặc xếp hàng |

### UC-02: Chạy mã ở Terminal

| Mục | Nội dung |
|---|---|
| Tác nhân | Người học, Khách, Dịch vụ thực thi mã |
| Điều kiện trước | Có kết nối mạng |
| Luồng chính | 1. Chọn Python hoặc C<br>2. Nhập mã và dữ liệu nhập (nếu có)<br>3. Nhấn chạy<br>4. Máy chủ kiểm tra rồi gửi đến sandbox<br>5. Hiển thị kết quả |
| Luồng thay thế | Mã không hợp lệ: báo lỗi đầu vào. Quá giờ hoặc dịch vụ lỗi: báo trạng thái tương ứng |
| Điều kiện sau | Kết quả hiển thị trên màn hình |

### UC-03: Hỏi AI Tutor

| Mục | Nội dung |
|---|---|
| Tác nhân | Người học, Dịch vụ AI |
| Điều kiện trước | Có kết nối mạng; máy chủ đã cấu hình khóa Gemini |
| Luồng chính | 1. Người học mở giải thích ở một câu hỏi<br>2. Ứng dụng gửi câu hỏi, đáp án, mã liên quan đến máy chủ<br>3. Máy chủ tạo prompt và gọi Gemini<br>4. Hiển thị câu trả lời dạng Markdown |
| Luồng thay thế | Chưa cấu hình AI: máy chủ trả mã `503` và thông báo rõ. Model lỗi: thử model dự phòng |
| Điều kiện sau | Người học có thể hỏi thêm |

### UC-04: Quản trị giáo trình

| Mục | Nội dung |
|---|---|
| Tác nhân | Quản trị viên |
| Điều kiện trước | Đăng nhập bằng tài khoản ADMIN |
| Luồng chính | 1. Mở Giáo trình<br>2. Thêm hoặc sửa bài học, câu hỏi<br>3. Xem trước câu hỏi<br>4. Lưu và đăng lên máy chủ |
| Điều kiện sau | Phiên bản giáo trình tăng, ứng dụng nhận bản mới qua OTA |

---

# 4. BỘ SƠ ĐỒ USE CASE VÀ SƠ ĐỒ HOẠT ĐỘNG

Các sơ đồ viết bằng Mermaid, có thể xem trực tiếp trong trình xem Markdown hoặc xuất ảnh để chèn vào báo cáo.

## 4.1. Sơ đồ use case tổng quát

```mermaid
flowchart LR
    KH(["Khách"])
    NH(["Người học"])
    AD(["Quản trị viên"])
    AI(["Dịch vụ AI"])
    SB(["Dịch vụ chạy mã"])

    subgraph APP["Ứng dụng Android CodeLingo"]
        UC1("Chọn ngôn ngữ")
        UC2("Học bài và làm câu hỏi")
        UC3("Tra cứu Cẩm nang")
        UC4("Chạy mã ở Terminal")
        UC5("Làm Boss battle")
        UC6("Hỏi AI Tutor")
        UC7("Xem Sổ lỗi")
        UC8("Xem XP, streak, radar")
        UC9("Xem bảng xếp hạng")
        UC10("Làm nhiệm vụ, dùng cửa hàng")
        UC11("Đăng ký, đăng nhập")
        UC12("Đồng bộ dữ liệu")
    end

    subgraph WEB["Web Admin CMS"]
        UC13("Quản lý người dùng")
        UC14("Quản lý giáo trình và câu hỏi")
        UC15("Sinh câu hỏi bằng AI")
        UC16("Xem thống kê hệ thống")
    end

    KH --- UC1
    KH --- UC2
    KH --- UC3
    KH --- UC4
    KH --- UC5
    NH --- UC1
    NH --- UC2
    NH --- UC3
    NH --- UC4
    NH --- UC5
    NH --- UC6
    NH --- UC7
    NH --- UC8
    NH --- UC9
    NH --- UC10
    NH --- UC11
    NH --- UC12
    AD --- UC13
    AD --- UC14
    AD --- UC15
    AD --- UC16
    UC4 --- SB
    UC6 --- AI
    UC15 --- AI
```

## 4.2. Sơ đồ use case theo nhóm

### 4.2.1. Nhóm tài khoản và đồng bộ

```mermaid
flowchart LR
    NH(["Người học"])
    UCa("Đăng ký")
    UCb("Đăng nhập")
    UCc("Dùng chế độ khách")
    UCd("Đồng bộ giao dịch")
    UCe("Xếp hàng khi mất mạng")
    NH --- UCa
    NH --- UCb
    NH --- UCc
    UCb -. include .-> UCd
    UCd -. extend .-> UCe
```

### 4.2.2. Nhóm quản trị

```mermaid
flowchart LR
    AD(["Quản trị viên"])
    U1("Đăng nhập quản trị")
    U2("Khóa hoặc mở khóa người dùng")
    U3("Chỉnh sửa giáo trình")
    U4("Xem trước câu hỏi")
    U5("Đăng giáo trình lên máy chủ")
    U6("Sinh câu hỏi bằng AI")
    AD --- U1
    AD --- U2
    AD --- U3
    U3 -. include .-> U4
    U3 -. include .-> U5
    AD --- U6
```

## 4.3. Sơ đồ hoạt động

### 4.3.1. Học bài và làm câu hỏi

```mermaid
flowchart TD
    A([Bắt đầu]) --> B["Chọn bài trên lộ trình"]
    B --> C{"Bài đã mở?"}
    C -- Chưa --> C1["Hiển thị bài bị khóa"] --> Z([Kết thúc])
    C -- Rồi --> D["Hiển thị câu hỏi"]
    D --> E["Người học chọn đáp án"]
    E --> F{"Đáp án đúng?"}
    F -- Đúng --> G["Báo đúng, hiển thị giải thích"]
    F -- Sai --> H["Báo sai, lưu vào Sổ lỗi"]
    H --> G
    G --> I{"Còn câu hỏi?"}
    I -- Còn --> D
    I -- Hết --> J["Tính kết quả, cộng XP, cập nhật streak"]
    J --> K{"Đã đăng nhập?"}
    K -- Chưa --> L["Lưu cục bộ trên máy"]
    K -- Rồi --> M["Tạo giao dịch trong Room"]
    M --> N["Gửi lên máy chủ nếu có mạng"]
    L --> Z
    N --> Z
```

### 4.3.2. Chạy mã ở Terminal

```mermaid
flowchart TD
    A([Bắt đầu]) --> B["Chọn ngôn ngữ Python hoặc C"]
    B --> C["Nhập mã và dữ liệu nhập"]
    C --> D["Nhấn chạy"]
    D --> E["Ứng dụng gửi yêu cầu đến máy chủ"]
    E --> F{"Dữ liệu hợp lệ?"}
    F -- Không --> F1["Trả lỗi đầu vào"] --> Z
    F -- Có --> G["Máy chủ gọi dịch vụ sandbox, chờ tối đa 10 giây"]
    G --> H{"Có kết quả?"}
    H -- Quá giờ --> H1["Trạng thái TIMEOUT"] --> Z
    H -- Lỗi dịch vụ --> H2["Trạng thái UNAVAILABLE"] --> Z
    H -- Có --> I{"Mã thoát bằng 0?"}
    I -- Có --> I1["COMPLETED, hiển thị đầu ra"]
    I -- Không --> I2{"Có lỗi biên dịch?"}
    I2 -- Có --> I3["COMPILE_ERROR"]
    I2 -- Không --> I4["RUNTIME_ERROR"]
    I1 --> Z([Kết thúc])
    I3 --> Z
    I4 --> Z
```

### 4.3.3. Hỏi AI Tutor

```mermaid
flowchart TD
    A([Bắt đầu]) --> B["Mở giải thích ở một câu hỏi"]
    B --> C["Ứng dụng gửi câu hỏi, đáp án, mã liên quan"]
    C --> D{"Máy chủ có khóa Gemini?"}
    D -- Không --> D1["Trả 503, thông báo chưa cấu hình AI"] --> Z
    D -- Có --> E["Tạo prompt gia sư tiếng Việt"]
    E --> F["Gọi Gemini, thử model dự phòng nếu lỗi"]
    F --> G{"Có phản hồi?"}
    G -- Không --> G1["Thông báo lỗi tạm thời"] --> Z
    G -- Có --> H["Hiển thị câu trả lời Markdown"]
    H --> I{"Hỏi thêm?"}
    I -- Có --> C
    I -- Không --> Z([Kết thúc])
```

### 4.3.4. Đăng nhập và đồng bộ

```mermaid
flowchart TD
    A([Bắt đầu]) --> B["Nhập tài khoản, mật khẩu"]
    B --> C["Gửi yêu cầu đăng nhập"]
    C --> D{"Thông tin đúng?"}
    D -- Sai --> D1["Báo lỗi đăng nhập"] --> B
    D -- Đúng --> E["Máy chủ trả JWT"]
    E --> F["Lưu token trên thiết bị"]
    F --> G{"Còn giao dịch chờ?"}
    G -- Có --> H["Gửi giao dịch lên máy chủ"]
    H --> I["Máy chủ xác nhận, cập nhật dữ liệu"]
    G -- Không --> J["Tải tiến độ về máy"]
    I --> J
    J --> Z([Kết thúc])
```

### 4.3.5. Quản trị đăng giáo trình

```mermaid
flowchart TD
    A([Bắt đầu]) --> B["Đăng nhập trang quản trị"]
    B --> C{"Là ADMIN?"}
    C -- Không --> C1["Từ chối truy cập"] --> Z
    C -- Có --> D["Mở Giáo trình"]
    D --> E{"Cách tạo câu hỏi"}
    E -- Thủ công --> F["Nhập câu hỏi, đáp án, giải thích"]
    E -- Dùng AI --> G["Nhập chủ đề, độ khó, dạng câu hỏi"]
    G --> H["AI sinh câu hỏi"] --> I["Quản trị viên kiểm tra, chỉnh sửa"]
    F --> J["Xem trước câu hỏi"]
    I --> J
    J --> K["Lưu và đăng giáo trình"]
    K --> L["Máy chủ tăng phiên bản"]
    L --> M["Ứng dụng nhận bản mới qua OTA"]
    M --> Z([Kết thúc])
```

### 4.3.6. Cập nhật giáo trình qua OTA

```mermaid
flowchart TD
    A([Bắt đầu]) --> B["Ứng dụng hỏi phiên bản giáo trình trên máy chủ"]
    B --> C{"Phiên bản máy chủ mới hơn?"}
    C -- Không --> Z([Kết thúc])
    C -- Có --> D["Tải giáo trình"]
    D --> E["Ghi vào Room"]
    E --> F["Cập nhật giao diện lộ trình"]
    F --> Z
```

## 4.4. Sơ đồ ERD sơ bộ (để dùng cho tuần 2)

Tên bảng lấy từ [schema.sql](../server/database/schema.sql) hiện có: `users`, `courses`, `chapters`, `lessons`, `questions`, `user_lesson_progress`, `user_mistakes`, `code_submissions`, `daily_quests`, `user_daily_quests`, `shop_items`, `user_transactions`, `user_weekly_stats`. Bản ERD chi tiết sẽ làm ở tuần 2.

---

# 5. VIỆC CẦN BẠN KIỂM TRA TRƯỚC KHI NỘP

- **Bảng khảo sát (mục 1):** tôi viết từ hiểu biết chung về các ứng dụng. Hãy dùng thử và chỉnh lại, nhất là phần "trả phí".
- **Giáo trình (mục 2):** Python 8 bài/66 câu, C 6 bài/56 câu là số thực từ hai tệp JSON. Bài "Bài 4: Bài học mới" cần đổi hoặc bỏ.
- **Danh mục kiến thức mở rộng (mục 2.4):** phần Hàm, danh sách, chuỗi chưa có đủ trong giáo trình, nên ghi rõ là "dự kiến".
- **Yêu cầu phi chức năng (mục 3.4):** NFR-12 (phiên bản Android tối thiểu) cần bạn điền theo `build.gradle`. NFR-10 (chế độ sáng/tối) lấy từ tài liệu kiểm thử giao diện.
- **FR-17 đến FR-23:** XP, streak, nhiệm vụ, cửa hàng lấy từ README. Quy tắc tính điểm cụ thể chưa được tôi xác minh, nên chưa ghi vào báo cáo.
