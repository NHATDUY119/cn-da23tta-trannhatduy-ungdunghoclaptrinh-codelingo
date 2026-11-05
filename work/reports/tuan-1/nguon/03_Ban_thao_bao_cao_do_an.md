TRƯỜNG KỸ THUẬT VÀ CÔNG NGHỆ

KHOA CÔNG NGHỆ THÔNG TIN



ISO 9001:2015



CHUYÊN NGÀNH



XÂY DỰNG ỨNG DỤNG HỌC LẬP TRÌNH TRÊN HỆ ĐIỀU HÀNH ANDROID TÍCH HỢP TRỢ LÝ AI



Sinh viên: Trần Nhật Duy

Lớp: DA23TTA

MSSV: 110123008

GVHD: ThS. Nguyễn Hoàng Duy Thiện





VĨNH LONG, NĂM 2026


---

TRƯỜNG KỸ THUẬT VÀ CÔNG NGHỆ

KHOA CÔNG NGHỆ THÔNG TIN



ISO 9001:2015



CHUYÊN NGÀNH



XÂY DỰNG ỨNG DỤNG HỌC LẬP TRÌNH TRÊN HỆ ĐIỀU HÀNH ANDROID TÍCH HỢP TRỢ LÝ AI



Sinh viên: Trần Nhật Duy

Lớp: DA23TTA

MSSV: 110123008

GVHD: ThS. Nguyễn Hoàng Duy Thiện





VĨNH LONG, NĂM 2026


---

## LỜI CAM ĐOAN

Tôi tên Trần Nhật Duy, MSSV 110123008, sinh viên lớp DA23TTA. Tôi cam đoan nội dung báo cáo đề tài “Xây dựng ứng dụng học lập trình trên hệ điều hành Android tích hợp trợ lý AI” được trình bày trung thực trong phạm vi công việc đã thực hiện.

Các tài liệu tham khảo được ghi nguồn. Những nội dung chưa triển khai hoặc chưa kiểm chứng được trình bày là kế hoạch và yêu cầu, không được xem là kết quả hoàn thành.

Tôi chịu trách nhiệm về tính chính xác của nội dung báo cáo và việc sử dụng tài liệu tham khảo theo quy định của nhà trường.

Vĩnh Long, ngày ...... tháng ...... năm 2026

Sinh viên thực hiện





Trần Nhật Duy


---

## LỜI CẢM ƠN

Tôi xin cảm ơn quý thầy cô Khoa Công nghệ thông tin, Trường Kỹ thuật và Công nghệ đã giảng dạy các kiến thức nền tảng để tôi thực hiện đồ án chuyên ngành.

Tôi xin cảm ơn ThS. Nguyễn Hoàng Duy Thiện, giảng viên hướng dẫn đề tài. Tôi mong nhận được ý kiến góp ý của thầy và quý thầy cô để hoàn thiện nội dung báo cáo và ứng dụng CodeLingo.

Sinh viên thực hiện

Trần Nhật Duy


---

## NHẬN XÉT CỦA GIẢNG VIÊN HƯỚNG DẪN

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

Giảng viên hướng dẫn

(Ký và ghi rõ họ tên)


---

## NHẬN XÉT CỦA GIẢNG VIÊN CHẤM ĐỒ ÁN

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

........................................................................................................

Giảng viên chấm

(Ký và ghi rõ họ tên)


---

## MỤC LỤC


---

## DANH MỤC CHỮ VIẾT TẮT

| Thuật ngữ | Tên đầy đủ | Ý nghĩa trong đề tài |
| --- | --- | --- |
| AI | Artificial Intelligence | Trí tuệ nhân tạo hỗ trợ giải thích bài học và lỗi lập trình. |
| API | Application Programming Interface | Giao diện trao đổi dữ liệu giữa ứng dụng và backend. |
| APK | Android Package | Gói cài đặt ứng dụng Android. |
| CMS | Content Management System | Trang quản trị học liệu. |
| ERD | Entity Relationship Diagram | Sơ đồ mô tả thực thể và quan hệ dữ liệu. |
| JSON | JavaScript Object Notation | Định dạng dữ liệu giáo trình và REST API. |
| JWT | JSON Web Token | Token xác thực và phân quyền. |
| MVVM | Model View ViewModel | Mô hình tổ chức UI, trạng thái và dữ liệu. |
| OTA | Over The Air | Cập nhật giáo trình từ xa. |
| REST | Representational State Transfer | Kiểu thiết kế API qua HTTP. |
| UI | User Interface | Giao diện người dùng. |
| UML | Unified Modeling Language | Ngôn ngữ mô hình hóa hệ thống. |
| XP | Experience Points | Điểm kinh nghiệm trong ứng dụng. |


