package com.example.data

// ============================================================================
// FILE: BugHuntQuestionBank.kt
// MÔ TẢ: Ngân hàng câu hỏi "Truy tìm dòng lỗi" cho Bug Hunt (Python và C).
// LƯU Ý: File này được sinh tự động từ gen_bughunt.py đồng bộ với server/data/bug_hunt_catalog.json.
// ============================================================================

object BugHuntQuestionBank {
    val ALL: List<BugHuntQuestion> = listOf(
        BugHuntQuestion(
            id = "bh_py_01",
            language = "python",
            level = 1,
            title = "Khai báo hàm",
            code = "def calculate_sum(a, b)\n    return a + b\nprint(calculate_sum(3, 4))",
            buggyLine = 1,
            bugName = "Thiếu dấu hai chấm ':'",
            explanation = "Định nghĩa hàm trong Python bắt buộc kết thúc bằng dấu hai chấm ':'. Sửa thành 'def calculate_sum(a, b):'."
        ),
        BugHuntQuestion(
            id = "bh_py_02",
            language = "python",
            level = 1,
            title = "Cấu trúc rẽ nhánh",
            code = "x = 10\nif x > 5\n    print(\"Lớn hơn 5\")",
            buggyLine = 2,
            bugName = "Thiếu dấu hai chấm ':'",
            explanation = "Mệnh đề if trong Python bắt buộc có dấu hai chấm ':'. Sửa thành 'if x > 5:'."
        ),
        BugHuntQuestion(
            id = "bh_py_03",
            language = "python",
            level = 1,
            title = "Khai báo chuỗi",
            code = "greeting = \"Xin chào'\nprint(greeting)",
            buggyLine = 1,
            bugName = "Dấu nháy đóng mở không khớp",
            explanation = "Chuỗi mở bằng nháy kép (\") thì phải đóng bằng nháy kép (\")."
        ),
        BugHuntQuestion(
            id = "bh_py_04",
            language = "python",
            level = 1,
            title = "Vòng lặp for",
            code = "for i in range(5)\n    print(i)",
            buggyLine = 1,
            bugName = "Thiếu dấu hai chấm ':'",
            explanation = "Dòng lặp for phải kết thúc bằng dấu hai chấm ':'. Sửa thành 'for i in range(5):'."
        ),
        BugHuntQuestion(
            id = "bh_py_05",
            language = "python",
            level = 1,
            title = "Quy tắc đặt tên biến",
            code = "1st_score = 95\nprint(1st_score)",
            buggyLine = 1,
            bugName = "Tên biến bắt đầu bằng số",
            explanation = "Tên biến trong Python không được bắt đầu bằng chữ số. Nên đổi thành 'score_1st' hoặc 'first_score'."
        ),
        BugHuntQuestion(
            id = "bh_py_06",
            language = "python",
            level = 1,
            title = "Cộng kiểu dữ liệu",
            code = "age = 20\ntext = \"Tuổi: \" + age\nprint(text)",
            buggyLine = 2,
            bugName = "Cộng chuỗi với số nguyên (TypeError)",
            explanation = "Không thể nối chuỗi str với int trực tiếp. Sửa thành 'str(age)'."
        ),
        BugHuntQuestion(
            id = "bh_py_07",
            language = "python",
            level = 1,
            title = "Gọi hàm print",
            code = "print(\"Xin chào bạn\"\nprint(\"CodeLingo\")",
            buggyLine = 1,
            bugName = "Thiếu dấu ngoặc đóng ')'",
            explanation = "Lời gọi hàm print ở dòng 1 thiếu dấu ngoặc đóng ')'."
        ),
        BugHuntQuestion(
            id = "bh_py_08",
            language = "python",
            level = 1,
            title = "Thụt lề khối lệnh",
            code = "score = 85\nif score >= 80:\nprint(\"Chúc mừng qua môn!\")",
            buggyLine = 3,
            bugName = "Lỗi thụt lề (IndentationError)",
            explanation = "Thân của khối lệnh if bắt buộc phải được thụt lề vào trong ít nhất 4 khoảng trắng."
        ),
        BugHuntQuestion(
            id = "bh_py_09",
            language = "python",
            level = 2,
            title = "Chỉ số danh sách",
            code = "items = [\"Python\", \"C\", \"Rust\"]\nprint(items[3])",
            buggyLine = 2,
            bugName = "Truy cập ngoài phạm vi (IndexError)",
            explanation = "List có 3 phần tử chỉ có chỉ số từ 0 đến 2. Truy cập items[3] sẽ quăng lỗi IndexError."
        ),
        BugHuntQuestion(
            id = "bh_py_10",
            language = "python",
            level = 2,
            title = "Truy cập Dictionary",
            code = "user = {\"name\": \"Alex\", \"xp\": 200}\nprint(user[\"email\"])",
            buggyLine = 2,
            bugName = "Khóa không tồn tại (KeyError)",
            explanation = "Khóa 'email' không có trong từ điển. Nên dùng 'user.get(\"email\")' để an toàn."
        ),
        BugHuntQuestion(
            id = "bh_py_11",
            language = "python",
            level = 2,
            title = "Phép chia cho 0",
            code = "total = 100\ncount = 0\naverage = total / count\nprint(average)",
            buggyLine = 3,
            bugName = "Chia cho số 0 (ZeroDivisionError)",
            explanation = "Không thể chia một số cho 0 trong Python. Cần kiểm tra 'if count != 0:' trước khi chia."
        ),
        BugHuntQuestion(
            id = "bh_py_12",
            language = "python",
            level = 2,
            title = "Ép kiểu chuỗi sang số",
            code = "raw_input = \"abc\"\nnumber = int(raw_input)\nprint(number * 2)",
            buggyLine = 2,
            bugName = "Chuỗi không phải số (ValueError)",
            explanation = "Hàm int() không thể chuyển đổi chuỗi chữ cái 'abc' sang số nguyên."
        ),
        BugHuntQuestion(
            id = "bh_py_13",
            language = "python",
            level = 2,
            title = "Gọi hàm thiếu tham số",
            code = "def multiply(x, y):\n    return x * y\nresult = multiply(5)\nprint(result)",
            buggyLine = 3,
            bugName = "Thiếu đối số bắt buộc (TypeError)",
            explanation = "Hàm multiply yêu cầu 2 tham số x và y nhưng dòng 3 chỉ truyền 1 đối số."
        ),
        BugHuntQuestion(
            id = "bh_py_14",
            language = "python",
            level = 2,
            title = "Gọi phương thức trên None",
            code = "user_profile = None\nprint(user_profile.upper())",
            buggyLine = 2,
            bugName = "Gọi thuộc tính trên None (AttributeError)",
            explanation = "user_profile mang giá trị None, không có phương thức .upper()."
        ),
        BugHuntQuestion(
            id = "bh_py_15",
            language = "python",
            level = 2,
            title = "Phương thức của List",
            code = "scores = [8, 9, 7]\nscores.push(10)\nprint(scores)",
            buggyLine = 2,
            bugName = "Phương thức không tồn tại (AttributeError)",
            explanation = "List trong Python dùng .append() để thêm phần tử, không có phương thức .push()."
        ),
        BugHuntQuestion(
            id = "bh_py_16",
            language = "python",
            level = 2,
            title = "Vòng lặp vô hạn",
            code = "count = 5\nwhile count > 0:\n    print(count)\n    count += 1",
            buggyLine = 4,
            bugName = "Tăng biến đếm sai hướng (Loop vô hạn)",
            explanation = "Để dừng khi count <= 0, biến đếm phải giảm 'count -= 1' thay vì tăng '+='."
        ),
        BugHuntQuestion(
            id = "bh_py_17",
            language = "python",
            level = 3,
            title = "Hàm đệ quy",
            code = "def factorial(n):\n    return n * factorial(n - 1)\nprint(factorial(5))",
            buggyLine = 2,
            bugName = "Thiếu điều kiện dừng (RecursionError)",
            explanation = "Hàm đệ quy thiếu điều kiện cơ sở (n <= 1 return 1) khiến Call Stack bị tràn."
        ),
        BugHuntQuestion(
            id = "bh_py_18",
            language = "python",
            level = 3,
            title = "Phạm vi biến toàn cục",
            code = "counter = 0\ndef increment():\n    counter += 1\nincrement()",
            buggyLine = 3,
            bugName = "Sửa biến toàn cục (UnboundLocalError)",
            explanation = "Để gán lại biến toàn cục bên trong hàm, cần khai báo 'global counter' ở dòng trước."
        ),
        BugHuntQuestion(
            id = "bh_py_19",
            language = "python",
            level = 3,
            title = "Sửa list khi đang lặp",
            code = "numbers = [1, 2, 3, 4, 5]\nfor num in numbers:\n    numbers.remove(num)\nprint(numbers)",
            buggyLine = 3,
            bugName = "Xóa phần tử khi đang lặp for",
            explanation = "Sửa đổi (mutate) danh sách trong khi đang lặp làm nhảy cóc chỉ số và gây sai lệch kết quả."
        ),
        BugHuntQuestion(
            id = "bh_py_20",
            language = "python",
            level = 3,
            title = "Toán học nâng cao",
            code = "import math\nvalue = -9\nresult = math.sqrt(value)\nprint(result)",
            buggyLine = 3,
            bugName = "Căn bậc hai số âm (ValueError)",
            explanation = "math.sqrt() không nhận số âm. Cần dùng thư viện cmath nếu làm việc với số phức."
        ),
        BugHuntQuestion(
            id = "bh_py_21",
            language = "python",
            level = 3,
            title = "Gán giá trị vào Tuple",
            code = "coords = (10, 20, 30)\ncoords[0] = 99\nprint(coords)",
            buggyLine = 2,
            bugName = "Gán phần tử Tuple (TypeError)",
            explanation = "Tuple là kiểu dữ liệu bất biến (immutable), không thể thay đổi giá trị phần tử sau khi tạo."
        ),
        BugHuntQuestion(
            id = "bh_py_22",
            language = "python",
            level = 3,
            title = "Cú pháp phân tích JSON",
            code = "import json\ndata = json.loads(\"{'id': 1}\")\nprint(data)",
            buggyLine = 2,
            bugName = "Chuỗi JSON sai chuẩn (JSONDecodeError)",
            explanation = "Chuẩn JSON bắt buộc dùng nháy kép (\"key\": \"value\") cho tên trường và chuỗi."
        ),
        BugHuntQuestion(
            id = "bh_py_23",
            language = "python",
            level = 3,
            title = "Chỉ số của Set",
            code = "unique_tags = {\"python\", \"c\", \"code\"}\nfirst_tag = unique_tags[0]\nprint(first_tag)",
            buggyLine = 2,
            bugName = "Truy cập index trên Set (TypeError)",
            explanation = "Tập hợp Set không có thứ tự và không hỗ trợ truy cập bằng chỉ mục index."
        ),
        BugHuntQuestion(
            id = "bh_py_24",
            language = "python",
            level = 3,
            title = "Mở file không tồn tại",
            code = "f = open(\"khong_ton_tai.txt\", \"r\")\ncontent = f.read()\nprint(content)",
            buggyLine = 1,
            bugName = "File không tồn tại (FileNotFoundError)",
            explanation = "Mở file với chế độ 'r' khi file chưa tồn tại sẽ gây lỗi FileNotFoundError. Cần dùng try-except."
        ),
        BugHuntQuestion(
            id = "bh_c_01",
            language = "c",
            level = 1,
            title = "Dấu chấm phẩy",
            code = "#include <stdio.h>\nint main() {\n    printf(\"Hello CodeLingo\")\n    return 0;\n}",
            buggyLine = 3,
            bugName = "Thiếu dấu chấm phẩy ';'",
            explanation = "Mọi câu lệnh trong C bắt buộc kết thúc bằng dấu chấm phẩy ';'. Dòng printf thiếu ';'."
        ),
        BugHuntQuestion(
            id = "bh_c_02",
            language = "c",
            level = 1,
            title = "Khai báo kiểu dữ liệu",
            code = "#include <stdio.h>\nint main() {\n    int age = \"Hai mươi\";\n    return 0;\n}",
            buggyLine = 3,
            bugName = "Gán chuỗi vào biến int (Type clash)",
            explanation = "Kiểu int chỉ nhận số nguyên, không thể gán trực tiếp con trỏ chuỗi ký tự char*."
        ),
        BugHuntQuestion(
            id = "bh_c_03",
            language = "c",
            level = 1,
            title = "Tên định danh biến",
            code = "#include <stdio.h>\nint main() {\n    int 1st_rank = 1;\n    return 0;\n}",
            buggyLine = 3,
            bugName = "Tên biến bắt đầu bằng số",
            explanation = "Trong C, tên định danh không được bắt đầu bằng chữ số. Nên đổi thành 'rank_1st'."
        ),
        BugHuntQuestion(
            id = "bh_c_04",
            language = "c",
            level = 1,
            title = "Ký tự đơn char",
            code = "#include <stdio.h>\nint main() {\n    char c = 'ABC';\n    return 0;\n}",
            buggyLine = 3,
            bugName = "Gán nhiều ký tự vào char",
            explanation = "Dấu nháy đơn '...' chỉ chứa 1 ký tự duy nhất. Chuỗi nhiều ký tự phải dùng nháy kép \"...\"."
        ),
        BugHuntQuestion(
            id = "bh_c_05",
            language = "c",
            level = 1,
            title = "Thư viện tiêu chuẩn",
            code = "int main() {\n    printf(\"Tong: %d\\n\", 10);\n    return 0;\n}",
            buggyLine = 2,
            bugName = "Thiếu header thư viện stdio.h",
            explanation = "Hàm printf yêu cầu khai báo `#include <stdio.h>` ở đầu file để compiler nhận diện."
        ),
        BugHuntQuestion(
            id = "bh_c_06",
            language = "c",
            level = 1,
            title = "Kết thúc lệnh",
            code = "#include <stdio.h>\nint main() {\n    int x = 5\n    int y = 10;\n    return 0;\n}",
            buggyLine = 3,
            bugName = "Thiếu dấu chấm phẩy ';'",
            explanation = "Khai báo biến 'int x = 5' thiếu dấu chấm phẩy ';' ở cuối dòng."
        ),
        BugHuntQuestion(
            id = "bh_c_07",
            language = "c",
            level = 1,
            title = "Kiểu trả về hàm",
            code = "#include <stdio.h>\nvoid print_message() {\n    printf(\"Done\");\n    return 100;\n}",
            buggyLine = 4,
            bugName = "Hàm void trả về giá trị",
            explanation = "Hàm có kiểu trả về là 'void' thì không được phép trả về giá trị (return 100;)."
        ),
        BugHuntQuestion(
            id = "bh_c_08",
            language = "c",
            level = 1,
            title = "Phép chia cho 0",
            code = "#include <stdio.h>\nint main() {\n    int a = 10, b = 0;\n    int c = a / b;\n    return 0;\n}",
            buggyLine = 4,
            bugName = "Chia cho số 0 (Division by zero)",
            explanation = "Phép chia cho 0 tại dòng 4 gây crash chương trình khi thực thi."
        ),
        BugHuntQuestion(
            id = "bh_c_09",
            language = "c",
            level = 2,
            title = "Nhập liệu với scanf",
            code = "#include <stdio.h>\nint main() {\n    int age;\n    scanf(\"%d\", age);\n    return 0;\n}",
            buggyLine = 4,
            bugName = "Thiếu toán tử địa chỉ '&'",
            explanation = "scanf cần con trỏ vùng nhớ để lưu dữ liệu. Truyền 'age' thay vì '&age' gây ghi đè bộ nhớ rác."
        ),
        BugHuntQuestion(
            id = "bh_c_10",
            language = "c",
            level = 2,
            title = "Con trỏ rỗng NULL",
            code = "#include <stdio.h>\nint main() {\n    int *ptr = NULL;\n    *ptr = 100;\n    return 0;\n}",
            buggyLine = 4,
            bugName = "Ghi vào con trỏ NULL (Segfault)",
            explanation = "ptr đang trỏ vào địa chỉ 0x0 (NULL). Phép gán '*ptr = 100' gây lỗi Segmentation Fault."
        ),
        BugHuntQuestion(
            id = "bh_c_11",
            language = "c",
            level = 2,
            title = "Chỉ số mảng vượt biên",
            code = "#include <stdio.h>\nint main() {\n    int arr[3] = {10, 20, 30};\n    printf(\"%d\", arr[5]);\n    return 0;\n}",
            buggyLine = 4,
            bugName = "Truy cập mảng ngoài phạm vi",
            explanation = "Mảng arr chỉ có 3 phần tử (index 0 đến 2). Truy cập arr[5] là đọc vùng nhớ không xác định."
        ),
        BugHuntQuestion(
            id = "bh_c_12",
            language = "c",
            level = 2,
            title = "Nhầm toán tử gán",
            code = "#include <stdio.h>\nint main() {\n    int status = 1;\n    if (status = 0) {\n        printf(\"Active\");\n    }\n    return 0;\n}",
            buggyLine = 4,
            bugName = "Dùng nhầm '=' thay vì '=='",
            explanation = "Biểu thức 'status = 0' là phép gán giá trị 0 cho status (luôn false), không phải so sánh '=='."
        ),
        BugHuntQuestion(
            id = "bh_c_13",
            language = "c",
            level = 2,
            title = "Tràn bộ nhớ chuỗi",
            code = "#include <stdio.h>\n#include <string.h>\nint main() {\n    char buf[4];\n    strcpy(buf, \"CodeLingo\");\n    return 0;\n}",
            buggyLine = 5,
            bugName = "Tràn bộ đệm (Buffer Overflow)",
            explanation = "buf chỉ có 4 bytes nhưng 'CodeLingo' cần ít nhất 10 bytes (kèm '\\0'). strcpy gây ghi đè tràn bộ nhớ."
        ),
        BugHuntQuestion(
            id = "bh_c_14",
            language = "c",
            level = 2,
            title = "Vòng lặp rỗng vô hạn",
            code = "#include <stdio.h>\nint main() {\n    int count = 0;\n    while (count < 5);\n    {\n        count++;\n    }\n    return 0;\n}",
            buggyLine = 4,
            bugName = "Dấu ';' sau while gây loop vô hạn",
            explanation = "Dấu ';' ngay sau while làm thân vòng lặp thành rỗng; biến count mãi mãi là 0 và chương trình bị treo."
        ),
        BugHuntQuestion(
            id = "bh_c_15",
            language = "c",
            level = 2,
            title = "Sửa biến hằng const",
            code = "#include <stdio.h>\nint main() {\n    const int LIMIT = 50;\n    LIMIT = 100;\n    return 0;\n}",
            buggyLine = 4,
            bugName = "Gán lại giá trị biến const",
            explanation = "Biến được khai báo bằng 'const' là hằng số chỉ đọc, không thể gán lại giá trị mới."
        ),
        BugHuntQuestion(
            id = "bh_c_16",
            language = "c",
            level = 2,
            title = "Giải phóng bộ nhớ 2 lần",
            code = "#include <stdlib.h>\nint main() {\n    int *p = malloc(sizeof(int));\n    free(p);\n    free(p);\n    return 0;\n}",
            buggyLine = 5,
            bugName = "Lỗi giải phóng 2 lần (Double Free)",
            explanation = "Gọi free(p) 2 lần liên tiếp làm hỏng bảng quản lý vùng nhớ Heap và gây crash chương trình."
        ),
        BugHuntQuestion(
            id = "bh_c_17",
            language = "c",
            level = 3,
            title = "Sử dụng sau khi free",
            code = "#include <stdlib.h>\nint main() {\n    int *p = malloc(sizeof(int));\n    free(p);\n    *p = 50;\n    return 0;\n}",
            buggyLine = 5,
            bugName = "Truy cập sau khi giải phóng (Use-After-Free)",
            explanation = "Sau khi free(p), vùng nhớ đã bị thu hồi. Ghi vào '*p = 50' là lỗi Use-After-Free nguy hiểm."
        ),
        BugHuntQuestion(
            id = "bh_c_18",
            language = "c",
            level = 3,
            title = "Trả về con trỏ Stack",
            code = "#include <stdio.h>\nint* get_data() {\n    int local_num = 99;\n    return &local_num;\n}",
            buggyLine = 4,
            bugName = "Trả về địa chỉ biến cục bộ (Dangling pointer)",
            explanation = "local_num là biến trên Stack sẽ bị hủy ngay khi hàm kết thúc; địa chỉ trả về trở thành con trỏ hoang."
        ),
        BugHuntQuestion(
            id = "bh_c_19",
            language = "c",
            level = 3,
            title = "Sửa String Literal",
            code = "#include <stdio.h>\nint main() {\n    char *str = \"readonly\";\n    str[0] = 'R';\n    return 0;\n}",
            buggyLine = 4,
            bugName = "Ghi vào hằng chuỗi chỉ đọc",
            explanation = "Chuỗi \"readonly\" được lưu trong vùng nhớ chỉ đọc (Read-only data segment). Ghi đè vào str[0] gây crash."
        ),
        BugHuntQuestion(
            id = "bh_c_20",
            language = "c",
            level = 3,
            title = "Vòng lặp unsigned int",
            code = "#include <stdio.h>\nint main() {\n    unsigned int i;\n    for (i = 5; i >= 0; i--) {\n        printf(\"%u\", i);\n    }\n    return 0;\n}",
            buggyLine = 4,
            bugName = "unsigned int luôn >= 0 (Loop vô tận)",
            explanation = "Kiểu unsigned int không bao giờ âm; khi i = 0 thì i-- tràn số về 4294967295 khiến điều kiện luôn đúng."
        ),
        BugHuntQuestion(
            id = "bh_c_21",
            language = "c",
            level = 3,
            title = "So sánh số thực float",
            code = "#include <stdio.h>\nint main() {\n    float x = 0.0f;\n    while (x != 1.0f) {\n        x += 0.1f;\n    }\n    return 0;\n}",
            buggyLine = 4,
            bugName = "So sánh chính xác số float (Loop vô tận)",
            explanation = "0.1 trong hệ nhị phân có sai số dấu phẩy động; x không bao giờ bằng đúng 1.0f dẫn đến vòng lặp vô tận."
        ),
        BugHuntQuestion(
            id = "bh_c_22",
            language = "c",
            level = 3,
            title = "Con trỏ vượt mảng",
            code = "#include <stdio.h>\nint main() {\n    int a[2] = {1, 2};\n    int *p = a;\n    p += 10;\n    printf(\"%d\", *p);\n    return 0;\n}",
            buggyLine = 5,
            bugName = "Dereference con trỏ ngoài biên mảng",
            explanation = "Con trỏ dịch chuyển 10 vị trí (p += 10) nằm ngoài kích thước mảng a (2 phần tử), gây đọc vùng nhớ rác."
        ),
        BugHuntQuestion(
            id = "bh_c_23",
            language = "c",
            level = 3,
            title = "Biến chưa khởi tạo",
            code = "#include <stdio.h>\nint main() {\n    int uninit_var;\n    printf(\"%d\", uninit_var + 10);\n    return 0;\n}",
            buggyLine = 4,
            bugName = "Đọc biến cục bộ chưa khởi tạo",
            explanation = "Biến uninit_var chưa được gán giá trị mang dữ liệu rác ngẫu nhiên trên ngăn xếp Stack."
        ),
        BugHuntQuestion(
            id = "bh_c_24",
            language = "c",
            level = 3,
            title = "Đệ quy không điểm dừng",
            code = "#include <stdio.h>\nint calc_fact(int n) {\n    return n * calc_fact(n - 1);\n}",
            buggyLine = 3,
            bugName = "Đệ quy thiếu điều kiện dừng cơ sở",
            explanation = "Hàm gọi đệ quy vô hạn mà không có điều kiện cơ sở (if n <= 1 return 1;), gây tràn ngăn xếp Stack Overflow."
        )
    )

    fun forLanguage(language: String): List<BugHuntQuestion> =
        ALL.filter { it.language.equals(language, ignoreCase = true) }
}
