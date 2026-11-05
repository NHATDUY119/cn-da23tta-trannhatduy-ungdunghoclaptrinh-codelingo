## BỘ SẢN PHẨM TUẦN 1

Đề tài: Xây dựng ứng dụng học lập trình trên hệ điều hành Android tích hợp trợ lý AI

Sinh viên: Trần Nhật Duy | MSSV: 110123008 | Lớp: DA23TTA

GVHD: ThS. Nguyễn Hoàng Duy Thiện

Kỳ báo cáo: 19/10/2026 – 25/10/2026. Ngày biên soạn và rà soát tài liệu: 27/10/2026.

| Mã | Sản phẩm | Nội dung |
| --- | --- | --- |
| SP01 | Khảo sát nền tảng | 3 nền tảng; tiêu chí, ưu điểm, giới hạn và hướng áp dụng. |
| SP02 | Bộ học liệu cơ bản | 6 chủ đề × 2 ngôn ngữ; 12 ví dụ; bài tập và đáp án. |
| SP03 | Đặc tả yêu cầu | Tác nhân; 14 yêu cầu chức năng; 8 yêu cầu phi chức năng. |
| SP04 | Bộ sơ đồ UML | 2 use case; 4 hoạt động; mô tả use case trọng tâm. |
| SP05 | Bản thảo cuốn báo cáo | Phần đầu; Chương 1–2; khung Chương 3–5, lưu tại tài liệu riêng. |

### 1. SP01 Khảo sát nền tảng học lập trình

#### 1.1. Phương pháp và tiêu chí

Khảo sát tài liệu công khai của nhà cung cấp [1]–[4], truy cập ngày 27/10/2026. Đánh giá gồm: phạm vi Python/C, cách chia bài, bài tập và chạy mã, hỗ trợ khi sai, khả năng áp dụng vào CodeLingo. Các nhận xét dưới đây là phân tích tài liệu; không phải kết quả dùng thử toàn bộ ứng dụng hoặc khảo sát người học.

- Ghi nhận chức năng được mô tả rõ trên trang chính thức.
- Phân biệt giới hạn thông tin công bố với hạn chế đã được kiểm chứng.
- Rút ra yêu cầu phù hợp quy mô đồ án; không sao chép nội dung khóa học.


---

## 1.2. Bảng tổng hợp khảo sát

| Nền tảng | Điểm tham khảo | Giới hạn và nhận xét | Áp dụng |
| --- | --- | --- | --- |
| Sololearn [1] | Có khóa nhập môn Python/C; bài học ngắn, câu hỏi trong bài và mục Code Compiler. | Nguồn công khai mô tả nhiều khóa; chưa đủ căn cứ đánh giá chất lượng phản hồi cho từng lỗi của người học. | Chia bài ngắn; kết hợp câu hỏi và Terminal. |
| Mimo [2] | Có lộ trình Python, bài học tương tác, bài tập, dự án và hướng dẫn bằng AI. | Danh mục được xem có Python; chưa xác nhận khóa C từ nguồn đã đọc. Chưa đo độ chính xác hướng dẫn AI. | Gợi ý ngắn theo ngữ cảnh; tăng dần mức thực hành. |
| W3Schools [3][4] | Có mục học Python/C theo chủ đề, ví dụ và bài tập; có công cụ thử mã trên trang học. | Dữ liệu khảo sát chủ yếu là cấu trúc tài liệu web; chưa đánh giá đầy đủ trải nghiệm trên ứng dụng di động. | Cẩm nang tra cứu theo chương; ví dụ và đầu ra rõ ràng. |

### 1.3. Kết luận khảo sát

- CodeLingo tập trung Python và C ở mức cơ bản, trình bày bằng tiếng Việt.
- Mỗi bài cần gắn lý thuyết, ví dụ và câu hỏi kiểm tra.
- Sổ lỗi giúp người học tìm lại câu sai; AI Tutor bổ sung giải thích theo bài tập.
- Terminal cần tách stdout, stderr và trạng thái; mất mạng phải có thông báo.
- Gamification được dùng để ghi nhận hoạt động; hiệu quả tạo động lực cần được đánh giá bằng dữ liệu ở giai đoạn sau.

### 2. SP02 Bộ nội dung kiến thức cơ bản

