package com.example.data

object PythonLessonData {
    val pythonChapters = listOf(
        Chapter(
            id = "py_ch1",
            title = "Chương 1: Biến số & Nhập xuất",
            subtitle = "Khai phá cú pháp & Variables",
            lessons = listOf(
                Lesson(
                    id = "py_l1_1",
                    title = "Bài 1.1: Trống đồng Hello World",
                    description = "Cùng viết chương trình Python đầu tiên và làm quen với cú pháp in dữ liệu ra terminal.",
                    questions = listOf(
                        Question(
                            id = "py_q1_1_1",
                            questionText = "Chương trình sau đây sẽ in ra kết quả gì trên màn hình?",
                            codeSnippet = "print(\"CodeLingo\")",
                            options = listOf("CodeLingo", "\"CodeLingo\"", "error", "Không in ra gì cả"),
                            correctAnswerIdx = 0,
                            explanation = "Trong Python, hàm print() được dùng để in chuỗi chữ ra màn hình. Hai dấu nháy kép chỉ dùng để khai báo chuỗi và sẽ không xuất hiện ở đầu ra."
                        ),
                        Question(
                            id = "py_q1_1_2",
                            questionText = "Đọc đoạn code sau và tìm kết quả đúng:",
                            codeSnippet = "print(\"Python\" + \"3\")",
                            options = listOf("Python + 3", "Python 3", "Python3", "error: không thể ghép chữ và số"),
                            correctAnswerIdx = 2,
                            explanation = "Phép toán cộng (+) giữa hai chuỗi chữ \"Python\" và \"3\" là phép ghép chuỗi liên tiếp (String Concatenation), kết quả thu được là \"Python3\" khít nhau."
                        ),
                        Question(
                            id = "py_q1_1_3",
                            questionText = "Đoạn code nào sau đây bị lỗi cú pháp trong Python 3?",
                            codeSnippet = "# Chọn đoạn code bị lỗi:\nOption A: print(\"Xin chao\")\nOption B: print \"Xin chao\"",
                            options = listOf("Cả A và B đều đúng", "Chỉ Option A lỗi", "Chỉ Option B lỗi", "Cả hai đều không lỗi"),
                            correctAnswerIdx = 2,
                            explanation = "Trong Python 3, hàm print() bắt buộc phải sử dụng cặp ngoặc đơn tròn (parentheses). Cách viết `print \"text\"` không có ngoặc chỉ hợp lệ ở phiên bản Python 2 cũ trở về trước."
                        ),
                        Question(
                            id = "py_q1_1_4",
                            questionText = "Làm thế nào để in ra nhiều giá trị trên cùng một dòng bằng hàm print()?",
                            codeSnippet = "print(\"Hello\", \"World\")",
                            options = listOf("Hello World", "HelloWorld", "Hello,World", "Báo lỗi"),
                            correctAnswerIdx = 0,
                            explanation = "Khi truyền nhiều tham số vào hàm print() cách nhau bởi dấu phẩy, Python sẽ mặc định in chúng ra và cách nhau bởi một khoảng trắng."
                        ),
                        Question(
                            id = "py_q1_1_5",
                            questionText = "Ký tự nào được dùng để comment (chú thích) một dòng trong Python?",
                            codeSnippet = "... Đây là chú thích",
                            options = listOf("//", "/*", "#", "--"),
                            correctAnswerIdx = 2,
                            explanation = "Trong Python, dấu thăng `#` được sử dụng để bắt đầu một dòng chú thích. Trình thông dịch sẽ bỏ qua mọi thứ sau dấu `#` trên dòng đó."
                        ),
                        Question(
                            id = "py_q1_1_6",
                            questionText = "Kết quả của đoạn mã sau là gì?",
                            codeSnippet = "print(5 + 3)",
                            options = listOf("\"5 + 3\"", "53", "8", "5 + 3"),
                            correctAnswerIdx = 2,
                            explanation = "Bên trong hàm print không có dấu ngoặc kép, do đó Python sẽ thực hiện phép toán số học cộng 5 và 3 trước, sau đó in ra kết quả là 8."
                        ),
                        Question(
                            id = "py_q1_1_7",
                            questionText = "Làm sao để in xuống dòng mới ngay trong một chuỗi?",
                            codeSnippet = "print(\"Dòng 1...Dòng 2\")",
                            options = listOf("\\n", "\\t", "/n", "endl"),
                            correctAnswerIdx = 0,
                            explanation = "Ký tự điều khiển `\\n` (newline) được chèn vào chuỗi để yêu cầu con trỏ văn bản xuống dòng."
                        ),
                        Question(
                            id = "py_q1_1_8",
                            questionText = "Cú pháp nào sau đây in ra chuỗi chứa dấu nháy kép một cách hợp lệ?",
                            codeSnippet = "",
                            options = listOf("print(\"Anh ấy nói \"Xin chào\"\")", "print('Anh ấy nói \"Xin chào\"')", "print(\"Anh ấy nói 'Xin chào\")", "Tất cả đều sai"),
                            correctAnswerIdx = 1,
                            explanation = "Để in ra dấu nháy kép bên trong chuỗi, cách dễ nhất là bao bọc toàn bộ chuỗi đó bằng dấu nháy đơn `'...'`."
                        ),
                        Question(
                            id = "py_q1_1_9",
                            questionText = "GÕ PHÍM: Gõ đúng lệnh để in ra chữ Hello (có ngoặc và dấu nháy kép).",
                            codeSnippet = "...",
                            options = listOf("print(\"Hello\")"),
                            correctAnswerIdx = -1,
                            explanation = "Trong Python 3, bạn dùng print(\"Hello\") để in chữ Hello ra màn hình."
                        ),
                        Question(
                            id = "py_q1_1_10",
                            questionText = "GÕ PHÍM: Xóa khoảng trắng thừa và sửa lỗi cú pháp cho đoạn lệnh bị thiếu đóng ngoặc sau (chỉ gõ lại dòng lệnh đúng).",
                            codeSnippet = "print  (   \"Python\"   ",
                            options = listOf("print(\"Python\")"),
                            correctAnswerIdx = -1,
                            explanation = "Lệnh đúng là print(\"Python\") - không có khoảng trắng thừa và phải đóng ngoặc tròn."
                        )
                    )
                ),
                Lesson(
                    id = "py_l1_2",
                    title = "Bài 1.2: Biến số đa năng",
                    description = "Tìm hiểu cách khai báo biến, cơ chế tự động nhận dạng kiểu dữ liệu (Dynamic Typing) tiện lợi của Python.",
                    questions = listOf(
                        Question(
                            id = "py_q1_2_1",
                            questionText = "Biến x trong đoạn code sau thuộc kiểu dữ liệu nào?",
                            codeSnippet = "x = 99",
                            options = listOf("float (Số thực)", "int (Số nguyên)", "str (Chuỗi văn bản)", "bool (Đúng/Sai)"),
                            correctAnswerIdx = 1,
                            explanation = "Số nguyên không chứa dấu chấm thập phân được Python tự động gán kiểu số nguyên (int)."
                        ),
                        Question(
                            id = "py_q1_2_2",
                            questionText = "Giá trị in ra của biến y sau khi chạy đoạn mã dưới đây là bao nhiêu?",
                            codeSnippet = "x = 10\ny = x + 5\nx = 20\nprint(y)",
                            options = listOf("10", "15", "25", "20"),
                            correctAnswerIdx = 1,
                            explanation = "Biến y được tính toán là x + 5 = 10 + 5 = 15. Việc thay đổi x = 20 sau đó không ảnh hưởng tới biến y đã được gán giá trị trước đó."
                        ),
                        Question(
                            id = "py_q1_2_3",
                            questionText = "Đoạn code nào gán lại thành công biến x từ số thành chữ mà không bị lỗi biên dịch?",
                            codeSnippet = "x = 10\nx = \"Chào bạn!\"\nprint(x)",
                            options = listOf("Bị lỗi vì kiểu dữ liệu không thể thay đổi", "Chạy bình thường, in ra \"Chào bạn!\"", "Chỉ gán được số thực", "Phải dùng từ khóa var"),
                            correctAnswerIdx = 1,
                            explanation = "Python sử dụng cơ chế Dynamic Typing: biến số có thể đổi từ kiểu dữ liệu này sang kiểu dữ liệu khác một cách hoàn toàn tự do trong vòng đời chạy."
                        ),
                        Question(
                            id = "py_q1_2_4",
                            questionText = "Tên biến nào sau đây là KHÔNG hợp lệ trong Python?",
                            codeSnippet = "",
                            options = listOf("my_var", "_myVar", "2nd_var", "var2"),
                            correctAnswerIdx = 2,
                            explanation = "Tên biến trong Python không được phép bắt đầu bằng một chữ số. `2nd_var` vi phạm quy tắc này."
                        ),
                        Question(
                            id = "py_q1_2_5",
                            questionText = "Cách gán nhiều biến cùng lúc nào là chuẩn trong Python?",
                            codeSnippet = "",
                            options = listOf("a, b = 1, 2", "a = 1, b = 2", "a: 1, b: 2", "let a=1, b=2"),
                            correctAnswerIdx = 0,
                            explanation = "Python hỗ trợ Multiple Assignment, cho phép gán `a, b = 1, 2` rất ngắn gọn và rõ ràng."
                        ),
                        Question(
                            id = "py_q1_2_6",
                            questionText = "Hàm nào được dùng để kiểm tra kiểu dữ liệu của một biến?",
                            codeSnippet = "x = 5.5\nprint(...(x))",
                            options = listOf("typeof", "type", "check_type", "is_type"),
                            correctAnswerIdx = 1,
                            explanation = "Hàm `type()` là hàm tích hợp sẵn của Python để kiểm tra và trả về kiểu dữ liệu của một biến hoặc giá trị."
                        ),
                        Question(
                            id = "py_q1_2_7",
                            questionText = "Đoạn code sau in ra gì?",
                            codeSnippet = "a = 5\nb = 2\nprint(a / b)",
                            options = listOf("2", "2.5", "2.0", "Lỗi chia không nguyên"),
                            correctAnswerIdx = 1,
                            explanation = "Phép chia `/` trong Python 3 luôn trả về một số thực (float), do đó 5 / 2 = 2.5."
                        ),
                        Question(
                            id = "py_q1_2_8",
                            questionText = "Toán tử nào lấy phần dư của phép chia?",
                            codeSnippet = "print(10 ... 3)",
                            options = listOf("/", "//", "%", "**"),
                            correctAnswerIdx = 2,
                            explanation = "Toán tử `%` (modulo) dùng để chia lấy phần dư. 10 chia 3 dư 1, nên `10 % 3` bằng 1."
                        ),
                        Question(
                            id = "py_q1_2_9",
                            questionText = "GÕ PHÍM: Khai báo một biến tên là age và gán cho nó giá trị 25.",
                            codeSnippet = "...",
                            options = listOf("age = 25"),
                            correctAnswerIdx = -1,
                            explanation = "Trong Python bạn chỉ cần ghi tên biến = giá trị."
                        )
                    )
                ),
                Lesson(
                    id = "py_l1_3",
                    title = "Bài 1.3: Ép kiểu (Type Casting)",
                    description = "Học cách chuyển đổi linh hoạt giữa chữ và số, số nguyên và số thực trong Python.",
                    questions = listOf(
                        Question(
                            id = "py_q1_3_1",
                            questionText = "Hàm nào sau đây dùng để ép một chuỗi ký tự chứa số thành kiểu số nguyên (int)?",
                            codeSnippet = "tuoi = \"20\"\ntuoi_so = ... (tuoi)",
                            options = listOf("int()", "str()", "float()", "parse()"),
                            correctAnswerIdx = 0,
                            explanation = "Hàm `int()` được dùng để chuyển đổi các kiểu dữ liệu khác thành số nguyên."
                        ),
                        Question(
                            id = "py_q1_3_2",
                            questionText = "Kết quả của đoạn code sau là bao nhiêu?",
                            codeSnippet = "print(int(3.99))",
                            options = listOf("4", "3.99", "3", "Lỗi"),
                            correctAnswerIdx = 2,
                            explanation = "Khi ép kiểu số thực sang số nguyên bằng `int()`, Python chỉ lấy phần nguyên và chặt bỏ hoàn toàn phần thập phân, không thực hiện làm tròn số."
                        ),
                        Question(
                            id = "py_q1_3_3",
                            questionText = "Hàm nào dùng để chuyển đổi dữ liệu thành kiểu số thập phân (số thực)?",
                            codeSnippet = "gia_tien = ... (\"99.99\")",
                            options = listOf("dec()", "double()", "real()", "float()"),
                            correctAnswerIdx = 3,
                            explanation = "Trong Python, số thập phân được gọi là float, do đó hàm ép kiểu tương ứng là `float()`."
                        ),
                        Question(
                            id = "py_q1_3_4",
                            questionText = "Sau khi chạy đoạn lệnh này, biến x thuộc kiểu dữ liệu gì?",
                            codeSnippet = "x = str(15)",
                            options = listOf("Số nguyên (int)", "Số thực (float)", "Chuỗi văn bản (str)", "Lỗi do sai kiểu"),
                            correctAnswerIdx = 2,
                            explanation = "Hàm `str()` nhận đầu vào là số 15 và trả về một chuỗi văn bản `\"15\"`."
                        ),
                        Question(
                            id = "py_q1_3_5",
                            questionText = "Điều gì sẽ xảy ra nếu bạn cố tình ép kiểu một chuỗi chữ cái thành số nguyên?",
                            codeSnippet = "x = int(\"Hello\")",
                            options = listOf("Báo lỗi ValueError", "Trả về giá trị 0", "Trả về độ dài chuỗi là 5", "Mã ASCII của chữ cái"),
                            correctAnswerIdx = 0,
                            explanation = "Python không thể đoán được chữ 'Hello' tương ứng với số nào, do đó nó sẽ ném ra lỗi `ValueError`."
                        ),
                        Question(
                            id = "py_q1_3_6",
                            questionText = "Đoạn code sau hoạt động hợp lệ hay sẽ báo lỗi?",
                            codeSnippet = "x = float(\"5.5\")\nprint(x + 2.0)",
                            options = listOf("In ra 7.5", "Báo lỗi cộng chuỗi", "In ra 5.52.0", "In ra 7"),
                            correctAnswerIdx = 0,
                            explanation = "Chuỗi \"5.5\" được ép kiểu thành công sang số thực 5.5, sau đó phép cộng toán học với 2.0 diễn ra bình thường cho ra 7.5."
                        ),
                        Question(
                            id = "py_q1_3_7",
                            questionText = "Làm thế nào để nối chuỗi và số mà không bị báo lỗi TypeError?",
                            codeSnippet = "nam = 2026\n# Chọn cách viết đúng:\nOption A: print(\"Năm \" + nam)\nOption B: print(\"Năm \" + str(nam))",
                            options = listOf("Option A đúng", "Option B đúng", "Cả 2 đều đúng", "Cả 2 đều sai"),
                            correctAnswerIdx = 1,
                            explanation = "Python không cho phép cộng (nối) trực tiếp chuỗi chữ với số. Bạn bắt buộc phải dùng `str(nam)` để biến số thành chuỗi trước khi nối."
                        ),
                        Question(
                            id = "py_q1_3_8",
                            questionText = "Khi ép kiểu số 0 sang boolean (Đúng/Sai), kết quả sẽ là gì?",
                            codeSnippet = "print(bool(0))",
                            options = listOf("True", "False", "None", "0"),
                            correctAnswerIdx = 1,
                            explanation = "Trong Python, số 0 luôn luôn được đánh giá là `False`. Các số khác 0 (ví dụ 1, -5) được đánh giá là `True`."
                        ),
                        Question(
                            id = "py_q1_3_9",
                            questionText = "GÕ PHÍM: Sử dụng hàm str() để chuyển đổi số 100 thành chuỗi chữ.",
                            codeSnippet = "...",
                            options = listOf("str(100)"),
                            correctAnswerIdx = -1,
                            explanation = "Hàm str() dùng để chuyển đổi mọi kiểu dữ liệu về dạng chuỗi văn bản."
                        ),
                        Question(
                            id = "py_q1_3_10",
                            questionText = "GÕ PHÍM: Dùng hàm float() ép kiểu số nguyên 5 thành số thực (kết quả mong đợi là 5.0).",
                            codeSnippet = "...",
                            options = listOf("float(5)"),
                            correctAnswerIdx = -1,
                            explanation = "Hàm float() sẽ biến số nguyên 5 thành số thập phân 5.0."
                        )
                    )
                )
            )
        ),
        Chapter(
            id = "py_ch2",
            title = "Chương 2: Điều khiển luồng",
            subtitle = "Sức mạnh rẽ nhánh If-Else",
            lessons = listOf(
                Lesson(
                    id = "py_l2_1",
                    title = "Bài 2.1: Quyết định If-Else",
                    description = "Sử dụng câu lệnh Rẽ nhánh điều kiện để điều hướng logic chương trình linh hoạt.",
                    questions = listOf(
                        Question(
                            id = "py_q2_1_1",
                            questionText = "Kết quả xuất ra của đoạn chương trình rẽ nhánh này là gì?",
                            codeSnippet = "tuoi = 16\nif tuoi >= 18:\n    print(\"Du tuoi\")\nelse:\n    print(\"Chua du tuoi\")",
                            options = listOf("Du tuoi", "Chua du tuoi", "In ra cả hai câu", "Lỗi cú pháp đè dòng"),
                            correctAnswerIdx = 1,
                            explanation = "Biến tuoi có giá trị là 16. Điều kiện tuoi >= 18 (16 >= 18) trả về False, do đó khối lệnh của nhánh `else` sẽ được nhảy vào thực thi."
                        ),
                        Question(
                            id = "py_q2_1_2",
                            questionText = "Tại sao đoạn code sau đây lại gây ra lỗi cú pháp IndentationError?",
                            codeSnippet = "if True:\nprint(\"Thanh cong\")",
                            options = listOf("Hàm print ghi sai chính tả", "Thiếu điều kiện so sánh", "Thiếu thụt lề (khoảng trắng/tab) ở câu lệnh print", "Không dùng dấu chấm phẩy"),
                            correctAnswerIdx = 2,
                            explanation = "Trong Python, thụt lề (Indentation) là bắt buộc để nhóm các khối lệnh con (Blocks). Dưới lệnh if/for/while, ta phải thụt lề 4 khoảng trắng."
                        ),
                        Question(
                            id = "py_q2_1_3",
                            questionText = "Chương trình chấm điểm sau sẽ in ra chữ cái gì?",
                            codeSnippet = "diem = 85\nif diem >= 90:\n    print(\"A\")\nelif diem >= 80:\n    print(\"B\")\nelse:\n    print(\"C\")",
                            options = listOf("A", "B", "C", "Lỗi vì dùng từ elif"),
                            correctAnswerIdx = 1,
                            explanation = "Diem là 85. Điều kiện thứ nhất (>=90) là False. Điều kiện thứ hai `elif diem >= 80` (85 >= 80) là True, nên in ra 'B' và bỏ qua các nhánh còn lại."
                        ),
                        Question(
                            id = "py_q2_1_4",
                            questionText = "Khối lệnh nào sẽ được thực thi khi điều kiện của lệnh `if` bị sai (False) và không có `elif`?",
                            codeSnippet = "",
                            options = listOf("Khối if", "Khối else", "Báo lỗi", "Dừng chương trình ngay lập tức"),
                            correctAnswerIdx = 1,
                            explanation = "Khối lệnh `else` (nếu có) sẽ luôn được thực thi khi tất cả các điều kiện `if` và `elif` phía trước đều là False."
                        ),
                        Question(
                            id = "py_q2_1_5",
                            questionText = "Một câu lệnh `if` có bắt buộc phải đi kèm với `else` không?",
                            codeSnippet = "",
                            options = listOf("Bắt buộc", "Không bắt buộc", "Chỉ bắt buộc nếu có `elif`", "Chỉ bắt buộc trong Python 3"),
                            correctAnswerIdx = 1,
                            explanation = "Câu lệnh `if` có thể đứng độc lập mà không cần `elif` hay `else`. Nếu điều kiện sai, chương trình chỉ đơn giản là bỏ qua khối lệnh `if` đó."
                        ),
                        Question(
                            id = "py_q2_1_6",
                            questionText = "Đoạn code sau in ra kết quả gì?",
                            codeSnippet = "x = 10\nif x = 10:\n    print(\"Mười\")",
                            options = listOf("Mười", "Báo lỗi SyntaxError", "Không in gì cả", "Lỗi logic"),
                            correctAnswerIdx = 1,
                            explanation = "Dấu `=` là toán tử gán, không phải toán tử so sánh. Để so sánh bằng trong câu lệnh `if`, bạn phải dùng `==`. Do đó Python sẽ báo SyntaxError."
                        ),
                        Question(
                            id = "py_q2_1_7",
                            questionText = "Trong Python, từ khóa nào sau đây được dùng để kiểm tra nhiều điều kiện kế tiếp nhau?",
                            codeSnippet = "",
                            options = listOf("else if", "elseif", "elif", "case"),
                            correctAnswerIdx = 2,
                            explanation = "Python sử dụng từ khóa `elif` (viết tắt của else if) để kiểm tra các điều kiện bổ sung nếu điều kiện trước đó sai."
                        ),
                        Question(
                            id = "py_q2_1_8",
                            questionText = "Cú pháp `if - else` viết tắt (Ternary Operator) nào sau đây là hợp lệ?",
                            codeSnippet = "",
                            options = listOf("x = 5 if a > 0 else 10", "x = if (a > 0) 5 else 10", "x = a > 0 ? 5 : 10", "x = (a > 0) ? 5 : 10"),
                            correctAnswerIdx = 0,
                            explanation = "Trong Python, toán tử ba ngôi được viết dưới dạng: `giá_trị_đúng if điều_kiện else giá_trị_sai`."
                        ),
                        Question(
                            id = "py_q2_1_9",
                            questionText = "GÕ PHÍM: Gõ lệnh if để kiểm tra xem biến x có lớn hơn 10 hay không (Nhớ có dấu hai chấm).",
                            codeSnippet = "...",
                            options = listOf("if x > 10:"),
                            correctAnswerIdx = -1,
                            explanation = "Lệnh if trong python luôn kết thúc bằng dấu hai chấm (:) ở cuối dòng."
                        )
                    )
                ),
                Lesson(
                    id = "py_l2_2",
                    title = "Bài 2.2: Phép toán so sánh logic",
                    description = "Kết hợp nhiều biểu thức so sánh logic thông qua các từ khóa and, or và not.",
                    questions = listOf(
                        Question(
                            id = "py_q2_2_1",
                            questionText = "Biểu thức Boolean sau đây trả về kết quả Đúng (True) hay Sai (False)?",
                            codeSnippet = "is_member = True\nhas_coupon = False\nallow_free = is_member or has_coupon\nprint(allow_free)",
                            options = listOf("True", "False", "None", "error"),
                            correctAnswerIdx = 0,
                            explanation = "Phép toán logic OR (hoặc) chỉ cần một trong hai vế có giá trị True là toàn bộ biểu thức sẽ trả về True. Ở đây is_member là True."
                        ),
                        Question(
                            id = "py_q2_2_2",
                            questionText = "Nhận diện xem đoạn so sánh này in ra kết quả gì?",
                            codeSnippet = "x = 12\nprint(x > 10 and x < 15)",
                            options = listOf("12", "True", "False", "error: không thể và ba thứ"),
                            correctAnswerIdx = 1,
                            explanation = "Vế trái: x > 10 (12 > 10) là True. Vế phải: x < 15 (12 < 15) là True. Phép logic AND (và) đòi hỏi cả 2 vế đều Đúng, kết quả chung là True."
                        ),
                        Question(
                            id = "py_q2_2_3",
                            questionText = "Phép toán nào đại diện cho phép so sánh 'KHÔNG bằng' (Khác nhau)?",
                            codeSnippet = "x = 5\ny = 10\nif x ... y:\n    print(\"Khac nhau\")",
                            options = listOf("!=", "==", "<>", "not"),
                            correctAnswerIdx = 0,
                            explanation = "Toán tử `!=` được sử dụng rộng rãi làm biểu tượng so sánh không bằng (khác nhau) trong Python và đa số các ngôn ngữ hiện đại."
                        ),
                        Question(
                            id = "py_q2_2_4",
                            questionText = "Kết quả của `not True` là gì?",
                            codeSnippet = "print(not True)",
                            options = listOf("True", "False", "None", "Lỗi"),
                            correctAnswerIdx = 1,
                            explanation = "Từ khóa `not` đảo ngược giá trị Boolean. `not True` sẽ trở thành `False`."
                        ),
                        Question(
                            id = "py_q2_2_5",
                            questionText = "Đoạn code sau in ra gì?",
                            codeSnippet = "print(5 > 3 or 5 < 1)",
                            options = listOf("True", "False", "Lỗi cú pháp", "None"),
                            correctAnswerIdx = 0,
                            explanation = "Vế `5 > 3` là True, vế `5 < 1` là False. Toán tử `or` chỉ cần một vế True là kết quả cuối cùng sẽ là True."
                        ),
                        Question(
                            id = "py_q2_2_6",
                            questionText = "Bạn có thể so sánh chuỗi văn bản bằng toán tử `==` không?",
                            codeSnippet = "print(\"hello\" == \"hello\")",
                            options = listOf("Có, in ra True", "Không, báo lỗi", "Có, in ra False", "Luôn in ra False vì khác địa chỉ nhớ"),
                            correctAnswerIdx = 0,
                            explanation = "Python hỗ trợ so sánh nội dung chuỗi một cách trực tiếp bằng toán tử `==`. Đoạn code trên hoàn toàn hợp lệ và trả về True."
                        ),
                        Question(
                            id = "py_q2_2_7",
                            questionText = "Đâu là cách viết gộp điều kiện hợp lệ trong Python (Chained Comparison)?",
                            codeSnippet = "",
                            options = listOf("if 10 < x && x < 20:", "if 10 < x < 20:", "if (10 < x) and (< 20):", "Không thể viết gộp"),
                            correctAnswerIdx = 1,
                            explanation = "Python có tính năng rất độc đáo cho phép viết gộp toán tử so sánh như trong toán học: `10 < x < 20`, tương đương với `10 < x and x < 20`."
                        ),
                        Question(
                            id = "py_q2_2_8",
                            questionText = "Thứ tự ưu tiên của các toán tử logic trong Python là gì?",
                            codeSnippet = "",
                            options = listOf("and -> or -> not", "not -> and -> or", "or -> and -> not", "Tính từ trái qua phải, ưu tiên bằng nhau"),
                            correctAnswerIdx = 1,
                            explanation = "Theo quy tắc ưu tiên toán tử trong Python, `not` được ưu tiên cao nhất, sau đó đến `and`, và cuối cùng là `or`."
                        ),
                        Question(
                            id = "py_q2_2_9",
                            questionText = "GÕ PHÍM: Gõ toán tử so sánh để kiểm tra biến a khác biến b.",
                            codeSnippet = "...",
                            options = listOf("a != b"),
                            correctAnswerIdx = -1,
                            explanation = "Toán tử != được dùng để kiểm tra sự khác nhau."
                        )
                    )
                )
            )
        ),
        Chapter(
            id = "py_ch3",
            title = "Chương 3: Vòng lặp siêu tốc",
            subtitle = "Cơ chế lặp For & While",
            lessons = listOf(
                Lesson(
                    id = "py_l3_1",
                    title = "Bài 3.1: Vòng lặp For",
                    description = "Học cách duyệt qua chuỗi ký tự hay thực thi một khối lệnh nhiều lần bằng vòng lặp For.",
                    questions = listOf(
                        Question(
                            id = "py_q3_1_1",
                            questionText = "Đoạn mã sau sẽ in ra các giá trị nào trên từng dòng một?",
                            codeSnippet = "for i in range(3):\n    print(i)",
                            options = listOf("1, 2, 3", "0, 1, 2", "0, 1, 2, 3", "3, 3, 3"),
                            correctAnswerIdx = 1,
                            explanation = "Hàm range(n) sinh ra dải số nguyên liên tục bắt đầu từ số 0 cho tới n-1. Do vậy, range(3) sẽ chạy vòng lặp cho i nhận các giá trị lần lượt là 0, 1, 2."
                        ),
                        Question(
                            id = "py_q3_1_2",
                            questionText = "Tính tổng của dãy lặp sau hoạt động ra sao?",
                            codeSnippet = "tong = 0\nfor x in [2, 3, 5]:\n    tong = tong + x\nprint(tong)",
                            options = listOf("0", "10", "5", "6"),
                            correctAnswerIdx = 1,
                            explanation = "Vòng lặp For sẽ lần lượt cộng từng giá trị trong danh sách [2, 3, 5] vào biến tong: 0 + 2 + 3 + 5 = 10."
                        ),
                        Question(
                            id = "py_q3_1_3",
                            questionText = "Làm sao để dừng ngay lập tức một vòng lặp For đang thực thi bất chấp điều kiện?",
                            codeSnippet = "# Chọn từ khóa thích hợp:\nfor i in range(100):\n    if i == 5:\n        ...",
                            options = listOf("stop", "break", "return", "exit"),
                            correctAnswerIdx = 1,
                            explanation = "Từ khóa `break` dùng để kết thúc và nhảy ra khỏi vòng lặp (For hoặc While) gần nhất ngay lập tức."
                        ),
                        Question(
                            id = "py_q3_1_4",
                            questionText = "Hàm `range(1, 5)` sẽ sinh ra các giá trị nào?",
                            codeSnippet = "",
                            options = listOf("1, 2, 3, 4, 5", "0, 1, 2, 3, 4", "1, 2, 3, 4", "2, 3, 4, 5"),
                            correctAnswerIdx = 2,
                            explanation = "Hàm `range(start, end)` bắt đầu từ `start` và kết thúc ở `end - 1`. Do đó `range(1, 5)` trả về 1, 2, 3, 4."
                        ),
                        Question(
                            id = "py_q3_1_5",
                            questionText = "Có thể lặp qua các ký tự của một chuỗi bằng vòng lặp For được không?",
                            codeSnippet = "for c in \"ABC\":\n    print(c)",
                            options = listOf("Không được", "Được, in ra A, B, C", "Được, in ra 0, 1, 2", "Báo lỗi Type"),
                            correctAnswerIdx = 1,
                            explanation = "Chuỗi (String) là một cấu trúc dữ liệu có thể duyệt qua được (iterable). Vòng lặp for sẽ lặp qua từng ký tự một."
                        ),
                        Question(
                            id = "py_q3_1_6",
                            questionText = "Từ khóa nào bỏ qua phần còn lại của lượt lặp hiện tại và nhảy tới lượt lặp kế tiếp?",
                            codeSnippet = "",
                            options = listOf("skip", "next", "continue", "pass"),
                            correctAnswerIdx = 2,
                            explanation = "Từ khóa `continue` dùng để bỏ qua các câu lệnh bên dưới nó trong vòng lặp và đi thẳng tới lượt lặp (iteration) tiếp theo."
                        ),
                        Question(
                            id = "py_q3_1_7",
                            questionText = "Hàm `range(0, 10, 2)` có ý nghĩa gì?",
                            codeSnippet = "",
                            options = listOf("Lặp 10 lần chia 2", "Từ 0 đến 9, bước nhảy là 2 (0, 2, 4, 6, 8)", "Từ 0 đến 10, bước nhảy 2", "Lỗi cú pháp vì range chỉ nhận 2 tham số"),
                            correctAnswerIdx = 1,
                            explanation = "Tham số thứ 3 của `range` là bước nhảy (step). `range(0, 10, 2)` sẽ bắt đầu từ 0, nhảy từng bước 2 đơn vị và dừng lại trước 10."
                        ),
                        Question(
                            id = "py_q3_1_8",
                            questionText = "Khối `else` có thể đi kèm với vòng lặp `for` không?",
                            codeSnippet = "for i in range(3):\n    pass\nelse:\n    print(\"Done\")",
                            options = listOf("Không thể", "Có thể, thực thi khi vòng lặp kết thúc bình thường (không bị break)", "Chỉ thực thi nếu vòng lặp bị lỗi", "Chỉ dùng được với lệnh if"),
                            correctAnswerIdx = 1,
                            explanation = "Python cho phép dùng `else` cùng với `for` hoặc `while`. Khối `else` này sẽ chạy nếu vòng lặp chạy hết mà không bị ngắt bởi lệnh `break`."
                        ),
                        Question(
                            id = "py_q3_1_9",
                            questionText = "GÕ PHÍM: Gõ lệnh for để lặp 5 lần bằng hàm range (có dấu hai chấm).",
                            codeSnippet = "...",
                            options = listOf("for i in range(5):"),
                            correctAnswerIdx = -1,
                            explanation = "Dùng hàm range(5) sẽ sinh ra dải số từ 0 đến 4 (5 lần lặp)."
                        )
                    )
                ),
                Lesson(
                    id = "py_l3_2",
                    title = "Bài 3.2: Vòng lặp While",
                    description = "Thực thi khối lệnh lặp đi lặp lại liên tục chừng nào biểu thức điều kiện còn đúng.",
                    questions = listOf(
                        Question(
                            id = "py_q3_2_1",
                            questionText = "Giá trị cuối cùng của biến dem khi in ra là mấy?",
                            codeSnippet = "dem = 1\nwhile dem < 3:\n    dem += 1\nprint(dem)",
                            options = listOf("1", "2", "3", "4"),
                            correctAnswerIdx = 2,
                            explanation = "Ban đầu dem = 1. Lần 1: dem < 3 đúng, dem tăng thành 2. Lần 2: dem < 3 (2 < 3) vẫn đúng, dem tăng thành 3. Lần 3: dem < 3 (3 < 3) là False, vòng lặp dừng. Kết quả là 3."
                        ),
                        Question(
                            id = "py_q3_2_2",
                            questionText = "Thảm họa nào xảy ra nếu bạn quên tăng biến đếm điều kiện bên trong vòng lặp While?",
                            codeSnippet = "while True:\n    print(\"CodeLingo\")",
                            options = listOf("Chương trình hiển thị lỗi SyntaxError", "Vòng lặp vô tận khiến máy đơ âm thầm", "In ra đúng 1 lần", "Chương trình lập tức crash tắt"),
                            correctAnswerIdx = 1,
                            explanation = "Nếu điều kiện luôn Đúng (True) và không bao giờ bị thay đổi thành False, vòng lặp sẽ chạy vô hạn lần (Infinite Loop), tiêu hao bộ nhớ CPU."
                        ),
                        Question(
                            id = "py_q3_2_3",
                            questionText = "Hành vi nào xảy ra khi gặp câu lệnh continue bên trong vòng lặp?",
                            codeSnippet = "for i in range(3):\n    if i == 1:\n        continue\n    print(i)",
                            options = listOf("Dừng vòng lặp hoàn toàn", "Bỏ qua phần code phía dưới và nhảy tới lượt lặp tiếp theo", "Khởi động lại vòng lặp về 0", "Lỗi biên dịch"),
                            correctAnswerIdx = 1,
                            explanation = "Từ khóa `continue` dùng để kết thúc sớm lượt chạy hiện tại của vòng lặp và chuyển hướng điều khiển tiến lên lượt lặp tiếp theo."
                        ),
                        Question(
                            id = "py_q3_2_4",
                            questionText = "Đoạn code sau in ra màn hình bao nhiêu lần chữ 'Hi'?",
                            codeSnippet = "x = 5\nwhile x > 5:\n    print(\"Hi\")",
                            options = listOf("1 lần", "5 lần", "Vô hạn", "Không in lần nào"),
                            correctAnswerIdx = 3,
                            explanation = "Điều kiện `x > 5` (5 > 5) là False ngay từ đầu, nên vòng lặp `while` sẽ không chạy nội dung bên trong bất kỳ lần nào."
                        ),
                        Question(
                            id = "py_q3_2_5",
                            questionText = "Cú pháp `x += 1` có ý nghĩa gì?",
                            codeSnippet = "x = 0\nx += 1",
                            options = listOf("Gán x bằng 1", "Kiểm tra x có bằng 1 không", "Cộng thêm 1 vào x hiện tại", "Báo lỗi"),
                            correctAnswerIdx = 2,
                            explanation = "Toán tử `+=` là cách viết tắt của `x = x + 1`. Nó lấy giá trị hiện tại cộng thêm một khoảng và lưu lại vào chính biến đó."
                        ),
                        Question(
                            id = "py_q3_2_6",
                            questionText = "Có thể dùng `break` bên trong vòng lặp `while` không?",
                            codeSnippet = "",
                            options = listOf("Có, nó dùng để thoát vòng lặp ngay lập tức", "Không, `break` chỉ dành cho vòng lặp `for`", "Có, nhưng chỉ khi `while True`", "Báo lỗi"),
                            correctAnswerIdx = 0,
                            explanation = "Từ khóa `break` hoạt động cho cả vòng lặp `for` và `while` để thoát hoàn toàn khỏi vòng lặp tại thời điểm gọi."
                        ),
                        Question(
                            id = "py_q3_2_7",
                            questionText = "Câu lệnh `while 1:` tương đương với gì trong Python?",
                            codeSnippet = "",
                            options = listOf("while False:", "while True:", "Vòng lặp chạy 1 lần", "Lỗi"),
                            correctAnswerIdx = 1,
                            explanation = "Trong Python, số `1` được đánh giá là `True`. Do đó `while 1:` tạo ra một vòng lặp vô tận tương tự `while True:`."
                        ),
                        Question(
                            id = "py_q3_2_8",
                            questionText = "Khối `else` của vòng lặp `while` sẽ không chạy khi nào?",
                            codeSnippet = "",
                            options = listOf("Khi vòng lặp kết thúc do điều kiện sai", "Khi vòng lặp chạy quá 100 lần", "Khi vòng lặp bị ngắt bằng lệnh `break`", "Khối `else` luôn luôn chạy"),
                            correctAnswerIdx = 2,
                            explanation = "Tương tự vòng lặp `for`, khối `else` của `while` chỉ chạy nếu vòng lặp kết thúc tự nhiên (điều kiện thành False), chứ không chạy nếu bị dừng bằng `break`."
                        ),
                        Question(
                            id = "py_q3_2_9",
                            questionText = "GÕ PHÍM: Gõ lệnh vòng lặp while vô tận (nhớ viết hoa chữ T và có dấu hai chấm).",
                            codeSnippet = "...",
                            options = listOf("while True:"),
                            correctAnswerIdx = -1,
                            explanation = "while True: là cú pháp chuẩn trong Python để tạo vòng lặp vô tận."
                        )
                    )
                )
            )
        ),
        Chapter(
            id = "py_ch4",
            title = "Chương 4: Hàm và Đóng gói logic",
            subtitle = "Sức mạnh của Functions",
            lessons = listOf(
                Lesson(
                    id = "py_l4_1",
                    title = "Bài 4.1: Khai báo hàm cơ bản",
                    description = "Hàm (Function) giúp tái sử dụng mã nguồn và tổ chức chương trình rõ ràng hơn.",
                    questions = listOf(
                        Question(
                            id = "py_q4_1_1",
                            questionText = "Từ khóa nào được dùng để định nghĩa một hàm trong Python?",
                            codeSnippet = "... say_hello():\n    print(\"Hello\")",
                            options = listOf("function", "def", "func", "define"),
                            correctAnswerIdx = 1,
                            explanation = "Trong Python, từ khóa `def` (viết tắt của define) được sử dụng để định nghĩa một hàm mới."
                        ),
                        Question(
                            id = "py_q4_1_2",
                            questionText = "Làm cách nào để gọi hàm `greet` vừa tạo?",
                            codeSnippet = "def greet():\n    print(\"Hi\")",
                            options = listOf("call greet", "greet", "greet()", "run greet"),
                            correctAnswerIdx = 2,
                            explanation = "Để thực thi (gọi) một hàm, ta viết tên hàm kèm theo cặp dấu ngoặc đơn `()`."
                        ),
                        Question(
                            id = "py_q4_1_3",
                            questionText = "Hàm sau trả về giá trị bao nhiêu?",
                            codeSnippet = "def get_number():\n    return 42\n\nx = get_number()\nprint(x)",
                            options = listOf("None", "42", "0", "Lỗi cú pháp"),
                            correctAnswerIdx = 1,
                            explanation = "Từ khóa `return` sẽ trả về một giá trị từ hàm. Ở đây hàm trả về 42, và được gán vào biến x."
                        ),
                        Question(
                            id = "py_q4_1_4",
                            questionText = "Nếu một hàm không có từ khóa `return`, nó sẽ trả về giá trị gì mặc định?",
                            codeSnippet = "def do_nothing():\n    pass\n\nprint(do_nothing())",
                            options = listOf("0", "False", "None", "Lỗi"),
                            correctAnswerIdx = 2,
                            explanation = "Mọi hàm trong Python nếu kết thúc mà không gặp từ khóa `return` (hoặc chỉ có `return` trống) đều trả về giá trị `None`."
                        ),
                        Question(
                            id = "py_q4_1_5",
                            questionText = "Hàm có thể được định nghĩa bên trong một hàm khác không?",
                            codeSnippet = "def outer():\n    def inner():\n        pass",
                            options = listOf("Không thể", "Có thể (Nested functions)", "Chỉ trong Class", "Gây lỗi đệ quy"),
                            correctAnswerIdx = 1,
                            explanation = "Python hoàn toàn hỗ trợ định nghĩa hàm lồng nhau (Nested functions). Hàm con sẽ chỉ có thể được gọi từ bên trong hàm cha."
                        ),
                        Question(
                            id = "py_q4_1_6",
                            questionText = "Từ khóa nào được dùng để đại diện cho một khối lệnh rỗng (chưa code gì) mà không gây lỗi?",
                            codeSnippet = "def my_func():\n    ...",
                            options = listOf("empty", "void", "null", "pass"),
                            correctAnswerIdx = 3,
                            explanation = "Từ khóa `pass` là một câu lệnh giả (placeholder) không làm gì cả, giúp mã không bị lỗi thụt lề khi bạn chưa viết logic cho hàm/lớp."
                        ),
                        Question(
                            id = "py_q4_1_7",
                            questionText = "Đoạn code sau in ra gì?",
                            codeSnippet = "def test():\n    return 1\n    return 2\n\nprint(test())",
                            options = listOf("1", "2", "1 2", "Lỗi"),
                            correctAnswerIdx = 0,
                            explanation = "Khi gặp từ khóa `return` đầu tiên, hàm sẽ ngay lập tức trả về giá trị đó (1) và dừng hoàn toàn mọi lệnh phía dưới. Do đó lệnh `return 2` không bao giờ chạy."
                        ),
                        Question(
                            id = "py_q4_1_8",
                            questionText = "Có bắt buộc phải thụt lề (indent) các câu lệnh bên trong hàm không?",
                            codeSnippet = "",
                            options = listOf("Không", "Có, phải thụt lề", "Tùy IDE", "Chỉ khi hàm có return"),
                            correctAnswerIdx = 1,
                            explanation = "Thụt lề (indentation) là 문 (syntax) bắt buộc trong Python để định nghĩa khối lệnh của một hàm."
                        ),
                        Question(
                            id = "py_q4_1_9",
                            questionText = "GÕ PHÍM: Khai báo một hàm tên là hello không có tham số (nhớ có dấu hai chấm).",
                            codeSnippet = "...",
                            options = listOf("def hello():"),
                            correctAnswerIdx = -1,
                            explanation = "Từ khóa def dùng để định nghĩa hàm, theo sau là tên hàm và dấu ngoặc()."
                        )
                    )
                ),
                Lesson(
                    id = "py_l4_2",
                    title = "Bài 4.2: Tham số và Đối số",
                    description = "Truyền dữ liệu vào hàm để xử lý linh hoạt hơn.",
                    questions = listOf(
                        Question(
                            id = "py_q4_2_1",
                            questionText = "Hàm sau in ra kết quả gì?",
                            codeSnippet = "def chao(ten):\n    print(\"Hi \" + ten)\n\nchao(\"Lingo\")",
                            options = listOf("Hi ten", "Hi Lingo", "Lingo", "Lỗi do thiếu tham số"),
                            correctAnswerIdx = 1,
                            explanation = "Tham số `ten` nhận giá trị \"Lingo\" khi hàm được gọi. Do đó hàm in ra \"Hi Lingo\"."
                        ),
                        Question(
                            id = "py_q4_2_2",
                            questionText = "Điều gì xảy ra nếu gọi hàm thiếu đối số?",
                            codeSnippet = "def cong(a, b):\n    return a + b\n\ncong(5)",
                            options = listOf("Trả về 5", "Trả về 0", "Báo lỗi TypeError", "Báo lỗi SyntaxError"),
                            correctAnswerIdx = 2,
                            explanation = "Hàm `cong` yêu cầu 2 tham số (a và b). Nếu chỉ truyền 1 tham số (5), Python sẽ báo lỗi TypeError (thiếu đối số bắt buộc)."
                        ),
                        Question(
                            id = "py_q4_2_3",
                            questionText = "Cách khai báo giá trị mặc định cho tham số của hàm?",
                            codeSnippet = "",
                            options = listOf("def f(x default 5):", "def f(x = 5):", "def f(x) = 5:", "def f(x: 5):"),
                            correctAnswerIdx = 1,
                            explanation = "Tham số mặc định (Default Argument) được khai báo bằng dấu bằng ngay trong định nghĩa hàm: `def f(x = 5):`."
                        ),
                        Question(
                            id = "py_q4_2_4",
                            questionText = "Nếu hàm có tham số mặc định, ta có thể gọi hàm mà không truyền tham số đó không?",
                            codeSnippet = "def f(x = 10):\n    print(x)\nf()",
                            options = listOf("Có, in ra 10", "Không, báo lỗi thiếu tham số", "Có, in ra None", "Có, in ra 0"),
                            correctAnswerIdx = 0,
                            explanation = "Nếu không truyền đối số, tham số sẽ tự động nhận giá trị mặc định đã khai báo (là 10)."
                        ),
                        Question(
                            id = "py_q4_2_5",
                            questionText = "Truyền đối số theo tên (Keyword Arguments) giúp ích gì?",
                            codeSnippet = "def chia(a, b):\n    return a / b\nchia(b=2, a=10)",
                            options = listOf("Code chạy nhanh hơn", "Không cần nhớ thứ tự các tham số", "Bắt buộc phải có", "Giúp ẩn dữ liệu"),
                            correctAnswerIdx = 1,
                            explanation = "Keyword Arguments cho phép ta truyền đối số bằng cách chỉ định rõ tên tham số `(b=2, a=10)`. Nhờ vậy ta không cần phải truyền đúng thứ tự định nghĩa ban đầu."
                        ),
                        Question(
                            id = "py_q4_2_6",
                            questionText = "Đoạn mã sau hợp lệ không?",
                            codeSnippet = "def f(a = 1, b):\n    pass",
                            options = listOf("Hợp lệ", "Không hợp lệ", "Chạy trên Python 2", "Phụ thuộc thư viện"),
                            correctAnswerIdx = 1,
                            explanation = "Trong định nghĩa hàm, các tham số CÓ giá trị mặc định phải được đặt SAU tất cả các tham số KHÔNG có giá trị mặc định. Đoạn mã trên sẽ gây SyntaxError."
                        ),
                        Question(
                            id = "py_q4_2_7",
                            questionText = "Tham số `*args` dùng để làm gì?",
                            codeSnippet = "def f(*args):\n    pass",
                            options = listOf("Nhận con trỏ bộ nhớ", "Nhận 1 tham số bắt buộc", "Nhận một số lượng tùy ý các đối số truyền vào thành một tuple", "Nhận dictionary"),
                            correctAnswerIdx = 2,
                            explanation = "Cú pháp `*args` (Arbitrary Arguments) cho phép hàm nhận một số lượng không xác định các đối số và gom chúng lại thành một Tuple."
                        ),
                        Question(
                            id = "py_q4_2_8",
                            questionText = "Tham số `**kwargs` sẽ gom các đối số truyền theo tên thành cấu trúc dữ liệu nào?",
                            codeSnippet = "",
                            options = listOf("List", "Tuple", "Dictionary", "Set"),
                            correctAnswerIdx = 2,
                            explanation = "`**kwargs` thu thập tất cả các đối số có tên (Keyword Arguments) dư thừa và đóng gói chúng vào một đối tượng Từ điển (Dictionary)."
                        ),
                        Question(
                            id = "py_q4_2_9",
                            questionText = "GÕ PHÍM: Sử dụng từ khóa để trả về giá trị 100 từ trong một hàm.",
                            codeSnippet = "...",
                            options = listOf("return 100"),
                            correctAnswerIdx = -1,
                            explanation = "Từ khóa return dùng để trả về giá trị."
                        )
                    )
                )
            )
        ),
        Chapter(
            id = "py_ch5",
            title = "Chương 5: Cấu trúc dữ liệu",
            subtitle = "Danh sách & Từ điển",
            lessons = listOf(
                Lesson(
                    id = "py_l5_1",
                    title = "Bài 5.1: Danh sách (List)",
                    description = "List là một tập hợp các phần tử có thứ tự và có thể thay đổi.",
                    questions = listOf(
                        Question(
                            id = "py_q5_1_1",
                            questionText = "Phần tử đầu tiên của danh sách có chỉ số (index) là bao nhiêu?",
                            codeSnippet = "ds = [10, 20, 30]",
                            options = listOf("1", "0", "-1", "Không xác định"),
                            correctAnswerIdx = 1,
                            explanation = "Trong Python, chỉ số của List (và các chuỗi) bắt đầu từ 0."
                        ),
                        Question(
                            id = "py_q5_1_2",
                            questionText = "Làm sao để thêm phần tử vào cuối danh sách?",
                            codeSnippet = "ds = [1, 2]\n# Thêm số 3 vào cuối ds",
                            options = listOf("ds.add(3)", "ds.push(3)", "ds.append(3)", "ds.insert(3)"),
                            correctAnswerIdx = 2,
                            explanation = "Phương thức `append()` được sử dụng để thêm một phần tử vào vị trí cuối cùng của List."
                        ),
                        Question(
                            id = "py_q5_1_3",
                            questionText = "Làm sao để lấy ra độ dài (số lượng phần tử) của một List?",
                            codeSnippet = "a = [1, 2, 3]",
                            options = listOf("a.size()", "a.length", "len(a)", "size(a)"),
                            correctAnswerIdx = 2,
                            explanation = "Hàm tích hợp `len()` (viết tắt của length) trả về tổng số phần tử chứa trong List."
                        ),
                        Question(
                            id = "py_q5_1_4",
                            questionText = "Truy cập phần tử có index `-1` mang ý nghĩa gì?",
                            codeSnippet = "ds = [10, 20, 30]\nprint(ds[-1])",
                            options = listOf("Báo lỗi index", "Phần tử đầu tiên", "Phần tử cuối cùng", "Xóa phần tử"),
                            correctAnswerIdx = 2,
                            explanation = "Python hỗ trợ chỉ số âm. `-1` đại diện cho phần tử cuối cùng của List, `-2` là phần tử áp chót, v.v."
                        ),
                        Question(
                            id = "py_q5_1_5",
                            questionText = "Một List trong Python có thể chứa các kiểu dữ liệu khác nhau không?",
                            codeSnippet = "mix = [1, \"Hello\", True, 5.5]",
                            options = listOf("Không thể", "Có thể", "Chỉ List đặc biệt mới được", "Báo lỗi Type"),
                            correctAnswerIdx = 1,
                            explanation = "List của Python vô cùng linh hoạt, nó có thể chứa lẫn lộn bất kỳ kiểu dữ liệu nào cùng một lúc."
                        ),
                        Question(
                            id = "py_q5_1_6",
                            questionText = "Phương thức nào xóa và trả về phần tử cuối cùng của List?",
                            codeSnippet = "",
                            options = listOf("remove()", "delete()", "pop()", "clear()"),
                            correctAnswerIdx = 2,
                            explanation = "Phương thức `pop()` mặc định sẽ gỡ bỏ phần tử cuối cùng khỏi List và trả về giá trị của chính phần tử đó."
                        ),
                        Question(
                            id = "py_q5_1_7",
                            questionText = "Đoạn mã sau làm gì?",
                            codeSnippet = "ds = [1, 2, 3]\nds.insert(1, 99)",
                            options = listOf("Thêm 99 vào vị trí index 1", "Sửa phần tử thứ 1 thành 99", "Thay thế số 1 bằng 99", "Lỗi"),
                            correctAnswerIdx = 0,
                            explanation = "Phương thức `insert(index, value)` dùng để chèn một phần tử vào List tại vị trí `index` chỉ định, các phần tử phía sau sẽ bị đẩy lùi lại."
                        ),
                        Question(
                            id = "py_q5_1_8",
                            questionText = "Cách sao chép toàn bộ một List sang List mới (độc lập bộ nhớ)?",
                            codeSnippet = "a = [1, 2, 3]\nb = ...",
                            options = listOf("b = a", "b = a.copy()", "b == a", "b = clone(a)"),
                            correctAnswerIdx = 1,
                            explanation = "Phép gán `b = a` chỉ tạo tham chiếu (cùng trỏ chung 1 chỗ bộ nhớ). Để tạo một bản sao độc lập, ta dùng `a.copy()` hoặc `a[:]`."
                        ),
                        Question(
                            id = "py_q5_1_9",
                            questionText = "GÕ PHÍM: Gõ lệnh để thêm phần tử 99 vào cuối danh sách có tên là arr.",
                            codeSnippet = "...",
                            options = listOf("arr.append(99)"),
                            correctAnswerIdx = -1,
                            explanation = "Phương thức .append() thêm phần tử vào cuối List."
                        )
                    )
                ),
                Lesson(
                    id = "py_l5_2",
                    title = "Bài 5.2: Từ điển (Dictionary)",
                    description = "Dictionary lưu trữ dữ liệu dưới dạng các cặp Khóa - Giá trị (Key-Value).",
                    questions = listOf(
                        Question(
                            id = "py_q5_2_1",
                            questionText = "Đoạn mã sau in ra gì?",
                            codeSnippet = "tu_dien = {\"ten\": \"Lingo\", \"tuoi\": 1}\nprint(tu_dien[\"ten\"])",
                            options = listOf("tuoi", "1", "Lingo", "ten"),
                            correctAnswerIdx = 2,
                            explanation = "Để truy cập giá trị trong Dictionary, ta sử dụng khóa tương ứng bên trong cặp ngoặc vuông `[]`. Khóa \"ten\" có giá trị \"Lingo\"."
                        ),
                        Question(
                            id = "py_q5_2_2",
                            questionText = "Ký hiệu nào dùng để khai báo một Dictionary rỗng?",
                            codeSnippet = "d = ...",
                            options = listOf("[]", "{}", "()", "None"),
                            correctAnswerIdx = 1,
                            explanation = "Cặp ngoặc nhọn `{}` biểu thị một Dictionary (nếu chứa cặp key: value) hoặc để khai báo một Dictionary rỗng."
                        ),
                        Question(
                            id = "py_q5_2_3",
                            questionText = "Nếu truy cập một Key không tồn tại bằng cú pháp ngoặc vuông `dict[key]`, điều gì xảy ra?",
                            codeSnippet = "d = {\"a\": 1}\nprint(d[\"b\"])",
                            options = listOf("Trả về None", "Trả về False", "Báo lỗi KeyError", "Trả về 0"),
                            correctAnswerIdx = 2,
                            explanation = "Sử dụng cú pháp ngoặc vuông để gọi một Key không tồn tại sẽ trực tiếp gây ra lỗi KeyError và dừng chương trình."
                        ),
                        Question(
                            id = "py_q5_2_4",
                            questionText = "Làm cách nào an toàn hơn để lấy giá trị mà không bị sập chương trình nếu Key không tồn tại?",
                            codeSnippet = "",
                            options = listOf("d.get(\"key\")", "d.fetch(\"key\")", "d.find(\"key\")", "d.obtain(\"key\")"),
                            correctAnswerIdx = 0,
                            explanation = "Phương thức `get(key)` lấy giá trị theo Khóa. Nếu Khóa không tồn tại, nó sẽ trả về `None` thay vì báo lỗi KeyError."
                        ),
                        Question(
                            id = "py_q5_2_5",
                            questionText = "Đoạn code sau có tác dụng gì?",
                            codeSnippet = "d = {\"a\": 1}\nd[\"b\"] = 2",
                            options = listOf("Cập nhật lại toàn bộ từ điển", "Sửa đổi Key a thành b", "Thêm cặp Key-Value mới {\"b\": 2} vào Dictionary", "Báo lỗi"),
                            correctAnswerIdx = 2,
                            explanation = "Gán giá trị cho một Key mới `d[\"b\"] = 2` sẽ tự động thêm cặp Key-Value đó vào Dictionary. Nếu Key đã có sẵn thì nó sẽ ghi đè giá trị."
                        ),
                        Question(
                            id = "py_q5_2_6",
                            questionText = "Làm sao để lấy danh sách tất cả các Khóa (Keys) trong Dictionary?",
                            codeSnippet = "d = {\"x\": 10, \"y\": 20}",
                            options = listOf("d.all_keys()", "d.keys()", "d.get_keys()", "keys(d)"),
                            correctAnswerIdx = 1,
                            explanation = "Phương thức `keys()` trả về một đối tượng chứa toàn bộ các Khóa hiện có trong Dictionary."
                        ),
                        Question(
                            id = "py_q5_2_7",
                            questionText = "Key (Khóa) trong Dictionary bắt buộc phải thỏa mãn tính chất nào?",
                            codeSnippet = "",
                            options = listOf("Phải là chuỗi (string)", "Phải là số nguyên (int)", "Phải là dữ liệu không thể thay đổi (immutable)", "Phải là List"),
                            correctAnswerIdx = 2,
                            explanation = "Trong Python, Key của Dictionary phải là kiểu dữ liệu có thể hash được (hashable), nghĩa là không thay đổi được (immutable) như String, Integer, Tuple."
                        ),
                        Question(
                            id = "py_q5_2_8",
                            questionText = "Từ khóa nào dùng để xóa hoàn toàn một cặp Key-Value khỏi Dictionary?",
                            codeSnippet = "d = {\"a\": 1}\n... d[\"a\"]",
                            options = listOf("remove", "delete", "del", "clear"),
                            correctAnswerIdx = 2,
                            explanation = "Từ khóa `del` dùng để xóa một mục khỏi Dictionary dựa vào Key của nó (ví dụ: `del d[\"a\"]`)."
                        ),
                        Question(
                            id = "py_q5_2_9",
                            questionText = "GÕ PHÍM: Gõ lệnh lấy số lượng phần tử (độ dài) của danh sách có tên my_list.",
                            codeSnippet = "...",
                            options = listOf("len(my_list)"),
                            correctAnswerIdx = -1,
                            explanation = "Hàm len() lấy độ dài của một List hoặc Dictionary."
                        )
                    )
                )
            )
        ),
        Chapter(
            id = "py_ch6",
            title = "Chương 6: Bắt lỗi & Xử lý Ngoại lệ",
            subtitle = "An toàn ứng dụng & Exception Handling",
            lessons = listOf(
                Lesson(
                    id = "py_l6_1",
                    title = "Bài 6.1: Khối lệnh Try - Except cơ bản",
                    description = "Bắt và xử lý các lỗi runtime thường gặp như chia cho 0, ép kiểu sai hay truy cập ngoài mảng.",
                    questions = listOf(
                        Question(
                            id = "py_q6_1_1",
                            questionText = "Mục đích chính của khối lệnh try...except trong Python là gì?",
                            codeSnippet = "try:\n    x = 10 / 0\nexcept:\n    print(\"Co loi xay ra!\")",
                            options = listOf("Kiểm soát lỗi phát sinh khi chạy (Runtime Error) và tránh dừng app đột ngột", "Tăng tốc độ chạy chương trình", "Tự động sửa lỗi sai cú pháp", "Bỏ qua việc kiểm tra kiểu dữ liệu"),
                            correctAnswerIdx = 0,
                            explanation = "Khối try...except giúp lập trình viên bắt được các ngoại lệ phát sinh trong lúc chạy (Runtime Exception), ngăn ứng dụng bị crash đột ngột."
                        ),
                        Question(
                            id = "py_q6_1_2",
                            questionText = "Ngoại lệ nào sau đây sẽ bị ném ra khi cố tình chia một số cho số 0?",
                            codeSnippet = "print(100 / 0)",
                            options = listOf("ValueError", "ZeroDivisionError", "TypeError", "IndexError"),
                            correctAnswerIdx = 1,
                            explanation = "Trong Python, phép chia cho số 0 luôn ném ra ngoại lệ ZeroDivisionError."
                        ),
                        Question(
                            id = "py_q6_1_3",
                            questionText = "Đoạn code sau in ra kết quả gì?",
                            codeSnippet = "try:\n    val = int(\"CodeLingo\")\n    print(\"Thanh cong\")\nexcept ValueError:\n    print(\"Sai dinh dang!\")",
                            options = listOf("Thanh cong", "Sai dinh dang!", "CodeLingo", "Báo lỗi crash"),
                            correctAnswerIdx = 1,
                            explanation = "Chuỗi 'CodeLingo' không thể ép sang số nguyên, nên phát sinh ngoại lệ ValueError, điều hướng luồng chương trình vào nhánh except."
                        ),
                        Question(
                            id = "py_q6_1_4",
                            questionText = "Làm thế nào để lấy thông điệp chi tiết của lỗi vào một biến trong khối except?",
                            codeSnippet = "try:\n    x = 1 / 0\nexcept ZeroDivisionError as e:\n    print(e)",
                            options = listOf("as", "in", "to", "with"),
                            correctAnswerIdx = 0,
                            explanation = "Cú pháp except ExceptionType as e: cho phép lưu đối tượng lỗi vào biến e để đọc thông điệp lỗi chi tiết."
                        ),
                        Question(
                            id = "py_q6_1_5",
                            questionText = "Một khối try có thể đi kèm với nhiều khối except khác nhau để bắt từng loại lỗi cụ thể không?",
                            codeSnippet = "try:\n    # code ...\nexcept ValueError:\n    # ...\nexcept IndexError:\n    # ...",
                            options = listOf("Có, có thể định nghĩa nhiều khối except liên tiếp cho từng loại lỗi", "Không thể, chỉ được 1 except duy nhất", "Tối đa chỉ được 2 except", "Báo lỗi cú pháp"),
                            correctAnswerIdx = 0,
                            explanation = "Python cho phép đặt nhiều khối except liên tiếp để bắt riêng biệt từng loại ngoại lệ cụ thể, giúp xử lý lỗi chính xác theo ngữ cảnh."
                        ),
                        Question(
                            id = "py_q6_1_6",
                            questionText = "Nếu gặp lỗi IndexError: list index out of range, nguyên nhân thường là do đâu?",
                            codeSnippet = "colors = [\"red\", \"green\"]\nprint(colors[5])",
                            options = listOf("Truy cập vào chỉ số (index) vượt quá kích thước của danh sách", "Tên biến danh sách không tồn tại", "Gán giá trị sai kiểu vào mảng", "Danh sách có quá nhiều phần tử"),
                            correctAnswerIdx = 0,
                            explanation = "Danh sách colors chỉ có 2 phần tử (index 0 và 1). Việc gọi colors[5] vượt khỏi độ dài mảng nên gây ra lỗi IndexError."
                        ),
                        Question(
                            id = "py_q6_1_7",
                            questionText = "Lớp ngoại lệ gốc chung của hầu hết các lỗi tiêu chuẩn trong Python là gì?",
                            codeSnippet = "try:\n    # do something\nexcept ...:\n    print(\"Lỗi chung\")",
                            options = listOf("Exception", "BaseError", "Runtime", "AllErrors"),
                            correctAnswerIdx = 0,
                            explanation = "Lớp Exception là lớp cha của hầu hết các ngoại lệ thông thường trong ứng dụng Python."
                        ),
                        Question(
                            id = "py_q6_1_8",
                            questionText = "Khối except trần không có tên lỗi except: có nhược điểm gì mà các chuyên gia khuyên nên hạn chế?",
                            codeSnippet = "try:\n    do_work()\nexcept:\n    pass",
                            options = listOf("Nó bắt mọi ngoại lệ kể cả KeyboardInterrupt (Ctrl+C), khiến khó dừng chương trình và giấu lỗi logic", "Nó làm chậm chương trình 10 lần", "Python 3 không còn hỗ trợ cú pháp này", "Chỉ bắt được lỗi số học"),
                            correctAnswerIdx = 0,
                            explanation = "Bắt lỗi trần quá rộng sẽ vô tình nuốt cả các tín hiệu dừng hệ thống hoặc lỗi gõ sai tên biến, gây khó khăn cho việc debug."
                        ),
                        Question(
                            id = "py_q6_1_9",
                            questionText = "GÕ PHÍM: Gõ từ khóa bắt đầu khối kiểm soát lỗi trong Python (có dấu hai chấm).",
                            codeSnippet = "...",
                            options = listOf("try:"),
                            correctAnswerIdx = -1,
                            explanation = "Cú pháp mở đầu khối bắt lỗi là try: với dấu hai chấm ở cuối."
                        )
                    )
                ),
                Lesson(
                    id = "py_l6_2",
                    title = "Bài 6.2: Khối Else, Finally & Chủ động Raise",
                    description = "Làm chủ khối dọn dẹp tài nguyên finally, khối thành công else và chủ động ném lỗi bằng raise.",
                    questions = listOf(
                        Question(
                            id = "py_q6_2_1",
                            questionText = "Khối lệnh finally trong cấu trúc xử lý ngoại lệ có đặc tính gì đặc biệt nhất?",
                            codeSnippet = "try:\n    # ...\nfinally:\n    print(\"Don dep tai nguyen\")",
                            options = listOf("Luôn luôn được thực thi dù try có bị lỗi hay không", "Chỉ chạy khi có lỗi xảy ra", "Chỉ chạy khi không có lỗi nào", "Chỉ chạy khi hàm return"),
                            correctAnswerIdx = 0,
                            explanation = "Khối finally đảm bảo chạy 100% trong mọi tình huống, cực kỳ thích hợp để giải phóng tài nguyên, đóng file hoặc đóng kết nối mạng."
                        ),
                        Question(
                            id = "py_q6_2_2",
                            questionText = "Khối lệnh else đặt sau các khối except sẽ được thực thi khi nào?",
                            codeSnippet = "try:\n    x = 10 / 2\nexcept ZeroDivisionError:\n    print(\"Loi chia 0\")\nelse:\n    print(\"Thanh cong\")",
                            options = listOf("Chỉ chạy khi khối try hoàn thành suôn sẻ và KHÔNG có lỗi nào", "Luôn luôn chạy", "Chỉ chạy khi có lỗi xảy ra", "Không hợp lệ trong Python"),
                            correctAnswerIdx = 0,
                            explanation = "Khối else chỉ được kích hoạt khi phần thân trong khối try thực thi hoàn tất mà không phát sinh bất kỳ ngoại lệ nào."
                        ),
                        Question(
                            id = "py_q6_2_3",
                            questionText = "Từ khóa nào trong Python được dùng để chủ động phát sinh (ném) một ngoại lệ?",
                            codeSnippet = "if age < 0:\n    ... ValueError(\"Tuoi khong hop le\")",
                            options = listOf("throw", "raise", "error", "catch"),
                            correctAnswerIdx = 1,
                            explanation = "Trong Python, từ khóa raise được dùng để ném ngoại lệ (tương tự như throw trong Java/C++)."
                        ),
                        Question(
                            id = "py_q6_2_4",
                            questionText = "Đoạn code sau in ra những dòng nào?",
                            codeSnippet = "try:\n    print(\"A\")\n    x = 1 / 0\nexcept:\n    print(\"B\")\nfinally:\n    print(\"C\")",
                            options = listOf("A, B, C", "A, C", "B, C", "A, B"),
                            correctAnswerIdx = 0,
                            explanation = "1. In 'A' -> 2. Gặp lỗi chia 0 nhảy vào except in 'B' -> 3. Cuối cùng finally luôn luôn chạy in 'C'. Kết quả là A, B, C."
                        ),
                        Question(
                            id = "py_q6_2_5",
                            questionText = "Làm thế nào để tạo một lớp ngoại lệ tự định nghĩa (Custom Exception) trong Python?",
                            codeSnippet = "class TaiKhoanBiKhoaError(...):\n    pass",
                            options = listOf("Tạo class kế thừa từ Exception", "Tạo biến kiểu Error", "Khai báo hàm với từ khóa raise", "Dùng thẻ @exception"),
                            correctAnswerIdx = 0,
                            explanation = "Để tạo ngoại lệ riêng, ta định nghĩa một class kế thừa từ lớp cha Exception: class TaiKhoanBiKhoaError(Exception): pass."
                        ),
                        Question(
                            id = "py_q6_2_6",
                            questionText = "Câu lệnh assert trong Python thường dùng để làm gì?",
                            codeSnippet = "assert x > 0, \"x phai lon hon 0\"",
                            options = listOf("Kiểm tra một điều kiện logic giả định, nếu False sẽ tự ném AssertionError", "Khai báo kiểu dữ liệu cho biến", "Tăng hiệu năng của vòng lặp", "Bắt buộc người dùng nhập từ bàn phím"),
                            correctAnswerIdx = 0,
                            explanation = "Cú pháp assert <điều_kiện>, <thông_điệp> giúp debug và kiểm tra tính đúng đắn của dữ liệu giả định trong quá trình phát triển mã nguồn."
                        ),
                        Question(
                            id = "py_q6_2_7",
                            questionText = "Đoạn code sau in ra gì khi gọi kiem_tra_diem(11)?",
                            codeSnippet = "def kiem_tra_diem(d):\n    if d > 10:\n        raise ValueError(\"Diem qua cao\")\ntry:\n    kiem_tra_diem(11)\nexcept ValueError as e:\n    print(e)",
                            options = listOf("Diem qua cao", "11", "None", "Báo lỗi crash"),
                            correctAnswerIdx = 0,
                            explanation = "Hàm chủ động raise ValueError('Diem qua cao') khi d > 10, khối except bắt được và in ra thông điệp 'Diem qua cao'."
                        ),
                        Question(
                            id = "py_q6_2_8",
                            questionText = "Nếu khối try có lệnh return, khối finally có được thực thi trước khi hàm thực sự trả về không?",
                            codeSnippet = "def test():\n    try:\n        return 1\n    finally:\n        print(\"Done\")",
                            options = listOf("Có, khối finally vẫn được bảo đảm thực thi trước khi hàm kết thúc", "Không, return sẽ bỏ qua khối finally", "Báo lỗi cú pháp", "Hàm trả về None thay vì giá trị return"),
                            correctAnswerIdx = 0,
                            explanation = "Ngay cả khi gặp lệnh return trong try, Python vẫn luôn luôn thực thi khối finally xong xuôi rồi mới hoàn tất trả giá trị ra ngoài."
                        ),
                        Question(
                            id = "py_q6_2_9",
                            questionText = "GÕ PHÍM: Gõ lệnh chủ động ném lỗi ValueError với thông điệp Loi (có nháy kép và ngoặc tròn).",
                            codeSnippet = "...",
                            options = listOf("raise ValueError(\"Loi\")"),
                            correctAnswerIdx = -1,
                            explanation = "Cú pháp là raise ValueError(\"Loi\") để chủ động phát sinh ngoại lệ."
                        )
                    )
                )
            )
        ),
        Chapter(
            id = "py_ch7",
            title = "Chương 7: Hướng đối tượng OOP & Đọc ghi File",
            subtitle = "Class, Object, Kế thừa & Quản lý File I/O",
            lessons = listOf(
                Lesson(
                    id = "py_l7_1",
                    title = "Bài 7.1: Lập trình Hướng đối tượng OOP",
                    description = "Khai phá tư duy OOP, định nghĩa Class, khởi tạo Object qua __init__ và tham số self.",
                    questions = listOf(
                        Question(
                            id = "py_q7_1_1",
                            questionText = "Từ khóa nào trong Python được dùng để định nghĩa một Lớp (Class)?",
                            codeSnippet = "... NguoiDung:\n    pass",
                            options = listOf("struct", "class", "object", "interface"),
                            correctAnswerIdx = 1,
                            explanation = "Từ khóa class dùng để khai báo một khuôn mẫu lớp đối tượng trong Python."
                        ),
                        Question(
                            id = "py_q7_1_2",
                            questionText = "Phương thức đặc biệt nào đóng vai trò là hàm khởi tạo (Constructor) của một Class trong Python?",
                            codeSnippet = "class Dog:\n    def ...(self, name):\n        self.name = name",
                            options = listOf("__construct__", "__init__", "__start__", "__create__"),
                            correctAnswerIdx = 1,
                            explanation = "Phương thức def __init__(self, ...): được tự động gọi khi một thực thể (instance) mới của class được khởi tạo."
                        ),
                        Question(
                            id = "py_q7_1_3",
                            questionText = "Tham số đầu tiên self trong các phương thức của Class đại diện cho cái gì?",
                            codeSnippet = "def sua(self):\n    print(self.name)",
                            options = listOf("Đại diện cho chính đối tượng (instance) đang gọi phương thức", "Đại diện cho class cha", "Là một biến toàn cục (global)", "Là tham số tĩnh bắt buộc không đổi"),
                            correctAnswerIdx = 0,
                            explanation = "self tham chiếu đến chính đối tượng hiện tại, cho phép truy cập và sửa đổi các thuộc tính của đối tượng đó."
                        ),
                        Question(
                            id = "py_q7_1_4",
                            questionText = "Làm thế nào để tạo ra một đối tượng (object) từ class Car?",
                            codeSnippet = "class Car:\n    pass",
                            options = listOf("my_car = Car()", "my_car = new Car()", "Car my_car = Car.create()", "my_car = class(Car)"),
                            correctAnswerIdx = 0,
                            explanation = "Trong Python không cần từ khóa new. Để tạo object, chỉ cần gọi tên class kèm cặp ngoặc tròn như một hàm: my_car = Car()."
                        ),
                        Question(
                            id = "py_q7_1_5",
                            questionText = "Đoạn code sau in ra giá trị gì?",
                            codeSnippet = "class Robot:\n    def __init__(self, name):\n        self.name = name\nr = Robot(\"LingoBot\")\nprint(r.name)",
                            options = listOf("LingoBot", "Robot", "self.name", "None"),
                            correctAnswerIdx = 0,
                            explanation = "Đối tượng r được tạo với thuộc tính name nhận giá trị 'LingoBot', do đó r.name in ra 'LingoBot'."
                        ),
                        Question(
                            id = "py_q7_1_6",
                            questionText = "Cú pháp cho class Cat kế thừa từ class Animal trong Python là gì?",
                            codeSnippet = "",
                            options = listOf("class Cat(Animal):", "class Cat extends Animal:", "class Cat inherits Animal:", "class Cat : public Animal:"),
                            correctAnswerIdx = 0,
                            explanation = "Python thể hiện tính kế thừa bằng cách đặt tên class cha trong ngoặc đơn ngay sau tên class con: class Cat(Animal):."
                        ),
                        Question(
                            id = "py_q7_1_7",
                            questionText = "Hàm super() trong phương thức của class con dùng để làm gì?",
                            codeSnippet = "class Student(Person):\n    def __init__(self, name, id):\n        super().__init__(name)\n        self.id = id",
                            options = listOf("Gọi phương thức hoặc hàm khởi tạo của lớp cha", "Xóa lớp cha khỏi bộ nhớ", "Đóng băng các biến trong lớp", "Chuyển đổi thành lớp trừu tượng"),
                            correctAnswerIdx = 0,
                            explanation = "super() trả về một đối tượng đại diện cho lớp cha, giúp tái sử dụng mã nguồn khởi tạo của lớp cha."
                        ),
                        Question(
                            id = "py_q7_1_8",
                            questionText = "Phương thức đặc biệt __str__(self) được dùng để làm gì?",
                            codeSnippet = "class Book:\n    def __str__(self):\n        return \"Lap trinh Python\"",
                            options = listOf("Trả về chuỗi văn bản đại diện cho đối tượng khi dùng lệnh print()", "Ép kiểu đối tượng thành số nguyên", "So sánh hai đối tượng với nhau", "Hủy đối tượng khỏi RAM"),
                            correctAnswerIdx = 0,
                            explanation = "__str__ trả về một chuỗi văn bản thân thiện giúp print(object) in ra thông tin đẹp mắt thay vì in địa chỉ vùng nhớ."
                        ),
                        Question(
                            id = "py_q7_1_9",
                            questionText = "GÕ PHÍM: Khai báo class rỗng tên là Hero (thêm dấu hai chấm).",
                            codeSnippet = "...",
                            options = listOf("class Hero:"),
                            correctAnswerIdx = -1,
                            explanation = "Cú pháp khai báo lớp là class Hero: với dấu hai chấm ở cuối."
                        )
                    )
                ),
                Lesson(
                    id = "py_l7_2",
                    title = "Bài 7.2: Thao tác Đọc và Ghi File",
                    description = "Thao tác với tệp văn bản, sử dụng Context Manager with open() để đảm bảo file luôn được đóng an toàn.",
                    questions = listOf(
                        Question(
                            id = "py_q7_2_1",
                            questionText = "Cú pháp nào sau đây là chuẩn Best Practice để mở và đọc file trong Python?",
                            codeSnippet = "... open(\"data.txt\", \"r\") as f:\n    content = f.read()",
                            options = listOf("with", "try", "using", "for"),
                            correctAnswerIdx = 0,
                            explanation = "Cú pháp with open(...) as f: (Context Manager) tự động đóng file an toàn ngay cả khi có ngoại lệ xảy ra trong quá trình đọc/ghi."
                        ),
                        Question(
                            id = "py_q7_2_2",
                            questionText = "Chế độ (mode) 'w' khi mở file có đặc điểm gì cần lưu ý?",
                            codeSnippet = "with open(\"out.txt\", \"w\") as f:\n    f.write(\"Hello\")",
                            options = listOf("Mở để ghi; nếu file đã tồn tại nó sẽ XÓA SẠCH nội dung cũ để ghi đè", "Chỉ mở để đọc", "Ghi nối tiếp vào cuối file", "Chỉ đọc số nguyên"),
                            correctAnswerIdx = 0,
                            explanation = "Chế độ 'w' (write) sẽ tạo file mới nếu chưa có, hoặc ghi đè (overwrite) xóa sạch toàn bộ nội dung cũ."
                        ),
                        Question(
                            id = "py_q7_2_3",
                            questionText = "Để ghi thêm dữ liệu vào cuối file mà KHÔNG làm mất nội dung cũ, ta dùng chế độ nào?",
                            codeSnippet = "with open(\"log.txt\", ...) as f:\n    f.write(\"New log entry\\n\")",
                            options = listOf("'a'", "'w'", "'r'", "'x'"),
                            correctAnswerIdx = 0,
                            explanation = "Chế độ 'a' (Append) mở file để ghi nối tiếp thêm dữ liệu vào cuối tệp mà không làm ảnh hưởng nội dung cũ."
                        ),
                        Question(
                            id = "py_q7_2_4",
                            questionText = "Phương thức nào dùng để đọc từng dòng một của file thành một danh sách (List) các chuỗi?",
                            codeSnippet = "with open(\"data.txt\") as f:\n    lines = ...",
                            options = listOf("f.readlines()", "f.all_lines()", "f.read_list()", "f.get_lines()"),
                            correctAnswerIdx = 0,
                            explanation = "f.readlines() đọc toàn bộ các dòng và gom thành một List các chuỗi ký tự."
                        ),
                        Question(
                            id = "py_q7_2_5",
                            questionText = "Hàm f.readline() khác hàm f.read() ở điểm nào?",
                            codeSnippet = "",
                            options = listOf("readline() chỉ đọc 1 dòng đơn lẻ, còn read() đọc toàn bộ file", "readline() chỉ đọc số", "read() chạy chậm hơn 100 lần", "Không có sự khác biệt"),
                            correctAnswerIdx = 0,
                            explanation = "readline() đọc một dòng duy nhất từ vị trí con trỏ hiện tại, trong khi read() đọc toàn bộ nội dung tệp thành một chuỗi lớn."
                        ),
                        Question(
                            id = "py_q7_2_6",
                            questionText = "Chuyện gì xảy ra nếu bạn cố gắng mở một file không hề tồn tại ở chế độ đọc 'r'?",
                            codeSnippet = "f = open(\"not_exist.txt\", \"r\")",
                            options = listOf("Ném ra ngoại lệ FileNotFoundError", "Tự động tạo file rỗng mới", "Trả về chuỗi rỗng", "Treo chương trình"),
                            correctAnswerIdx = 0,
                            explanation = "Mở file không tồn tại ở mode 'r' lập tức ném ra ngoại lệ FileNotFoundError."
                        ),
                        Question(
                            id = "py_q7_2_7",
                            questionText = "Tại sao nên thêm tham số encoding=\"utf-8\" khi mở tệp văn bản?",
                            codeSnippet = "open(\"vanban.txt\", \"r\", encoding=\"utf-8\")",
                            options = listOf("Để đọc và ghi đúng các ký tự tiếng Việt có dấu và Unicode, tránh lỗi font", "Để file nhẹ hơn", "Để tăng tốc độ đọc", "Bắt buộc theo chuẩn POSIX"),
                            correctAnswerIdx = 0,
                            explanation = "Chỉ định encoding=\"utf-8\" giúp xử lý chuẩn xác các ký tự tiếng Việt và ký tự quốc tế đặc biệt, tránh lỗi UnicodeDecodeError trên Windows."
                        ),
                        Question(
                            id = "py_q7_2_8",
                            questionText = "Thư viện có sẵn nào trong Python giúp thao tác với đường dẫn tệp tin đa nền tảng hiện đại?",
                            codeSnippet = "from ... import Path\np = Path(\"folder/file.txt\")",
                            options = listOf("pathlib", "filetools", "ospath", "director"),
                            correctAnswerIdx = 0,
                            explanation = "Thư viện pathlib (tích hợp sẵn từ Python 3.4) cung cấp đối tượng Path xử lý đường dẫn tệp tin cực kỳ hiện đại và an toàn."
                        ),
                        Question(
                            id = "py_q7_2_9",
                            questionText = "GÕ PHÍM: Gõ chế độ mở file để ghi thêm vào cuối (chỉ gõ chuỗi chế độ có nháy đơn).",
                            codeSnippet = "open('test.txt', ...)",
                            options = listOf("'a'"),
                            correctAnswerIdx = -1,
                            explanation = "'a' là chế độ append để ghi thêm nội dung vào cuối file."
                        )
                    )
                )
            )
        )
    )
}
