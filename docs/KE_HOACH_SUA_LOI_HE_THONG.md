# Kế hoạch sửa lỗi hệ thống CodeLingo

## 1. Phạm vi và cơ sở

- Cơ sở: đánh giá mã nguồn Android, Node.js, PostgreSQL và Web Admin.
- Kết quả kiểm thử trước khi sửa: `:app:testDebugUnitTest` chạy 24 test, đạt 21, lỗi 3.
- Đã giả lập được: Terminal báo thành công khi dịch vụ lỗi; API nhận XP tùy ý; route seed thiếu middleware; hợp nhất Gems làm mất giao dịch tiêu Gems.
- Chưa kiểm chứng triển khai Cloud thực tế. Kiểm thử tích hợp sẽ dùng database riêng.
- Tài liệu này là kế hoạch; chưa sửa mã nguồn ứng dụng hay database.

### Quy ước triển khai

- P0: bảo mật và toàn vẹn số dư. P1: tính đúng của chức năng và dữ liệu. P2: kiểm thử, kiến trúc và bảo trì.
- Giữ MVVM: UI → ViewModel → UseCase/Repository → API/DAO.
- Giữ công thức thưởng hiện có trước khi tối ưu. Không đổi tất cả phần thưởng thành 15 XP.
- Giữ quy tắc hồi 1 tim/30 phút đang chạy; sửa test và chú thích cũ theo quy tắc này.
- Đề xuất thống nhất ngày học theo UTC+7; dùng thời gian server cho giao dịch online.
- Khách tiếp tục học cục bộ. Tài khoản đăng nhập dùng dữ liệu server đã xác nhận và thao tác offline đang chờ.
- Không chạy ADB lên thiết bị thật. Kiểm tra giao diện bằng emulator hoặc thao tác thủ công được người dùng thực hiện.

## 2. Thứ tự và phụ thuộc

| Gói | Công việc | Ưu tiên | Phụ thuộc | Ước lượng |
|---|---|---|---|---|
| 01 | Bảo vệ API seed | P0 | Không | 0,5 ngày |
| 02 | Quản lý secret, kiểm tra phiên | P0 | Không | 0,5–1 ngày |
| 03 | Bỏ gửi tiến độ và thưởng trùng | P0 | Không | 0,5–1 ngày |
| 04 | Server tính thưởng, giao dịch không xử lý lặp | P0 | 02, 03; quy tắc chấm ở 08; hợp đồng phiên bản nội dung ở 07 | 3–5 ngày |
| 05 | Terminal phản hồi đúng trạng thái | P1 | 02 | 1–1,5 ngày |
| 06 | Đồng bộ trạng thái, Sổ lỗi, cô lập tài khoản | P1 | 04 | 3–5 ngày |
| 07 | Xóa nội dung CMS và xuất bản nhất quán | P1 | 01, 02 | 1,5–2,5 ngày |
| 08 | Thống nhất chấm đáp án | P1 | Không; làm sớm trước 04 | 1–2 ngày |
| 09 | Sửa test hiện có, thêm test hồi quy | P2; bắt đầu ngay | Theo từng gói | 1–2 ngày bổ sung |
| 10 | Tách trách nhiệm theo MVVM | P2 | Các hợp đồng ở 04–08 đã ổn định | 2–3 ngày |

- Ước lượng dành cho một lập trình viên: khoảng 15–24 ngày công, gồm kiểm thử và tích hợp.
- Thứ tự đề xuất: 09 phần test nền → 01–03 → 05, 08 và phần hợp đồng/migration nội dung ở 07 → 04–06 → hoàn thiện UI CMS ở 07 → 10 → kiểm thử toàn luồng.
- Mỗi gói có commit/PR riêng. Test hồi quy đi cùng sửa lỗi; gói 09 không có nghĩa là chờ cuối mới viết test.
- Thời gian thay khóa trên Cloud, xử lý dữ liệu lịch sử và vấn đề môi trường có thể làm thay đổi ước lượng.

## 3. Chi tiết từng gói

### 01. API seed không yêu cầu quyền ADMIN

