package com.example.data

// ============================================================================
// FILE: OutputRushQuestionBank.kt
// MÔ TẢ: Ngân hàng câu hỏi "đoán output" cho Output Rush (Python và C).
// LƯU Ý: File này được sinh từ cùng nguồn dữ liệu với server/data/output_rush_catalog.json.
//        Test OutputRushQuestionBankTest so khớp id và đáp án với catalog của server.
// ============================================================================

object OutputRushQuestionBank {
    val ALL: List<RushQuestion> = listOf(
        RushQuestion(
            id = "py_01",
            language = "python",
            level = 1,
            code = "print(2 + 3 * 4)",
            answer = "14",
            wrongAnswers = listOf("20", "24", "9"),
            explanation = "Nhân trước, cộng sau: 3 * 4 = 12, rồi 2 + 12 = 14."
        ),
        RushQuestion(
            id = "py_02",
            language = "python",
            level = 1,
            code = "x = 7\nprint(x // 2)",
            answer = "3",
            wrongAnswers = listOf("3.5", "4", "2"),
            explanation = "Toán tử // là chia lấy phần nguyên: 7 // 2 = 3."
        ),
        RushQuestion(
            id = "py_03",
            language = "python",
            level = 1,
            code = "print(\"Hi\" * 3)",
            answer = "HiHiHi",
            wrongAnswers = listOf("Hi 3", "Hi Hi Hi", "TypeError"),
            explanation = "Nhân chuỗi với số sẽ lặp chuỗi, không thêm khoảng trắng."
        ),
        RushQuestion(
            id = "py_04",
            language = "python",
            level = 1,
            code = "s = \"code\"\nprint(s[1])",
            answer = "o",
            wrongAnswers = listOf("c", "d", "e"),
            explanation = "Chỉ số bắt đầu từ 0: s[0] = 'c', s[1] = 'o'."
        ),
        RushQuestion(
            id = "py_05",
            language = "python",
            level = 1,
            code = "print(len([1, 2, 3, 4]))",
            answer = "4",
            wrongAnswers = listOf("3", "5", "10"),
            explanation = "len() trả về số phần tử của list."
        ),
        RushQuestion(
            id = "py_06",
            language = "python",
            level = 1,
            code = "print(10 % 3)",
            answer = "1",
            wrongAnswers = listOf("3", "0", "3.33"),
            explanation = "% là phép chia lấy dư: 10 chia 3 dư 1."
        ),
        RushQuestion(
            id = "py_07",
            language = "python",
            level = 1,
            code = "print(5 > 3 and 2 > 4)",
            answer = "False",
            wrongAnswers = listOf("True", "None", "2"),
            explanation = "and chỉ True khi cả hai vế đúng, mà 2 > 4 là False."
        ),
        RushQuestion(
            id = "py_08",
            language = "python",
            level = 1,
            code = "x = 5\nx += 2\nprint(x)",
            answer = "7",
            wrongAnswers = listOf("5", "52", "2"),
            explanation = "x += 2 tương đương x = x + 2, nên x = 7."
        ),
        RushQuestion(
            id = "py_09",
            language = "python",
            level = 2,
            code = "nums = [1, 2, 3]\nnums.append(4)\nprint(nums)",
            answer = "[1, 2, 3, 4]",
            wrongAnswers = listOf("[4, 1, 2, 3]", "[1, 2, 3]", "[1, 2, 3, [4]]"),
            explanation = "append() thêm phần tử vào cuối list."
        ),
        RushQuestion(
            id = "py_10",
            language = "python",
            level = 2,
            code = "print(\"a,b,c\".split(\",\"))",
            answer = "['a', 'b', 'c']",
            wrongAnswers = listOf("['a,b,c']", "a b c", "['a', ',', 'b', ',', 'c']"),
            explanation = "split(',') tách chuỗi tại dấu phẩy và trả về list."
        ),
        RushQuestion(
            id = "py_11",
            language = "python",
            level = 2,
            code = "for i in range(3):\n    print(i, end=\" \")",
            answer = "0 1 2",
            wrongAnswers = listOf("1 2 3", "0 1 2 3", "0 1"),
            explanation = "range(3) sinh 0, 1, 2; end=\" \" in cách nhau bằng khoảng trắng."
        ),
        RushQuestion(
            id = "py_12",
            language = "python",
            level = 2,
            code = "d = {\"a\": 1}\nprint(d.get(\"b\", 0))",
            answer = "0",
            wrongAnswers = listOf("None", "KeyError", "1"),
            explanation = "get() trả về giá trị mặc định khi khóa không tồn tại, không báo lỗi."
        ),
        RushQuestion(
            id = "py_13",
            language = "python",
            level = 2,
            code = "print([x * x for x in range(4)])",
            answer = "[0, 1, 4, 9]",
            wrongAnswers = listOf("[1, 4, 9, 16]", "[0, 1, 2, 3]", "[0, 2, 4, 6]"),
            explanation = "x chạy 0..3 nên bình phương lần lượt là 0, 1, 4, 9."
        ),
        RushQuestion(
            id = "py_14",
            language = "python",
            level = 2,
            code = "a = [1, 2]\nb = a\nb.append(3)\nprint(a)",
            answer = "[1, 2, 3]",
            wrongAnswers = listOf("[1, 2]", "[3]", "[1, 2, 3, 3]"),
            explanation = "b = a không sao chép mà trỏ cùng một list, nên sửa b cũng đổi a."
        ),
        RushQuestion(
            id = "py_15",
            language = "python",
            level = 2,
            code = "print(\"python\".upper()[:3])",
            answer = "PYT",
            wrongAnswers = listOf("pyt", "PYTHON", "THO"),
            explanation = "upper() viết hoa thành PYTHON, rồi [:3] lấy 3 ký tự đầu."
        ),
        RushQuestion(
            id = "py_16",
            language = "python",
            level = 2,
            code = "def f(x):\n    return x * 2\nprint(f(f(3)))",
            answer = "12",
            wrongAnswers = listOf("6", "9", "18"),
            explanation = "f(3) = 6, rồi f(6) = 12."
        ),
        RushQuestion(
            id = "py_17",
            language = "python",
            level = 3,
            code = "x = 10\ndef f():\n    x = 5\nf()\nprint(x)",
            answer = "10",
            wrongAnswers = listOf("5", "None", "UnboundLocalError"),
            explanation = "x = 5 trong hàm tạo biến cục bộ, không đổi x toàn cục."
        ),
        RushQuestion(
            id = "py_18",
            language = "python",
            level = 3,
            code = "print(0.1 + 0.2 == 0.3)",
            answer = "False",
            wrongAnswers = listOf("True", "0.3", "Error"),
            explanation = "Số thực nhị phân có sai số: 0.1 + 0.2 = 0.30000000000000004."
        ),
        RushQuestion(
            id = "py_19",
            language = "python",
            level = 3,
            code = "def add(x, items=[]):\n    items.append(x)\n    return items\nadd(1)\nprint(add(2))",
            answer = "[1, 2]",
            wrongAnswers = listOf("[2]", "[1]", "[1, 2, 2]"),
            explanation = "List mặc định chỉ tạo một lần và được dùng chung giữa các lần gọi."
        ),
        RushQuestion(
            id = "py_20",
            language = "python",
            level = 3,
            code = "t = (1, 2, 3)\nprint(t[-1] + t[0])",
            answer = "4",
            wrongAnswers = listOf("3", "2", "6"),
            explanation = "t[-1] là phần tử cuối (3), t[0] là 1, tổng là 4."
        ),
        RushQuestion(
            id = "py_21",
            language = "python",
            level = 3,
            code = "print(\"\" or \"empty\")",
            answer = "empty",
            wrongAnswers = listOf("(dòng trống)", "False", "None"),
            explanation = "Chuỗi rỗng là falsy nên 'or' trả về vế phải."
        ),
        RushQuestion(
            id = "py_22",
            language = "python",
            level = 3,
            code = "n = 0\nfor i in range(1, 5):\n    if i % 2 == 0:\n        continue\n    n += i\nprint(n)",
            answer = "4",
            wrongAnswers = listOf("6", "10", "3"),
            explanation = "continue bỏ qua số chẵn, chỉ cộng 1 và 3 nên n = 4."
        ),
        RushQuestion(
            id = "py_23",
            language = "python",
            level = 3,
            code = "s = \"abc\"\nprint(s[::-1])",
            answer = "cba",
            wrongAnswers = listOf("abc", "bca", "acb"),
            explanation = "Bước nhảy -1 đọc chuỗi từ cuối về đầu."
        ),
        RushQuestion(
            id = "py_24",
            language = "python",
            level = 3,
            code = "x = [3, 1, 2]\nprint(sorted(x), x)",
            answer = "[1, 2, 3] [3, 1, 2]",
            wrongAnswers = listOf("[1, 2, 3] [1, 2, 3]", "[3, 1, 2] [1, 2, 3]", "None [1, 2, 3]"),
            explanation = "sorted() trả về list mới đã sắp xếp, list gốc giữ nguyên."
        ),
        RushQuestion(
            id = "c_01",
            language = "c",
            level = 1,
            code = "printf(\"%d\", 2 + 3 * 4);",
            answer = "14",
            wrongAnswers = listOf("20", "24", "9"),
            explanation = "Nhân trước, cộng sau: 3 * 4 = 12, rồi 2 + 12 = 14."
        ),
        RushQuestion(
            id = "c_02",
            language = "c",
            level = 1,
            code = "int x = 7;\nprintf(\"%d\", x / 2);",
            answer = "3",
            wrongAnswers = listOf("3.5", "4", "2"),
            explanation = "Chia hai số nguyên trong C cho kết quả nguyên: 7 / 2 = 3."
        ),
        RushQuestion(
            id = "c_03",
            language = "c",
            level = 1,
            code = "printf(\"%d\", 10 % 3);",
            answer = "1",
            wrongAnswers = listOf("3", "0", "3.33"),
            explanation = "% là phép chia lấy dư: 10 chia 3 dư 1."
        ),
        RushQuestion(
            id = "c_04",
            language = "c",
            level = 1,
            code = "int x = 5;\nx += 2;\nprintf(\"%d\", x);",
            answer = "7",
            wrongAnswers = listOf("5", "52", "2"),
            explanation = "x += 2 tương đương x = x + 2, nên x = 7."
        ),
        RushQuestion(
            id = "c_05",
            language = "c",
            level = 1,
            code = "char c = 'A';\nprintf(\"%c\", c + 1);",
            answer = "B",
            wrongAnswers = listOf("A", "66", "C"),
            explanation = "'A' + 1 là 'B'; %c in ký tự thay vì mã số."
        ),
        RushQuestion(
            id = "c_06",
            language = "c",
            level = 1,
            code = "printf(\"%d\", 5 > 3 && 2 > 4);",
            answer = "0",
            wrongAnswers = listOf("1", "true", "false"),
            explanation = "2 > 4 sai nên cả biểu thức sai; C in giá trị 0 chứ không in chữ false."
        ),
        RushQuestion(
            id = "c_07",
            language = "c",
            level = 1,
            code = "int a = 3, b = 4;\nprintf(\"%d\", a * b);",
            answer = "12",
            wrongAnswers = listOf("7", "34", "1"),
            explanation = "a * b = 3 * 4 = 12."
        ),
        RushQuestion(
            id = "c_08",
            language = "c",
            level = 1,
            code = "int i = 5;\nprintf(\"%d\", i++);",
            answer = "5",
            wrongAnswers = listOf("6", "4", "56"),
            explanation = "i++ trả về giá trị cũ (5) rồi mới tăng i lên."
        ),
        RushQuestion(
            id = "c_09",
            language = "c",
            level = 2,
            code = "int i = 5;\nprintf(\"%d\", ++i);",
            answer = "6",
            wrongAnswers = listOf("5", "7", "4"),
            explanation = "++i tăng i lên trước rồi mới trả về giá trị mới (6)."
        ),
        RushQuestion(
            id = "c_10",
            language = "c",
            level = 2,
            code = "int a[3] = {1, 2, 3};\nprintf(\"%d\", a[1] + a[2]);",
            answer = "5",
            wrongAnswers = listOf("3", "4", "6"),
            explanation = "a[1] = 2 và a[2] = 3, tổng là 5."
        ),
        RushQuestion(
            id = "c_11",
            language = "c",
            level = 2,
            code = "for (int i = 0; i < 3; i++)\n    printf(\"%d \", i);",
            answer = "0 1 2",
            wrongAnswers = listOf("1 2 3", "0 1 2 3", "0 1"),
            explanation = "i chạy 0, 1, 2 (dừng khi i = 3); mỗi số in kèm một khoảng trắng."
        ),
        RushQuestion(
            id = "c_12",
            language = "c",
            level = 2,
            code = "printf(\"%d\", 7 / 2 * 2);",
            answer = "6",
            wrongAnswers = listOf("7", "8", "3"),
            explanation = "Tính từ trái sang phải: 7 / 2 = 3 (nguyên), rồi 3 * 2 = 6."
        ),
        RushQuestion(
            id = "c_13",
            language = "c",
            level = 2,
            code = "printf(\"%.1f\", 7 / 2.0);",
            answer = "3.5",
            wrongAnswers = listOf("3.0", "3", "4.0"),
            explanation = "2.0 là số thực nên phép chia giữ phần thập phân: 3.5."
        ),
        RushQuestion(
            id = "c_14",
            language = "c",
            level = 2,
            code = "char s[] = \"code\";\nprintf(\"%c\", s[2]);",
            answer = "d",
            wrongAnswers = listOf("c", "o", "e"),
            explanation = "s[0]='c', s[1]='o', s[2]='d'."
        ),
        RushQuestion(
            id = "c_15",
            language = "c",
            level = 2,
            code = "int x = 10;\nint *p = &x;\n*p = 20;\nprintf(\"%d\", x);",
            answer = "20",
            wrongAnswers = listOf("10", "30", "Địa chỉ ngẫu nhiên"),
            explanation = "*p = 20 ghi vào vùng nhớ của x thông qua con trỏ."
        ),
        RushQuestion(
            id = "c_16",
            language = "c",
            level = 2,
            code = "int n = 0;\nwhile (n < 5)\n    n += 2;\nprintf(\"%d\", n);",
            answer = "6",
            wrongAnswers = listOf("5", "4", "7"),
            explanation = "n tăng 0, 2, 4, 6; dừng khi n = 6 vì không còn nhỏ hơn 5."
        ),
        RushQuestion(
            id = "c_17",
            language = "c",
            level = 3,
            code = "int x = 10;\n{\n    int x = 5;\n}\nprintf(\"%d\", x);",
            answer = "10",
            wrongAnswers = listOf("5", "15", "Lỗi biên dịch"),
            explanation = "x = 5 chỉ tồn tại trong khối { }; ngoài khối vẫn là x = 10."
        ),
        RushQuestion(
            id = "c_18",
            language = "c",
            level = 3,
            code = "unsigned char c = 255;\nc++;\nprintf(\"%d\", c);",
            answer = "0",
            wrongAnswers = listOf("256", "255", "-1"),
            explanation = "unsigned char tối đa 255; tăng thêm 1 sẽ tràn và quay về 0."
        ),
        RushQuestion(
            id = "c_19",
            language = "c",
            level = 3,
            code = "int a = 5, b = 2;\nprintf(\"%d\", a / b + a % b);",
            answer = "3",
            wrongAnswers = listOf("2", "4", "7"),
            explanation = "5 / 2 = 2 và 5 % 2 = 1, tổng là 3."
        ),
        RushQuestion(
            id = "c_20",
            language = "c",
            level = 3,
            code = "printf(\"%d\", (int)3.9);",
            answer = "3",
            wrongAnswers = listOf("4", "3.9", "0"),
            explanation = "Ép kiểu sang int cắt bỏ phần thập phân, không làm tròn."
        ),
        RushQuestion(
            id = "c_21",
            language = "c",
            level = 3,
            code = "int i;\nfor (i = 0; i < 5; i++) {\n    if (i == 3) break;\n}\nprintf(\"%d\", i);",
            answer = "3",
            wrongAnswers = listOf("4", "5", "2"),
            explanation = "break thoát vòng lặp ngay khi i = 3, trước khi i++ chạy."
        ),
        RushQuestion(
            id = "c_22",
            language = "c",
            level = 3,
            code = "int n = 0;\nfor (int i = 1; i <= 4; i++) {\n    if (i % 2 == 0) continue;\n    n += i;\n}\nprintf(\"%d\", n);",
            answer = "4",
            wrongAnswers = listOf("6", "10", "3"),
            explanation = "continue bỏ qua số chẵn, chỉ cộng 1 và 3 nên n = 4."
        ),
        RushQuestion(
            id = "c_23",
            language = "c",
            level = 3,
            code = "int a[] = {4, 5, 6};\nint *p = a;\nprintf(\"%d\", *(p + 2));",
            answer = "6",
            wrongAnswers = listOf("4", "5", "8"),
            explanation = "*(p + 2) tương đương a[2], phần tử thứ ba là 6."
        ),
        RushQuestion(
            id = "c_24",
            language = "c",
            level = 3,
            code = "printf(\"%d\", 6 & 3);",
            answer = "2",
            wrongAnswers = listOf("3", "6", "0"),
            explanation = "6 = 110, 3 = 011 (nhị phân); AND từng bit cho 010 = 2."
        )
    )

    fun forLanguage(language: String): List<RushQuestion> =
        ALL.filter { it.language.equals(language, ignoreCase = true) }
}