---

## DANH MỤC BẢNG BIỂU

| Bảng | Tên bảng | Vị trí |
| --- | --- | --- |
| 1.1 | Mục tiêu và đầu ra của đề tài | Mục 1.2 |
| 1.2 | Kế hoạch theo các đợt báo cáo | Mục 1.6 |
| 2.1 | Đối chiếu kiến thức Python và C | Mục 2.1 |
| 2.2 | Vai trò các công nghệ trong hệ thống | Mục 2.3 |
| 2.3 | Các cơ chế Gamification | Mục 2.5 |

## DANH MỤC HÌNH ẢNH

| Hình | Tên hình | Vị trí |
| --- | --- | --- |
| 2.1 | Quan hệ các thành phần MVVM trong CodeLingo | Mục 2.2 |

Bộ sơ đồ use case và hoạt động tuần 1 được trình bày đầy đủ trong tài liệu sản phẩm kèm theo; các hình phân tích chi tiết sẽ bổ sung ở Chương 3.


---

## TÓM TẮT ĐỒ ÁN

Đề tài hướng đến xây dựng CodeLingo, ứng dụng học lập trình trên Android dành cho người mới bắt đầu với Python và C. Ứng dụng kết hợp nội dung lý thuyết, câu hỏi thực hành, Terminal chạy mã và trợ lý AI để hỗ trợ quá trình tự học.

Hệ thống được tổ chức thành ứng dụng Android, backend REST API, cơ sở dữ liệu PostgreSQL và Web Admin CMS. Android sử dụng Kotlin, Jetpack Compose, Room và kiến trúc MVVM. Backend sử dụng Node.js và Express; AI Tutor và chức năng chạy mã được tích hợp qua dịch vụ bên ngoài.

Các chức năng hỗ trợ gồm Sổ lỗi, theo dõi tiến độ, radar kỹ năng, điểm kinh nghiệm, lượt thử, chuỗi ngày học, nhiệm vụ, Boss battle và cập nhật giáo trình OTA. Các cơ chế này được xem xét theo phạm vi triển khai và kế hoạch kiểm thử của đồ án.

Ở đợt báo cáo tuần 1, đầu ra là tài liệu khảo sát, bộ học liệu cơ bản, đặc tả yêu cầu, sơ đồ use case và hoạt động, cùng bản thảo phần tổng quan và cơ sở lý thuyết. Chưa có kết luận định lượng về hiệu quả học tập, độ chính xác AI hoặc hiệu năng hệ thống.

Từ khóa: Android, Kotlin, Jetpack Compose, MVVM, Python, C, AI Tutor, Gamification.


---

## CHƯƠNG 1 TỔNG QUAN

### 1.1. Lý do chọn đề tài

Người mới học lập trình cần hiểu cú pháp, luyện tư duy xử lý bài toán và kiểm tra kết quả bằng chương trình chạy được. Khi tự học, người học có thể gặp lỗi nhưng chưa biết nguyên nhân hoặc cách sửa. Việc tách rời tài liệu, bài tập và công cụ chạy mã cũng khiến quá trình thực hành bị gián đoạn.

Thiết bị Android cho phép học trong các khoảng thời gian ngắn. Tuy vậy, nội dung phải phù hợp màn hình nhỏ, thao tác nhập code và điều kiện kết nối mạng. Đề tài lựa chọn Python và C để xây dựng lộ trình nhập môn có lý thuyết ngắn, ví dụ và bài tập đi kèm.

CodeLingo được phát triển theo hướng tích hợp bài học, Terminal và AI Tutor. Sổ lỗi hỗ trợ xem lại câu trả lời sai; tiến độ và các cơ chế Gamification ghi nhận hoạt động học. Hiệu quả của cách tổ chức này cần được kiểm tra ở giai đoạn đánh giá sản phẩm.

### 1.2. Mục tiêu đề tài

#### 1.2.1. Mục tiêu chung

Có ứng dụng Android hỗ trợ người mới học Python và C thông qua lý thuyết, bài tập và chạy mã; tích hợp trợ lý AI cùng các cơ chế ghi nhận tiến độ học tập.

#### 1.2.2. Mục tiêu cụ thể