Bộ học liệu gồm 6 chủ đề cho mỗi ngôn ngữ. Đây là nội dung biên soạn để rà soát và đưa vào giáo trình, chưa phải bằng chứng đã nhập toàn bộ vào ứng dụng. Cấu trúc bám theo chương, bài và câu hỏi hiện có; tham khảo [5][6].


---

## 2.1. Chủ đề 1 Cú pháp và xuất dữ liệu

Mã học liệu: PY01 và C01. Mục tiêu: Viết được chương trình đầu tiên; nhận biết lệnh in và cấu trúc chương trình.

#### Python

Python dùng print() để in dữ liệu; chuỗi được đặt trong dấu nháy. Dấu # bắt đầu chú thích.

```
print("CodeLingo")
```

#### C

C dùng printf() khai báo trong stdio.h. Ví dụ dùng main trong môi trường thực thi thông thường và return 0 để kết thúc thành công.

```
#include <stdio.h>
int main(void) {
    printf("CodeLingo\n");
    return 0;
}
```

Kết quả ví dụ: CodeLingo

Bài tập áp dụng cho cả hai ngôn ngữ: Đổi chuỗi xuất ra thành Xin chao.

Đáp án hoặc ca kiểm tra: Xin chao

Lỗi thường gặp: Quên đóng ngoặc hoặc dấu nháy; thiếu dấu chấm phẩy trong C.


---

## 2.2. Chủ đề 2 Biến kiểu dữ liệu và nhập dữ liệu

Mã học liệu: PY02 và C02. Mục tiêu: Đọc một số nguyên và dùng giá trị đó trong biểu thức.

#### Python

input() trả về chuỗi; int() chuyển chuỗi biểu diễn số nguyên thành giá trị int. Tên biến phân biệt chữ hoa và chữ thường.

```
n = int(input())
print(n + 1)
```

#### C

Khai báo int trước khi dùng biến. scanf("%d", &n) ghi giá trị vào biến n; cần kiểm tra số giá trị đọc được.

```
#include <stdio.h>
int main(void) {
    int n;
    if (scanf("%d", &n) != 1) return 1;
    printf("%d\n", n + 1);
    return 0;
}
```

Kết quả ví dụ: Với stdin = 4, stdout = 5.

Bài tập áp dụng cho cả hai ngôn ngữ: Đọc số nguyên n trong [−100, 100], in gấp đôi n.

Đáp án hoặc ca kiểm tra: n = 0 → 0; n = 4 → 8; n = −3 → −6.

Lỗi thường gặp: Cộng chuỗi khi chưa ép kiểu ở Python; thiếu & trước biến int trong scanf.


---

## 2.3. Chủ đề 3 Toán tử và biểu thức

Mã học liệu: PY03 và C03. Mục tiêu: Tính được thương nguyên, số dư và so sánh hai số nguyên.

#### Python

Python có / cho phép chia thực, // cho chia lấy sàn và % cho số dư. Với các toán hạng không âm, // cho phần nguyên của phép chia.

```
a, b = 7, 2
print(a // b, a % b)
```

#### C

Phép chia giữa hai int trong C cho thương cắt về 0; % cho số dư. Ví dụ dùng số dương để so sánh với Python.

```
#include <stdio.h>
int main(void) {
    int a = 7, b = 2;
    printf("%d %d\n", a / b, a % b);
    return 0;
}
```

Kết quả ví dụ: 3 1

Bài tập áp dụng cho cả hai ngôn ngữ: Tính thương nguyên và số dư của 10 chia 3.

Đáp án hoặc ca kiểm tra: 3 1. Với 0 chia 3: 0 0.

Lỗi thường gặp: Nhầm = với ==; chia cho 0; coi quy tắc chia số âm của hai ngôn ngữ là giống nhau.


---

## 2.4. Chủ đề 4 Cấu trúc rẽ nhánh

Mã học liệu: PY04 và C04. Mục tiêu: Kiểm tra điều kiện và chọn một nhánh xử lý.

#### Python

Dùng if, elif, else; dấu hai chấm mở đầu khối lệnh. Thụt lề xác định các câu lệnh thuộc một nhánh.

```
n = int(input())
if n % 2 == 0:
    print("CHAN")
else:
    print("LE")
```

#### C

C dùng if và else; khối lệnh nằm trong ngoặc nhọn. Biểu thức n % 2 == 0 kiểm tra số nguyên chẵn.

