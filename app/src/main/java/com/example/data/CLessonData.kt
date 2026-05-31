package com.example.data

object CLessonData {
    val cChapters = listOf(
        Chapter(
            id = "c_ch1",
            title = "Chương 1: Cú pháp & Khai báo C",
            subtitle = "Nhập môn biên dịch cơ bản",
            lessons = listOf(
                Lesson(
                    id = "c_l1_1",
                    title = "Bài 1.1: Trống đồng C Hello World",
                    description = "Chương trình C có cấu trúc chặt chẽ. Học cách khai báo hàm main và in văn bản.",
                    questions = listOf(
                        Question(
                            id = "c_q1_1_1",
                            questionText = "Thư viện nào bắt buộc phải khai báo đầu chương trình để gọi hàm in ra printf?",
                            codeSnippet = "...",
                            options = listOf("#include <stdio.h>", "#include <conio.h>", "#include <stdlib.h>", "Không cần khai báo"),
                            correctAnswerIdx = 0,
                            explanation = "Hàm printf() nằm trong thư viện nhập xuất tiêu chuẩn của C là Standard Input/Output (<stdio.h>)."
                        ),
                        Question(
                            id = "c_q1_1_2",
                            questionText = "Mỗi phát biểu, câu lệnh đơn trong ngôn ngữ C kết thúc bằng ký tự gì?",
                            codeSnippet = "int x = 10...",
                            options = listOf("Dấu hai chấm ( : )", "Dấu chấm phẩy ( ; )", "Không cần ký tự gì", "Dấu xuống dòng"),
                            correctAnswerIdx = 1,
                            explanation = "Ngôn ngữ C quy định dấu chấm phẩy ( ; ) đóng vai trò nhận diện kết thúc hoàn chỉnh của một câu lệnh lập trình."
                        ),
                        Question(
                            id = "c_q1_1_3",
                            questionText = "Ký tự điều khiển nào dùng để in xuống dòng mới trong hàm printf?",
                            codeSnippet = "printf(\"Hello...World\");",
                            options = listOf("\\t", "\\n", "\\r", "/n"),
                            correctAnswerIdx = 1,
                            explanation = "Chuỗi thoát '\\n' (newline) được sử dụng để di chuyển con trỏ văn bản xuống dòng mới."
                        ),
                        Question(
                            id = "c_q1_1_4",
                            questionText = "Trong C, điểm bắt đầu thực thi của mọi chương trình là ở đâu?",
                            codeSnippet = "",
                            options = listOf("Hàm start()", "Hàm main()", "Từ dòng đầu tiên của file", "Phụ thuộc vào trình biên dịch"),
                            correctAnswerIdx = 1,
                            explanation = "Chương trình C luôn luôn bắt đầu thực thi từ hàm `main()`. Đây là điểm nhập (entry point) tiêu chuẩn bắt buộc phải có."
                        ),
                        Question(
                            id = "c_q1_1_5",
                            questionText = "Ký hiệu nào dùng để bắt đầu một khối lệnh (block of code) trong C?",
                            codeSnippet = "int main() ...\n    printf(\"Hi\");\n...",
                            options = listOf("[ ]", "< >", "{ }", "( )"),
                            correctAnswerIdx = 2,
                            explanation = "Dấu ngoặc nhọn `{` mở khối lệnh và `}` đóng khối lệnh để gom nhóm các mã lệnh thành một khối thống nhất (như phần thân của hàm)."
                        ),
                        Question(
                            id = "c_q1_1_6",
                            questionText = "Cách viết chú thích trên 1 dòng (single-line comment) chuẩn trong C là gì?",
                            codeSnippet = "",
                            options = listOf("# Chú thích", "// Chú thích", "/* Chú thích */", "-- Chú thích"),
                            correctAnswerIdx = 1,
                            explanation = "Giống như C++ hay Java, ngôn ngữ C (từ chuẩn C99) hỗ trợ `//` để chú thích nội dung nằm trên cùng một dòng."
                        ),
                        Question(
                            id = "c_q1_1_7",
                            questionText = "Lệnh `return 0;` trong hàm `main` có ý nghĩa gì đối với hệ điều hành?",
                            codeSnippet = "int main() {\n    return 0;\n}",
                            options = listOf("Chương trình chạy lỗi", "Chương trình chạy vô tận", "Chương trình kết thúc thành công", "Chương trình khởi động lại"),
                            correctAnswerIdx = 2,
                            explanation = "Theo quy ước, việc trả về giá trị `0` từ hàm `main` báo hiệu cho Hệ điều hành biết rằng chương trình đã kết thúc một cách an toàn và không gặp lỗi."
                        ),
                        Question(
                            id = "c_q1_1_8",
                            questionText = "Đoạn mã sau bị lỗi gì?",
                            codeSnippet = "#include <stdio.h>\nint main() {\n    printf('Hello')\n    return 0;\n}",
                            options = listOf("Chỉ lỗi thiếu chấm phẩy ở printf", "Chỉ lỗi dùng nháy đơn cho chuỗi", "Cả 2 lỗi trên", "Không có lỗi"),
                            correctAnswerIdx = 2,
                            explanation = "Chương trình có 2 lỗi: thứ nhất là chuỗi văn bản trong C phải nằm trong cặp nháy kép `\"Hello\"` (nháy đơn `'H'` chỉ dành cho 1 ký tự), và thứ hai là thiếu dấu chấm phẩy `;` sau hàm printf."
                        ),
                        Question(
                            id = "c_q1_1_9",
                            questionText = "GÕ PHÍM: Hãy nhập chính xác lệnh để in ra chuỗi \"CodeLingo\" (nhớ có dấu chấm phẩy ở cuối).",
                            codeSnippet = "int main() {\n    ...\n    return 0;\n}",
                            options = listOf("printf(\"CodeLingo\");"),
                            correctAnswerIdx = -1,
                            explanation = "Lệnh printf(\"CodeLingo\"); là lệnh xuất ra chuỗi CodeLingo hợp lệ trong C."
                        ),
                        Question(
                            id = "c_q1_1_10",
                            questionText = "GÕ PHÍM: Hãy điền kiểu dữ liệu trả về chuẩn của hàm main.",
                            codeSnippet = "... main() {\n    return 0;\n}",
                            options = listOf("int"),
                            correctAnswerIdx = -1,
                            explanation = "Hàm main theo chuẩn C phải luôn có kiểu trả về là số nguyên int."
                        )
                    )
                ),
                Lesson(
                    id = "c_l1_2",
                    title = "Bài 1.2: Định dạng & Kiểu số nguyên C",
                    description = "C quy định nghiêm ngặt về phân vùng dữ liệu số thực, số nguyên và ký tự.",
                    questions = listOf(
                        Question(
                            id = "c_q1_2_1",
                            questionText = "Định dạng thu giữ nào dùng để đại diện in ra một số nguyên int trong printf?",
                            codeSnippet = "int score = 100;\nprintf(\"...\", score);",
                            options = listOf("%f", "%s", "%d", "%c"),
                            correctAnswerIdx = 2,
                            explanation = "Ký tự định dạng `%d` (hoặc `%i`) đại diện cho kiểu dữ liệu số nguyên có dấu (decimal integer)."
                        ),
                        Question(
                            id = "c_q1_2_2",
                            questionText = "Kích thước ô nhớ chuẩn thông thường của kiểu dữ liệu char trong C là mấy byte?",
                            codeSnippet = "char ch = 'A';",
                            options = listOf("1 byte", "2 byte", "4 byte", "8 byte"),
                            correctAnswerIdx = 0,
                            explanation = "Một biến kiểu ký tự char trong ngôn ngữ C luôn sở hữu kích thước là 1 byte (8-bit), đủ chứa bảng mã ASCII."
                        ),
                        Question(
                            id = "c_q1_2_3",
                            questionText = "Kết quả in ra màn hình của biến x là bao nhiêu khi thực hiện phép chia nguyên sau?",
                            codeSnippet = "int x = 5 / 2;\nprintf(\"%d\", x);",
                            options = listOf("2.5", "2", "3", "Biên dịch lỗi"),
                            correctAnswerIdx = 1,
                            explanation = "Vì cả tử và mẫu (5 và 2) đều là kiểu số nguyên, C thực hiện phép chia lấy phần nguyên và vứt bỏ phần dư thập phân, thu về 2."
                        ),
                        Question(
                            id = "c_q1_2_4",
                            questionText = "Kiểu dữ liệu nào được dùng để lưu trữ các con số có phần thập phân (số thực)?",
                            codeSnippet = "... pi = 3.14;",
                            options = listOf("int", "float", "char", "bool"),
                            correctAnswerIdx = 1,
                            explanation = "Trong C, `float` (hoặc `double`) là kiểu dữ liệu được sử dụng để biểu diễn và lưu trữ số thực dấu phẩy động."
                        ),
                        Question(
                            id = "c_q1_2_5",
                            questionText = "Định dạng nào dùng để nhập một số thực (float) từ bàn phím bằng hàm `scanf`?",
                            codeSnippet = "float f;\nscanf(\"...\", &f);",
                            options = listOf("%d", "%f", "%c", "%s"),
                            correctAnswerIdx = 1,
                            explanation = "Ký tự `%f` được sử dụng cho kiểu `float` trong cả hàm nhập `scanf` và hàm xuất `printf`."
                        ),
                        Question(
                            id = "c_q1_2_6",
                            questionText = "Đoạn code sau in ra gì?",
                            codeSnippet = "int a = 10, b = 20;\nprintf(\"%d\", a + b);",
                            options = listOf("1020", "a + b", "30", "Lỗi"),
                            correctAnswerIdx = 2,
                            explanation = "Biểu thức `a + b` tính toán kết quả là 30, sau đó truyền vào `%d` để in ra dưới dạng chuỗi."
                        ),
                        Question(
                            id = "c_q1_2_7",
                            questionText = "Tên biến hợp lệ trong C là?",
                            codeSnippet = "",
                            options = listOf("2_number", "number 2", "_number2", "number-2"),
                            correctAnswerIdx = 2,
                            explanation = "Tên biến không được bắt đầu bằng chữ số, không chứa khoảng trắng và không dùng dấu gạch ngang (dễ nhầm với phép trừ). `_number2` là cách đặt tên hoàn toàn hợp lệ."
                        ),
                        Question(
                            id = "c_q1_2_8",
                            questionText = "Toán tử nào dùng để tăng giá trị của biến số nguyên lên 1 đơn vị?",
                            codeSnippet = "int count = 0;\ncount...;",
                            options = listOf("++", "**", "+1", "=="),
                            correctAnswerIdx = 0,
                            explanation = "Toán tử `++` (tăng) sẽ cộng trực tiếp 1 vào giá trị hiện có của biến (`count++` tương đương `count = count + 1`)."
                        ),
                        Question(
                            id = "c_q1_2_9",
                            questionText = "GÕ PHÍM: Hãy điền định dạng in ra một biến số thực (float).",
                            codeSnippet = "float pi = 3.14;\nprintf(\"...\", pi);",
                            options = listOf("%f"),
                            correctAnswerIdx = -1,
                            explanation = "Định dạng thu giữ %f được dùng để in ra dữ liệu kiểu số thực float."
                        ),
                        Question(
                            id = "c_q1_2_10",
                            questionText = "GÕ PHÍM: Khai báo một biến ký tự tên là ch và gán cho nó giá trị 'A' (có chấm phẩy).",
                            codeSnippet = "...",
                            options = listOf("char ch = 'A';"),
                            correctAnswerIdx = -1,
                            explanation = "Trong C, char ch = 'A'; dùng để khai báo và khởi tạo một biến kiểu ký tự với giá trị 'A'."
                        )
                    )
                )
            )
        ),
        Chapter(
            id = "c_ch2",
            title = "Chương 2: Điều khiển luồng trong C",
            subtitle = "Rẽ nhánh và Vòng lặp",
            lessons = listOf(
                Lesson(
                    id = "c_l2_1",
                    title = "Bài 2.1: Câu lệnh rẽ nhánh if-else",
                    description = "Sử dụng if-else để kiểm tra điều kiện và thay đổi luồng thực thi.",
                    questions = listOf(
                        Question(
                            id = "c_q2_1_1",
                            questionText = "Cú pháp đúng của câu lệnh if trong C là gì?",
                            codeSnippet = "",
                            options = listOf("if x > 5 { }", "if (x > 5) { }", "if x > 5: ", "if (x > 5) then { }"),
                            correctAnswerIdx = 1,
                            explanation = "Trong C, điều kiện của câu lệnh if bắt buộc phải nằm trong cặp ngoặc đơn `()`."
                        ),
                        Question(
                            id = "c_q2_1_2",
                            questionText = "Toán tử nào dùng để kiểm tra sự bằng nhau trong điều kiện if?",
                            codeSnippet = "if (a ... b) { }",
                            options = listOf("=", "==", "===", "!="),
                            correctAnswerIdx = 1,
                            explanation = "Toán tử `==` dùng để so sánh bằng nhau. Toán tử `=` là toán tử gán, sử dụng nhầm có thể gây ra lỗi logic nghiêm trọng."
                        ),
                        Question(
                            id = "c_q2_1_3",
                            questionText = "Đoạn mã sau in ra gì nếu x = 0?",
                            codeSnippet = "if (x) {\n    printf(\"True\");\n} else {\n    printf(\"False\");\n}",
                            options = listOf("True", "False", "Lỗi cú pháp", "Chương trình treo"),
                            correctAnswerIdx = 1,
                            explanation = "Trong C không có kiểu boolean tự nhiên chuẩn (trừ C99 stdbool). Mọi giá trị `0` đều được coi là False, còn khác `0` là True. Vì `x = 0`, nhánh `else` sẽ được chạy."
                        ),
                        Question(
                            id = "c_q2_1_4",
                            questionText = "Toán tử nào đại diện cho logic AND (Và) trong C?",
                            codeSnippet = "if (a > 0 ... b > 0)",
                            options = listOf("and", "&", "&&", "||"),
                            correctAnswerIdx = 2,
                            explanation = "Toán tử `&&` (Logical AND) yêu cầu cả 2 biểu thức hai bên phải đúng thì toàn bộ điều kiện mới đúng. `&` chỉ là toán tử Bitwise AND."
                        ),
                        Question(
                            id = "c_q2_1_5",
                            questionText = "Câu lệnh rẽ nhánh nào tốt nhất khi cần so sánh một biến số nguyên với nhiều giá trị cụ thể?",
                            codeSnippet = "",
                            options = listOf("Lồng nhiều if liên tục", "Sử dụng switch-case", "Sử dụng while", "Dùng hàm printf"),
                            correctAnswerIdx = 1,
                            explanation = "Cấu trúc `switch-case` thường hiệu quả, gọn gàng và dễ đọc hơn khi cần phân nhánh một biến số/ký tự ứng với các hằng số rõ ràng."
                        ),
                        Question(
                            id = "c_q2_1_6",
                            questionText = "Trong cấu trúc switch-case, lệnh gì phải dùng ở cuối mỗi case để không bị trôi sang case kế tiếp?",
                            codeSnippet = "case 1:\n    printf(\"Mot\");\n    ...;",
                            options = listOf("stop", "return", "exit", "break"),
                            correctAnswerIdx = 3,
                            explanation = "Nếu không có `break`, C sẽ tiếp tục thực thi các dòng code của các `case` bên dưới (hiện tượng fall-through) cho tới khi gặp `break` hoặc kết thúc switch."
                        ),
                        Question(
                            id = "c_q2_1_7",
                            questionText = "Toán tử phủ định (NOT) trong C là gì?",
                            codeSnippet = "if (...(x == 5))",
                            options = listOf("not", "!", "~", "!=="),
                            correctAnswerIdx = 1,
                            explanation = "Dấu chấm than `!` được đặt trước một biểu thức boolean để đảo ngược kết quả (True thành False, False thành True)."
                        ),
                        Question(
                            id = "c_q2_1_8",
                            questionText = "Đoạn code nào tìm giá trị lớn nhất trong 2 số bằng toán tử ba ngôi hợp lệ?",
                            codeSnippet = "",
                            options = listOf("max = (a > b) ? a : b;", "max = a > b if a else b;", "max = a > b ?? a : b;", "max = (a > b) : a ? b;"),
                            correctAnswerIdx = 0,
                            explanation = "Cú pháp toán tử ba ngôi (Ternary) trong C là: `biểu_thức_điều_kiện ? giá_trị_nếu_đúng : giá_trị_nếu_sai;`"
                        ),
                        Question(
                            id = "c_q2_1_9",
                            questionText = "GÕ PHÍM: Gõ lệnh if kiểm tra biến x bằng 5 (dùng đúng toán tử so sánh bằng).",
                            codeSnippet = "...",
                            options = listOf("if (x == 5)"),
                            correctAnswerIdx = -1,
                            explanation = "Trong C, toán tử so sánh bằng là == và điều kiện phải bọc trong ngoặc tròn."
                        )
                    )
                ),
                Lesson(
                    id = "c_l2_2",
                    title = "Bài 2.2: Vòng lặp for và while",
                    description = "Thực hiện lặp lại một đoạn mã nhiều lần bằng for hoặc while.",
                    questions = listOf(
                        Question(
                            id = "c_q2_2_1",
                            questionText = "Vòng lặp for sau đây sẽ in ra màn hình bao nhiêu lần?",
                            codeSnippet = "for (int i = 0; i < 5; i++) {\n    printf(\"Hello\");\n}",
                            options = listOf("4 lần", "5 lần", "6 lần", "Vô hạn lần"),
                            correctAnswerIdx = 1,
                            explanation = "Biến i bắt đầu từ 0 và lặp đến khi i < 5 (tức là 0, 1, 2, 3, 4). Vậy vòng lặp thực hiện 5 lần."
                        ),
                        Question(
                            id = "c_q2_2_2",
                            questionText = "Điều gì tạo nên một vòng lặp while vô hạn trong C?",
                            codeSnippet = "while (...) { }",
                            options = listOf("while(0)", "while(false)", "while(1)", "while(end)"),
                            correctAnswerIdx = 2,
                            explanation = "Trong C, mọi giá trị khác 0 đều được coi là True. `while(1)` luôn đúng nên tạo ra một vòng lặp vô hạn."
                        ),
                        Question(
                            id = "c_q2_2_3",
                            questionText = "Vòng lặp `do-while` khác với `while` ở điểm quan trọng nào?",
                            codeSnippet = "",
                            options = listOf("Chạy vô hạn lần", "Phải viết bằng chữ in hoa", "Luôn thực thi khối lệnh ít nhất 1 lần trước khi xét điều kiện", "Chỉ dùng cho số thực"),
                            correctAnswerIdx = 2,
                            explanation = "Trong `do-while`, điều kiện được kiểm tra ở **cuối** vòng lặp, do đó nó đảm bảo các câu lệnh bên trong sẽ được chạy ít nhất một lần dù điều kiện sai ngay từ đầu."
                        ),
                        Question(
                            id = "c_q2_2_4",
                            questionText = "Câu lệnh `continue` trong vòng lặp có tác dụng gì?",
                            codeSnippet = "",
                            options = listOf("Dừng hẳn vòng lặp lại", "Tạm dừng chương trình vài giây", "Bỏ qua các lệnh bên dưới và nhảy tới lần lặp tiếp theo", "Thoát khỏi hàm main"),
                            correctAnswerIdx = 2,
                            explanation = "`continue` cắt ngang bước chạy hiện tại của vòng lặp, chuyển thẳng lên phần cập nhật biến (với for) hoặc kiểm tra điều kiện lại (với while/do-while)."
                        ),
                        Question(
                            id = "c_q2_2_5",
                            questionText = "Đoạn code sau gây lỗi biên dịch ở vị trí nào? (Với chuẩn C89 cũ)",
                            codeSnippet = "for (int i=0; i<10; i++) { }",
                            options = listOf("Dùng từ khóa int trong biểu thức for", "Không có lệnh nào trong {}", "Điều kiện i<10 sai cú pháp", "Không có lỗi"),
                            correctAnswerIdx = 0,
                            explanation = "Trong tiêu chuẩn C rất cũ (C89/C90), biến vòng lặp không được khai báo bên trong lệnh `for`. Nó phải được khai báo trước đó. Tuy nhiên, chuẩn C99 trở lên đã cho phép làm điều này."
                        ),
                        Question(
                            id = "c_q2_2_6",
                            questionText = "Vòng lặp nào sau đây là vòng lặp vô hạn hợp lệ?",
                            codeSnippet = "",
                            options = listOf("for(;;)", "for( )", "for(;)", "for(1)"),
                            correctAnswerIdx = 0,
                            explanation = "Để tạo vòng lặp vô hạn với từ khóa `for`, bạn có thể bỏ trống cả 3 phần biểu thức nhưng vẫn phải giữ 2 dấu chấm phẩy `for(;;)`."
                        ),
                        Question(
                            id = "c_q2_2_7",
                            questionText = "Đoạn code này in ra số cuối cùng là bao nhiêu?",
                            codeSnippet = "int x = 0;\nwhile (x < 3) {\n    x++;\n}\nprintf(\"%d\", x);",
                            options = listOf("2", "3", "4", "0"),
                            correctAnswerIdx = 1,
                            explanation = "Vòng lặp chạy cho x=0, x=1, x=2. Sau lượt x=2, `x++` làm biến tăng lên 3. Lượt kiểm tra tiếp theo 3 < 3 (False) nên vòng lặp dừng. Cuối cùng biến giữ giá trị 3."
                        ),
                        Question(
                            id = "c_q2_2_8",
                            questionText = "Biểu thức cuối cùng `i++` trong cú pháp for đóng vai trò gì?",
                            codeSnippet = "for (khởi_tạo; điều_kiện; i++)",
                            options = listOf("Khởi tạo giá trị", "Thay đổi giá trị biến sau mỗi vòng chạy", "Kiểm tra giới hạn", "In kết quả"),
                            correctAnswerIdx = 1,
                            explanation = "Biểu thức thứ 3 (Cập nhật) luôn được thực thi một cách tự động ở cuối mỗi lần lặp, nhằm tịnh tiến các biến chạy để chuẩn bị xét điều kiện kế tiếp."
                        ),
                        Question(
                            id = "c_q2_2_9",
                            questionText = "GÕ PHÍM: Gõ toán tử logic AND để kết nối hai điều kiện trong C.",
                            codeSnippet = "...",
                            options = listOf("&&"),
                            correctAnswerIdx = -1,
                            explanation = "Toán tử && dùng cho phép logic AND."
                        )
                    )
                )
            )
        ),
        Chapter(
            id = "c_ch3",
            title = "Chương 3: Mảng & Con trỏ",
            subtitle = "Nền tảng bộ nhớ C",
            lessons = listOf(
                Lesson(
                    id = "c_l3_1",
                    title = "Bài 3.1: Mảng 1 chiều",
                    description = "Lưu trữ nhiều giá trị cùng kiểu dữ liệu liên tiếp trong bộ nhớ.",
                    questions = listOf(
                        Question(
                            id = "c_q3_1_1",
                            questionText = "Khai báo mảng số nguyên gồm 10 phần tử nào sau đây là đúng?",
                            codeSnippet = "",
                            options = listOf("int a[10];", "array int a[10];", "int[10] a;", "int a(10);"),
                            correctAnswerIdx = 0,
                            explanation = "Cú pháp khai báo mảng trong C là `kiểu_dữ_liệu tên_mảng[số_phần_tử];`."
                        ),
                        Question(
                            id = "c_q3_1_2",
                            questionText = "Chỉ số của phần tử cuối cùng trong mảng `int a[5];` là bao nhiêu?",
                            codeSnippet = "",
                            options = listOf("5", "4", "0", "6"),
                            correctAnswerIdx = 1,
                            explanation = "Chỉ số mảng bắt đầu từ 0. Với mảng 5 phần tử, chỉ số lớn nhất là 5 - 1 = 4."
                        ),
                        Question(
                            id = "c_q3_1_3",
                            questionText = "Làm cách nào khởi tạo các giá trị đầu tiên cho mảng ngay khi khai báo?",
                            codeSnippet = "",
                            options = listOf("int a[3] = (1, 2, 3);", "int a[3] = [1, 2, 3];", "int a[3] = {1, 2, 3};", "int a[3] := 1,2,3;"),
                            correctAnswerIdx = 2,
                            explanation = "Ngôn ngữ C sử dụng cặp ngoặc nhọn `{}` để bao bọc các danh sách khởi tạo của mảng."
                        ),
                        Question(
                            id = "c_q3_1_4",
                            questionText = "Điều gì xảy ra khi bạn truy cập vượt quá phạm vi mảng, ví dụ gọi `a[10]` của mảng 5 phần tử?",
                            codeSnippet = "",
                            options = listOf("Trình biên dịch báo lỗi ngay", "Chương trình sẽ truy cập một vùng nhớ ngẫu nhiên không xác định (Undefined Behavior)", "C tự động thêm phần tử", "C tự báo lỗi OutOfBounds"),
                            correctAnswerIdx = 1,
                            explanation = "C không tự động kiểm tra biên bảo vệ cho mảng lúc thực thi (runtime) để tối đa tốc độ. Việc truy cập ngoài mảng dẫn đến hành vi không xác định, có thể gây crash."
                        ),
                        Question(
                            id = "c_q3_1_5",
                            questionText = "Để duyệt mảng 1 chiều, vòng lặp nào thường được dùng phổ biến nhất?",
                            codeSnippet = "",
                            options = listOf("for", "while", "do-while", "foreach"),
                            correctAnswerIdx = 0,
                            explanation = "Vòng lặp `for` sinh ra hoàn hảo cho việc duyệt qua mảng do nó chứa sẵn các tham số cấu hình: điểm xuất phát `i=0`, điểm kết thúc `i<n` và biến nhảy `i++`."
                        ),
                        Question(
                            id = "c_q3_1_6",
                            questionText = "Chuỗi văn bản (String) trong C bản chất thực sự là gì?",
                            codeSnippet = "char s[] = \"CodeLingo\";",
                            options = listOf("Một kiểu dữ liệu class string", "Một mảng các ký tự (char array)", "Một con trỏ hàm", "Một tệp tin"),
                            correctAnswerIdx = 1,
                            explanation = "C không cung cấp kiểu chuỗi phức tạp. Một chuỗi chỉ là một mảng 1 chiều chứa liên tiếp nhiều ký tự `char`, và kết thúc bởi ký tự NULL (`'\\0'`)."
                        ),
                        Question(
                            id = "c_q3_1_7",
                            questionText = "Ký tự kết thúc chuỗi bí mật luôn có ở cuối mọi string C là gì?",
                            codeSnippet = "char str[] = \"A\";",
                            options = listOf("\\n", "EOF", "\\0", "\\end"),
                            correctAnswerIdx = 2,
                            explanation = "Ký tự Null character `\\0` được tự động nối vào cuối mỗi chuỗi do người dùng khai báo, cho hệ thống C biết ranh giới nơi chuỗi kết thúc."
                        ),
                        Question(
                            id = "c_q3_1_8",
                            questionText = "Dùng hàm nào trong thư viện `<string.h>` để lấy độ dài của một chuỗi chữ?",
                            codeSnippet = "char str[] = \"Hello\";\nint len = ...;",
                            options = listOf("str_len(str)", "length(str)", "strlen(str)", "size(str)"),
                            correctAnswerIdx = 2,
                            explanation = "Hàm `strlen` (string length) sẽ đếm các ký tự trong mảng (cho đến khi chạm trán NULL terminator) và trả về số lượng ký tự."
                        ),
                        Question(
                            id = "c_q3_1_9",
                            questionText = "GÕ PHÍM: Gõ từ khóa để dừng hoàn toàn vòng lặp (nhớ có chấm phẩy).",
                            codeSnippet = "...",
                            options = listOf("break;"),
                            correctAnswerIdx = -1,
                            explanation = "Lệnh break; giúp nhảy ra khỏi vòng lặp ngay lập tức."
                        )
                    )
                ),
                Lesson(
                    id = "c_l3_2",
                    title = "Bài 3.2: Cơ bản về Con trỏ",
                    description = "Con trỏ (Pointer) lưu trữ địa chỉ bộ nhớ của một biến khác.",
                    questions = listOf(
                        Question(
                            id = "c_q3_2_1",
                            questionText = "Toán tử nào dùng để lấy địa chỉ của một biến?",
                            codeSnippet = "int x = 10;\nint *ptr = ...x;",
                            options = listOf("*", "->", "&", "@"),
                            correctAnswerIdx = 2,
                            explanation = "Toán tử `&` (address-of) được dùng để lấy địa chỉ bộ nhớ của một biến trong C."
                        ),
                        Question(
                            id = "c_q3_2_2",
                            questionText = "Toán tử nào dùng để lấy giá trị tại địa chỉ mà con trỏ đang trỏ tới?",
                            codeSnippet = "int x = 10;\nint *ptr = &x;\nprintf(\"%d\", ...ptr);",
                            options = listOf("&", "*", "->", "$"),
                            correctAnswerIdx = 1,
                            explanation = "Toán tử `*` (dereference) dùng để truy xuất hoặc sửa đổi giá trị tại vùng nhớ mà con trỏ đang trỏ tới."
                        ),
                        Question(
                            id = "c_q3_2_3",
                            questionText = "Một con trỏ kiểu `int*` được tạo ra để trỏ tới loại dữ liệu gì?",
                            codeSnippet = "",
                            options = listOf("Ký tự", "Số thực", "Số nguyên", "Một mảng bất kỳ"),
                            correctAnswerIdx = 2,
                            explanation = "Kiểu của con trỏ phản ánh kiểu của giá trị tại ô nhớ mà nó trỏ tới. `int*` có nghĩa nó lưu địa chỉ của một ô nhớ kiểu `int`."
                        ),
                        Question(
                            id = "c_q3_2_4",
                            questionText = "Tên của một mảng bản thân nó cũng đóng vai trò là một cái gì?",
                            codeSnippet = "int arr[5];",
                            options = listOf("Một số nguyên", "Một hằng số con trỏ trỏ vào phần tử đầu tiên", "Một vòng lặp", "Một struct"),
                            correctAnswerIdx = 1,
                            explanation = "Trong C, bản chất tên mảng phân rã thành một con trỏ trỏ trực tiếp đến phần tử đầu tiên (`&arr[0]`)."
                        ),
                        Question(
                            id = "c_q3_2_5",
                            questionText = "Con trỏ có thể chứa một giá trị đặc biệt ám chỉ nó \"không trỏ đi đâu cả\" là gì?",
                            codeSnippet = "int *p = ...;",
                            options = listOf("NONE", "0x00", "NULL", "EMPTY"),
                            correctAnswerIdx = 2,
                            explanation = "Khởi tạo một con trỏ bằng `NULL` (hay số 0) đảm bảo rằng con trỏ đó hiện tại đang rỗng và an toàn, tránh trỏ tới các vùng nhớ rác nguy hiểm."
                        ),
                        Question(
                            id = "c_q3_2_6",
                            questionText = "Con trỏ tới mảng ký tự thường dùng để tạo loại dữ liệu gì cực phổ biến trong C?",
                            codeSnippet = "char *msg = \"Hi\";",
                            options = listOf("Mảng 2 chiều", "Struct", "Chuỗi ký tự (String) động", "File"),
                            correctAnswerIdx = 2,
                            explanation = "Thay vì khai báo mảng `char[]`, một chuỗi cũng có thể được quản lý linh hoạt bằng con trỏ `char*` trỏ tới dãy ký tự."
                        ),
                        Question(
                            id = "c_q3_2_7",
                            questionText = "Toán tử số học áp dụng lên con trỏ (`ptr + 1`) hoạt động như thế nào?",
                            codeSnippet = "",
                            options = listOf("Cộng thêm số học 1 vào địa chỉ gốc", "Tiến lên vị trí bộ nhớ tiếp theo dựa theo kích thước kiểu dữ liệu", "Báo lỗi", "Làm thay đổi giá trị x"),
                            correctAnswerIdx = 1,
                            explanation = "Khi cộng `1` vào con trỏ, C sẽ nhảy địa chỉ tiến thêm một khoảng đúng bằng kích thước Byte của kiểu dữ liệu mà nó đang trỏ (Ví dụ int là tăng 4 byte)."
                        ),
                        Question(
                            id = "c_q3_2_8",
                            questionText = "Làm sao để gán một giá trị mới cho ô nhớ mà con trỏ đang nắm giữ?",
                            codeSnippet = "int x = 5;\nint *p = &x;\n... = 99;",
                            options = listOf("p = 99", "*p = 99", "&p = 99", "x = &99"),
                            correctAnswerIdx = 1,
                            explanation = "Sử dụng lại toán tử giải tham chiếu `*`. Lệnh `*p = 99` sẽ ghi đè giá trị 99 trực tiếp lên ô nhớ của biến `x` mà `p` đang trỏ đến."
                        ),
                        Question(
                            id = "c_q3_2_9",
                            questionText = "GÕ PHÍM: Gõ lệnh vòng lặp while với điều kiện đúng mãi mãi (dùng số 1).",
                            codeSnippet = "...",
                            options = listOf("while(1)"),
                            correctAnswerIdx = -1,
                            explanation = "Trong C, while(1) tạo một vòng lặp vô hạn vì 1 tương đương với true."
                        )
                    )
                )
            )
        )
    )
}
