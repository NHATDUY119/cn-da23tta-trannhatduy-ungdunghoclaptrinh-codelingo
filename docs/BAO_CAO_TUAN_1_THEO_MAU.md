TÓM TẮT ĐỒ ÁN CƠ SỞ NGÀNH

Lập trình là kỹ năng nền tảng của ngành Công nghệ thông tin, nhu cầu học ngày càng tăng, đặc biệt ở sinh viên năm đầu và người mới bắt đầu. Tuy nhiên, người mới thường gặp ba khó khăn: lý thuyết dài và ít thực hành, gặp lỗi nhưng không hiểu nguyên nhân và không có ai hỗ trợ ngay, thiếu động lực để học đều đặn. Nhiều ứng dụng hiện có chỉ dừng ở trắc nghiệm, hoặc chỉ cung cấp trình soạn mã mà thiếu hướng dẫn, một số khóa học còn giới hạn tính năng ở gói trả phí.

Để giải quyết vấn đề trên, đồ án tập trung nghiên cứu và xây dựng ứng dụng học lập trình trên hệ điều hành Android tích hợp trợ lý AI, đặt tên là CodeLingo. Ứng dụng cho phép người học học Python và C theo lộ trình bài học ngắn, làm bài tập, viết và chạy mã ngay trên điện thoại, được trợ lý AI giải thích kiến thức và gợi ý sửa lỗi, đồng thời theo dõi tiến độ bằng điểm kinh nghiệm, chuỗi ngày học và bảng xếp hạng.

Đồ án được xây dựng dựa trên các công nghệ hiện đại và phổ biến:
- Ứng dụng Android: sử dụng ngôn ngữ Kotlin và bộ công cụ giao diện Jetpack Compose theo kiến trúc MVVM; cơ sở dữ liệu cục bộ Room để lưu bài học, tiến độ và hỗ trợ học khi không có mạng.
- Hệ thống máy chủ: sử dụng Node.js với Express để cung cấp REST API, xác thực bằng JWT, kèm trang quản trị Web Admin CMS để quản lý người dùng, bài học và bài tập.
- Cơ sở dữ liệu máy chủ: sử dụng hệ quản trị PostgreSQL để lưu trữ và truy vấn dữ liệu.
- Trợ lý AI: sử dụng Google Gemini API, được gọi qua máy chủ để khóa API không nằm trong ứng dụng.
- Thực thi mã nguồn: mã Python và C của người học được gửi qua máy chủ đến dịch vụ sandbox bên ngoài để biên dịch và chạy.

Ở giai đoạn đầu, đồ án hoàn thành khảo sát các ứng dụng hiện có, biên soạn kiến thức cơ bản của Python và C, xác định yêu cầu hệ thống và xây dựng bộ sơ đồ phân tích. Trên nền đó, ứng dụng hướng đến các chức năng chính: đăng ký, đăng nhập; học bài và làm bài tập; Terminal chạy mã Python/C; AI Tutor; Sổ lỗi lưu các bài làm chưa đúng; biểu đồ radar kỹ năng; Boss battle; nhiệm vụ và cửa hàng; cập nhật giáo trình qua OTA; quản trị nội dung trên Web Admin.

Trần Nhật Duy
vii

Xây dựng ứng dụng học lập trình trên hệ điều hành Android tích hợp trợ lý AI

CHƯƠNG 1: TỔNG QUAN

1.1. Lý do chọn đề tài

Trong bối cảnh chuyển đổi số hiện nay, lập trình là kỹ năng nền tảng và có nhu cầu học rất lớn, đặc biệt đối với sinh viên ngành Công nghệ thông tin và những người muốn chuyển sang lĩnh vực này. Tuy nhiên, thực tế cho thấy người mới bắt đầu thường gặp nhiều khó khăn: tài liệu lý thuyết dài, ít cơ hội thực hành, khi gặp lỗi không hiểu thông báo lỗi và không có người hỗ trợ kịp thời, dẫn đến mất động lực và bỏ dở việc học.