Bảng 1.1 Mục tiêu và đầu ra của đề tài

| Mục tiêu | Đầu ra cần đạt |
| --- | --- |
| Nội dung học tập | Lộ trình và bộ bài học Python/C cơ bản có lý thuyết, ví dụ, câu hỏi và giải thích. |
| Thực hành và hỗ trợ | Terminal chạy mã; AI Tutor giải thích theo ngữ cảnh; Sổ lỗi cho phép làm lại. |
| Theo dõi quá trình học | Tiến độ, radar kỹ năng và các chức năng Gamification theo quy tắc xác định. |
| Quản lý hệ thống | Backend, PostgreSQL và Web Admin CMS để quản lý tài khoản, học liệu và dữ liệu học. |
| Hoàn thiện sản phẩm | APK, hồ sơ thiết kế, kết quả kiểm thử, báo cáo, slide và poster. |


---

## 1.3. Nội dung thực hiện

- Khảo sát tài liệu của các nền tảng học lập trình, tổng hợp điểm có thể tham khảo.
- Biên soạn nội dung Python/C và tổ chức dữ liệu chương, bài, câu hỏi.
- Phân tích yêu cầu chức năng, phi chức năng và quy tắc nghiệp vụ.
- Thiết kế UML, ERD, giao diện và kiến trúc trao đổi dữ liệu.
- Phát triển Android, backend, cơ sở dữ liệu và Web Admin CMS.
- Tích hợp dịch vụ thực thi mã và AI Tutor; xây dựng luồng đồng bộ, cache và OTA.
- Kiểm thử chức năng, ghi nhận lỗi, điều chỉnh sản phẩm và hoàn thiện hồ sơ báo cáo.

### 1.4. Đối tượng và phạm vi

#### 1.4.1. Đối tượng nghiên cứu

- Cách tổ chức lý thuyết và bài tập lập trình cơ bản trên Android.
- Mô hình MVVM, lưu trữ cục bộ và trao đổi dữ liệu qua REST API.
- Cách tích hợp AI để giải thích kiến thức, gợi ý và phân tích lỗi.
- Các cơ chế theo dõi tiến độ và Gamification phù hợp với ứng dụng học tập.

#### 1.4.2. Phạm vi nghiên cứu

Người dùng chính là học sinh, sinh viên và người mới bắt đầu học lập trình. Nội dung cốt lõi gồm cú pháp, biến, kiểu dữ liệu, nhập xuất, toán tử, rẽ nhánh, vòng lặp và hàm trong Python và C.

Phạm vi triển khai gồm ứng dụng Android, REST API, PostgreSQL và trang quản trị. Đề cương đặt phạm vi Android 8.0 trở lên và định hướng PostgreSQL trên Supabase. Cấu hình Gradle hiện dùng minSdk 24; cấu hình hỗ trợ và danh sách thiết bị kiểm thử cần được thống nhất trước nghiệm thu.

Đề tài sử dụng dịch vụ AI và dịch vụ thực thi mã sẵn có. Không huấn luyện mô hình AI mới hoặc tự xây dựng trình biên dịch. Chức năng trực tuyến phụ thuộc kết nối; nội dung có sẵn hoặc đã cache có thể được đọc cục bộ.


---

## 1.5. Phương pháp thực hiện

- Nghiên cứu tài liệu: đọc tài liệu chính thức về Android, Python/C, backend, PostgreSQL, Gemini API và UML.
- Khảo sát và phân tích: đối chiếu tài liệu công khai của Sololearn, Mimo, W3Schools để xác định yêu cầu.
- Phân tích và thiết kế: mô tả tác nhân, use case, hoạt động, dữ liệu và giao diện.
- Xây dựng và tích hợp: phát triển từng thành phần, kiểm tra hợp đồng API và kết nối hệ thống.
- Kiểm thử và đánh giá: xây dựng ca kiểm thử, kiểm tra kết quả mong đợi, ghi lỗi và xác nhận sau sửa.

### 1.6. Kế hoạch và sản phẩm dự kiến

Bảng 1.2 Kế hoạch theo các đợt báo cáo

| Đợt | Thời gian theo đề cương | Đầu ra chính |
| --- | --- | --- |
| Tuần 1 | 19/10–25/10/2026 | Khảo sát; học liệu; yêu cầu; use case/hoạt động; phần đầu và Chương 1–2. |
| Tuần 2 | 09/11–15/11/2026 | ERD; dữ liệu máy chủ và cục bộ; giao diện; prompt AI; Chương 3. |
| Tuần 3 | 30/11–06/12/2026 | Backend/CMS; Android; đồng bộ; chạy mã; AI Tutor; bản thảo Chương 4. |
| Tuần 4 | 21/12–27/12/2026 | Kiểm thử; sửa lỗi; APK; Chương 4–5; slide và poster. |