```
#include <stdio.h>
int main(void) {
    int n;
    if (scanf("%d", &n) != 1) return 1;
    if (n % 2 == 0) printf("CHAN\n");
    else printf("LE\n");
    return 0;
}
```

Kết quả ví dụ: Với stdin = 6, stdout = CHAN.

Bài tập áp dụng cho cả hai ngôn ngữ: Phân loại số nguyên chẵn hoặc lẻ.

Đáp án hoặc ca kiểm tra: 0 → CHAN; 7 → LE; −4 → CHAN.

Lỗi thường gặp: Sai thụt lề trong Python; đặt dấu ; ngay sau if trong C.


---

## 2.5. Chủ đề 5 Vòng lặp

Mã học liệu: PY05 và C05. Mục tiêu: Dùng vòng lặp để cộng các số từ 1 đến n.

#### Python

for duyệt dãy giá trị. range(1, n + 1) sinh các số từ 1 đến n; cận cuối không được lấy.

```
n = int(input())
s = 0
for i in range(1, n + 1):
    s += i
print(s)
```

#### C

for gồm khởi tạo, điều kiện và cập nhật. Ví dụ dùng n trong [0, 100] để kết quả nằm trong miền giá trị int thông dụng.

```
#include <stdio.h>
int main(void) {
    int n, s = 0;
    if (scanf("%d", &n) != 1) return 1;
    for (int i = 1; i <= n; i++) s += i;
    printf("%d\n", s);
    return 0;
}
```

Kết quả ví dụ: Với stdin = 5, stdout = 15.

Bài tập áp dụng cho cả hai ngôn ngữ: Tính tổng từ 1 đến n với 0 ≤ n ≤ 100.

Đáp án hoặc ca kiểm tra: 0 → 0; 1 → 1; 5 → 15; 100 → 5050.

Lỗi thường gặp: Nhầm cận cuối; quên cập nhật biến điều khiển trong while; chưa khởi tạo tổng.


---

## 2.6. Chủ đề 6 Hàm và tái sử dụng mã

Mã học liệu: PY06 và C06. Mục tiêu: Khai báo, gọi hàm có tham số và nhận giá trị trả về.

#### Python

def khai báo hàm; return trả kết quả. Biến tham số là tên nhận dữ liệu khi gọi hàm.

```
def tong(a, b):
    return a + b

print(tong(3, 4))
```

#### C

Hàm C khai báo kiểu trả về và kiểu từng tham số. Ví dụ định nghĩa tong trước main để dùng trực tiếp.

```
#include <stdio.h>
int tong(int a, int b) { return a + b; }
int main(void) {
    printf("%d\n", tong(3, 4));
    return 0;
}
```

Kết quả ví dụ: 7

Bài tập áp dụng cho cả hai ngôn ngữ: Viết hàm bình phương một số nguyên trong [−100, 100].

Đáp án hoặc ca kiểm tra: 0 → 0; 5 → 25; −3 → 9. Đáp án: trả về n * n.

Lỗi thường gặp: Quên return; gọi sai số đối số; nhầm biến cục bộ với biến ngoài hàm.


---

## 2.7. Quy tắc tổ chức và rà soát học liệu

- Mỗi bài có ID ổn định, tên, mô tả, thời lượng ước tính và danh sách câu hỏi.
- Câu trắc nghiệm có các lựa chọn, chỉ số đáp án từ 0 và giải thích.
- Câu điền đáp án dùng correctAnswerIdx = −1; đáp án chuẩn nằm ở options[0].
- Ví dụ Terminal có ngôn ngữ, code, stdin và đầu ra mong đợi; bài có stdin phải nói rõ miền đầu vào.
- Trước xuất bản cần chạy ví dụ trên dịch vụ thực thi được cấu hình và rà lại lỗi chính tả, cú pháp, đáp án.

#### Mẫu câu hỏi theo model Android

```
{
  "id": "t1_py_q01",
  "questionText": "Đoạn mã sau in ra giá trị nào?",
  "codeSnippet": "print(7 // 2)",
  "options": [
    "3",
    "3.5",
    "4",
    "2"
  ],
  "correctAnswerIdx": 0,
  "explanation": "Hai toán hạng không âm; phép // lấy phần nguyên: 7 // 2 = 3."
}
```