**Mục tiêu:** Chỉ ADMIN còn hoạt động được phép nạp giáo trình gốc.

**Vị trí:** `server/routes/curriculumRoutes.js`, route `POST /api/curriculum/seed-assets`.

**Nội dung:**

- Thêm `verifyToken` và `requireRole('ADMIN')` trước handler.
- Thêm cờ cấu hình cho phép seed; mặc định tắt trên môi trường phát hành.
- Đưa lần nạp dữ liệu vào transaction; lỗi giữa chừng phải rollback.
- Ngăn hai lần seed chạy đồng thời bằng khóa transaction hoặc cơ chế tương đương.
- Kiểm tra file assets và cấu trúc dữ liệu trước khi ghi. Không trả thành công nếu không có nguồn dữ liệu hợp lệ.
- Nếu môi trường serverless không đóng gói Android assets, chuyển seed sang script quản trị có nguồn dữ liệu rõ ràng.
- Khi seed thay đổi nội dung, cập nhật phiên bản giáo trình theo gói 07.

**Kiểm thử:** Không token → 401; STUDENT → 403; ADMIN và seed bị tắt → từ chối; ADMIN hợp lệ → nạp được; lỗi ghi giữa chừng → database không đổi.

**Tiêu chí hoàn thành:** Request không đủ quyền không thực thi câu SQL ghi; một lần seed không để lại dữ liệu dở dang.

### 02. Khóa Gemini trong code và JWT secret mặc định

**Mục tiêu:** Không có secret hoạt động trong mã nguồn; phiên của tài khoản bị khóa không tiếp tục được cấp quyền.

**Vị trí:** `server/middleware/authMiddleware.js`, `server/routes/aiRoutes.js`, `server/routes/compilerRoutes.js`, cấu hình server và `.env.example`.

**Nội dung:**

- Xóa mọi `DEFAULT_GEMINI_KEY` và JWT secret mặc định. Dùng module cấu hình chung để tránh mỗi route có một cách đọc biến môi trường.
- Thiếu JWT secret: từ chối khởi động chức năng xác thực, thông báo tên biến thiếu và không in giá trị secret.
- Thiếu Gemini key: AI trả trạng thái chưa cấu hình; các chức năng không phụ thuộc AI vẫn dùng được.
- Nếu khóa hardcode từng được sử dụng, thay và thu hồi khóa cũ ở nhà cung cấp. Xóa khỏi code không đủ để bảo vệ khóa đã lộ.
- Nếu JWT mặc định từng được dùng, đổi secret và buộc các phiên cũ đăng nhập lại.
- Middleware kiểm tra người dùng tồn tại, `is_active` và quyền hiện tại từ database; không chỉ tin role trong JWT 30 ngày.
- Android phân biệt 401/403 với lỗi mạng: hết phiên thì yêu cầu đăng nhập lại; mất mạng thì giữ dữ liệu cục bộ.
- Thêm `.env.example` với placeholder, hướng dẫn cấu hình và kiểm tra secret trong CI.
- Bổ sung giới hạn request cho đăng nhập, AI và Terminal; hỗ trợ Khách bằng hạn mức phù hợp. Với nhiều instance, bộ đếm phải dùng kho chung.

**Kiểm thử:** Token sai/hết hạn; token cũ của tài khoản vừa khóa; role vừa bị thu hồi; thiếu từng biến cấu hình; request vượt hạn mức; log không lộ khóa.

**Tiêu chí hoàn thành:** Không còn secret fallback; API bảo vệ từ chối phiên bị khóa; việc thay khóa ở Cloud có xác nhận riêng.

### 03. Gửi tiến độ hai lần và cộng XP trùng

**Mục tiêu:** Một lần hoàn thành bài tạo một thao tác thưởng duy nhất.

**Vị trí:** `AppViewModel.nextQuestion()`, `LessonRepository.saveLessonProgress()`, `LessonViewModel.nextQuestion()`, `server/routes/progressRoutes.js`.

**Nội dung:**

