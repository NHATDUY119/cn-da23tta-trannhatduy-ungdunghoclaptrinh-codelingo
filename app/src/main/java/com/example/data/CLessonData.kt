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
                            options = listOf("Chương trình chỉ lỗi thiếu chấm phẩy", "Chương trình chỉ lỗi dùng nháy đơn cho chuỗi", "Cả 2 lỗi: nháy đơn cho chuỗi và thiếu chấm phẩy", "Không có lỗi nào"),
                            correctAnswerIdx = 2,
                            explanation = "Chương trình có 2 lỗi: thứ nhất là chuỗi văn bản trong C phải nằm trong cặp nháy kép \"Hello\" (nháy đơn 'H' chỉ dành cho 1 ký tự), và thứ hai là thiếu dấu chấm phẩy ; sau hàm printf."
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
                        ),
                    )
                ),
                Lesson(
                    id = "c_l1_2",
                    title = "Bài 1.2: Định dạng & Kiểu số nguyên C",
                    description = "C quy định nghiêm ngặt về phân vùng dữ liệu số thực, số nguyên và ký tự.",
                    questions = listOf(
                        Question(
                            id = "c_q1_2_1",
                            questionText = "Đặc tả định dạng (Format Specifier) nào dùng cho số nguyên `int` trong hàm printf và scanf?",
                            codeSnippet = "int age = 20;\nprintf(\"...\", age);",
                            options = listOf("%f", "%d", "%s", "%c"),
                            correctAnswerIdx = 1,
                            explanation = "Ký hiệu `%d` (hoặc `%i`) đại diện cho số nguyên hệ thập phân (decimal integer) có dấu trong C."
                        ),
                        Question(
                            id = "c_q1_2_2",
                            questionText = "Để in một số thực `float` ra màn hình, đặc tả định dạng nào sau đây là chính xác?",
                            codeSnippet = "float pi = 3.14;\nprintf(\"...\", pi);",
                            options = listOf("%f", "%d", "%c", "%lf"),
                            correctAnswerIdx = 0,
                            explanation = "`%f` được sử dụng để xuất biến kiểu số thực `float` ra màn hình."
                        ),
                        Question(
                            id = "c_q1_2_3",
                            questionText = "Toán tử nào bắt buộc phải đặt trước tên biến khi nhập dữ liệu bằng hàm `scanf` cho biến số nguyên?",
                            codeSnippet = "int n;\nscanf(\"%d\", ...n);",
                            options = listOf("*", "&", "#", "\$"),
                            correctAnswerIdx = 1,
                            explanation = "Toán tử địa chỉ `&` dùng để truyền địa chỉ ô nhớ của biến `n` cho hàm scanf ghi dữ liệu vào."
                        ),
                        Question(
                            id = "c_q1_2_4",
                            questionText = "Kiểu dữ liệu nào dùng để lưu trữ một ký tự đơn trong bảng mã ASCII?",
                            codeSnippet = "... ch = 'A';",
                            options = listOf("string", "char", "letter", "byte"),
                            correctAnswerIdx = 1,
                            explanation = "Kiểu `char` chiếm 1 byte trong bộ nhớ và lưu trữ đúng một ký tự đơn trong cặp dấu nháy đơn `'A'`."
                        ),
                        Question(
                            id = "c_q1_2_5",
                            questionText = "Kết quả in ra của đoạn mã sau là gì?",
                            codeSnippet = "int a = 7, b = 2;\nprintf(\"%d\", a / b);",
                            options = listOf("3.5", "3", "4", "Báo lỗi chia"),
                            correctAnswerIdx = 1,
                            explanation = "Vì cả hai toán hạng đều là số nguyên (int), C sẽ thực hiện phép chia lấy phần nguyên (Integer Division), bỏ qua phần thập phân để được kết quả là 3."
                        ),
                        Question(
                            id = "c_q1_2_6",
                            questionText = "Toán tử nào dùng để lấy số dư của phép chia giữa hai số nguyên trong C?",
                            codeSnippet = "int rem = 10 ... 3; // rem = 1",
                            options = listOf("//", "%", "mod", "^"),
                            correctAnswerIdx = 1,
                            explanation = "Toán tử phần trăm `%` (modulo) trả về phần dư của phép chia nguyên."
                        ),
                        Question(
                            id = "c_q1_2_7",
                            questionText = "Cách khai báo một hằng số không thể thay đổi giá trị trong C là gì?",
                            codeSnippet = "... int MAX = 100;",
                            options = listOf("final", "static", "const", "immutable"),
                            correctAnswerIdx = 2,
                            explanation = "Từ khóa `const` đặt trước kiểu dữ liệu biến biến đó thành hằng số chỉ đọc (read-only)."
                        ),
                        Question(
                            id = "c_q1_2_8",
                            questionText = "Làm thế nào để in số thực lấy chính xác 2 chữ số sau dấu phẩy?",
                            codeSnippet = "float price = 12.3456;\nprintf(\"...\", price);",
                            options = listOf("%.2f", "%2f", "%0.2", "%f.2"),
                            correctAnswerIdx = 0,
                            explanation = "Cú pháp `%.2f` chỉ định độ chính xác (precision) là 2 chữ số phần thập phân."
                        ),
                        Question(
                            id = "c_q1_2_9",
                            questionText = "GÕ PHÍM: Gõ lệnh khai báo biến số nguyên x có giá trị khởi tạo bằng 10.",
                            codeSnippet = "...",
                            options = listOf("int x = 10;"),
                            correctAnswerIdx = -1,
                            explanation = "Khai báo kiểu dữ liệu int x = 10; với dấu chấm phẩy ở cuối là chuẩn ngữ pháp C."
                        ),
                        Question(
                            id = "c_q1_2_10",
                            questionText = "GÕ PHÍM: Nhập format specifier cho ký tự đơn (ví dụ dùng cho printf('ch = %...'))",
                            codeSnippet = "...",
                            options = listOf("%c"),
                            correctAnswerIdx = -1,
                            explanation = "Ký hiệu %c đại diện cho kiểu ký tự char."
                        ),
                    )
                ),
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
                    description = "Sử dụng if-else và switch-case để kiểm tra điều kiện và thay đổi luồng thực thi.",
                    questions = listOf(
                        Question(
                            id = "c_q2_1_1",
                            questionText = "Biểu thức điều kiện trong câu lệnh `if` của ngôn ngữ C bắt buộc phải đặt trong cặp dấu nào?",
                            codeSnippet = "if ... x > 0 ... {\n    printf(\"Duong\");\n}",
                            options = listOf("[ ]", "{ }", "( )", "< >"),
                            correctAnswerIdx = 2,
                            explanation = "Trong C, điều kiện của lệnh if bắt buộc phải được bao bọc bởi cặp dấu ngoặc đơn `( )`."
                        ),
                        Question(
                            id = "c_q2_1_2",
                            questionText = "Trong C (trước chuẩn C99), giá trị nào được coi là điều kiện SAI (False)?",
                            codeSnippet = "if (0) { printf(\"A\"); } else { printf(\"B\"); }",
                            options = listOf("Số 0", "Số âm (-1)", "Số 1", "Số khác 0"),
                            correctAnswerIdx = 0,
                            explanation = "Trong C cổ điển, số 0 đại diện cho False, bất kỳ giá trị nào khác 0 (kể cả số âm hay số dương) đều được coi là True."
                        ),
                        Question(
                            id = "c_q2_1_3",
                            questionText = "Toán tử so sánh bằng (kiểm tra 2 vế bằng nhau) trong C được viết như thế nào?",
                            codeSnippet = "if (score ... 100) { printf(\"Tuyet doi\"); }",
                            options = listOf("=", "==", "===", "equals"),
                            correctAnswerIdx = 1,
                            explanation = "Toán tử `==` dùng để so sánh bằng, trong khi dấu `=` đơn là toán tử gán giá trị."
                        ),
                        Question(
                            id = "c_q2_1_4",
                            questionText = "Toán tử logic VÀ (AND) trong C được viết bằng ký hiệu nào?",
                            codeSnippet = "if (a > 0 ... b > 0) { ... }",
                            options = listOf("and", "&", "&&", "AND"),
                            correctAnswerIdx = 2,
                            explanation = "Toán tử logic AND là `&&`. Cả 2 vế đều phải True thì toàn bộ biểu thức mới True."
                        ),
                        Question(
                            id = "c_q2_1_5",
                            questionText = "Từ khóa nào dùng để thoát ra khỏi khối `switch-case` khi tìm thấy trường hợp khớp?",
                            codeSnippet = "switch(n) {\n    case 1: printf(\"Mot\"); ...\n}",
                            options = listOf("exit", "stop", "break", "continue"),
                            correctAnswerIdx = 2,
                            explanation = "Lệnh `break` lập tức ngắt việc thực thi và thoát ra khỏi switch-case, tránh hiện tượng rơi tự do (fall-through)."
                        ),
                        Question(
                            id = "c_q2_1_6",
                            questionText = "Trong cấu trúc `switch-case`, nhánh nào sẽ được thực thi khi không có case nào khớp?",
                            codeSnippet = "",
                            options = listOf("else", "default", "otherwise", "catch"),
                            correctAnswerIdx = 1,
                            explanation = "Nhánh `default:` đóng vai trò tương tự như `else` cuối cùng, bắt các trường hợp không trùng khớp."
                        ),
                        Question(
                            id = "c_q2_1_7",
                            questionText = "Đoạn code sau in ra gì khi x = 5?",
                            codeSnippet = "int x = 5;\nif (x = 0) {\n    printf(\"A\");\n} else {\n    printf(\"B\");\n}",
                            options = listOf("A", "B", "Lỗi cú pháp không thể gán", "Không in ra gì"),
                            correctAnswerIdx = 1,
                            explanation = "Đây là bug kinh điển! Phép gán `x = 0` trả về giá trị 0 (tương đương False), do đó chương trình nhảy vào nhánh else in ra B."
                        ),
                        Question(
                            id = "c_q2_1_8",
                            questionText = "Toán tử 3 ngôi (Ternary Operator) nào sau đây tương đương với cấu trúc if-else rút gọn?",
                            codeSnippet = "int max = (a > b) ... a ... b;",
                            options = listOf("? và :", "if và else", "-> và :", ": và ?"),
                            correctAnswerIdx = 0,
                            explanation = "Cú pháp: `điều_kiện ? giá_trị_nếu_đúng : giá_trị_nếu_sai`."
                        ),
                        Question(
                            id = "c_q2_1_9",
                            questionText = "GÕ PHÍM: Gõ lệnh kiểm tra nếu biến tuổi `age` lớn hơn hoặc bằng 18 (không cần thân hàm).",
                            codeSnippet = "...",
                            options = listOf("if(age >= 18)"),
                            correctAnswerIdx = -1,
                            explanation = "Cú pháp chuẩn là if(age >= 18) với điều kiện đặt trong ngoặc tròn."
                        ),
                    )
                ),
                Lesson(
                    id = "c_l2_2",
                    title = "Bài 2.2: Vòng lặp for và while",
                    description = "Thực hiện lặp lại một đoạn mã nhiều lần bằng for, while hoặc do-while.",
                    questions = listOf(
                        Question(
                            id = "c_q2_2_1",
                            questionText = "Cấu trúc vòng lặp for trong C gồm mấy thành phần cách nhau bởi dấu chấm phẩy?",
                            codeSnippet = "for (khoi_tao; dieu_kien; buoc_nhay)",
                            options = listOf("2 thành phần", "3 thành phần", "4 thành phần", "1 thành phần"),
                            correctAnswerIdx = 1,
                            explanation = "Vòng lặp for gồm 3 thành phần: Khởi tạo biến lặp, Điều kiện dừng, và Bước nhảy biến lặp sau mỗi vòng."
                        ),
                        Question(
                            id = "c_q2_2_2",
                            questionText = "Vòng lặp sau sẽ in ra chữ \"Hi\" bao nhiêu lần?",
                            codeSnippet = "for (int i = 0; i < 5; i++) {\n    printf(\"Hi\\n\");\n}",
                            options = listOf("4 lần", "5 lần", "6 lần", "Vô hạn lần"),
                            correctAnswerIdx = 1,
                            explanation = "Biến i nhận các giá trị: 0, 1, 2, 3, 4 (tổng cộng 5 lần lặp). Khi i = 5 thì điều kiện 5 < 5 sai và thoát."
                        ),
                        Question(
                            id = "c_q2_2_3",
                            questionText = "Điểm khác biệt quan trọng nhất giữa `while` và `do-while` là gì?",
                            codeSnippet = "",
                            options = listOf("do-while luôn thực thi thân vòng lặp ít nhất 1 lần trước khi kiểm tra điều kiện", "while nhanh hơn do-while", "do-while không cần điều kiện dừng", "while có thể lặp vô hạn còn do-while thì không"),
                            correctAnswerIdx = 0,
                            explanation = "`do-while` kiểm tra điều kiện ở cuối (post-test loop), do đó thân vòng lặp được bảo đảm chạy ít nhất một lần đầu tiên."
                        ),
                        Question(
                            id = "c_q2_2_4",
                            questionText = "Lệnh nào dùng để bỏ qua các câu lệnh còn lại trong vòng lặp hiện tại và nhảy sang lần lặp kế tiếp?",
                            codeSnippet = "",
                            options = listOf("break", "continue", "skip", "pass"),
                            correctAnswerIdx = 1,
                            explanation = "`continue` lập tức bỏ qua phần còn lại của thân vòng lặp hiện tại và chuyển sang bước tăng/kiểm tra cho vòng lặp mới."
                        ),
                        Question(
                            id = "c_q2_2_5",
                            questionText = "Vòng lặp sau đây gặp vấn đề nghiêm trọng gì?",
                            codeSnippet = "int i = 1;\nwhile (i <= 5) {\n    printf(\"%d \", i);\n}",
                            options = listOf("Lỗi biên dịch thiếu chấm phẩy", "Vòng lặp vô hạn (Infinite Loop)", "Không in ra gì cả", "Lỗi chia cho 0"),
                            correctAnswerIdx = 1,
                            explanation = "Biến `i` không bao giờ được tăng giá trị (thiếu i++), nên điều kiện 1 <= 5 luôn đúng mãi mãi \$\\rightarrow\$ Vòng lặp vô hạn!"
                        ),
                        Question(
                            id = "c_q2_2_6",
                            questionText = "Đoạn code sau in ra giá trị nào của i?",
                            codeSnippet = "int i;\nfor (i = 0; i < 3; i++) {}\nprintf(\"%d\", i);",
                            options = listOf("2", "3", "0", "Báo lỗi biến i"),
                            correctAnswerIdx = 1,
                            explanation = "Khi i = 2, i++ tăng lên 3, điều kiện 3 < 3 sai nên thoát vòng for. Giá trị cuối cùng của i được giữ lại là 3."
                        ),
                        Question(
                            id = "c_q2_2_7",
                            questionText = "Toán tử `i++` và `++i` khác nhau ở điểm nào khi dùng trong một biểu thức?",
                            codeSnippet = "int a = 5; int b = a++;",
                            options = listOf("a++ gán giá trị cũ của a cho b trước rồi mới tăng a lên 1", "++i chậm hơn i++", "Hoàn toàn giống nhau không khác gì", "a++ tăng a lên 2 đơn vị"),
                            correctAnswerIdx = 0,
                            explanation = "Hậu tố `a++` trả về giá trị trước khi tăng (b nhận 5, a thành 6). Tiền tố `++a` tăng trước rồi mới trả về giá trị mới."
                        ),
                        Question(
                            id = "c_q2_2_8",
                            questionText = "Cách tạo một vòng lặp for vô hạn chuẩn trong C là gì?",
                            codeSnippet = "",
                            options = listOf("for(;;)", "for(1)", "for(while)", "for(0; 0; 0)"),
                            correctAnswerIdx = 0,
                            explanation = "Cú pháp `for(;;)` bỏ trống cả 3 thành phần được hiểu là một vòng lặp vô tận (tương đương `while(1)`)."
                        ),
                        Question(
                            id = "c_q2_2_9",
                            questionText = "GÕ PHÍM: Gõ từ khóa dùng để thoát hoàn toàn khỏi vòng lặp ngay lập tức.",
                            codeSnippet = "...",
                            options = listOf("break;"),
                            correctAnswerIdx = -1,
                            explanation = "Lệnh break; dùng để ngắt vòng lặp ngay tại thời điểm đó."
                        ),
                    )
                ),
            )
        ),
        Chapter(
            id = "c_ch3",
            title = "Chương 3: Hàm & Cơ chế truyền tham số",
            subtitle = "Tái sử dụng mã nguồn & Call Stack",
            lessons = listOf(
                Lesson(
                    id = "c_l3_1",
                    title = "Bài 3.1: Khai báo và Định nghĩa hàm",
                    description = "Học cách chia nhỏ chương trình thành các hàm độc lập, nguyên mẫu hàm và giá trị trả về.",
                    questions = listOf(
                        Question(
                            id = "c_q3_1_1",
                            questionText = "Từ khóa nào biểu thị một hàm KHÔNG trả về bất kỳ giá trị nào trong C?",
                            codeSnippet = "... inLoiChao() {\n    printf(\"Xin chao!\\n\");\n}",
                            options = listOf("null", "empty", "void", "none"),
                            correctAnswerIdx = 2,
                            explanation = "Kiểu `void` được dùng làm kiểu trả về của hàm khi hàm đó chỉ thực hiện hành động mà không trả về kết quả."
                        ),
                        Question(
                            id = "c_q3_1_2",
                            questionText = "Nguyên mẫu hàm (Function Prototype) được đặt ở đâu và có vai trò gì?",
                            codeSnippet = "int tinhTong(int a, int b); // Đây là gì?",
                            options = listOf("Khai báo trước với trình biên dịch về tên hàm, kiểu trả về và tham số trước khi định nghĩa chi tiết", "Là hàm thực thi chính", "Là chú thích code", "Là một biến số đặc biệt"),
                            correctAnswerIdx = 0,
                            explanation = "Function Prototype giúp compiler biết thông tin về hàm nếu hàm đó được gọi trước khi phần thân hàm được viết ở dưới."
                        ),
                        Question(
                            id = "c_q3_1_3",
                            questionText = "Từ khóa nào dùng để trả kết quả từ một hàm về nơi đã gọi nó?",
                            codeSnippet = "int binhPhuong(int x) {\n    ... x * x;\n}",
                            options = listOf("give", "send", "return", "output"),
                            correctAnswerIdx = 2,
                            explanation = "`return` trả về giá trị tính toán và ngay lập tức kết thúc quá trình thực thi của hàm đó."
                        ),
                        Question(
                            id = "c_q3_1_4",
                            questionText = "Các biến được khai báo bên trong thân một hàm có tính chất gì?",
                            codeSnippet = "void test() {\n    int temp = 100;\n}",
                            options = listOf("Biến toàn cục, file nào cũng đọc được", "Biến cục bộ (local variable), chỉ tồn tại trong phạm vi hàm test và bị hủy khi hàm kết thúc", "Biến lưu vĩnh viễn trong ổ cứng", "Biến con trỏ"),
                            correctAnswerIdx = 1,
                            explanation = "Biến khai báo trong hàm được cấp phát trên Stack Frame của hàm đó và bị giải phóng tự động khi hàm return."
                        ),
                        Question(
                            id = "c_q3_1_5",
                            questionText = "Đoạn code sau in ra kết quả gì?",
                            codeSnippet = "int nhanDoi(int n) {\n    return n * 2;\n}\nint main() {\n    printf(\"%d\", nhanDoi(5));\n    return 0;\n}",
                            options = listOf("5", "10", "2", "Lỗi biên dịch"),
                            correctAnswerIdx = 1,
                            explanation = "Hàm nhanDoi(5) nhận tham số n = 5, tính 5 * 2 = 10 và return 10, printf in ra 10."
                        ),
                        Question(
                            id = "c_q3_1_6",
                            questionText = "Một hàm có thể gọi lại chính nó được gọi là kỹ thuật gì?",
                            codeSnippet = "int giaiThua(int n) {\n    if (n <= 1) return 1;\n    return n * giaiThua(n - 1);\n}",
                            options = listOf("Vòng lặp", "Đệ quy (Recursion)", "Kế thừa", "Đa hình"),
                            correctAnswerIdx = 1,
                            explanation = "Kỹ thuật một hàm tự gọi lại chính nó với bài toán con nhỏ hơn kèm điều kiện dừng được gọi là Đệ quy (Recursion)."
                        ),
                        Question(
                            id = "c_q3_1_7",
                            questionText = "Điều gì xảy ra nếu hàm đệ quy không có điều kiện dừng (base case)?",
                            codeSnippet = "",
                            options = listOf("Chương trình chạy nhanh hơn", "Tràn ngăn xếp gọi hàm (Stack Overflow)", "Hệ điều hành tắt máy", "Không có lỗi gì"),
                            correctAnswerIdx = 1,
                            explanation = "Các stack frame liên tục được đẩy vào Call Stack mà không bao giờ được pop giải phóng, dẫn tới lỗi tràn bộ nhớ Stack Overflow (Segfault)."
                        ),
                        Question(
                            id = "c_q3_1_8",
                            questionText = "Tham số hình thức (Parameter) và Đối số thực sự (Argument) khác nhau như thế nào?",
                            codeSnippet = "int add(int a, int b) { ... } // a, b là gì?\nadd(10, 20); // 10, 20 là gì?",
                            options = listOf("a, b là Parameter (khai báo); 10, 20 là Argument (giá trị thực tế khi gọi)", "Hoàn toàn giống nhau không phân biệt", "a, b là Argument; 10, 20 là Parameter", "C không có khái niệm tham số"),
                            correctAnswerIdx = 0,
                            explanation = "Parameter là biến định nghĩa trong tiêu đề hàm; Argument là giá trị thực tế truyền vào khi gọi hàm."
                        ),
                        Question(
                            id = "c_q3_1_9",
                            questionText = "GÕ PHÍM: Khai báo tiêu đề hàm tên là `xinChao`, không nhận tham số và không trả về giá trị (thêm dấu mở ngoặc nhọn).",
                            codeSnippet = "...",
                            options = listOf("void xinChao() {"),
                            correctAnswerIdx = -1,
                            explanation = "void xinChao() { là cú pháp định nghĩa hàm không trả về giá trị và không có tham số."
                        ),
                    )
                ),
                Lesson(
                    id = "c_l3_2",
                    title = "Bài 3.2: Truyền tham trị vs Truyền con trỏ",
                    description = "Hiểu rõ cơ chế sao chép giá trị (Pass-by-value) và cách dùng con trỏ để sửa đổi biến gốc.",
                    questions = listOf(
                        Question(
                            id = "c_q3_2_1",
                            questionText = "Theo mặc định trong C, cơ chế truyền tham số vào hàm hoạt động theo kiểu nào?",
                            codeSnippet = "void tang(int x) { x++; }",
                            options = listOf("Truyền tham chiếu trực tiếp", "Truyền tham trị (Pass-by-value - sao chép giá trị)", "Truyền con trỏ ẩn", "Truyền địa chỉ"),
                            correctAnswerIdx = 1,
                            explanation = "C thuần túy chỉ có Pass-by-value. Khi truyền một biến, C sẽ copy giá trị của biến đó sang một ô nhớ mới trong Stack của hàm con."
                        ),
                        Question(
                            id = "c_q3_2_2",
                            questionText = "Đoạn code sau in ra giá trị của a là bao nhiêu sau khi gọi hàm tangLen?",
                            codeSnippet = "void tangLen(int x) {\n    x = x + 10;\n}\nint main() {\n    int a = 5;\n    tangLen(a);\n    printf(\"%d\", a);\n    return 0;\n}",
                            options = listOf("15", "5", "10", "Báo lỗi biên dịch"),
                            correctAnswerIdx = 1,
                            explanation = "Vì hàm chỉ thay đổi bản sao `x`, biến gốc `a` trong main hoàn toàn không bị ảnh hưởng, vẫn giữ nguyên giá trị 5."
                        ),
                        Question(
                            id = "c_q3_2_3",
                            questionText = "Để hàm có thể thay đổi trực tiếp giá trị của biến `a` ở hàm gọi, ta phải truyền cái gì vào hàm?",
                            codeSnippet = "void tangThat(int *p) { ... }\n// Trong main:\ntangThat(...);",
                            options = listOf("Giá trị a", "Địa chỉ của biến &a", "Chuỗi \"a\"", "Số 0"),
                            correctAnswerIdx = 1,
                            explanation = "Ta phải truyền địa chỉ ô nhớ `&a` cho một biến con trỏ `int *p` tiếp nhận, từ đó hàm can thiệp trực tiếp vào ô nhớ gốc."
                        ),
                        Question(
                            id = "c_q3_2_4",
                            questionText = "Cách viết thân hàm hoán vị hai số `swap` chuẩn xác trong C là gì?",
                            codeSnippet = "void swap(int *a, int *b) {\n    ...\n}",
                            options = listOf("int temp = *a; *a = *b; *b = temp;", "int temp = a; a = b; b = temp;", "*a = *b; *b = *a;", "a = &b; b = &a;"),
                            correctAnswerIdx = 0,
                            explanation = "Dùng biến phụ temp lưu giá trị `*a`, gán giá trị tại `*b` cho `*a`, sau đó gán `temp` cho `*b`."
                        ),
                        Question(
                            id = "c_q3_2_5",
                            questionText = "Khi gọi hàm `swap(int *a, int *b)`, lời gọi trong hàm main phải viết thế nào với 2 biến x và y?",
                            codeSnippet = "int x = 1, y = 2;\nswap(...);",
                            options = listOf("swap(x, y);", "swap(*x, *y);", "swap(&x, &y);", "swap(int x, int y);"),
                            correctAnswerIdx = 2,
                            explanation = "Vì hàm yêu cầu 2 con trỏ, ta phải dùng toán tử `&` để truyền địa chỉ ô nhớ: `swap(&x, &y);`."
                        ),
                        Question(
                            id = "c_q3_2_6",
                            questionText = "Khi truyền một mảng `int arr[]` vào hàm, thực chất C đang truyền cái gì?",
                            codeSnippet = "void xuatMang(int a[], int n) { ... }",
                            options = listOf("Sao chép toàn bộ các phần tử của mảng", "Truyền con trỏ trỏ đến phần tử đầu tiên của mảng (&a[0])", "Chỉ truyền độ dài mảng", "Tạo một mảng mới"),
                            correctAnswerIdx = 1,
                            explanation = "Tên mảng tự động phân rã thành con trỏ tới phần tử đầu tiên, do đó hàm con có thể chỉnh sửa trực tiếp các phần tử của mảng gốc!"
                        ),
                        Question(
                            id = "c_q3_2_7",
                            questionText = "Tại sao khi viết hàm xử lý mảng trong C, ta thường phải truyền kèm tham số `int n` (kích thước mảng)?",
                            codeSnippet = "void process(int arr[], int n)",
                            options = listOf("Vì con trỏ mảng không lưu thông tin về độ dài mảng, sizeof(arr) bên trong hàm chỉ trả về kích thước của con trỏ (4 hoặc 8 byte)", "Bắt buộc theo cú pháp C++", "Để mảng không bị tràn bộ nhớ", "Không bắt buộc, C có hàm arr.length"),
                            correctAnswerIdx = 0,
                            explanation = "Trong hàm, `arr` chỉ là con trỏ thuần túy nên `sizeof(arr)` chỉ là 4 hoặc 8 byte. C bắt buộc phải truyền thêm kích thước `n`."
                        ),
                        Question(
                            id = "c_q3_2_8",
                            questionText = "Từ khóa `const` đặt trước con trỏ tham số `const int *p` có tác dụng bảo vệ gì?",
                            codeSnippet = "void xem(const int *p) { ... }",
                            options = listOf("Ngăn chặn hàm con sửa đổi giá trị ô nhớ mà p trỏ tới (chỉ đọc)", "Làm con trỏ chạy nhanh gấp đôi", "Biến p thành số thực", "Không có tác dụng gì"),
                            correctAnswerIdx = 0,
                            explanation = "`const int *p` cam kết hàm chỉ đọc dữ liệu chứ không được phép ghi đè (`*p = val` sẽ bị báo lỗi biên dịch)."
                        ),
                        Question(
                            id = "c_q3_2_9",
                            questionText = "GÕ PHÍM: Gọi hàm swap cho 2 biến số nguyên x và y (có dấu chấm phẩy).",
                            codeSnippet = "...",
                            options = listOf("swap(&x, &y);"),
                            correctAnswerIdx = -1,
                            explanation = "Cú pháp truyền địa chỉ để swap là swap(&x, &y);"
                        ),
                    )
                ),
            )
        ),
        Chapter(
            id = "c_ch4",
            title = "Chương 4: Mảng & Chuỗi ký tự",
            subtitle = "Cấu trúc dữ liệu tuyến tính & Thư viện string.h",
            lessons = listOf(
                Lesson(
                    id = "c_l4_1",
                    title = "Bài 4.1: Mảng 1 chiều & Mảng 2 chiều",
                    description = "Khai báo, khởi tạo và thao tác trên mảng số nguyên, duyệt mảng bằng vòng lặp.",
                    questions = listOf(
                        Question(
                            id = "c_q4_1_1",
                            questionText = "Chỉ số (index) của phần tử đầu tiên trong mảng C luôn luôn bắt đầu từ số mấy?",
                            codeSnippet = "int arr[10];\n// Phần tử đầu tiên là gì?",
                            options = listOf("1", "0", "-1", "Tùy thuộc vào người lập trình"),
                            correctAnswerIdx = 1,
                            explanation = "Trong C, mảng tuân thủ quy tắc 0-indexed (đánh số chỉ mục bắt đầu từ 0 đến N-1)."
                        ),
                        Question(
                            id = "c_q4_1_2",
                            questionText = "Nếu khai báo `int a[5] = {1, 2};`, các phần tử còn lại `a[2], a[3], a[4]` sẽ có giá trị là bao nhiêu?",
                            codeSnippet = "",
                            options = listOf("Giá trị rác ngẫu nhiên", "Số 0", "Số 1", "Báo lỗi thiếu phần tử"),
                            correctAnswerIdx = 1,
                            explanation = "Khi mảng được khởi tạo một phần, chuẩn C quy định tất cả các phần tử còn lại chưa được gán giá trị sẽ tự động khởi tạo bằng 0."
                        ),
                        Question(
                            id = "c_q4_1_3",
                            questionText = "Chuyện gì xảy ra nếu bạn cố gắng đọc hoặc ghi vào `arr[10]` của một mảng có 10 phần tử (`int arr[10]`)?",
                            codeSnippet = "",
                            options = listOf("Trình biên dịch tự động mở rộng mảng", "Lỗi truy cập ngoài vùng nhớ (Buffer Overflow / Undefined Behavior)", "Giá trị luôn trả về 0 an toàn", "Chương trình chạy bình thường không có gì sai"),
                            correctAnswerIdx = 1,
                            explanation = "Chỉ số hợp lệ chỉ từ 0 đến 9. Truy cập index 10 là truy cập vượt biên mảng (Out of bounds), gây crash chương trình hoặc hỏng dữ liệu."
                        ),
                        Question(
                            id = "c_q4_1_4",
                            questionText = "Cách tính số lượng phần tử của một mảng số nguyên `arr` tại nơi khai báo là gì?",
                            codeSnippet = "int arr[] = {1, 4, 9, 16, 25};",
                            options = listOf("arr.length", "sizeof(arr) / sizeof(arr[0])", "len(arr)", "count(arr)"),
                            correctAnswerIdx = 1,
                            explanation = "Lấy tổng kích thước byte của toàn bộ mảng chia cho kích thước byte của 1 phần tử: `sizeof(arr) / sizeof(arr[0])`."
                        ),
                        Question(
                            id = "c_q4_1_5",
                            questionText = "Khai báo ma trận 3 hàng, 4 cột số nguyên trong C như thế nào?",
                            codeSnippet = "",
                            options = listOf("int matrix[3][4];", "int matrix[4][3];", "matrix<3, 4> m;", "int matrix[3, 4];"),
                            correctAnswerIdx = 0,
                            explanation = "Mảng 2 chiều trong C có cú pháp `kiểu_dữ_liệu tên[số_hàng][số_cột]`, do đó `int matrix[3][4];` có 3 hàng và 4 cột."
                        ),
                        Question(
                            id = "c_q4_1_6",
                            questionText = "Để duyệt qua toàn bộ các phần tử của một mảng 2 chiều, ta cần cấu trúc gì?",
                            codeSnippet = "",
                            options = listOf("1 vòng lặp while", "2 vòng lặp lồng nhau (Nested loops)", "3 câu lệnh if", "Hàm scanf"),
                            correctAnswerIdx = 1,
                            explanation = "Cần 2 vòng lặp lồng nhau: vòng ngoài duyệt từng hàng (i), vòng trong duyệt từng cột của hàng đó (j)."
                        ),
                        Question(
                            id = "c_q4_1_7",
                            questionText = "Các phần tử của mảng được sắp xếp như thế nào trong bộ nhớ máy tính?",
                            codeSnippet = "",
                            options = listOf("Nằm rải rác ngẫu nhiên khắp nơi trong RAM", "Nằm liên tục, liền kề nhau trên các ô nhớ kề cận", "Lưu trên ổ cứng", "Tùy vào hệ điều hành"),
                            correctAnswerIdx = 1,
                            explanation = "Mảng là cấu trúc dữ liệu liên tục (contiguous memory), các phần tử nằm nối tiếp nhau liền kề trong bộ nhớ."
                        ),
                        Question(
                            id = "c_q4_1_8",
                            questionText = "Giá trị của đoạn code sau in ra là gì?",
                            codeSnippet = "int a[3] = {10, 20, 30};\nprintf(\"%d\", a[1] + a[2]);",
                            options = listOf("30", "50", "20", "60"),
                            correctAnswerIdx = 1,
                            explanation = "`a[1]` là phần tử thứ hai (20), `a[2]` là phần tử thứ ba (30). Tổng 20 + 30 = 50."
                        ),
                        Question(
                            id = "c_q4_1_9",
                            questionText = "GÕ PHÍM: Khai báo một mảng số nguyên tên `scores` có 100 phần tử (kèm dấu chấm phẩy).",
                            codeSnippet = "...",
                            options = listOf("int scores[100];"),
                            correctAnswerIdx = -1,
                            explanation = "int scores[100]; là cú pháp chuẩn để khai báo mảng 100 số nguyên."
                        ),
                    )
                ),
                Lesson(
                    id = "c_l4_2",
                    title = "Bài 4.2: Chuỗi ký tự char[] & Thư viện string.h",
                    description = "Bản chất chuỗi trong C là mảng ký tự kết thúc bởi null byte ('\\0') và các hàm xử lý chuỗi.",
                    questions = listOf(
                        Question(
                            id = "c_q4_2_1",
                            questionText = "Ký tự đặc biệt nào đánh dấu kết thúc của một chuỗi văn bản (String) trong C?",
                            codeSnippet = "char s[] = \"Hello\";",
                            options = listOf("'\\n'", "'\\0' (Null Terminator)", "' '", "EOF"),
                            correctAnswerIdx = 1,
                            explanation = "Chuỗi trong C bắt buộc kết thúc bằng ký tự byte 0 (`'\\0'`). Nhờ đó các hàm xử lý chuỗi biết điểm dừng."
                        ),
                        Question(
                            id = "c_q4_2_2",
                            questionText = "Chuỗi `\"ABC\"` chiếm bao nhiêu byte trong bộ nhớ máy tính?",
                            codeSnippet = "char str[] = \"ABC\";\nprintf(\"%zu\", sizeof(str));",
                            options = listOf("3 byte", "4 byte", "5 byte", "2 byte"),
                            correctAnswerIdx = 1,
                            explanation = "Gồm 3 ký tự 'A', 'B', 'C' cộng thêm 1 ký tự kết thúc chuỗi `'\\0'`, tổng cộng chiếm đúng 4 byte."
                        ),
                        Question(
                            id = "c_q4_2_3",
                            questionText = "Thư viện chuẩn nào chứa các hàm thao tác chuỗi như strlen, strcpy, strcmp?",
                            codeSnippet = "#include <...>",
                            options = listOf("<string.h>", "<stdlib.h>", "<stdio.h>", "<math.h>"),
                            correctAnswerIdx = 0,
                            explanation = "Thư viện `<string.h>` cung cấp đầy đủ các hàm xử lý chuỗi ký tự trong C."
                        ),
                        Question(
                            id = "c_q4_2_4",
                            questionText = "Hàm `strlen(\"CodeLingo\")` trả về kết quả là bao nhiêu?",
                            codeSnippet = "#include <string.h>\nint len = strlen(\"CodeLingo\");",
                            options = listOf("9", "10", "8", "Không xác định"),
                            correctAnswerIdx = 0,
                            explanation = "Từ \"CodeLingo\" có 9 ký tự. Hàm `strlen` đếm số lượng ký tự thực tế (không tính ký tự null '\\0')."
                        ),
                        Question(
                            id = "c_q4_2_5",
                            questionText = "Vì sao ta KHÔNG THỂ gán chuỗi bằng toán tử bằng `str = \"Moi\";` sau khi đã khai báo?",
                            codeSnippet = "char str[20];\nstr = \"Moi\"; // Lỗi biên dịch!",
                            options = listOf("Vì tên mảng str là một hằng con trỏ, không thể thay đổi địa chỉ của nó", "Vì chuỗi C chỉ được ghi 1 lần", "Vì thiếu ký tự nháy kép", "C không hỗ trợ chuỗi"),
                            correctAnswerIdx = 0,
                            explanation = "Tên mảng không phải là l-value có thể gán được. Để sao chép nội dung chuỗi, ta phải dùng hàm `strcpy(str, \"Moi\");`."
                        ),
                        Question(
                            id = "c_q4_2_6",
                            questionText = "Hàm nào dùng để so sánh nội dung của hai chuỗi ký tự xem có giống nhau không?",
                            codeSnippet = "",
                            options = listOf("strcmp(s1, s2)", "s1 == s2", "strcat(s1, s2)", "strcpy(s1, s2)"),
                            correctAnswerIdx = 0,
                            explanation = "Hàm `strcmp(s1, s2)` so sánh theo thứ tự từ điển, trả về 0 nếu 2 chuỗi hoàn toàn giống hệt nhau."
                        ),
                        Question(
                            id = "c_q4_2_7",
                            questionText = "Hàm `strcat(dest, src)` thực hiện công việc gì?",
                            codeSnippet = "",
                            options = listOf("Nối chuỗi src vào đuôi chuỗi dest (String Concatenation)", "Xóa chuỗi dest", "Đếm số từ", "Đảo ngược chuỗi"),
                            correctAnswerIdx = 0,
                            explanation = "`strcat` (String Concatenate) nối nội dung chuỗi `src` vào sau ký tự cuối của chuỗi `dest`."
                        ),
                        Question(
                            id = "c_q4_2_8",
                            questionText = "Tại sao dùng hàm `gets()` để nhập chuỗi từ bàn phím lại cực kỳ nguy hiểm và bị xóa khỏi chuẩn C11?",
                            codeSnippet = "",
                            options = listOf("Vì gets() không kiểm tra kích thước bộ đệm, dễ dẫn đến lỗi tràn bộ đệm Buffer Overflow làm sập ứng dụng hoặc bị tấn công bảo mật", "Vì nó chạy quá chậm", "Vì nó không đọc được chữ hoa", "Vì nó tốn RAM"),
                            correctAnswerIdx = 0,
                            explanation = "`gets()` không giới hạn số ký tự người dùng gõ vào, gây tràn mảng nghiêm trọng. Nên thay thế bằng `fgets(str, sizeof(str), stdin);`."
                        ),
                        Question(
                            id = "c_q4_2_9",
                            questionText = "GÕ PHÍM: Nhập thư viện cần include để dùng hàm strlen.",
                            codeSnippet = "...",
                            options = listOf("#include <string.h>"),
                            correctAnswerIdx = -1,
                            explanation = "Cần khai báo #include <string.h> để dùng các hàm xử lý chuỗi."
                        ),
                        Question(
                            id = "c_q4_2_10",
                            questionText = "GÕ PHÍM: Nhập ký tự null kết thúc chuỗi (kèm cặp dấu nháy đơn).",
                            codeSnippet = "...",
                            options = listOf("'\\0'"),
                            correctAnswerIdx = -1,
                            explanation = "'\\0' là ký tự null byte đánh dấu kết thúc chuỗi trong C."
                        ),
                    )
                ),
            )
        ),
        Chapter(
            id = "c_ch5",
            title = "Chương 5: Con trỏ & Quản lý bộ nhớ",
            subtitle = "Bản chất con trỏ, ô nhớ & Cấp phát động",
            lessons = listOf(
                Lesson(
                    id = "c_l5_1",
                    title = "Bài 5.1: Con trỏ & Số học địa chỉ ô nhớ",
                    description = "Làm chủ con trỏ, toán tử giải tham chiếu, mối quan hệ giữa con trỏ và mảng.",
                    questions = listOf(
                        Question(
                            id = "c_q5_1_1",
                            questionText = "Toán tử `&` đặt trước một biến có ý nghĩa gì?",
                            codeSnippet = "int x = 10;\nprintf(\"%p\", &x);",
                            options = listOf("Lấy giá trị của x", "Lấy địa chỉ ô nhớ của biến x trong RAM", "Nhân đôi giá trị", "Ép kiểu x"),
                            correctAnswerIdx = 1,
                            explanation = "Toán tử `&` (address-of operator) trả về địa chỉ vật lý của biến đó trong bộ nhớ RAM."
                        ),
                        Question(
                            id = "c_q5_1_2",
                            questionText = "Toán tử `*` (giải tham chiếu - dereference) khi áp dụng lên biến con trỏ dùng để làm gì?",
                            codeSnippet = "int x = 20;\nint *p = &x;\nprintf(\"%d\", *p);",
                            options = listOf("Truy xuất hoặc thay đổi trực tiếp giá trị nằm tại địa chỉ ô nhớ mà p đang trỏ tới", "Nhân địa chỉ lên 2 lần", "Xóa con trỏ", "Tạo con trỏ mới"),
                            correctAnswerIdx = 0,
                            explanation = "`*p` sẽ đi tới ô nhớ mà `p` đang nắm giữ địa chỉ để đọc hoặc ghi đè giá trị tại đó."
                        ),
                        Question(
                            id = "c_q5_1_3",
                            questionText = "Giá trị đặc biệt nào biểu thị con trỏ hiện tại \"rỗng\" và chưa trỏ tới bất kỳ ô nhớ hợp lệ nào?",
                            codeSnippet = "int *ptr = ...;",
                            options = listOf("NONE", "NULL", "0x00", "EMPTY"),
                            correctAnswerIdx = 1,
                            explanation = "`NULL` (tương đương 0) là hằng số biểu thị con trỏ rỗng an toàn, tránh trỏ vào vùng nhớ rác (wild pointer)."
                        ),
                        Question(
                            id = "c_q5_1_4",
                            questionText = "Nếu `p` là con trỏ kiểu `int*` (giả sử int = 4 byte) đang trỏ tới địa chỉ `1000`, thì `p + 1` sẽ có giá trị địa chỉ là bao nhiêu?",
                            codeSnippet = "",
                            options = listOf("1001", "1004", "1002", "1008"),
                            correctAnswerIdx = 1,
                            explanation = "Số học con trỏ (Pointer Arithmetic) tăng theo kích thước kiểu dữ liệu: 1000 + 1 * sizeof(int) = 1004."
                        ),
                        Question(
                            id = "c_q5_1_5",
                            questionText = "Biểu thức `*(arr + i)` hoàn toàn tương đương với cú pháp truy xuất mảng nào?",
                            codeSnippet = "",
                            options = listOf("arr[i]", "&arr[i]", "arr + i", "arr.get(i)"),
                            correctAnswerIdx = 0,
                            explanation = "Trong C, cú pháp mảng `arr[i]` thực chất chỉ là cú pháp đường mật (syntactic sugar) của `*(arr + i)`."
                        ),
                        Question(
                            id = "c_q5_1_6",
                            questionText = "Con trỏ vô kiểu `void*` có đặc điểm gì đặc biệt?",
                            codeSnippet = "void *ptr;",
                            options = listOf("Có thể trỏ tới bất kỳ kiểu dữ liệu nào (Generic Pointer)", "Không thể trỏ tới đâu", "Chỉ trỏ tới hàm", "Tự động giải phóng bộ nhớ"),
                            correctAnswerIdx = 0,
                            explanation = "`void*` là con trỏ tổng quát có thể lưu địa chỉ của bất kỳ loại dữ liệu nào, thường dùng trong malloc và qsort."
                        ),
                        Question(
                            id = "c_q5_1_7",
                            questionText = "Đoạn code sau in ra giá trị gì?",
                            codeSnippet = "int a = 5;\nint *p = &a;\n*p = 100;\nprintf(\"%d\", a);",
                            options = listOf("5", "100", "Địa chỉ ô nhớ", "Báo lỗi"),
                            correctAnswerIdx = 1,
                            explanation = "Lệnh `*p = 100` ghi đè giá trị 100 trực tiếp lên biến `a`, do đó biến `a` mang giá trị 100."
                        ),
                        Question(
                            id = "c_q5_1_8",
                            questionText = "Lỗi \"Segmentation Fault\" thường xảy ra nhất do hành vi bất hợp pháp nào liên quan đến con trỏ?",
                            codeSnippet = "int *p = NULL;\n*p = 10; // Chuyện gì xảy ra?",
                            options = listOf("Giải tham chiếu con trỏ NULL hoặc con trỏ trỏ tới vùng nhớ bị cấm truy cập", "Bộ nhớ RAM quá lớn", "Dùng nhầm lệnh printf", "Hàm main không có return"),
                            correctAnswerIdx = 0,
                            explanation = "Cố tình đọc hoặc ghi vào con trỏ NULL (`Dereferencing NULL pointer`) sẽ bị Hệ điều hành chặn lại ngay lập tức và bắn lỗi Segfault."
                        ),
                        Question(
                            id = "c_q5_1_9",
                            questionText = "GÕ PHÍM: Khai báo một con trỏ số nguyên tên `ptr` và gán cho nó địa chỉ của biến `x`.",
                            codeSnippet = "int x = 10;\n...",
                            options = listOf("int *ptr = &x;"),
                            correctAnswerIdx = -1,
                            explanation = "int *ptr = &x; là cú pháp chuẩn để khai báo con trỏ và gán địa chỉ ô nhớ."
                        ),
                    )
                ),
                Lesson(
                    id = "c_l5_2",
                    title = "Bài 5.2: Cấp phát bộ nhớ động (malloc & free)",
                    description = "Quản lý vùng nhớ Heap, sử dụng malloc, calloc và giải phóng bộ nhớ bằng free.",
                    questions = listOf(
                        Question(
                            id = "c_q5_2_1",
                            questionText = "Vùng nhớ Heap khác vùng nhớ Stack ở điểm cơ bản nào?",
                            codeSnippet = "",
                            options = listOf("Stack được hệ thống tự động cấp phát và giải phóng; Heap do lập trình viên chủ động xin cấp phát và phải tự giải phóng", "Heap nhanh hơn Stack", "Stack chỉ lưu chuỗi", "Heap không cần địa chỉ"),
                            correctAnswerIdx = 0,
                            explanation = "Bộ nhớ động trên Heap cho phép dữ liệu tồn tại vượt ra ngoài phạm vi hàm, nhưng đòi hỏi người lập trình phải quản lý vòng đời của nó."
                        ),
                        Question(
                            id = "c_q5_2_2",
                            questionText = "Thư viện nào bắt buộc phải include để sử dụng hàm `malloc()` và `free()`?",
                            codeSnippet = "",
                            options = listOf("<stdlib.h>", "<stdio.h>", "<string.h>", "<math.h>"),
                            correctAnswerIdx = 0,
                            explanation = "Các hàm cấp phát bộ nhớ động chuẩn nằm trong Standard Library `<stdlib.h>`."
                        ),
                        Question(
                            id = "c_q5_2_3",
                            questionText = "Cú pháp chuẩn để xin cấp phát động một mảng `n` số nguyên trên Heap bằng hàm `malloc` là gì?",
                            codeSnippet = "int *arr = (... ) malloc(...);",
                            options = listOf("(int*) malloc(n * sizeof(int));", "malloc(n);", "new int[n];", "allocate(n * 4);"),
                            correctAnswerIdx = 0,
                            explanation = "`malloc(n * sizeof(int))` tính tổng số byte cần thiết và trả về con trỏ vùng nhớ trên Heap."
                        ),
                        Question(
                            id = "c_q5_2_4",
                            questionText = "Nếu máy tính hết bộ nhớ RAM và không thể cấp phát được nữa, hàm `malloc` sẽ trả về giá trị gì?",
                            codeSnippet = "int *p = malloc(huge_size);",
                            options = listOf("Số 0", "Con trỏ NULL", "Báo lỗi compiler", "Treo máy"),
                            correctAnswerIdx = 1,
                            explanation = "Khi thất bại, `malloc` trả về con trỏ `NULL`. Do đó sau khi gọi malloc, ta luôn phải kiểm tra `if (p == NULL)`."
                        ),
                        Question(
                            id = "c_q5_2_5",
                            questionText = "Hàm `calloc(n, size)` có điểm gì vượt trội hơn hàm `malloc()`?",
                            codeSnippet = "",
                            options = listOf("calloc tự động xóa sạch và gán tất cả các byte vùng nhớ vừa cấp phát về giá trị 0", "calloc không bao giờ bị tràn RAM", "calloc tự giải phóng vùng nhớ", "calloc chỉ dùng cho kiểu char"),
                            correctAnswerIdx = 0,
                            explanation = "`malloc` để nguyên dữ liệu rác cũ, trong khi `calloc` (clean allocate) khởi tạo sẵn toàn bộ các ô nhớ bằng 0."
                        ),
                        Question(
                            id = "c_q5_2_6",
                            questionText = "Hiện tượng Rò rỉ bộ nhớ (Memory Leak) xảy ra khi nào?",
                            codeSnippet = "",
                            options = listOf("Khi xin cấp phát bộ nhớ bằng malloc/calloc nhưng quên không gọi hàm free() trước khi kết thúc hoặc mất dấu con trỏ", "Khi ghi mảng quá dài", "Khi chia cho số 0", "Khi dùng con trỏ NULL"),
                            correctAnswerIdx = 0,
                            explanation = "Khi mất con trỏ quản lý mà chưa `free()`, vùng nhớ đó bị chiếm dụng vô ích và không thể tái sử dụng, làm cạn kiệt RAM."
                        ),
                        Question(
                            id = "c_q5_2_7",
                            questionText = "Sau khi gọi `free(ptr);`, ta nên thực hiện thao tác an toàn nào tiếp theo với biến con trỏ ptr?",
                            codeSnippet = "free(ptr);\n... = NULL;",
                            options = listOf("ptr = NULL;", "ptr = 0x01;", "free(ptr); lần 2", "Không cần làm gì"),
                            correctAnswerIdx = 0,
                            explanation = "Gán `ptr = NULL;` để tránh biến nó thành con trỏ lơ lửng (Dangling Pointer), phòng ngừa lỗi Double Free hoặc truy cập vùng nhớ chết."
                        ),
                        Question(
                            id = "c_q5_2_8",
                            questionText = "Hàm `realloc(ptr, new_size)` được sử dụng trong tình huống nào?",
                            codeSnippet = "",
                            options = listOf("Thay đổi (thu nhỏ hoặc mở rộng) kích thước của vùng nhớ đã được cấp phát động trước đó", "Xóa sạch vùng nhớ", "Nhân bản mảng sang vùng nhớ mới", "Chỉ dùng để đổi kiểu dữ liệu"),
                            correctAnswerIdx = 0,
                            explanation = "`realloc` giúp mở rộng hoặc thu hẹp vùng nhớ Heap linh hoạt mà vẫn giữ nguyên nội dung dữ liệu hiện có."
                        ),
                        Question(
                            id = "c_q5_2_9",
                            questionText = "GÕ PHÍM: Gõ lệnh giải phóng vùng nhớ cho con trỏ `ptr` (kèm dấu chấm phẩy).",
                            codeSnippet = "...",
                            options = listOf("free(ptr);"),
                            correctAnswerIdx = -1,
                            explanation = "free(ptr); là lệnh tiêu chuẩn để trả lại vùng nhớ Heap cho hệ điều hành."
                        ),
                    )
                ),
            )
        ),
        Chapter(
            id = "c_ch6",
            title = "Chương 6: Cấu trúc Struct & Bản ghi",
            subtitle = "Kiểu dữ liệu người dùng tự định nghĩa",
            lessons = listOf(
                Lesson(
                    id = "c_l6_1",
                    title = "Bài 6.1: Khai báo Struct & Toán tử truy cập dấu chấm",
                    description = "Gom nhóm các biến thuộc các kiểu dữ liệu khác nhau thành một thực thể duy nhất bằng struct.",
                    questions = listOf(
                        Question(
                            id = "c_q6_1_1",
                            questionText = "Từ khóa nào trong C dùng để tạo kiểu dữ liệu cấu trúc gom nhóm nhiều trường dữ liệu?",
                            codeSnippet = "... SinhVien {\n    char ten[50];\n    int tuoi;\n    float gpa;\n};",
                            options = listOf("class", "struct", "object", "type"),
                            correctAnswerIdx = 1,
                            explanation = "Từ khóa `struct` cho phép định nghĩa một kiểu dữ liệu hỗn hợp gồm nhiều trường có kiểu dữ liệu khác nhau."
                        ),
                        Question(
                            id = "c_q6_1_2",
                            questionText = "Toán tử nào dùng để truy cập vào từng trường (member) của một biến struct thông thường?",
                            codeSnippet = "struct SinhVien sv1;\nsv1...tuoi = 20;",
                            options = listOf(". (dấu chấm)", "-> (mũi tên)", ":: (hai dấu hai chấm)", "\$"),
                            correctAnswerIdx = 0,
                            explanation = "Dấu chấm `.` (dot operator) dùng để truy cập các thuộc tính của một biến struct trực tiếp."
                        ),
                        Question(
                            id = "c_q6_1_3",
                            questionText = "Sau dấu ngoặc nhọn đóng `}` của định nghĩa struct bắt buộc phải có ký tự gì?",
                            codeSnippet = "struct Point {\n    int x;\n    int y;\n}...",
                            options = listOf("Dấu chấm phẩy ( ; )", "Không cần gì", "Dấu hai chấm ( : )", "Từ khóa end"),
                            correctAnswerIdx = 0,
                            explanation = "Ngôn ngữ C bắt buộc phải có dấu chấm phẩy `;` sau dấu ngoặc nhọn đóng của định nghĩa struct."
                        ),
                        Question(
                            id = "c_q6_1_4",
                            questionText = "Từ khóa nào thường kết hợp với struct để tạo tên bí danh ngắn gọn, không cần gõ lại chữ `struct`?",
                            codeSnippet = "... struct {\n    int x, y;\n} Point;",
                            options = listOf("typedef", "define", "alias", "rename"),
                            correctAnswerIdx = 0,
                            explanation = "`typedef` tạo định danh mới giúp bạn có thể khai báo trực tiếp `Point p1;` thay vì `struct Point p1;`."
                        ),
                        Question(
                            id = "c_q6_1_5",
                            questionText = "Cách khởi tạo giá trị nhanh cho một struct ngay khi khai báo là gì?",
                            codeSnippet = "struct Point {\n    int x, y;\n};\nstruct Point p1 = ...;",
                            options = listOf("{10, 20}", "[10, 20]", "(10, 20)", "\"10, 20\""),
                            correctAnswerIdx = 0,
                            explanation = "Dùng cặp dấu ngoặc nhọn `{10, 20}` để khởi tạo tuần tự các trường dữ liệu theo thứ tự khai báo."
                        ),
                        Question(
                            id = "c_q6_1_6",
                            questionText = "Một mảng chứa nhiều phần tử kiểu struct được khai báo như thế nào?",
                            codeSnippet = "typedef struct { char ten[30]; } SinhVien;",
                            options = listOf("SinhVien danhSach[50];", "array<SinhVien, 50>", "struct list[50];", "SinhVien[50] ds;"),
                            correctAnswerIdx = 0,
                            explanation = "Khai báo mảng struct hoàn toàn tương tự mảng thông thường: `SinhVien danhSach[50];` chứa 50 sinh viên."
                        ),
                        Question(
                            id = "c_q6_1_7",
                            questionText = "Khi gán hai biến struct cùng kiểu cho nhau `sv2 = sv1;`, điều gì diễn ra?",
                            codeSnippet = "",
                            options = listOf("C sao chép từng byte toàn bộ giá trị các trường của sv1 sang sv2 (shallow copy)", "C chỉ trỏ sv2 vào sv1", "Báo lỗi biên dịch không thể gán", "Chỉ sao chép trường đầu tiên"),
                            correctAnswerIdx = 0,
                            explanation = "Trong C, phép gán struct thực hiện sao chép toàn bộ khối dữ liệu byte của các thuộc tính."
                        ),
                        Question(
                            id = "c_q6_1_8",
                            questionText = "Một struct có thể chứa một biến của struct khác làm thuộc tính bên trong nó không (Struct lồng nhau)?",
                            codeSnippet = "struct NgaySinh { int ngay, thang, nam; };\nstruct NhanVien { char ten[30]; struct NgaySinh ns; };",
                            options = listOf("Hoàn toàn được, đó là cấu trúc lồng nhau (Nested Struct)", "Không thể, C báo lỗi", "Chỉ chứa được số nguyên", "Chỉ được chứa con trỏ"),
                            correctAnswerIdx = 0,
                            explanation = "Struct lồng nhau giúp mô hình hóa các thực thể phức tạp trong thế giới thực một cách bài bản."
                        ),
                        Question(
                            id = "c_q6_1_9",
                            questionText = "GÕ PHÍM: Gõ lệnh gán giá trị 10 cho thuộc tính `x` của biến struct `p1` (kèm chấm phẩy).",
                            codeSnippet = "...",
                            options = listOf("p1.x = 10;"),
                            correctAnswerIdx = -1,
                            explanation = "p1.x = 10; sử dụng toán tử dấu chấm để truy cập và gán giá trị."
                        ),
                    )
                ),
                Lesson(
                    id = "c_l6_2",
                    title = "Bài 6.2: Con trỏ Struct & Toán tử mũi tên (->)",
                    description = "Làm việc với con trỏ struct, toán tử mũi tên, cấp phát động struct và nền tảng danh sách liên kết.",
                    questions = listOf(
                        Question(
                            id = "c_q6_2_1",
                            questionText = "Toán tử nào dùng để truy cập thuộc tính của struct thông qua một con trỏ trỏ tới struct đó?",
                            codeSnippet = "struct SinhVien *ptr = &sv1;\nptr...gpa = 3.8;",
                            options = listOf("-> (mũi tên)", ". (dấu chấm)", "::", "*."),
                            correctAnswerIdx = 0,
                            explanation = "Toán tử mũi tên `->` là cách viết tắt trực quan của `(*ptr).thuoc_tinh`."
                        ),
                        Question(
                            id = "c_q6_2_2",
                            questionText = "Biểu thức `ptr->name` tương đương hoàn toàn với cách viết nào sau đây?",
                            codeSnippet = "",
                            options = listOf("(*ptr).name", "*ptr.name", "&ptr->name", "ptr.name"),
                            correctAnswerIdx = 0,
                            explanation = "Dấu ngoặc tròn `(*ptr)` là bắt buộc vì toán tử dấu chấm `.` có độ ưu tiên cao hơn toán tử `*`."
                        ),
                        Question(
                            id = "c_q6_2_3",
                            questionText = "Cấp phát động một biến struct trên Heap bằng hàm malloc như thế nào?",
                            codeSnippet = "typedef struct { int id; char code[10]; } Node;",
                            options = listOf("Node *n = (Node*) malloc(sizeof(Node));", "Node *n = malloc(Node);", "Node n = new Node();", "Node *n = allocate(Node);"),
                            correctAnswerIdx = 0,
                            explanation = "Dùng `malloc(sizeof(Node))` để cấp phát đúng số byte của cấu trúc Node trên vùng nhớ Heap."
                        ),
                        Question(
                            id = "c_q6_2_4",
                            questionText = "Tại sao khi truyền một biến struct kích thước lớn vào hàm, người ta luôn truyền bằng con trỏ `const Struct*` thay vì truyền giá trị trực tiếp?",
                            codeSnippet = "void inThongTin(const SinhVien *sv)",
                            options = listOf("Để tránh tốn chi phí sao chép toàn bộ dữ liệu struct lớn vào Stack, giúp chương trình chạy nhanh và tiết kiệm bộ nhớ", "Vì struct không cho phép truyền giá trị", "Để đổi được kiểu dữ liệu", "Chỉ là thói quen không có tác dụng gì"),
                            correctAnswerIdx = 0,
                            explanation = "Truyền con trỏ chỉ tốn 4 hoặc 8 byte địa chỉ, tránh việc phải copy hàng trăm byte của struct lớn vào Call Stack."
                        ),
                        Question(
                            id = "c_q6_2_5",
                            questionText = "Một struct chứa một con trỏ trỏ tới chính kiểu struct đó (Self-referential struct) là nền tảng của cấu trúc dữ liệu nào?",
                            codeSnippet = "struct Node {\n    int data;\n    struct Node *next;\n};",
                            options = listOf("Danh sách liên kết (Linked List)", "Biến số thực", "Vòng lặp", "Mảng tĩnh"),
                            correctAnswerIdx = 0,
                            explanation = "Đây là khối xây dựng cơ bản của Danh sách liên kết đơn (Linked List), Cây nhị phân (Binary Tree) và Hàng đợi (Queue)."
                        ),
                        Question(
                            id = "c_q6_2_6",
                            questionText = "Đoạn code sau in ra giá trị gì?",
                            codeSnippet = "typedef struct {\n    int val;\n} Box;\nBox b = {10};\nBox *p = &b;\np->val = 50;\nprintf(\"%d\", b.val);",
                            options = listOf("10", "50", "Địa chỉ ô nhớ", "0"),
                            correctAnswerIdx = 1,
                            explanation = "`p->val = 50;` thay đổi trực tiếp giá trị của trường val trong ô nhớ của biến `b`, do đó `b.val` bằng 50."
                        ),
                        Question(
                            id = "c_q6_2_7",
                            questionText = "Khi cấp phát động một struct bằng malloc, ta cần làm gì trước khi chương trình kết thúc?",
                            codeSnippet = "Node *p = malloc(sizeof(Node));\n// ...\n...;",
                            options = listOf("free(p);", "delete p;", "p.destroy();", "close(p);"),
                            correctAnswerIdx = 0,
                            explanation = "Phải giải phóng bộ nhớ bằng `free(p);` để tránh rò rỉ bộ nhớ (Memory Leak)."
                        ),
                        Question(
                            id = "c_q6_2_8",
                            questionText = "Con trỏ hàm (Function Pointer) có thể được lưu trữ làm một trường bên trong struct không?",
                            codeSnippet = "",
                            options = listOf("Có, đây là cách C mô phỏng phương thức (Methods) của Lập trình Hướng đối tượng OOP", "Không thể, C không cho phép", "Chỉ lưu được trong mảng", "Gây lỗi crash"),
                            correctAnswerIdx = 0,
                            explanation = "Con trỏ hàm trong struct là kỹ thuật kinh điển giúp ngôn ngữ C hiện thực hóa tính đóng gói và đa hình như OOP."
                        ),
                        Question(
                            id = "c_q6_2_9",
                            questionText = "GÕ PHÍM: Gõ toán tử mũi tên dùng để truy cập thuộc tính qua con trỏ struct.",
                            codeSnippet = "...",
                            options = listOf("->"),
                            correctAnswerIdx = -1,
                            explanation = "Toán tử -> (mũi tên tạo bởi dấu gạch ngang và dấu lớn hơn) dùng để truy cập trường qua con trỏ struct."
                        ),
                    )
                ),
            )
        ),
    )
}