Lưu ý tích hợp: backend có cấu trúc CODE_RUN và testCases, nhưng model Question phía Android hiện chỉ có các trường nêu trên. Bộ học liệu tuần 1 dùng trắc nghiệm, điền đáp án và bài thực hành Terminal độc lập; tích hợp chấm CODE_RUN cần kiểm chứng riêng.

#### Đối chiếu với giáo trình trong dự án

Assets Android có các chương cú pháp, biến/nhập xuất, điều khiển luồng, vòng lặp và hàm. Bộ tuần 1 chỉ chọn phần cơ bản theo đề cương; các chương OOP, file, con trỏ hoặc struct trong dữ liệu hiện có chưa nằm trong bộ học liệu này.


---

## 3. SP03 Đặc tả yêu cầu hệ thống

### 3.1. Mục đích và ranh giới

CodeLingo gồm ứng dụng Android, REST API, PostgreSQL và Web Admin CMS. Hai dịch vụ bên ngoài hỗ trợ tạo giải thích AI và thực thi Python/C. Tài liệu này mô tả yêu cầu và tiêu chí nghiệm thu; trạng thái triển khai được đối chiếu riêng trong phụ lục.

| Tác nhân | Quyền và phạm vi |
| --- | --- |
| Khách | Học và lưu dữ liệu trên máy; dùng các công cụ trực tuyến khi có mạng. Không đồng bộ tiến độ vào Cloud. |
| Học viên | Đăng nhập; học và đồng bộ dữ liệu tài khoản; xem bảng xếp hạng. |
| Quản trị viên | Đăng nhập CMS; quản lý tài khoản, học liệu, xuất bản và xem thống kê. |
| Dịch vụ AI | Nhận ngữ cảnh qua backend và trả nội dung giải thích hoặc gợi ý câu hỏi. |
| Dịch vụ thực thi | Nhận ngôn ngữ, code, stdin và trả kết quả chạy. |

### 3.2. Điều kiện chung

- Các API ghi dữ liệu tài khoản phải xác thực người gửi; API quản trị yêu cầu ADMIN.
- Nội dung lý thuyết và câu hỏi có thể đọc từ cache hoặc assets; dịch vụ trực tuyến yêu cầu kết nối.
- PostgreSQL là cơ sở dữ liệu máy chủ; Supabase là phương án triển khai theo đề cương.
- Phạm vi kiến thức tuần 1: cú pháp, biến/kiểu dữ liệu, nhập xuất, toán tử, rẽ nhánh, vòng lặp và hàm.


---

## 3.3. Yêu cầu chức năng FR01 đến FR07

| Mã và nhóm | Yêu cầu | Tiêu chí nghiệm thu |
| --- | --- | --- |
| FR01; Tài khoản và chế độ khách | Đăng ký, đăng nhập; khách học bằng dữ liệu riêng trên máy. | Đăng ký hợp lệ tạo tài khoản; đăng nhập sai báo lỗi; khách không ghi tiến độ Cloud. |
| FR02; Lộ trình và cẩm nang | Chọn Python/C; xem chương, bài và nội dung lý thuyết. | Đổi ngôn ngữ hiển thị đúng giáo trình; mở được cẩm nang của chương. |
| FR03; Bài tập và tổng kết | Trắc nghiệm, điền đáp án; phản hồi đúng/sai và kết quả bài. | Mỗi câu có đáp án và giải thích; tổng kết ghi nhận số câu đúng. |
| FR04; Terminal chạy mã | Gửi Python/C và stdin; hiển thị stdout, stderr và trạng thái. | Ca mẫu có kết quả mong đợi; mã lỗi và timeout không hiển thị là chạy thành công. |
| FR05; AI Tutor và ghi chú | Giải thích câu hỏi, mã, đáp án; hỏi tiếp và lưu ghi chú. | Yêu cầu có ngữ cảnh; lưu và đọc lại ghi chú; lỗi dịch vụ có thông báo. |
| FR06; Sổ lỗi | Lưu câu trả lời sai; cho phép làm lại. | Câu sai xuất hiện trong đúng tài khoản; làm đúng cập nhật trạng thái tương ứng. |
| FR07; Tiến độ và radar | Xem bài đã học và biểu đồ tổng hợp theo quy tắc. | Thay đổi dữ liệu học cập nhật phần hiển thị; chỉ số có giới hạn miền giá trị. |


---