### 1.7. Bố cục báo cáo

- Chương 1: vấn đề, mục tiêu, phạm vi, phương pháp và kế hoạch.
- Chương 2: kiến thức nền tảng và cơ sở lựa chọn công nghệ.
- Chương 3: yêu cầu, phân tích, thiết kế và cài đặt hệ thống.
- Chương 4: kết quả chức năng, giao diện, kiểm thử và đánh giá.
- Chương 5: kết luận, hạn chế và hướng phát triển.


---

## CHƯƠNG 2 CƠ SỞ LÝ THUYẾT

### 2.1. Kiến thức lập trình Python và C

Python là ngôn ngữ có kiểu động và được sử dụng qua trình thông dịch. Trong phạm vi đồ án, người học làm quen với biến, biểu thức, điều kiện, vòng lặp và hàm. Tài liệu Python chính thức cung cấp cấu trúc tham khảo cho các nhóm kiến thức này [5].

C cho phép khai báo kiểu dữ liệu, viết hàm và điều khiển luồng xử lý. Mã C được dịch trước khi thực thi trong môi trường đã cấu hình. Với bài nhập môn, chương trình dùng thư viện nhập xuất chuẩn và hàm main; hướng dẫn được đối chiếu tài liệu GNU C [6].

Bảng 2.1 Đối chiếu kiến thức Python và C

| Nhóm | Python | C |
| --- | --- | --- |
| Biến và kiểu | Gán giá trị; int, float, str, bool. | Khai báo kiểu như int, float, char. |
| Nhập xuất | input(), print(); chuyển kiểu khi cần. | scanf(), printf(); đúng định dạng và địa chỉ biến. |
| Toán tử | +, −, *, /, //, %, so sánh và logic. | +, −, *, /, %, so sánh và logic. |
| Rẽ nhánh | if/elif/else; thụt lề xác định khối. | if/else; khối lệnh dùng ngoặc nhọn. |
| Vòng lặp | for, range, while. | for, while, do-while. |
| Hàm | def; tham số; return. | Kiểu trả về; tham số; định nghĩa và gọi hàm. |

#### 2.1.1. Tổ chức một bài học

Mỗi bài được chia thành mục tiêu, lý thuyết ngắn, ví dụ, kết quả và câu hỏi. Câu trắc nghiệm kiểm tra đọc hiểu; câu điền đáp án kiểm tra cú pháp; Terminal hỗ trợ nhập và chạy chương trình. Các hình thức này được lựa chọn theo dữ liệu và luồng đang có trong dự án.

#### 2.1.2. Phân loại lỗi cơ bản

Nội dung phân biệt lỗi cú pháp hoặc biên dịch, lỗi trong khi chạy và lỗi logic. Lỗi logic có thể vẫn cho chương trình kết thúc bình thường nhưng trả kết quả sai. Vì vậy, bài thực hành cần đầu vào và đầu ra mong đợi, gồm trường hợp thường và trường hợp biên.


---

## 2.2. Android Kotlin Jetpack Compose và MVVM

Kotlin là ngôn ngữ triển khai ứng dụng Android trong đề tài. Jetpack Compose xây dựng UI bằng các hàm Composable, dựa trên trạng thái để cập nhật giao diện [8]. Màn hình bài học, Terminal, Sổ lỗi và tiến độ cần thể hiện trạng thái tải, dữ liệu, rỗng và lỗi rõ ràng.

Hướng dẫn kiến trúc Android tách trách nhiệm giữa lớp UI và lớp dữ liệu; ViewModel quản lý trạng thái liên quan đến giao diện [7]. CodeLingo áp dụng MVVM với Repository làm điểm truy cập dữ liệu, giúp UI không trực tiếp xử lý chi tiết REST API hoặc DAO.

- View: hiển thị dữ liệu và phát sự kiện thao tác.
- ViewModel: giữ trạng thái màn hình, xử lý sự kiện và gọi Repository.
- Repository: phối hợp nguồn dữ liệu cục bộ với nguồn máy chủ.
- Model: biểu diễn tài khoản, chương, bài, câu hỏi, tiến độ và câu sai.