- Bỏ gọi `submitLessonProgress()` trực tiếp ở AppViewModel sau khi Repository đã gửi.
- Kiểm tra luồng UI thực tế trước khi sửa `LessonViewModel`; không để tồn tại hai bộ xử lý hoàn thành khác nhau.
- Thêm trạng thái hoàn thành/đang lưu để chặn bấm liên tiếp và gọi lại `nextQuestion()` sau khi kết thúc.
- Tạo `attemptId` một lần khi bắt đầu lượt học; giữ nguyên khi retry, kể cả sau khi khởi động lại app.
- Không dùng duy nhất `lessonId` làm khóa chống trùng: luyện lại hợp lệ phải có lượt học mới.
- Lưu kết quả bài, trạng thái dự kiến và thao tác chờ gửi trong cùng Room transaction.
- Server có ràng buộc duy nhất `(user_id, attempt_id)`; gói 04 hoàn thiện giao dịch và kết quả trả lại khi retry.
- Trong bản vá tạm, xác thực kiểu/phạm vi số và chặn payload bất thường. Đây chưa thay thế việc tính thưởng ở server.
- Phân biệt rõ điểm lượt hiện tại với điểm cao nhất. Bỏ `score || 100`, vì điểm 0 phải được giữ nguyên.

**Kiểm thử:** Bấm hoàn thành hai lần; retry sau timeout; hai request đồng thời; luyện lại cùng bài với attempt mới; lượt điểm 0; mất mạng sau khi server commit.

**Tiêu chí hoàn thành:** Một attempt chỉ tăng XP/Gems một lần; attempt luyện lại khác vẫn được xử lý theo quy tắc hiện tại.

### 04. Client tự đặt XP, Gems, Hearts và Streak

**Mục tiêu:** Client gửi hành động; server xác thực và tính thay đổi số dư.

**Vị trí:** `server/routes/progressRoutes.js`, `server/database/schema.sql`, các Repository Android, `ApiModels.kt`, `ApiService.kt`, logic Shop/Quest/Boss/AI note.

**Nội dung:**

- Lập bảng quy tắc thưởng/chi phí từ code hiện tại: học lần đầu, luyện lại, perfect, 2X XP, sửa lỗi, lưu bí kíp AI, nhiệm vụ, Boss và từng sản phẩm Shop.
- Ví dụ phải giữ: lần đầu `5 × số câu đúng + 10 nếu perfect`; luyện lại `2 × số câu đúng + 4 nếu perfect`; áp dụng booster theo trạng thái đã xác nhận.
- Thêm bảng lượt học và bảng giao dịch có `eventId`, loại hành động, người dùng, dữ liệu kiểm tra, thay đổi số dư, kết quả và thời điểm xử lý.
- Request không nhận giá bán, số XP thưởng hoặc số dư đích làm căn cứ. Hoàn thành bài gửi lượt học, phiên bản nội dung và câu trả lời; server chấm bằng quy tắc ở gói 08.
- Server tính điểm cao nhất và công thức thưởng; đối chiếu trạng thái hoàn thành trước đó trong transaction.
- Chuyển Shop sang mua theo `productId`; kiểm tra Gems, giới hạn tim/vật phẩm. Server quyết định kết quả rương và lưu lại để retry không quay thưởng mới.
- Nhiệm vụ chỉ nhận thưởng một lần/ngày; Boss theo quy tắc thưởng đã chốt; XP tự học phải có nguồn hành động hợp lệ và giới hạn lặp.
- Khóa bản ghi người dùng khi xử lý giao dịch. Ghi giao dịch, tiến độ, kho vật phẩm và số dư trong cùng PostgreSQL transaction.
- Request trùng event trả lại kết quả cũ; cùng event nhưng payload khác trả 409; lỗi xác thực không ghi dữ liệu.
- Trả snapshot chuẩn và phiên bản trạng thái để Android đối chiếu, không tự cộng lại phần thưởng vừa nhận.
- Thay `/progress/state` bằng API cập nhật trường hồ sơ được cho phép và API giao dịch. Lộ trình ngừng API cũ phải đi cùng cập nhật Android.
- Đưa `currentLanguage`, ngày học cuối, mốc hồi tim, Streak Freeze, booster vào hợp đồng đồng bộ. Hiện DTO chưa bao phủ đủ.
- Ghi rõ giới hạn: chặn client tự đặt số dư không chứng minh người học tự giải bài; đáp án hiện có trong APK và API giáo trình.