## 3.3. Yêu cầu chức năng FR08 đến FR14

| Mã và nhóm | Yêu cầu | Tiêu chí nghiệm thu |
| --- | --- | --- |
| FR08; Gamification | XP, lượt thử, streak, nhiệm vụ và Shop. | Điểm và phần thưởng theo quy tắc; nhận thưởng lặp không làm tăng số dư hai lần. |
| FR09; Boss battle | Thử thách câu hỏi theo chặng và tổng kết trận. | Chọn Boss, trả lời câu hỏi; kết thúc khi đạt điều kiện thắng hoặc thua. |
| FR10; Bảng xếp hạng | Xem danh sách xếp hạng từ máy chủ. | Hiển thị thứ tự và điểm theo phản hồi API; báo lỗi khi không tải được. |
| FR11; Đồng bộ tiến độ | Hàng đợi sự kiện cho tài khoản; lấy trạng thái máy chủ xác nhận. | Gửi lại cùng sự kiện không cộng lặp; tài khoản khác không thấy dữ liệu riêng. |
| FR12; OTA giáo trình | Kiểm tra revision; tải giáo trình và giữ dữ liệu dự phòng. | Bản hợp lệ mới thay cache; lỗi tải vẫn đọc được cache hoặc assets. |
| FR13; Quản trị tài khoản | ADMIN xem người dùng; khóa/mở khóa và xem thống kê. | Học viên bị từ chối truy cập; thay đổi trạng thái đúng người dùng được chọn. |
| FR14; Quản trị học liệu | Biên soạn chương/bài/câu hỏi; gợi ý AI; xuất bản theo revision. | Dữ liệu sai bị từ chối; revision xung đột không ghi đè; xuất bản thành công tăng phiên bản. |


---

## 3.4. Yêu cầu phi chức năng

| Mã | Nhóm | Yêu cầu và cách kiểm tra |
| --- | --- | --- |
| NFR01 | Tương thích | Phạm vi nghiệm thu Android 8.0 trở lên; kiểm tra cài đặt và luồng học trên cấu hình đại diện. |
| NFR02 | Phân quyền và bí mật | API quản trị kiểm tra JWT và ADMIN; mật khẩu băm; Gemini key chỉ đặt trên backend. |
| NFR03 | Dữ liệu theo tài khoản | Cache tiến độ, Sổ lỗi và hàng đợi gắn userId; chuyển tài khoản không trộn dữ liệu. |
| NFR04 | Toàn vẹn giao dịch | Máy chủ xác nhận điểm và phần thưởng; định danh sự kiện chống xử lý lặp. |
| NFR05 | Lỗi dịch vụ chạy mã | Kiểm tra ngôn ngữ và đầu vào; thời gian chờ backend 10 giây; hiển thị TIMEOUT/UNAVAILABLE. |
| NFR06 | Khả năng dùng khi mất mạng | Đọc giáo trình từ cache hoặc assets; lưu hàng đợi cục bộ. AI, chạy mã và xếp hạng cần mạng. |
| NFR07 | Giao diện | Tiếng Việt rõ ràng; code dễ đọc; có trạng thái tải, rỗng, thành công và lỗi ở các luồng chính. |
| NFR08 | Bảo trì và kiểm thử | View → ViewModel → Repository; tách truy cập dữ liệu khỏi UI; lưu ca kiểm thử cho luồng quan trọng. |

Các tiêu chí trên là mục tiêu kiểm tra của dự án, chưa phải kết quả đã đo. Riêng giới hạn chạy mã đối chiếu compilerService.js: code tối đa 50.000 ký tự, stdin tối đa 10.000 ký tự; thời gian chờ gọi dịch vụ 10 giây.

### 3.5. Quy tắc nghiệp vụ

- Mỗi tài khoản sở hữu tiến độ và Sổ lỗi riêng; dữ liệu khách giữ cục bộ.
- Kết quả trả lời và tổng kết gắn bài học, câu hỏi và revision giáo trình.
- Máy chủ xác nhận các giao dịch tiến độ và phần thưởng; gửi lại sự kiện không được cộng thưởng lặp.
- Xuất bản giáo trình phải qua kiểm tra cấu trúc và expectedRevision; xung đột được trả về để biên tập lại.
- Radar tổng hợp dữ liệu theo quy tắc của ứng dụng; dùng để tham khảo tiến độ học.