Hình 2.1 Quan hệ các thành phần MVVM trong CodeLingo

![Hình 2.1 Quan hệ các thành phần MVVM trong CodeLingo](../so-do/kien-truc-mvvm.png)

Sơ đồ mô tả hướng gọi nghiệp vụ chính. Trạng thái và dữ liệu trả về được quan sát để cập nhật UI; chi tiết triển khai của từng luồng được trình bày ở Chương 3.


---

## 2.3. Lưu trữ dữ liệu và REST API

#### 2.3.1. Room và dữ liệu cục bộ

Room cung cấp lớp truy cập cơ sở dữ liệu SQLite thông qua Entity, DAO và Database [9]. Trong dự án, Room lưu tiến độ, câu sai, ghi chú AI và hàng đợi đồng bộ. Giáo trình được quản lý bằng cache JSON và assets; không đồng nhất toàn bộ cơ chế cache với Room.

#### 2.3.2. Backend và PostgreSQL

Express là framework xây dựng ứng dụng web và API trên Node.js [10]. Backend CodeLingo tổ chức route cho xác thực, giáo trình, tiến độ, xếp hạng, AI, thực thi mã và quản trị. Android trao đổi JSON qua HTTP bằng Retrofit/OkHttp.

PostgreSQL lưu dữ liệu quan hệ như tài khoản, khóa học, bài học, câu hỏi và tiến độ. Supabase cung cấp PostgreSQL được quản lý [11]; trong phạm vi đề cương, nền tảng này được chọn để triển khai cơ sở dữ liệu. Việc tạo và xác nhận kết nối thuộc giai đoạn thiết kế, triển khai tiếp theo.

Bảng 2.2 Vai trò các công nghệ trong hệ thống

| Thành phần | Công nghệ | Vai trò |
| --- | --- | --- |
| Android UI | Kotlin, Jetpack Compose | Hiển thị bài học và nhận thao tác. |
| Trạng thái UI | ViewModel, Coroutines | Điều phối tác vụ và cập nhật trạng thái. |
| Cục bộ | Room, cache JSON, assets | Lưu dữ liệu học và giáo trình dự phòng. |
| Kết nối | Retrofit, OkHttp, JSON | Gửi yêu cầu và nhận dữ liệu từ API. |
| Backend | Node.js, Express | Xử lý nghiệp vụ, xác thực và dịch vụ ngoài. |
| Máy chủ dữ liệu | PostgreSQL; Supabase theo đề cương | Lưu dữ liệu quan hệ của hệ thống. |

#### 2.3.3. Xác thực và phân quyền

Backend có luồng đăng ký, băm mật khẩu bằng bcrypt và cấp JWT khi đăng nhập. Route quản trị kiểm tra token và vai trò ADMIN. Gemini key được giữ ở backend. Các yêu cầu này cần được kiểm tra bằng ca không có token, token sai và tài khoản không đủ quyền.


---

## 2.4. AI Tutor và dịch vụ thực thi mã

#### 2.4.1. AI Tutor theo ngữ cảnh

Gemini API nhận nội dung đầu vào và tạo văn bản phản hồi [12]. AI Tutor trong CodeLingo gửi ngữ cảnh bài tập qua backend, gồm câu hỏi, đoạn mã, câu trả lời và yêu cầu hỏi tiếp. Prompt hướng dẫn AI giải thích ngắn bằng tiếng Việt và đưa ví dụ phù hợp ngôn ngữ đang học.

Phản hồi AI cần được trình bày là hỗ trợ tham khảo. Việc sinh câu hỏi ở trang quản trị cần bước kiểm tra câu hỏi, đáp án và ví dụ trước xuất bản. Chưa có cơ sở kết luận phản hồi luôn đúng hoặc giúp tăng kết quả học tập khi chưa có bộ đánh giá.

#### 2.4.2. Terminal chạy mã từ xa

Luồng thực thi gồm Android gửi ngôn ngữ, code và stdin; backend kiểm tra dữ liệu rồi gọi dịch vụ ngoài. compilerService.js hiện có tích hợp Wandbox cho Python và C. Kết quả được chuẩn hóa thành stdout, stderr, exitCode và status.

- COMPLETED: tiến trình kết thúc với mã thành công; vẫn cần đối chiếu đầu ra của bài tập.
- COMPILE_ERROR hoặc RUNTIME_ERROR: có lỗi biên dịch hoặc lỗi thực thi.
- TIMEOUT hoặc UNAVAILABLE: dịch vụ quá thời gian chờ hoặc không trả dữ liệu hợp lệ.