**Kiểm thử:** XP/Gems tùy ý bị từ chối; không đủ Gems; mua đồng thời; claim lặp; rương retry cùng kết quả; booster hết hạn; tim giới hạn 0–10; rollback khi lỗi; hai lượt học đồng thời.

**Tiêu chí hoàn thành:** Mọi thay đổi số dư của tài khoản đăng nhập có giao dịch được server xác nhận. Không còn đường ghi trực tiếp số dư từ client.

### 05. Terminal báo thành công khi chưa thực thi

**Mục tiêu:** Terminal phân biệt chạy thành công, lỗi chương trình và dịch vụ thực thi không khả dụng.

**Vị trí:** `server/routes/compilerRoutes.js`, `CodeRunResponse`, Repository/ViewModel chạy code và màn hình Terminal.

**Nội dung:**

- Xóa nhánh cuối tự báo cú pháp hợp lệ; bỏ Gemini suy đoán stdout khỏi luồng kết quả thực thi.
- Chỉ trả thành công khi dịch vụ sandbox có phản hồi hợp lệ và xác nhận kết thúc thành công.
- Quy định trạng thái: `COMPLETED`, `COMPILE_ERROR`, `RUNTIME_ERROR`, `TIMEOUT`, `UNAVAILABLE`.
- Cho `exitCode` có thể null khi chưa chạy; không dùng mặc định 0 để che trường thiếu.
- Kiểm tra enum ngôn ngữ, kiểu `code/stdin`, độ dài và giới hạn request trước khi gọi upstream.
- Giữ nguyên mã người dùng, đặc biệt không xóa mọi dấu `...` trong chương trình C. Nếu hỗ trợ lệnh đơn, tách chế độ bọc template rõ ràng.
- Không trim stdout để làm mất định dạng. Tách stdout/stderr, cảnh báo và lỗi dịch vụ.
- Kiểm tra HTTP status, schema phản hồi, timeout và giới hạn output. Hủy request khi người dùng rời luồng nếu phù hợp.
- UI hiển thị lỗi dịch vụ và cho chạy lại; không thưởng hoặc chấm đúng dựa trên kết quả chưa thực thi.

**Kiểm thử:** Python/C hợp lệ; sai cú pháp; lỗi runtime; vòng lặp quá lâu; upstream 429/500; JSON thiếu/sai; output rỗng và khoảng trắng; mã C có `...` trong chuỗi.

**Tiêu chí hoàn thành:** Khi sandbox lỗi, code sai không bao giờ được hiển thị là chạy thành công. AI Tutor tiếp tục là chức năng giải thích riêng.

### 06. Đồng bộ sai số dư, thiếu Sổ lỗi và cô lập tài khoản

**Mục tiêu:** Giữ được thao tác offline, không hoàn lại Gems đã tiêu và không trộn dữ liệu giữa tài khoản.

**Vị trí:** `UserProgressRepository`, `LessonRepository`, `MistakeRepository`, `AppDatabase`, `Dao.kt`, `Models.kt`, `GuestDataManager`, `AuthRepository`, `AppViewModel.syncWithCloud()`.

**Nội dung:**