---

## 3.6. Các use case trọng tâm

#### UC02 Học Python và C

Tác nhân và điều kiện: Khách hoặc học viên; có giáo trình và còn lượt thử.

Luồng chính: Chọn ngôn ngữ → mở bài → trả lời → xem giải thích → tiếp tục → tổng kết.

Kết quả và ngoại lệ: Câu sai vào Sổ lỗi; khách lưu trên máy, học viên ghi hàng đợi đồng bộ. Hết lượt lúc bắt đầu: hiển thị thông báo.

#### UC03 Thực hành Terminal

Tác nhân và điều kiện: Khách hoặc học viên; có mạng và backend hoạt động.

Luồng chính: Nhập Python/C, code và stdin → chạy → backend kiểm tra → gọi dịch vụ → xem stdout/stderr.

Kết quả và ngoại lệ: Code rỗng hoặc quá giới hạn bị từ chối. Timeout, lỗi dịch vụ hoặc mã lỗi có trạng thái riêng.

#### UC04 Hỏi AI Tutor

Tác nhân và điều kiện: Khách hoặc học viên; có câu hỏi và ngữ cảnh bài tập.

Luồng chính: Gửi yêu cầu → backend lập prompt → gọi Gemini → hiển thị giải thích → hỏi tiếp hoặc lưu ghi chú.

Kết quả và ngoại lệ: Thiếu câu hỏi: báo dữ liệu sai. Thiếu cấu hình hoặc không có phản hồi: báo lỗi và cho thử lại.

#### UC15 Xuất bản giáo trình

Tác nhân và điều kiện: Quản trị viên đăng nhập; đang biên soạn một revision.

Luồng chính: Sửa chương/bài/câu hỏi → gửi cùng expectedRevision → kiểm tra → lưu transaction → tăng revision.

Kết quả và ngoại lệ: Không phải ADMIN: từ chối. Dữ liệu sai: trả lỗi. Revision xung đột: không ghi đè; tải lại dữ liệu.


---

## 4. SP04 Sơ đồ use case người học

Hình SP04.1 Sơ đồ use case người học

![Hình SP04.1 Sơ đồ use case người học](../so-do/uc-nguoi-hoc.png)

Đường nối biểu diễn tác nhân tham gia use case. Khách và học viên có phạm vi lưu dữ liệu khác nhau. AI Tutor và Terminal cần mạng; các công cụ này không yêu cầu tiến độ khách được ghi vào Cloud.


---

## 4.1. Sơ đồ use case quản trị

Hình SP04.2 Sơ đồ use case quản trị

![Hình SP04.2 Sơ đồ use case quản trị](../so-do/uc-quan-tri.png)

Quản trị viên phải có quyền ADMIN ở backend. Chức năng sinh câu hỏi bằng AI cung cấp bản gợi ý; quản trị viên cần kiểm tra nội dung và đáp án trước khi xuất bản.

| Use case | Yêu cầu liên quan |
| --- | --- |
| UC01–UC02 | FR01–FR03 |
| UC03–UC05 | FR04–FR06 |
| UC06–UC09 | FR07–FR10 |
| UC10 | FR12 |
| UC11–UC12 và UC16 | FR01, FR13 |
| UC13–UC15 | FR14 |


---

## 4.2. Hoạt động học và làm bài

Hình SP04.3 Luồng học và làm bài

![Hình SP04.3 Luồng học và làm bài](../so-do/ad-hoc-tap.png)

Luồng thể hiện bài tập trắc nghiệm hoặc điền đáp án. Với tài khoản đăng nhập, kết quả cục bộ cần được máy chủ xác nhận qua đồng bộ; không coi trạng thái tạm trên máy là số dư đã xác nhận.


---

## 4.3. Hoạt động thực thi mã nguồn

Hình SP04.4 Luồng chạy mã trên Terminal

![Hình SP04.4 Luồng chạy mã trên Terminal](../so-do/ad-terminal.png)

Kết quả hợp lệ có thể chứa lỗi biên dịch hoặc lỗi chạy; UI cần hiển thị đúng trạng thái. Sơ đồ kết thúc ở một lượt chạy; người học có thể sửa và chạy lại.


---

## 4.4. Hoạt động hỏi AI Tutor

Hình SP04.5 Luồng giải thích bằng AI