#### 2.4.3. Giới hạn cần xét

Chạy mã và AI Tutor phụ thuộc mạng, cấu hình backend và dịch vụ bên ngoài. UI cần báo trạng thái chờ và lỗi; không biến lỗi dịch vụ thành đáp án sai của người học. Việc chạy code thử trên Terminal và việc chấm tự động bài CODE_RUN là hai luồng cần được kiểm thử riêng khi tích hợp.


---

## 2.5. Gamification và theo dõi tiến độ

Gamification trong phạm vi đồ án là sử dụng điểm, phần thưởng và thử thách để ghi nhận hoạt động học. Bảng dưới mô tả các thành phần có trong mã nguồn; chưa khẳng định tác động đến động lực hoặc kết quả học tập.

Bảng 2.3 Các cơ chế Gamification

| Cơ chế | Vai trò trong ứng dụng |
| --- | --- |
| XP và tiến độ | Ghi nhận kết quả học; mở bài và hiển thị quá trình học. |
| Lượt thử | Giới hạn số lần sai theo quy tắc; liên quan việc bắt đầu bài học. |
| Streak | Ghi nhận chuỗi ngày có hoạt động học. |
| Nhiệm vụ và Shop | Theo dõi mục tiêu hoạt động, nhận và sử dụng phần thưởng. |
| Bảng xếp hạng | Hiển thị thứ tự người học theo dữ liệu máy chủ. |
| Boss battle | Tạo thử thách câu hỏi theo chặng; có điều kiện thắng/thua. |

#### 2.5.1. Sổ lỗi và radar kỹ năng

Sổ lỗi lưu câu hỏi đã trả lời sai để người học chủ động làm lại. Radar tổng hợp các nhóm như cú pháp, rẽ nhánh, vòng lặp, cấu trúc dữ liệu và hàm theo quy tắc trong AppViewModel. Đây là chỉ báo tham khảo; cần rà lại cách ánh xạ bài học và đánh giá trước khi xem là thang đo năng lực.

#### 2.5.2. Đồng bộ và OTA

Tiến độ tài khoản được ghi thành sự kiện trong hàng đợi cục bộ và gửi lên máy chủ khi có kết nối. Máy chủ xác nhận giao dịch để hạn chế cộng thưởng lặp. Dữ liệu khách lưu riêng trên máy.

OTA trong đề tài là cập nhật giáo trình JSON theo revision, không phải tự động thay APK. Khi tải bản mới thất bại, ứng dụng có thể dùng cache hoặc assets. Xuất bản cần kiểm tra cấu trúc và phiên bản để hạn chế ghi đè thay đổi.


---

## 2.6. UML và phương pháp kiểm chứng

UML cung cấp các loại sơ đồ để mô hình hóa cấu trúc và hành vi hệ thống [13]. Ở tuần 1, sơ đồ use case xác định tác nhân và mục tiêu sử dụng; sơ đồ hoạt động mô tả thứ tự xử lý và các nhánh điều kiện.

- Use case: tên bắt đầu bằng hành động; đặt trong ranh giới hệ thống; nối tác nhân với chức năng tham gia.
- Hoạt động: có điểm bắt đầu, hành động, nhánh điều kiện, điểm gộp và kết thúc.
- ERD: được bổ sung ở đợt tiếp theo để thể hiện bảng, thuộc tính, khóa và quan hệ dữ liệu.

#### 2.6.1. Kiểm thử chức năng

Ca kiểm thử gồm tiền điều kiện, đầu vào, bước thực hiện, kết quả mong đợi và kết quả thực tế. Nhóm cần kiểm tra gồm xác thực, học bài, Sổ lỗi, Terminal, AI, đồng bộ, xuất bản và phân quyền. Ưu tiên cả luồng đúng và ngoại lệ như mất mạng, token hết hạn, dữ liệu sai và gửi lặp.

#### 2.6.2. Đánh giá kết quả

Chỉ báo cáo số liệu sau khi ghi rõ môi trường, bộ ca kiểm thử và cách đo. Đánh giá giao diện cần dựa trên quan sát hoặc phản hồi thu thập được. Chưa dùng các kết luận như hoạt động ổn định, chính xác cao hoặc tăng hiệu quả học tập khi chưa có bằng chứng.

### 2.7. Tổng kết chương