- Thay `maxOf` cho số dư bằng snapshot server đã xác nhận cộng các thao tác đang chờ. Streak được tính theo lịch học, không lấy giá trị lớn nhất.
- Thêm hàng đợi Room với `eventId`, `userId`, dữ liệu hành động, thứ tự phụ thuộc, trạng thái, số lần thử và lỗi gần nhất.
- Lưu thao tác offline và cập nhật UI dự kiến trong cùng transaction; khởi động lại app vẫn còn hàng đợi.
- Một lượt đồng bộ: gửi thao tác chờ theo thứ tự → xác nhận kết quả → kéo snapshot mới → áp lại phần chờ chưa xác nhận.
- Lỗi tạm thời retry có backoff; 401 dừng gửi để đăng nhập lại; lỗi dữ liệu không retry vô hạn và phải hiện trạng thái có thể xử lý.
- Với giao dịch bị server từ chối, bỏ thay đổi dự kiến tương ứng và giải thích cho người dùng. Số dư offline hiển thị rõ đang chờ xác nhận.
- Rương ngẫu nhiên của tài khoản đăng nhập cần online để nhận kết quả server; offline không tự xác nhận phần thưởng rương.
- Thêm `GET /progress/mistakes` và DTO đủ nội dung để dựng lại Sổ lỗi; ưu tiên join nội dung câu hỏi theo ID.
- Gửi đúng `wrongAnswer`, không gửi cả danh sách lựa chọn. Bỏ lần `addMistake()` trực tiếp trùng trong AppViewModel.
- Dùng thao tác thêm/giải quyết lỗi có định danh và trạng thái xóa chờ đồng bộ; tránh kéo bản cũ làm lỗi đã sửa xuất hiện lại.
- Bổ sung `userId` và khóa theo tài khoản cho tiến độ, bài học, Sổ lỗi và hàng đợi. AI notes đã có userId; rà soát thêm dữ liệu nhiệm vụ và Boss.
- Migration Room tăng từ version 5; bảo toàn dữ liệu hiện tại theo UID phiên đang có. Nếu không xác định được chủ dữ liệu, giữ snapshot để phục hồi, không tự gán cho tài khoản mới.
- Không xóa dữ liệu hoặc hàng đợi tài khoản cũ khi đăng xuất. Khách giữ UID ổn định và không gửi thao tác lên Cloud.
- Serialize việc đổi phiên và đồng bộ: thao tác A không được gửi bằng token B; hủy hoặc tạm dừng lượt đồng bộ cũ trước khi chuyển phiên.
- Chỉ một lượt sync cho mỗi tài khoản; dùng WorkManager cho tác vụ chờ mạng và khóa phối hợp với sync thủ công.
- Repository trả trạng thái thật: đã đồng bộ, còn chờ, lỗi mạng, hết phiên. ViewModel không bỏ qua `Result` rồi báo thành công.
- Thống nhất ngày học UTC+7; đưa lịch học và Streak Freeze vào quy tắc server. Offline timestamp được lưu nhưng phải kiểm tra phạm vi, không tin thời gian client tùy ý.

**Kiểm thử:** Gems 100 → mua còn 85 offline → sync vẫn trừ đúng 15; hai máy cùng tiêu Gems; mạng rớt sau commit; khởi động lại; thêm/xóa Sổ lỗi offline; A → B → A; Khách → đăng nhập → Khách; đổi ngày; Freeze; migration Room 1–5 lên phiên bản mới.

**Tiêu chí hoàn thành:** Không dùng `maxOf` để hợp nhất số dư; Sổ lỗi được phục hồi trên máy thứ hai; không mất hàng đợi khi đăng xuất; lỗi mạng không báo đã đồng bộ thành công.

### 07. Xóa câu hỏi trong CMS không được lưu xuống database

**Mục tiêu:** Nội dung đọc lại và OTA khớp bản ADMIN đã xuất bản, giữ được lịch sử học.

**Vị trí:** `server/public/app.js`, `server/routes/curriculumRoutes.js`, schema PostgreSQL, `CurriculumRepository`.

**Nội dung:**