Các phương pháp tự học truyền thống như đọc sách, xem video hay học trên máy tính thường bộc lộ một số hạn chế: khó học mọi lúc mọi nơi, ít tương tác, thiếu phản hồi tức thì và khó theo dõi tiến độ. Bên cạnh đó, nhiều ứng dụng học lập trình hiện có chỉ dừng ở câu hỏi trắc nghiệm, hoặc khóa miễn phí bị giới hạn, các tính năng quan trọng nằm ở gói trả phí.

Trong khi đó, điện thoại Android phổ biến và các mô hình ngôn ngữ lớn có khả năng giải thích kiến thức, phân tích lỗi mã nguồn bằng ngôn ngữ tự nhiên. Việc kết hợp học theo bài ngắn, thực hành chạy mã thật và hỗ trợ bằng AI trên cùng một ứng dụng di động là hướng tiếp cận phù hợp để giải quyết các khó khăn nêu trên.

Xuất phát từ nhu cầu thực tế đó, cùng với mong muốn áp dụng các kiến thức chuyên ngành đã học, em quyết định lựa chọn đề tài: "Xây dựng ứng dụng học lập trình trên hệ điều hành Android tích hợp trợ lý AI". Đề tài không chỉ giải quyết bài toán học lập trình trên thiết bị di động mà còn là cơ hội để em rèn luyện kỹ năng phát triển ứng dụng Android theo kiến trúc MVVM và xây dựng hệ thống máy chủ.

1.2. Mục đích nghiên cứu

Việc thực hiện đề tài hướng đến hai mục đích chính:
- Về mặt ứng dụng thực tiễn: Xây dựng thành công một ứng dụng Android có giao diện thân thiện, hỗ trợ người học học Python và C theo lộ trình bài học, làm bài tập, viết và chạy mã trực tiếp trên điện thoại. Ứng dụng tích hợp trợ lý AI giúp giải thích kiến thức và gợi ý sửa lỗi, đồng thời có các cơ chế theo dõi tiến độ như điểm kinh nghiệm, chuỗi ngày học, bảng xếp hạng và Sổ lỗi để người học duy trì thói quen học tập.
- Về mặt học thuật: Củng cố và nâng cao kiến thức về lập trình Android với Kotlin và Jetpack Compose; hiểu sâu kiến trúc MVVM và cơ sở dữ liệu cục bộ Room; nắm quy trình phân tích thiết kế hệ thống bằng UML và ERD; xây dựng máy chủ REST API với Node.js, PostgreSQL; tìm hiểu cách tích hợp mô hình ngôn ngữ lớn vào ứng dụng một cách an toàn.

1.3. Đối tượng nghiên cứu

- Đối tượng khoa học: Quy trình học và luyện tập lập trình cơ bản (học lý thuyết, làm bài tập, chạy mã, sửa lỗi, theo dõi tiến độ) và các kỹ thuật phát triển ứng dụng Android, xây dựng máy chủ REST API, tích hợp trợ lý AI và dịch vụ thực thi mã để giải quyết bài toán này.
- Đối tượng sử dụng (Người dùng hướng đến): Người mới bắt đầu học lập trình và sinh viên năm đầu ngành Công nghệ thông tin; ngoài ra có quản trị viên là người biên soạn và quản lý nội dung học tập.

1.4. Phạm vi nghiên cứu

Để đảm bảo tính khả thi và phù hợp với thời gian thực hiện đồ án, đề tài giới hạn trong các phạm vi sau:
- Phạm vi không gian (Nền tảng): Ứng dụng được xây dựng cho hệ điều hành Android; trang quản trị chạy trên trình duyệt web.
- Phạm vi nội dung: Kiến thức cơ bản của Python và C gồm biến, kiểu dữ liệu, toán tử, rẽ nhánh, vòng lặp, hàm, mảng/danh sách và chuỗi.
- Phạm vi chức năng:
  + Quản lý tài khoản người dùng (Đăng ký, Đăng nhập, chế độ khách).
  + Học bài và làm bài tập, tính điểm kinh nghiệm, chuỗi ngày học, bảng xếp hạng.
  + Terminal chạy mã Python và C.
  + Trợ lý AI giải thích kiến thức và hỗ trợ sửa lỗi.
  + Sổ lỗi lưu bài làm chưa đúng, biểu đồ radar kỹ năng.
  + Quản trị người dùng, bài học và bài tập trên Web Admin.