![Hình SP04.5 Luồng giải thích bằng AI](../so-do/ad-ai-tutor.png)

Backend gửi ngữ cảnh câu hỏi, code và đáp án; API key giữ phía máy chủ. Nội dung AI là hỗ trợ tham khảo, cần đối chiếu với lý thuyết và kết quả chạy.


---

## 4.5. Hoạt động xuất bản và OTA

Hình SP04.6 Luồng xuất bản giáo trình

![Hình SP04.6 Luồng xuất bản giáo trình](../so-do/ad-xuat-ban.png)

Xuất bản thành công tạo revision mới. Ứng dụng tải nội dung khi kiểm tra cập nhật; việc xuất bản không đồng nghĩa mọi thiết bị nhận ngay bản mới.


---

## 5. Đối chiếu yêu cầu với mã nguồn

| Nhóm | Thành phần đối chiếu | Kết luận rà soát |
| --- | --- | --- |
| Tài khoản | AuthViewModel; AuthRepository; authRoutes.js | Có thành phần Android/backend cho xác thực và chế độ khách. |
| Bài học và cẩm nang | LessonViewModel; ChapterTheoryData; assets/lessons | Có dữ liệu chương/bài/câu hỏi; có lý thuyết và ví dụ. |
| Terminal và AI | LearningToolsViewModel; ApiService; compilerService; aiRoutes | Có luồng gọi API. Hoạt động trực tuyến phụ thuộc cấu hình và dịch vụ ngoài. |
| Sổ lỗi và đồng bộ | MistakeReviewViewModel; ProgressSyncRepository; progressService | Có hàng đợi sự kiện và cơ chế máy chủ xác nhận. |
| Radar và Boss | AppViewModel.getUserCompetency; BossBattleViewModel | Có quy tắc tính chỉ số và luồng trận đấu; chưa đánh giá hiệu quả học tập. |
| Quản trị và OTA | public/app.js; curriculumRoutes; curriculumService; CurriculumRepository | Có biên soạn/xuất bản theo revision; cache và assets dự phòng. |
| CODE_RUN trong bài | Models.kt; curriculumService; progressService | Backend có cấu trúc; model Android chưa có testCases/questionType. Cần kiểm chứng tích hợp. |

Đối chiếu ở mức đọc mã nguồn ngày 27/10/2026, không thay thế kiểm thử tích hợp, đo hiệu năng hoặc kiểm thử trên thiết bị. Danh mục này không xác nhận các thành phần được hoàn thành trong riêng tuần 1.

### 6. SP05 Bản thảo báo cáo

Tài liệu 03_Ban_thao_bao_cao_do_an có hai trang bìa, phần đầu, tóm tắt, Chương 1 và Chương 2. Chương 3–5 bố trí các mục để cập nhật theo quá trình thực hiện; kết quả kiểm thử, APK, slide và poster thuộc các đợt sau.


---

## TÀI LIỆU THAM KHẢO

[1] Sololearn. Giới thiệu khóa học và môi trường thực hành. https://www.sololearn.com/en/. Truy cập ngày 27/10/2026.

[2] Mimo. Giới thiệu lộ trình học và hướng dẫn bằng AI. https://mimo.org/. Truy cập ngày 27/10/2026.

[3] W3Schools. Python Tutorial. https://www.w3schools.com/python/. Truy cập ngày 27/10/2026.

[4] W3Schools. C Tutorial. https://www.w3schools.com/c/. Truy cập ngày 27/10/2026.

[5] Python Software Foundation. The Python Tutorial phiên bản 3.12. https://docs.python.org/3.12/tutorial/. Truy cập ngày 27/10/2026.

[6] GNU Project. The GNU C Reference Manual. https://www.gnu.org/software/gnu-c-manual/gnu-c-manual.html. Truy cập ngày 27/10/2026.

[7] Google. Hướng dẫn kiến trúc ứng dụng Android. https://developer.android.com/topic/architecture. Truy cập ngày 27/10/2026.

[13] Object Management Group. Đặc tả UML 2.5.1. https://www.omg.org/spec/UML/2.5.1. Truy cập ngày 27/10/2026.

Nguồn nội bộ: đề cương chi tiết do sinh viên cung cấp; README.md; app/src/main/assets/lessons; app/src/main/java/com/example/data/Models.kt; các ViewModel, Repository và route/service được nêu trong mục 5.
