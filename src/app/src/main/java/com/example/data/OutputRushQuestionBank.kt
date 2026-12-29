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
            wrongAnswers = listOf("dòng trống", "False", "None"),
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
            id = "py_25",
            language = "python",
            level = 1,
            code = "print(2 ** 3)",
            answer = "8",
            wrongAnswers = listOf("6", "9", "5"),
            explanation = "Toán tử ** tính lũy thừa trong Python: 2 mũ 3 bằng 8."
        ),
        RushQuestion(
            id = "py_26",
            language = "python",
            level = 1,
            code = "print(\"Py\" + \"thon\")",
            answer = "Python",
            wrongAnswers = listOf("Py thon", "Py+thon", "Error"),
            explanation = "Phép cộng '+' nối hai chuỗi liên tiếp mà không tự chèn dấu cách."
        ),
        RushQuestion(
            id = "py_27",
            language = "python",
            level = 1,
            code = "print(bool(0))",
            answer = "False",
            wrongAnswers = listOf("True", "0", "None"),
            explanation = "Giá trị số 0 được xem là falsy nên bool(0) trả về False."
        ),
        RushQuestion(
            id = "py_28",
            language = "python",
            level = 1,
            code = "s = \"hello\"\nprint(s[-1])",
            answer = "o",
            wrongAnswers = listOf("h", "l", "IndexError"),
            explanation = "Chỉ số âm -1 truy cập ký tự cuối cùng của chuỗi."
        ),
        RushQuestion(
            id = "py_29",
            language = "python",
            level = 1,
            code = "print(max(3, 9, 5))",
            answer = "9",
            wrongAnswers = listOf("3", "5", "17"),
            explanation = "Hàm max() trả về giá trị lớn nhất trong các đối số truyền vào."
        ),
        RushQuestion(
            id = "py_30",
            language = "python",
            level = 1,
            code = "a = 4\nb = a\na = 10\nprint(b)",
            answer = "4",
            wrongAnswers = listOf("10", "14", "None"),
            explanation = "Số nguyên là bất biến; gán lại biến a không làm thay đổi giá trị của b."
        ),
        RushQuestion(
            id = "py_31",
            language = "python",
            level = 1,
            code = "print(type(3.0).__name__)",
            answer = "float",
            wrongAnswers = listOf("int", "double", "number"),
            explanation = "Số có phần thập phân như 3.0 mang kiểu float trong Python."
        ),
        RushQuestion(
            id = "py_32",
            language = "python",
            level = 1,
            code = "x = 3\nprint(\"Chan\" if x % 2 == 0 else \"Le\")",
            answer = "Le",
            wrongAnswers = listOf("Chan", "False", "1"),
            explanation = "Vì 3 % 2 bằng 1 khác 0 nên điều kiện sai và biểu thức chọn nhánh else."
        ),
        RushQuestion(
            id = "py_33",
            language = "python",
            level = 2,
            code = "print(\"-\".join([\"a\", \"b\", \"c\"]))",
            answer = "a-b-c",
            wrongAnswers = listOf("abc", "-a-b-c", "a, b, c"),
            explanation = "Phương thức join() ghép các phần tử trong list bằng dấu phân cách '-'."
        ),
        RushQuestion(
            id = "py_34",
            language = "python",
            level = 2,
            code = "nums = [10, 20, 30, 40]\nprint(nums[1:3])",
            answer = "[20, 30]",
            wrongAnswers = listOf("[10, 20, 30]", "[20, 30, 40]", "[10, 20]"),
            explanation = "Cắt lát nums[1:3] lấy từ chỉ số 1 đến trước chỉ số 3."
        ),
        RushQuestion(
            id = "py_35",
            language = "python",
            level = 2,
            code = "s = {1, 2, 2, 3, 1}\nprint(len(s))",
            answer = "3",
            wrongAnswers = listOf("5", "4", "2"),
            explanation = "Tập hợp set tự động loại bỏ các phần tử trùng lặp nên chỉ còn 3 phần tử."
        ),
        RushQuestion(
            id = "py_36",
            language = "python",
            level = 2,
            code = "d = {\"a\": 1, \"b\": 2}\nprint(\"a\" in d, 1 in d)",
            answer = "True False",
            wrongAnswers = listOf("True True", "False True", "False False"),
            explanation = "Toán tử in trên dictionary chỉ kiểm tra key, không kiểm tra value."
        ),
        RushQuestion(
            id = "py_37",
            language = "python",
            level = 2,
            code = "a = [1, 2, 3]\nprint(a.pop())",
            answer = "3",
            wrongAnswers = listOf("[1, 2]", "1", "None"),
            explanation = "Phương thức pop() lấy ra và trả về phần tử ở cuối danh sách."
        ),
        RushQuestion(
            id = "py_38",
            language = "python",
            level = 2,
            code = "n = 1\nwhile n < 8:\n    n *= 2\nprint(n)",
            answer = "8",
            wrongAnswers = listOf("4", "7", "16"),
            explanation = "Biến n tăng lần lượt 1 -> 2 -> 4 -> 8; khi n = 8 điều kiện n < 8 sai nên dừng."
        ),
        RushQuestion(
            id = "py_39",
            language = "python",
            level = 2,
            code = "print(\"banana\".count(\"na\"))",
            answer = "2",
            wrongAnswers = listOf("1", "3", "0"),
            explanation = "Hàm count() đếm số lần chuỗi con 'na' xuất hiện không chồng lấn là 2 lần."
        ),
        RushQuestion(
            id = "py_40",
            language = "python",
            level = 2,
            code = "a, *b, c = [1, 2, 3, 4]\nprint(b)",
            answer = "[2, 3]",
            wrongAnswers = listOf("[2]", "2", "[2, 3, 4]"),
            explanation = "Phép giải nén *b gom toàn bộ các phần tử ở giữa thành list [2, 3]."
        ),
        RushQuestion(
            id = "py_41",
            language = "python",
            level = 3,
            code = "print(True + True + False)",
            answer = "2",
            wrongAnswers = listOf("True", "3", "TypeError"),
            explanation = "Kiểu bool kế thừa từ int trong Python với True = 1 và False = 0."
        ),
        RushQuestion(
            id = "py_42",
            language = "python",
            level = 3,
            code = "a = [1, 2, 3]\nb = a[:]\nb.append(4)\nprint(len(a), len(b))",
            answer = "3 4",
            wrongAnswers = listOf("4 4", "3 3", "4 3"),
            explanation = "a[:] tạo bản sao danh sách độc lập nên thêm vào b không đổi độ dài của a."
        ),
        RushQuestion(
            id = "py_43",
            language = "python",
            level = 3,
            code = "x = 10\ndef f():\n    global x\n    x = 5\nf()\nprint(x)",
            answer = "5",
            wrongAnswers = listOf("10", "15", "UnboundLocalError"),
            explanation = "Từ khóa global x cho phép hàm f() thay đổi trực tiếp biến toàn cục x."
        ),
        RushQuestion(
            id = "py_44",
            language = "python",
            level = 3,
            code = "d = {\"a\": 1}\nprint(d.setdefault(\"a\", 9), d.setdefault(\"b\", 5))",
            answer = "1 5",
            wrongAnswers = listOf("9 5", "1 0", "9 0"),
            explanation = "setdefault() giữ nguyên giá trị nếu khóa đã có, chỉ gán mặc định nếu chưa có."
        ),
        RushQuestion(
            id = "py_45",
            language = "python",
            level = 3,
            code = "pairs = list(zip([1, 2], [\"a\", \"b\", \"c\"]))\nprint(len(pairs))",
            answer = "2",
            wrongAnswers = listOf("3", "5", "ValueError"),
            explanation = "Hàm zip() dừng ngay khi hết phần tử của danh sách ngắn hơn là 2 cặp."
        ),
        RushQuestion(
            id = "py_46",
            language = "python",
            level = 3,
            code = "print(any([0, \"\", None, 5]))",
            answer = "True",
            wrongAnswers = listOf("False", "5", "[5]"),
            explanation = "any() trả về True vì trong danh sách có phần tử 5 mang giá trị truthy."
        ),
        RushQuestion(
            id = "py_47",
            language = "python",
            level = 3,
            code = "a = [[0] * 2] * 2\na[0][0] = 1\nprint(a)",
            answer = "[[1, 0], [1, 0]]",
            wrongAnswers = listOf("[[1, 0], [0, 0]]", "[[1, 1], [0, 0]]", "[[1, 0], [0, 1]]"),
            explanation = "Nhân list lồng nhau lặp lại cùng một tham chiếu tới danh sách con."
        ),
        RushQuestion(
            id = "py_48",
            language = "python",
            level = 3,
            code = "print({x: x * 2 for x in range(1, 4)}.get(2, 0))",
            answer = "4",
            wrongAnswers = listOf("2", "0", "6"),
            explanation = "Dict comprehension tạo {1: 2, 2: 4, 3: 6} nên khóa 2 có giá trị là 4."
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
        ),
        RushQuestion(
            id = "c_25",
            language = "c",
            level = 1,
            code = "int a = 10, b = 3;\nprintf(\"%d\", a - b * 2);",
            answer = "4",
            wrongAnswers = listOf("14", "7", "6"),
            explanation = "Phép nhân có độ ưu tiên cao hơn phép trừ: 10 - 6 = 4."
        ),
        RushQuestion(
            id = "c_26",
            language = "c",
            level = 1,
            code = "printf(\"%d\", !0);",
            answer = "1",
            wrongAnswers = listOf("0", "-1", "true"),
            explanation = "Phép phủ định logic !0 trả về giá trị đúng là 1 trong ngôn ngữ C."
        ),
        RushQuestion(
            id = "c_27",
            language = "c",
            level = 1,
            code = "int x = 8;\nprintf(\"%d\", x == 8 ? 10 : 20);",
            answer = "10",
            wrongAnswers = listOf("20", "8", "1"),
            explanation = "Toán tử ba ngôi chọn nhánh đầu tiên vì điều kiện x == 8 đúng."
        ),
        RushQuestion(
            id = "c_28",
            language = "c",
            level = 1,
            code = "printf(\"%d\", 15 / 4);",
            answer = "3",
            wrongAnswers = listOf("3.75", "4", "3.0"),
            explanation = "Phép chia hai số nguyên trong C cắt bỏ phần thập phân nên kết quả là 3."
        ),
        RushQuestion(
            id = "c_29",
            language = "c",
            level = 1,
            code = "char c = 'a' + 2;\nprintf(\"%c\", c);",
            answer = "c",
            wrongAnswers = listOf("b", "99", "a2"),
            explanation = "Trong bảng mã ASCII, 'a' cộng thêm 2 đơn vị cho ký tự 'c'."
        ),
        RushQuestion(
            id = "c_30",
            language = "c",
            level = 1,
            code = "int a = 5, b = 9;\nprintf(\"%d\", a > b || b > 5);",
            answer = "1",
            wrongAnswers = listOf("0", "9", "5"),
            explanation = "Toán tử OR || trả về 1 vì biểu thức b > 5 mang giá trị đúng."
        ),
        RushQuestion(
            id = "c_31",
            language = "c",
            level = 1,
            code = "int x = 3;\nx *= 4;\nprintf(\"%d\", x - 2);",
            answer = "10",
            wrongAnswers = listOf("12", "14", "6"),
            explanation = "x *= 4 gán x = 12, sau đó x - 2 cho kết quả 10."
        ),
        RushQuestion(
            id = "c_32",
            language = "c",
            level = 1,
            code = "int n = 0;\nif (n) printf(\"Yes\");\nelse printf(\"No\");",
            answer = "No",
            wrongAnswers = listOf("Yes", "0", "Error"),
            explanation = "Số 0 bị coi là sai trong điều kiện if nên nhánh else được thực thi."
        ),
        RushQuestion(
            id = "c_33",
            language = "c",
            level = 2,
            code = "char s[] = \"hello\";\nprintf(\"%d\", (int)sizeof(s));",
            answer = "6",
            wrongAnswers = listOf("5", "4", "8"),
            explanation = "Chuỗi C luôn tự động kèm ký tự kết thúc '\\0' nên chiếm 6 byte."
        ),
        RushQuestion(
            id = "c_34",
            language = "c",
            level = 2,
            code = "int a[4] = {2, 4};\nprintf(\"%d\", a[2] + a[3]);",
            answer = "0",
            wrongAnswers = listOf("6", "Rác bộ nhớ", "4"),
            explanation = "Khi khởi tạo một phần mảng, các phần tử còn lại tự động nhận giá trị 0."
        ),
        RushQuestion(
            id = "c_35",
            language = "c",
            level = 2,
            code = "int x = 2;\nswitch (x) {\n    case 1: printf(\"A\"); break;\n    case 2: printf(\"B\");\n    case 3: printf(\"C\"); break;\n}",
            answer = "BC",
            wrongAnswers = listOf("B", "C", "ABC"),
            explanation = "Thiếu break ở case 2 khiến luồng chạy trôi tiếp sang case 3."
        ),
        RushQuestion(
            id = "c_36",
            language = "c",
            level = 2,
            code = "int i = 5;\ndo {\n    i++;\n} while (i < 5);\nprintf(\"%d\", i);",
            answer = "6",
            wrongAnswers = listOf("5", "4", "Vòng lặp vô hạn"),
            explanation = "Vòng lặp do-while luôn chạy thân lệnh trước ít nhất một lần nên i thành 6."
        ),
        RushQuestion(
            id = "c_37",
            language = "c",
            level = 2,
            code = "int a = 1, b = 2;\nint *p = &a;\np = &b;\nprintf(\"%d\", *p);",
            answer = "2",
            wrongAnswers = listOf("1", "3", "0"),
            explanation = "Con trỏ p được trỏ sang địa chỉ của b nên *p đọc giá trị của b."
        ),
        RushQuestion(
            id = "c_38",
            language = "c",
            level = 2,
            code = "printf(\"%d\", 1 << 3);",
            answer = "8",
            wrongAnswers = listOf("3", "4", "16"),
            explanation = "Phép dịch trái 3 bit (1 << 3) tương đương 1 nhân 2 mũ 3 bằng 8."
        ),
        RushQuestion(
            id = "c_39",
            language = "c",
            level = 2,
            code = "int f(int n) { return n + 1; }\nprintf(\"%d\", f(f(4)));",
            answer = "6",
            wrongAnswers = listOf("5", "4", "8"),
            explanation = "Lời gọi bên trong f(4) trả về 5, tiếp theo f(5) trả về 6."
        ),
        RushQuestion(
            id = "c_40",
            language = "c",
            level = 2,
            code = "char s[] = \"abcde\";\ns[3] = '\\0';\nprintf(\"%s\", s);",
            answer = "abc",
            wrongAnswers = listOf("abcde", "abcd", "abde"),
            explanation = "Ghi '\\0' vào vị trí chỉ số 3 làm hàm printf dừng in ngay tại ký tự thứ 3."
        ),
        RushQuestion(
            id = "c_41",
            language = "c",
            level = 3,
            code = "void inc() {\n    static int c = 0;\n    c++;\n    printf(\"%d\", c);\n}\ninc(); inc();",
            answer = "12",
            wrongAnswers = listOf("11", "01", "22"),
            explanation = "Biến static giữ lại giá trị giữa các lần gọi hàm nên in ra 1 rồi 2."
        ),
        RushQuestion(
            id = "c_42",
            language = "c",
            level = 3,
            code = "int a[] = {10, 20, 30, 40};\nint *p = a + 1;\nprintf(\"%d\", p[2]);",
            answer = "40",
            wrongAnswers = listOf("20", "30", "10"),
            explanation = "p trỏ từ phần tử a[1] nên p[2] truy cập vào phần tử a[3] có giá trị 40."
        ),
        RushQuestion(
            id = "c_43",
            language = "c",
            level = 3,
            code = "#define SQ(x) x * x\nprintf(\"%d\", SQ(2 + 3));",
            answer = "11",
            wrongAnswers = listOf("25", "13", "10"),
            explanation = "Macro thay nguyên văn thành 2 + 3 * 2 + 3 = 2 + 6 + 3 = 11."
        ),
        RushQuestion(
            id = "c_44",
            language = "c",
            level = 3,
            code = "int a = 0, b = 5;\nif (a && ++b) {}\nprintf(\"%d\", b);",
            answer = "5",
            wrongAnswers = listOf("6", "0", "1"),
            explanation = "Phép && đánh giá đoản mạch: a = 0 đã sai nên biểu thức ++b bị bỏ qua."
        ),
        RushQuestion(
            id = "c_45",
            language = "c",
            level = 3,
            code = "printf(\"%d\", 5 | 3);",
            answer = "7",
            wrongAnswers = listOf("1", "8", "6"),
            explanation = "5 = 101, 3 = 011 (nhị phân); OR từng bit cho 111 = 7."
        ),
        RushQuestion(
            id = "c_46",
            language = "c",
            level = 3,
            code = "int x = 10;\nprintf(\"%d %d\", x >> 1, x ^ x);",
            answer = "5 0",
            wrongAnswers = listOf("5 10", "20 0", "2 1"),
            explanation = "10 >> 1 bằng 5 và một số XOR với chính nó luôn bằng 0."
        ),
        RushQuestion(
            id = "c_47",
            language = "c",
            level = 3,
            code = "int sum(int n) {\n    if (n <= 1) return 1;\n    return n + sum(n - 1);\n}\nprintf(\"%d\", sum(4));",
            answer = "10",
            wrongAnswers = listOf("6", "9", "24"),
            explanation = "Hàm đệ quy tính tổng cộng dồn 4 + 3 + 2 + 1 = 10."
        ),
        RushQuestion(
            id = "c_48",
            language = "c",
            level = 3,
            code = "int a = 3, b = 4;\nint *p = &a, *q = &b;\nint t = *p; *p = *q; *q = t;\nprintf(\"%d %d\", a, b);",
            answer = "4 3",
            wrongAnswers = listOf("3 4", "4 4", "3 3"),
            explanation = "Hoán đổi qua con trỏ làm thay đổi trực tiếp giá trị của a và b thành 4 3."
        )
    )

    fun forLanguage(language: String): List<RushQuestion> =
        ALL.filter { it.language.equals(language, ignoreCase = true) }
}