- Giới hạn: Hệ thống không hỗ trợ kéo thả khối lệnh, không dùng thuật toán Spaced Repetition, không hỗ trợ ngôn ngữ khác ngoài Python và C, và việc thực thi mã phụ thuộc vào dịch vụ sandbox bên ngoài nên cần kết nối mạng.

Trần Nhật Duy
1

Xây dựng ứng dụng học lập trình trên hệ điều hành Android tích hợp trợ lý AI

CHƯƠNG 2: NGHIÊN CỨU LÝ THUYẾT

2.1. Cơ sở lý luận về học lập trình trên thiết bị di động

2.1.1. Khái niệm và tầm quan trọng

Học lập trình là quá trình người học tiếp thu kiến thức về cú pháp, tư duy giải quyết vấn đề và rèn luyện kỹ năng viết, chạy, sửa lỗi mã nguồn thông qua thực hành. Đối với người mới, việc thực hành thường xuyên và nhận phản hồi kịp thời có vai trò then chốt trong việc hình thành tư duy lập trình. Học qua di động (Mobile Learning) cho phép người học tiếp cận nội dung mọi lúc mọi nơi, phù hợp với hình thức học theo các bài ngắn (Micro-learning) với thời lượng vài phút mỗi lượt [1].

2.1.2. Xu hướng ứng dụng công nghệ trong học lập trình

Cơ sở lý luận của đề tài dựa trên việc ứng dụng công nghệ thông tin để hỗ trợ việc học. So với các cách học truyền thống như đọc sách hay xem video, ứng dụng di động tích hợp thực hành và AI mang lại các ưu điểm:
- Thực hành ngay: Người học viết và chạy mã trong cùng một ứng dụng, thấy kết quả tức thì.
- Phản hồi cá nhân hóa: Trợ lý AI giải thích kiến thức và phân tích lỗi dựa trên đoạn mã và thông báo lỗi cụ thể của người học.
- Duy trì động lực: Các yếu tố trò chơi hóa (Gamification) như điểm kinh nghiệm, chuỗi ngày học, bảng xếp hạng giúp khuyến khích học đều đặn [2].
- Theo dõi tiến độ: Hệ thống lưu kết quả, ghi nhận các bài làm chưa đúng trong Sổ lỗi và thể hiện mức thành thạo qua biểu đồ radar.

2.2. Giả thiết khoa học

Dựa trên các nghiên cứu về hành vi người học và khả năng của công nghệ hiện đại, đồ án đặt ra các giả thiết sau làm định hướng cho việc phát triển hệ thống:
- Giả thiết 1: Việc tích hợp Terminal chạy mã ngay trong ứng dụng giúp người học rút ngắn thời gian từ lúc đọc lý thuyết đến lúc thực hành so với việc phải chuyển sang công cụ khác.
- Giả thiết 2: Trợ lý AI dựa trên mô hình ngôn ngữ lớn, khi được định hướng bằng prompt có vai trò và ngữ cảnh rõ ràng, có thể giải thích kiến thức và gợi ý sửa lỗi phù hợp với người mới, giúp người học tự xử lý lỗi nhanh hơn.
- Giả thiết 3: Các cơ chế Gamification (điểm kinh nghiệm, chuỗi ngày học, bảng xếp hạng) và Sổ lỗi giúp người học duy trì thói quen học và ôn lại phần chưa nắm vững.
- Giả thiết 4: Sự kết hợp giữa ứng dụng Android có cơ sở dữ liệu cục bộ Room và máy chủ Node.js/PostgreSQL vừa đảm bảo trải nghiệm học khi mạng chập chờn, vừa đảm bảo dữ liệu tài khoản được lưu tập trung và đồng bộ.

Các giả thiết trên sẽ được kiểm chứng ở mức chức năng thông qua kiểm thử và chạy thử trên thiết bị thật ở các giai đoạn sau của đồ án.

2.3. Cơ sở lý thuyết về công nghệ thực hiện