Các cơ sở trên xác định cách tổ chức học liệu, kiến trúc Android, lưu trữ và kết nối API, cùng luồng AI và thực thi mã. Chương tiếp theo sử dụng các lựa chọn này để đặc tả yêu cầu, thiết kế dữ liệu, giao diện và cách cài đặt từng thành phần.


---

## CHƯƠNG 3 HIỆN THỰC HÓA NGHIÊN CỨU

Các mục dưới đây là khung triển khai cho giai đoạn phân tích, thiết kế và cài đặt. Hồ sơ tuần 1 được dùng làm đầu vào; thiết kế dữ liệu và chi tiết cài đặt được cập nhật ở các đợt tiếp theo.

### 3.1. Đặc tả nhu cầu

- 3.1.1. Tác nhân và phạm vi: khách, học viên, quản trị viên và dịch vụ ngoài.
- 3.1.2. Yêu cầu chức năng: dùng FR01–FR14 của sản phẩm tuần 1.
- 3.1.3. Yêu cầu phi chức năng và quy tắc: dùng NFR01–NFR08; cập nhật khi thống nhất phạm vi.

### 3.2. Phân tích hệ thống

- 3.2.1. Use case tổng quát và use case quản trị.
- 3.2.2. Đặc tả use case học bài, Terminal, AI Tutor và xuất bản.
- 3.2.3. Sơ đồ hoạt động, sơ đồ tuần tự cho các luồng trọng tâm.

### 3.3. Thiết kế hệ thống

- 3.3.1. Kiến trúc Android, backend và dịch vụ ngoài.
- 3.3.2. ERD, từ điển dữ liệu, khóa và các ràng buộc.
- 3.3.3. Room, dữ liệu theo tài khoản, cache và hàng đợi đồng bộ.
- 3.3.4. Giao diện và điều hướng; đặc tả REST API.

### 3.4. Cài đặt và tích hợp

- 3.4.1. Môi trường, cấu hình và cấu trúc mã nguồn.
- 3.4.2. Android theo MVVM; backend và Web Admin CMS.
- 3.4.3. Tích hợp AI, chạy mã, đồng bộ và OTA.
- 3.4.4. Cấu hình triển khai và quy trình đóng gói APK.


---

## CHƯƠNG 4 KẾT QUẢ NGHIÊN CỨU

Chương này được cập nhật khi có phiên bản tích hợp và biên bản kiểm thử. Ảnh giao diện phải lấy từ đúng phiên bản được mô tả; mỗi kết quả cần gắn với yêu cầu và điều kiện kiểm tra.

### 4.1. Môi trường và phiên bản đánh giá

- Ghi mã phiên bản APK/backend, ngày kiểm tra và revision giáo trình.
- Ghi cấu hình thiết bị hoặc emulator, Android, kết nối mạng và dữ liệu thử.

### 4.2. Kết quả chức năng

- Tài khoản, chế độ khách, học bài và cẩm nang.
- Terminal, AI Tutor, Sổ lỗi và ghi chú.
- Tiến độ, radar, Gamification và Boss battle.
- CMS, đồng bộ và OTA giáo trình.

### 4.3. Kết quả kiểm thử

| Mã ca | Yêu cầu | Đầu vào và bước | Mong đợi | Thực tế | Kết luận |
| --- | --- | --- | --- | --- | --- |
| TC... | FR... | Điền khi kiểm thử | Điền theo đặc tả | Chưa ghi nhận | Chưa đánh giá |

### 4.4. Đánh giá và hạn chế

- Tổng hợp số ca đã chạy, đạt, lỗi và chưa chạy từ biên bản thực tế.
- Nêu lỗi tồn đọng, điều kiện tái hiện và ảnh hưởng.
- Chỉ trình bày hiệu năng hoặc trải nghiệm người dùng nếu có dữ liệu đo hoặc phản hồi.


---

## CHƯƠNG 5 KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN

### 5.1. Kết luận

Phần kết luận cuối kỳ sẽ đối chiếu các mục tiêu ở Chương 1 với kết quả đã được kiểm chứng ở Chương 4. Mỗi kết quả cần nêu sản phẩm hoặc chức năng cụ thể; tránh nhận định chung chưa có số liệu.

- Kết quả tuần 1: hồ sơ khảo sát, học liệu, yêu cầu, UML và bản thảo Chương 1–2.
- Kết quả ứng dụng, APK và kiểm thử: cập nhật sau khi hoàn thành các đợt triển khai.

### 5.2. Hạn chế