- Thêm cờ lưu trữ cho chương, bài và câu hỏi; nội dung bỏ khỏi bản xuất bản được lưu trữ thay vì xóa cascade lịch sử tiến độ/Sổ lỗi.
- API kiểm tra cấu trúc toàn bộ payload, ID trùng, quan hệ cha–con, loại câu hỏi và phạm vi index đáp án trước khi ghi.
- Đối chiếu ID trong database và payload theo đúng khóa học; upsert phần còn lại và lưu trữ phần bị loại bỏ trong cùng transaction.
- Sửa danh sách trường cập nhật: loại câu hỏi, thứ tự, starter code và quan hệ cha–con theo chính sách đã xác định. Không âm thầm chiếm ID của khóa học khác.
- Sửa thứ tự ưu tiên loại câu hỏi: `CODE_RUN` không bị biến thành `FILL_BLANK` chỉ vì `correctAnswerIdx == -1`.
- Endpoint đọc giáo trình lọc nội dung được lưu trữ. Lịch sử cũ vẫn có thể tham chiếu nội dung đã học.
- Thêm revision tăng đơn điệu và kiểm tra revision gốc khi publish; hai ADMIN sửa cùng bản thì trả 409 để tránh ghi đè âm thầm.
- Giữ endpoint version cũ trong giai đoạn chuyển đổi; client mới bootstrap metadata revision sau lần tải thành công. Không so sánh revision bắt đầu từ 1 với epoch version cũ.
- Cache OTA ghi file tạm rồi thay file đích; chỉ cập nhật metadata sau khi parse và kiểm tra nội dung thành công.
- Nếu xuất bản nội dung thay đổi đáp án, lưu phiên bản cần thiết để chấm lượt offline theo đề đã nhận, không dùng đáp án mới cho lượt cũ.

**Kiểm thử:** Xóa rồi publish/reload; đổi thứ tự; đổi loại câu hỏi; sửa starter code; hai ADMIN publish; ID khóa học khác; lỗi giữa transaction; OTA tải dở; lịch sử cũ vẫn tồn tại.

**Tiêu chí hoàn thành:** Câu hỏi đã loại bỏ không xuất hiện lại trong giáo trình hiện hành; database và cache không có trạng thái xuất bản dở dang.

### 08. Chấm đáp án bằng `contains` và quy tắc không thống nhất

**Mục tiêu:** Cùng câu trả lời có cùng kết quả ở bài học, Sổ lỗi và server.

**Vị trí:** `AppViewModel.checkAnswer()`, `checkMistakeAnswer()`, `LessonViewModel.checkAnswer()`, `Question`, DTO giáo trình, quy tắc backend.

**Nội dung:**

- Bỏ `contains()` và bỏ chuẩn hóa tất cả chuỗi thành chữ thường khi chấm code/định danh.
- Tạo quy tắc chấm thuần, không phụ thuộc Context; dùng bộ dữ liệu kiểm thử chung cho Kotlin và JavaScript.
- Trắc nghiệm: kiểm tra đáp án nằm trong phạm vi; chưa chọn không được chuyển sang trạng thái đã chấm.
- Điền từ: so sánh đầy đủ sau khi bỏ khoảng trắng đầu/cuối; giữ phân biệt hoa/thường mặc định cho định danh và mã Python/C.
- Nếu một câu chấp nhận nhiều dạng tương đương, khai báo `acceptedAnswers` hoặc quy tắc riêng. Không xóa khoảng trắng bên trong literal.
- Rà soát từng câu điền từ trong assets và nội dung CMS trước khi áp dụng quy tắc nghiêm hơn.
- Bổ sung `questionType`, `starterCode`, `testCases` vào model Android nếu hỗ trợ `CODE_RUN`; hiện `Question` chưa mang các trường đó.
- Với `CODE_RUN`: chạy test case bằng sandbox thật ở server; so output theo quy tắc rõ ràng, không chấm bằng việc chứa đoạn code chuẩn. Giữ test ẩn trên server.
- Nếu chưa có đủ pipeline chấm `CODE_RUN`, CMS chặn xuất bản dạng này cho client chưa hỗ trợ; không hiển thị như bài đã được chấm bằng runtime.
- Thêm guard để một câu chỉ được tính đúng, trừ tim hoặc cập nhật nhiệm vụ một lần trong lượt.

**Kiểm thử:** Đáp án đúng chính xác; thêm ký tự đầu/cuối; đáp án rỗng; sai hoa/thường; literal có khoảng trắng; nhiều đáp án được phép; bấm kiểm tra lặp; bài CODE_RUN sai/đúng test; sandbox không khả dụng.