2.3.1. Ngôn ngữ Kotlin và Jetpack Compose

- Hệ điều hành Android: Android là hệ điều hành mã nguồn mở dựa trên nhân Linux, do Google phát triển. Ứng dụng được đóng gói thành tệp APK và chạy trong môi trường riêng biệt (sandbox) của từng ứng dụng [3].
- Ngôn ngữ Kotlin: Kotlin là ngôn ngữ lập trình hiện đại do JetBrains phát triển, được Google chọn làm ngôn ngữ chính cho Android. Kotlin hỗ trợ an toàn giá trị null (Null safety), lớp dữ liệu (Data class) và Coroutines để xử lý bất đồng bộ (gọi mạng, truy vấn cơ sở dữ liệu) mà không chặn luồng giao diện. Flow và StateFlow cung cấp luồng dữ liệu có thể quan sát để cập nhật giao diện theo trạng thái [4].
- Jetpack Compose: Là bộ công cụ xây dựng giao diện theo hướng khai báo (Declarative UI). Giao diện được mô tả bằng các hàm @Composable; khi trạng thái thay đổi, Compose tự động thực hiện recomposition cho các phần bị ảnh hưởng. Đồ án dùng Material 3 cho thành phần giao diện, Navigation Compose để điều hướng giữa các màn hình [5].

2.3.2. Kiến trúc MVVM và cơ sở dữ liệu cục bộ Room

- Kiến trúc MVVM: Chia ứng dụng thành ba lớp:
  + Model: Dữ liệu và nghiệp vụ, gồm Room, Repository và lớp gọi API.
  + View: Giao diện Compose, chỉ hiển thị và gửi sự kiện của người dùng.
  + ViewModel: Giữ trạng thái giao diện, xử lý logic và là trung gian giữa View và Model.
  Luồng dữ liệu đi một chiều: View gửi sự kiện, ViewModel xử lý và cập nhật StateFlow, View hiển thị lại. Kiến trúc này giúp tách biệt trách nhiệm, dễ kiểm thử và bảo trì [6].
- Room: Là thư viện ORM của Jetpack bọc lên SQLite, gồm ba thành phần Entity (ánh xạ bảng), DAO (khai báo truy vấn) và Database. Room kiểm tra truy vấn ngay khi biên dịch, hỗ trợ trả về Flow và cơ chế Migration khi đổi cấu trúc bảng. Trong đồ án, Room lưu nội dung bài học, tiến độ, Sổ lỗi và hàng đợi giao dịch chờ đồng bộ khi không có mạng [7].
- Giao tiếp mạng: Retrofit kết hợp OkHttp và Moshi được dùng để gọi REST API và chuyển đổi dữ liệu JSON; DataStore Preferences lưu các cấu hình nhỏ như địa chỉ máy chủ.

2.3.3. Node.js, Express và REST API

- Node.js: Là môi trường chạy JavaScript phía máy chủ với mô hình xử lý sự kiện không đồng bộ, phù hợp cho các ứng dụng có nhiều thao tác vào/ra như gọi cơ sở dữ liệu hay dịch vụ bên ngoài.
- Express: Là framework web tối giản của Node.js. Express cung cấp cơ chế định tuyến (Routing) và Middleware để xử lý trung gian như xác thực, phân quyền, kiểm tra dữ liệu đầu vào [8]. Trong đồ án, máy chủ tổ chức theo các nhóm route: xác thực, giáo trình, tiến độ, bảng xếp hạng, quản trị, AI và thực thi mã.
- REST API: Giao tiếp giữa ứng dụng Android và máy chủ thông qua giao thức HTTP, dữ liệu dạng JSON. Các phương thức GET, POST, PUT, DELETE tương ứng với thao tác đọc, tạo, cập nhật, xóa; kết quả được biểu thị bằng mã trạng thái HTTP. Máy chủ không lưu phiên (stateless), mỗi yêu cầu mang theo token xác thực.
- Xác thực và phân quyền: Hệ thống dùng JWT (JSON Web Token) gồm ba phần header, payload và chữ ký, do máy chủ ký sau khi đăng nhập [9]. Mật khẩu được băm một chiều bằng bcrypt, không lưu dạng rõ. Việc phân quyền theo vai trò (USER, ADMIN) bảo đảm các thao tác quản trị chỉ dành cho quản trị viên.