- Phạm vi học liệu cơ bản của hai ngôn ngữ Python và C.
- AI và chạy mã phụ thuộc dịch vụ bên ngoài.
- Chưa có số liệu đánh giá hiệu quả học tập ở giai đoạn tuần 1.

### 5.3. Hướng phát triển

- Rà soát và mở rộng chất lượng bài tập sau khi hoàn thiện nội dung cốt lõi.
- Hoàn thiện tích hợp CODE_RUN khi thống nhất model Android và hợp đồng backend.
- Rà lại cách tính radar; xây dựng cách đánh giá dựa trên dữ liệu học có kiểm chứng.
- Đánh giá phản hồi AI bằng bộ câu hỏi và tiêu chí rõ ràng.
- Cải thiện trạng thái lỗi, đồng bộ và trải nghiệm nhập code theo kết quả kiểm thử.


---

## DANH MỤC TÀI LIỆU THAM KHẢO

[1] Sololearn. Giới thiệu khóa học và môi trường thực hành. https://www.sololearn.com/en/. Truy cập ngày 27/10/2026.

[2] Mimo. Giới thiệu lộ trình học và hướng dẫn bằng AI. https://mimo.org/. Truy cập ngày 27/10/2026.

[3] W3Schools. Python Tutorial. https://www.w3schools.com/python/. Truy cập ngày 27/10/2026.

[4] W3Schools. C Tutorial. https://www.w3schools.com/c/. Truy cập ngày 27/10/2026.

[5] Python Software Foundation. The Python Tutorial phiên bản 3.12. https://docs.python.org/3.12/tutorial/. Truy cập ngày 27/10/2026.

[6] GNU Project. The GNU C Reference Manual. https://www.gnu.org/software/gnu-c-manual/gnu-c-manual.html. Truy cập ngày 27/10/2026.

[7] Google. Hướng dẫn kiến trúc ứng dụng Android. https://developer.android.com/topic/architecture. Truy cập ngày 27/10/2026.


---

## DANH MỤC TÀI LIỆU THAM KHẢO TIẾP THEO

[8] Google. Tài liệu Jetpack Compose. https://developer.android.com/develop/ui/compose/documentation. Truy cập ngày 27/10/2026.

[9] Google. Lưu dữ liệu cục bộ bằng Room. https://developer.android.com/training/data-storage/room. Truy cập ngày 27/10/2026.

[10] Express. Tài liệu Express. https://expressjs.com/. Truy cập ngày 27/10/2026.

[11] Supabase. Tổng quan PostgreSQL trong Supabase. https://supabase.com/docs/guides/database/overview. Truy cập ngày 27/10/2026.

[12] Google. Tạo văn bản bằng Gemini API. https://ai.google.dev/gemini-api/docs/text-generation. Truy cập ngày 27/10/2026.

[13] Object Management Group. Đặc tả UML 2.5.1. https://www.omg.org/spec/UML/2.5.1. Truy cập ngày 27/10/2026.

[14] Trần Nhật Duy. Đề cương chi tiết thực tập đồ án chuyên ngành. Ngày 08/10/2026. Tài liệu do sinh viên cung cấp.

[15] Mã nguồn CodeLingo. README.md; app/build.gradle.kts; Models.kt; ChapterTheoryData.kt; các ViewModel và Repository; server/routes; server/services. Đối chiếu ngày 27/10/2026.


---

## PHỤ LỤC

### Phụ lục A Hồ sơ tuần 1

| Mục | Tài liệu đi kèm |
| --- | --- |
| A.1 | Báo cáo tiến độ tuần 1. |
| A.2 | Bảng khảo sát và bộ học liệu Python/C. |
| A.3 | Đặc tả FR01–FR14 và NFR01–NFR08. |
| A.4 | Hai sơ đồ use case và bốn sơ đồ hoạt động; ảnh PNG và nguồn PlantUML. |

### Phụ lục B Hồ sơ thiết kế cần bổ sung

- ERD, từ điển dữ liệu và cấu trúc Room.
- Sơ đồ tuần tự, đặc tả API và giao diện.
- Mẫu prompt và quy tắc kiểm tra nội dung AI.

### Phụ lục C Hồ sơ triển khai cần bổ sung

- Hướng dẫn cấu hình và cài đặt APK/backend/CMS.
- Bộ ca kiểm thử và biên bản kết quả.
- Danh sách lỗi, phiên bản sửa và hình giao diện.
- Slide và poster của đề tài.