**Tiêu chí hoàn thành:** Chuỗi chứa đáp án nhưng sai toàn bộ bị từ chối; bài học/Sổ lỗi/server nhất quán; không tự thưởng khi runtime chưa chấm được.

### 09. Ba unit test đang lỗi và kiểm thử backend thiếu assertion

**Mục tiêu:** Test phản ánh hành vi thật và thất bại khi phát hiện lỗi.

**Vị trí:** `AuthRepositoryTest.kt`, `UserProgressRepositoryTest.kt`, `AppViewModelTest.kt`, `server/test-api.js`, `server/package.json`, cấu hình CI mới.

**Nội dung:**

- Hai test Auth khởi tạo `AuthRepository()` không Context nhưng kỳ vọng lỗi email/mật khẩu: dùng Context từ Robolectric để kiểm tra validation; thêm test riêng cho Context thiếu nếu vẫn cho phép constructor đó.
- Test hồi tim dùng 15 phút nhưng kỳ vọng đã hồi: đổi mốc theo quy tắc 30 phút; kiểm tra 29 phút 59 giây, đúng 30 phút, 60 phút và tim đầy.
- Inject nguồn thời gian để test không phụ thuộc đồng hồ thật.
- Test ViewModel dùng coroutine dispatcher kiểm soát được; inject Repository giả và dọn tài nguyên sau test. Không tự gọi Cloud trong unit test.
- Chuyển script backend từ in log thành assertion và mã thoát đúng; có thể dùng `node:test` cùng database kiểm thử riêng.
- Không tự kết luận 10/10 API đạt khi chỉ hoàn thành chuỗi request. Mỗi endpoint phải kiểm tra status, schema và tác động dữ liệu.
- Thêm fixture có dọn dữ liệu; chặn chạy test ghi khi cấu hình trỏ vào database phát hành.
- Thêm test hồi quy cho từng gói 01–08, nhất là request đồng thời, idempotency, tài khoản bị khóa và đồng bộ offline.
- CI chạy unit test Android, kiểm tra build/lint phù hợp, backend unit/integration test và kiểm tra secret. CI Android dùng JDK tương thích với cấu hình dự án.

**Kiểm thử:** Cố ý làm sai một assertion để xác nhận test trả mã lỗi; chạy lại bộ test với cùng fixture không để lại dữ liệu dư.

**Tiêu chí hoàn thành:** 24 test hiện có đều đạt sau sửa đúng nguyên nhân; test hồi quy mới đạt; CI phát hiện được các lỗi đã tái hiện ở đánh giá.

### 10. AppViewModel quá lớn và truy cập dữ liệu chưa đúng phân tầng

**Mục tiêu:** Mỗi ViewModel quản lý trạng thái một luồng; logic dữ liệu và giao dịch có một nơi xử lý.

**Vị trí:** `AppViewModel.kt`, các ViewModel hiện có, `Navigation.kt`, các màn hình, Repository.

**Nội dung:**

- Kiểm kê luồng đang dùng và ViewModel chưa được nối vào UI. Tái sử dụng `AuthViewModel`, `LessonViewModel`, `LeaderboardViewModel` sau khi thống nhất Repository; không chỉ thêm lớp mới cạnh logic cũ.
- Giữ AppViewModel cho phiên, điều hướng và trạng thái dùng chung.
- Chuyển bài học/chấm đáp án sang LessonViewModel; AI Tutor/Terminal, Shop và nhiệm vụ có ViewModel phù hợp với luồng.
- Tạo UseCase cho hoàn thành bài, mua vật phẩm, nhận thưởng và đồng bộ; giao dịch đa bảng không nằm trong composable hoặc ViewModel.
- Đưa truy cập AI notes vào Repository; ViewModel không gọi DAO/Retrofit trực tiếp.
- Inject Repository, thời gian và dispatcher bằng factory/container đơn giản; chưa bắt buộc thêm framework DI.
- Dùng trạng thái UI rõ ràng thay vì suy lỗi theo nội dung chuỗi. Mọi luồng xử lý lỗi/hủy coroutine nhất quán.
- Nạp lại giáo trình khi ngôn ngữ/revision thay đổi; không đọc và parse file mỗi lần XP/tim phát giá trị mới.
- Chuyển từng luồng trong PR riêng, giữ test hành vi và xóa đường xử lý trùng sau khi UI đã chuyển xong.