2.3.4. Hệ quản trị cơ sở dữ liệu PostgreSQL

PostgreSQL là hệ quản trị cơ sở dữ liệu quan hệ mã nguồn mở, hỗ trợ giao dịch với các thuộc tính ACID (Atomicity, Consistency, Isolation, Durability), ràng buộc khóa chính, khóa ngoại và kiểu dữ liệu JSON/JSONB [10]. Trong đồ án, PostgreSQL lưu thông tin người dùng, bài học, câu hỏi, tiến độ và giao dịch, bảo đảm tính nhất quán của dữ liệu. Khóa ngoại được sử dụng nhằm ràng buộc dữ liệu giữa các bảng (ví dụ: một kết quả làm bài phải thuộc về một người dùng và một câu hỏi xác định), ngăn chặn dữ liệu rác. Máy chủ dùng thư viện node-postgres để kết nối và truy vấn; Migration được dùng để quản lý thay đổi cấu trúc theo phiên bản. Dữ liệu được tổ chức theo hai tầng: PostgreSQL ở máy chủ là nguồn dữ liệu chính, Room trên thiết bị là bản lưu cục bộ phục vụ học khi không có mạng.

2.3.5. Trợ lý AI và dịch vụ thực thi mã

- Mô hình ngôn ngữ lớn và Gemini API: Mô hình ngôn ngữ lớn (LLM) là mô hình học sâu được huấn luyện trên lượng văn bản lớn, có khả năng hiểu và sinh ngôn ngữ tự nhiên, giải thích và sinh mã. Google Gemini API cho phép gọi mô hình Gemini qua HTTP [11]. Trong đồ án, máy chủ gọi Gemini thay cho ứng dụng Android nên khóa API chỉ lưu ở backend, không đặt trong APK; máy chủ cấu hình danh sách mô hình dự phòng để chuyển sang mô hình khác khi một mô hình không phản hồi.
- Kỹ thuật thiết kế prompt: Prompt được thiết kế theo bốn nguyên tắc: gán vai trò (giảng viên, gia sư lập trình); cung cấp ngữ cảnh (ngôn ngữ, chủ đề, đoạn mã, thông báo lỗi); ràng buộc định dạng đầu ra (ví dụ JSON) để máy chủ kiểm tra; yêu cầu trả lời bằng tiếng Việt, ngắn gọn và ưu tiên gợi ý hướng sửa. AI có thể trả lời sai hoặc không ổn định, vì vậy nội dung AI sinh ra cho bài tập cần được quản trị viên kiểm tra trước khi đưa vào lộ trình.
- Thực thi mã từ xa: Chạy trực tiếp mã của người dùng trên máy chủ ứng dụng tiềm ẩn rủi ro về bảo mật và tài nguyên, nên đồ án sử dụng dịch vụ sandbox bên ngoài (Wandbox) để biên dịch và chạy mã trong môi trường cách ly [12]. Luồng xử lý: ứng dụng gửi ngôn ngữ, mã nguồn và dữ liệu nhập đến máy chủ; máy chủ kiểm tra ngôn ngữ hợp lệ (Python hoặc C) và giới hạn kích thước dữ liệu; máy chủ gọi dịch vụ sandbox với thời gian chờ tối đa; kết quả trả về gồm đầu ra chuẩn, thông báo lỗi, mã thoát và trạng thái (hoàn thành, lỗi biên dịch, lỗi chạy, quá thời gian, dịch vụ không khả dụng).

2.3.6. Gamification trong giáo dục

Gamification là việc áp dụng các yếu tố của trò chơi vào hoạt động học tập nhằm tăng động lực và mức độ tham gia [2]. Đồ án sử dụng các yếu tố: điểm kinh nghiệm (XP) cho mỗi bài hoàn thành, chuỗi ngày học liên tiếp (Streak), bảng xếp hạng, nhiệm vụ, cửa hàng và Boss battle là thử thách tổng hợp cuối chặng. Bên cạnh đó, Sổ lỗi lưu lại các bài làm chưa đúng để người học xem lại, và biểu đồ radar thể hiện mức thành thạo theo nhóm kỹ năng.

2.4. Phương pháp nghiên cứu

Để đảm bảo tính khoa học và thực tiễn, đồ án áp dụng kết hợp bốn phương pháp nghiên cứu chính:

2.4.1. Phương pháp khảo sát

Dùng thử và so sánh các ứng dụng, nền tảng học lập trình hiện có để rút ra ưu điểm, hạn chế và các chức năng có thể tham khảo; từ đó xác định yêu cầu chức năng và phi chức năng của hệ thống.

2.4.2. Phương pháp nghiên cứu lý thuyết

Tiến hành thu thập, tổng hợp và phân tích thông tin từ các tài liệu hướng dẫn kỹ thuật chính thức (Official Documentation) của Android, Kotlin, Jetpack Compose, Room, Express, PostgreSQL và Gemini API. Mục tiêu là nắm vững nguyên lý hoạt động và các mẫu thiết kế chuẩn để xây dựng nền tảng kiến trúc vững chắc, dễ mở rộng cho hệ thống [3][5][8].

2.4.3. Phương pháp phân tích và thiết kế hệ thống

Sử dụng các kỹ thuật mô hình hóa phần mềm:
- Sơ đồ Ca sử dụng (Use Case Diagram): Xác định các tác nhân (Người học, Quản trị viên) và chức năng nghiệp vụ của hệ thống.
- Sơ đồ Hoạt động (Activity Diagram): Mô tả luồng xử lý của các chức năng chính như học bài, nộp bài, chạy mã, hỏi trợ lý AI.
- Sơ đồ Thực thể kết hợp (ERD): Thiết kế cấu trúc cơ sở dữ liệu chuẩn hóa, bảo đảm tính toàn vẹn dữ liệu.
- Figma: Thiết kế bộ mẫu giao diện trước khi lập trình.

2.4.4. Phương pháp thực nghiệm

Lập trình thực tế sản phẩm dựa trên các bản thiết kế bằng bộ công cụ Android Studio và Visual Studio Code. Sau khi hoàn thiện mã nguồn, tiến hành kiểm thử chức năng theo phương pháp hộp đen (Black-box testing), tập trung kiểm tra đầu vào, đầu ra dựa trên đặc tả yêu cầu mà không can thiệp vào cấu trúc mã bên trong, đồng thời chạy thử ứng dụng trên thiết bị Android thực tế nhằm đánh giá mức độ hoàn thiện và tính chính xác của các chức năng so với mục tiêu ban đầu.

Trần Nhật Duy
5

DANH MỤC TÀI LIỆU THAM KHẢO (gợi ý, cần kiểm tra lại trước khi nộp)

[1] Mô tả khái niệm Mobile Learning và Micro-learning: bổ sung 1 tài liệu học thuật bạn đã đọc (tác giả, năm, tên bài, nơi xuất bản).
[2] Deterding, S., Dixon, D., Khaled, R., Nacke, L. (2011). From Game Design Elements to Gamefulness: Defining "Gamification". Proceedings of the 15th International Academic MindTrek Conference.
[3] Android Developers. Platform architecture. https://developer.android.com/guide/platform
[4] Kotlin Documentation. https://kotlinlang.org/docs/home.html
[5] Android Developers. Jetpack Compose. https://developer.android.com/compose
[6] Android Developers. Guide to app architecture. https://developer.android.com/topic/architecture
[7] Android Developers. Save data in a local database using Room. https://developer.android.com/training/data-storage/room
[8] Express.js Documentation. https://expressjs.com
[9] Jones, M., Bradley, J., Sakimura, N. (2015). RFC 7519: JSON Web Token (JWT). IETF.
[10] PostgreSQL Documentation. https://www.postgresql.org/docs/
[11] Google AI for Developers. Gemini API documentation. https://ai.google.dev/gemini-api/docs
[12] Wandbox. https://wandbox.org