**Kiểm thử:** Điều hướng, đăng nhập/Khách, làm bài, AI Tutor, Terminal, Shop, nhiệm vụ, Boss và đổi ngôn ngữ; khôi phục trạng thái khi tái tạo màn hình.

**Tiêu chí hoàn thành:** Không còn đường dữ liệu song song cho cùng nghiệp vụ; màn hình làm việc qua ViewModel, ViewModel làm việc qua UseCase/Repository.

## 4. Migration, cập nhật và bảo toàn dữ liệu

1. Ghi nhận schema hiện tại; tạo bản sao database và dữ liệu Room mẫu để thử migration. Không đoán lại XP lịch sử chỉ từ điểm cao nhất.
2. Sửa 01–03 và 05 bằng các thay đổi nhỏ có test; phát hành hotfix nếu cần sau khi xác nhận cấu hình.
3. Migration PostgreSQL bổ sung bảng giao dịch, lượt học, kho vật phẩm, cờ lưu trữ và revision. Không xóa bảng/cột cũ ngay.
4. Backend cung cấp hợp đồng mới và trả lỗi rõ cho client cũ. Chọn thời điểm ngừng API tự đặt số dư; không giữ API ghi số dư vô thời hạn để tương thích.
5. Android cập nhật DTO, schema Room theo tài khoản, hàng đợi và đồng bộ. Thử migration trên dữ liệu phiên bản cũ trước khi phát hành APK.
6. Kiểm thử toàn luồng trên môi trường riêng, gồm client cũ/client mới và request trùng qua hai instance backend.
7. Sau khi xác nhận bản mới, đóng đường API cũ. Theo dõi số giao dịch trùng, lỗi sync, số dư bị từ chối và lỗi sandbox.
8. Nếu cần rollback, giữ bản ứng dụng và schema tương thích; không bật lại secret mặc định hoặc API cho phép tự đặt số dư.

### Dữ liệu lịch sử đã sai

- Đánh giá hiện tại chưa xác định tài khoản nào đã bị cộng XP thừa hoặc hoàn Gems.
- Lập báo cáo đối chiếu trước; không tự reset XP/Gems của mọi người dùng.
- Nếu không có lịch sử lượt học/giao dịch, không thể suy ra chính xác số dư đúng từ bảng tiến độ hiện tại.
- Giữ số dư làm mốc chuyển đổi và ngăn lỗi phát sinh mới; điều chỉnh dữ liệu cũ chỉ khi có bằng chứng và phương án được duyệt.

## 5. Checklist nghiệm thu toàn hệ thống

- API seed và API ADMIN chặn người không đủ quyền, kể cả token của tài khoản vừa khóa.
- Không có secret hoạt động trong mã nguồn; cấu hình thiếu được phát hiện rõ.
- Hoàn thành 1 lượt học, retry nhiều lần, chỉ có 1 giao dịch thưởng.
- Client không tự đặt XP/Gems/Hearts/Streak; mua và nhận thưởng được server tính.
- Terminal không báo thành công khi sandbox chưa chạy hoặc phản hồi không hợp lệ.
- Chi Gems offline không bị hoàn lại khi sync; hàng đợi sống qua khởi động lại và đăng xuất.
- Sổ lỗi được đồng bộ thêm, giải quyết và khôi phục trên máy khác.
- Chuyển tài khoản không làm lẫn tiến độ, vật phẩm, nhiệm vụ, Boss hoặc thao tác chờ.
- CMS xóa nội dung được phản ánh sau reload và OTA; lịch sử học vẫn giữ.
- Chấm đáp án thống nhất; CODE_RUN chỉ được công nhận sau thực thi thật.
- Unit test, backend test, migration và kiểm thử giao diện trên emulator đạt.
- Báo cáo nghiệm thu ghi lệnh đã chạy, kết quả, lỗi còn lại và phạm vi chưa kiểm chứng.
