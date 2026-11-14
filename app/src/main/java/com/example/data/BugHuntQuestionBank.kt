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
            id = "bh_py_25",
            language = "python",
            level = 1,
            title = "So sánh bằng trong if",
            code = "x = 5\nif x = 5:\n    print(\"Dung\")",
            buggyLine = 2,
            bugName = "Dùng '=' thay vì '==' trong điều kiện",
            explanation = "Phép so sánh bằng phải dùng '=='. Dùng '=' trong câu lệnh if sẽ gây SyntaxError."
        ),
        BugHuntQuestion(
            id = "bh_py_26",
            language = "python",
            level = 1,
            title = "Từ khóa dành riêng",
            code = "class = \"Python\"\nprint(class)",
            buggyLine = 1,
            bugName = "Đặt tên biến trùng từ khóa (SyntaxError)",
            explanation = "'class' là từ khóa khai báo lớp của Python, không thể dùng để đặt tên biến."
        ),
        BugHuntQuestion(
            id = "bh_py_27",
            language = "python",
            level = 1,
            title = "Giá trị Boolean viết thường",
            code = "is_ready = true\nif is_ready:\n    print(\"OK\")",
            buggyLine = 1,
            bugName = "Viết sai chữ hoa True/False (NameError)",
            explanation = "Boolean trong Python bắt buộc viết hoa chữ đầu là True và False."
        ),
        BugHuntQuestion(
            id = "bh_py_28",
            language = "python",
            level = 1,
            title = "Biến chưa khai báo",
            code = "price = 50\nprint(prce)",
            buggyLine = 2,
            bugName = "Dùng biến viết sai tên (NameError)",
            explanation = "Tên biến 'prce' chưa từng được định nghĩa vì thiếu chữ 'i' so với 'price'."
        ),
        BugHuntQuestion(
            id = "bh_py_29",
            language = "python",
            level = 1,
            title = "Giá trị trả về của append",
            code = "nums = [1, 2]\nnums = nums.append(3)\nprint(len(nums))",
            buggyLine = 2,
            bugName = "append() sửa trực tiếp list và trả về None",
            explanation = "nums.append(3) thay đổi list tại chỗ và trả về None, không nên gán ngược lại cho nums."
        ),
        BugHuntQuestion(
            id = "bh_py_30",
            language = "python",
            level = 1,
            title = "Nhân hai chuỗi với nhau",
            code = "a = \"Hi\"\nb = \"3\"\nprint(a * b)",
            buggyLine = 3,
            bugName = "Nhân chuỗi với chuỗi (TypeError)",
            explanation = "Chỉ có thể nhân chuỗi với số nguyên int; nhân hai chuỗi 'Hi' * '3' gây TypeError."
        ),
        BugHuntQuestion(
            id = "bh_py_31",
            language = "python",
            level = 1,
            title = "Dấu ngoặc vuông của List",
            code = "items = [10, 20, 30\nprint(items[0])",
            buggyLine = 1,
            bugName = "Thiếu dấu ngoặc vuông đóng ']'",
            explanation = "Danh sách khởi tạo thiếu dấu ngoặc vuông đóng ']' ở cuối dòng 1."
        ),
        BugHuntQuestion(
            id = "bh_py_32",
            language = "python",
            level = 1,
            title = "Lệnh return ngoài hàm",
            code = "x = 10\nif x > 5:\n    return x",
            buggyLine = 3,
            bugName = "Dùng return bên ngoài hàm (SyntaxError)",
            explanation = "Từ khóa return chỉ hợp lệ bên trong thân hàm def, đặt ở cấp ngoài sẽ báo SyntaxError."
        ),
        BugHuntQuestion(
            id = "bh_py_33",
            language = "python",
            level = 2,
            title = "Thứ tự tham số mặc định",
            code = "def greet(msg=\"Hi\", name):\n    print(msg, name)\ngreet(\"An\")",
            buggyLine = 1,
            bugName = "Tham số không mặc định sau tham số mặc định",
            explanation = "Trong Python, mọi tham số có giá trị mặc định phải nằm sau các tham số bắt buộc."
        ),
        BugHuntQuestion(
            id = "bh_py_34",
            language = "python",
            level = 2,
            title = "Xóa phần tử Set không tồn tại",
            code = "tags = {\"py\", \"c\"}\ntags.remove(\"java\")\nprint(tags)",
            buggyLine = 2,
            bugName = "remove() phần tử không tồn tại (KeyError)",
            explanation = "Phương thức remove() báo KeyError nếu phần tử không có trong set; nên dùng discard()."
        ),
        BugHuntQuestion(
            id = "bh_py_35",
            language = "python",
            level = 2,
            title = "Kiểu dữ liệu của input",
            code = "age = input(\"Nhap tuoi: \")\nnext_age = age + 1\nprint(next_age)",
            buggyLine = 2,
            bugName = "Cộng str từ input() với int (TypeError)",
            explanation = "Hàm input() trả về str nên phải chuyển sang int(age) trước khi cộng với 1."
        ),
        BugHuntQuestion(
            id = "bh_py_36",
            language = "python",
            level = 2,
            title = "Sửa ký tự trong String",
            code = "word = \"hello\"\nword[0] = \"H\"\nprint(word)",
            buggyLine = 2,
            bugName = "Chuỗi là kiểu bất biến (TypeError)",
            explanation = "String không cho phép gán lại từng ký tự qua chỉ số; cần tạo chuỗi mới."
        ),
        BugHuntQuestion(
            id = "bh_py_37",
            language = "python",
            level = 2,
            title = "Gọi hàm thừa tham số",
            code = "def add(a, b):\n    return a + b\nprint(add(1, 2, 3))",
            buggyLine = 3,
            bugName = "Truyền thừa đối số cho hàm (TypeError)",
            explanation = "Hàm add chỉ khai báo 2 tham số nhưng lời gọi lại truyền vào 3 đối số."
        ),
        BugHuntQuestion(
            id = "bh_py_38",
            language = "python",
            level = 2,
            title = "Giải nén sai số phần tử",
            code = "point = (3, 4)\nx, y, z = point\nprint(x, y)",
            buggyLine = 2,
            bugName = "Số biến nhận không khớp phần tử (ValueError)",
            explanation = "Tuple chỉ có 2 phần tử nhưng lại giải nén ra 3 biến x, y, z nên gây ValueError."
        ),
        BugHuntQuestion(
            id = "bh_py_39",
            language = "python",
            level = 2,
            title = "So sánh khác kiểu trong max",
            code = "data = [10, \"20\", 5]\nprint(max(data))",
            buggyLine = 2,
            bugName = "So sánh int với str trong max() (TypeError)",
            explanation = "Python không hỗ trợ so sánh trực tiếp giữa số nguyên và chuỗi ký tự."
        ),
        BugHuntQuestion(
            id = "bh_py_40",
            language = "python",
            level = 2,
            title = "Cắt lát với bước nhảy 0",
            code = "text = \"Python\"\npart = text[::0]\nprint(part)",
            buggyLine = 2,
            bugName = "Bước nhảy slice bằng 0 (ValueError)",
            explanation = "Tham số step trong phép cắt lát [start:stop:step] bắt buộc phải khác 0."
        ),
        BugHuntQuestion(
            id = "bh_py_41",
            language = "python",
            level = 3,
            title = "Khóa Dictionary kiểu List",
            code = "key = [1, 2]\nd = {key: \"value\"}\nprint(d)",
            buggyLine = 2,
            bugName = "Dùng list làm khóa Dictionary (TypeError)",
            explanation = "List là kiểu mutable không có hàm băm (unhashable) nên không làm key được; hãy dùng tuple."
        ),
        BugHuntQuestion(
            id = "bh_py_42",
            language = "python",
            level = 3,
            title = "Gọi hàm trước khi định nghĩa",
            code = "print(square(4))\ndef square(n):\n    return n * n",
            buggyLine = 1,
            bugName = "Gọi hàm trước lúc def được thực thi (NameError)",
            explanation = "Python thực thi tuần tự từ trên xuống, phải chạy qua khối def trước mới gọi được hàm."
        ),
        BugHuntQuestion(
            id = "bh_py_43",
            language = "python",
            level = 3,
            title = "Dùng nonlocal sai phạm vi",
            code = "x = 10\ndef f():\n    nonlocal x\n    x = 20",
            buggyLine = 3,
            bugName = "nonlocal không dùng được cho biến toàn cục",
            explanation = "Từ khóa nonlocal chỉ tham chiếu tới hàm bao ngoài gần nhất; với biến module phải dùng global."
        ),
        BugHuntQuestion(
            id = "bh_py_44",
            language = "python",
            level = 3,
            title = "Tham số mặc định kiểu List",
            code = "def add_item(v, box=[]):\n    box.append(v)\n    return box",
            buggyLine = 1,
            bugName = "Tham số mặc định là đối tượng mutable",
            explanation = "List mặc định [] chỉ được khởi tạo một lần và dùng chung cho mọi lần gọi hàm; nên đặt box=None."
        ),
        BugHuntQuestion(
            id = "bh_py_45",
            language = "python",
            level = 3,
            title = "Thiếu tham số self trong class",
            code = "class User:\n    def hello():\n        print(\"Hi\")\nUser().hello()",
            buggyLine = 2,
            bugName = "Phương thức đối tượng thiếu tham số self",
            explanation = "Phương thức của instance luôn tự động truyền chính đối tượng làm đối số đầu tiên (self)."
        ),
        BugHuntQuestion(
            id = "bh_py_46",
            language = "python",
            level = 3,
            title = "Pop trên danh sách rỗng",
            code = "stack = []\ntop = stack.pop()\nprint(top)",
            buggyLine = 2,
            bugName = "Lấy phần tử từ list rỗng (IndexError)",
            explanation = "Gọi pop() trên danh sách không còn phần tử nào sẽ ném ngoại lệ IndexError."
        ),
        BugHuntQuestion(
            id = "bh_py_47",
            language = "python",
            level = 3,
            title = "Ép kiểu chuỗi số thực",
            code = "s = \"3.14\"\nn = int(s)\nprint(n)",
            buggyLine = 2,
            bugName = "int() không parse trực tiếp chuỗi thập phân",
            explanation = "int(\"3.14\") gây ValueError; cần chuyển qua int(float(s))."
        ),
        BugHuntQuestion(
            id = "bh_py_48",
            language = "python",
            level = 3,
            title = "Đệ quy quên lệnh return",
            code = "def countdown(n):\n    if n == 0:\n        return \"Done\"\n    countdown(n - 1)\nprint(countdown(2))",
            buggyLine = 4,
            bugName = "Quên return kết quả lời gọi đệ quy",
            explanation = "Nhánh đệ quy gọi countdown(n - 1) nhưng không return khiến hàm trả về None."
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
        ),
        BugHuntQuestion(
            id = "bh_c_25",
            language = "c",
            level = 1,
            title = "Định dạng in số thực",
            code = "#include <stdio.h>\nint main() {\n    double pi = 3.14;\n    printf(\"%d\", pi);\n}",
            buggyLine = 4,
            bugName = "Dùng sai đặc tả %d cho kiểu double",
            explanation = "Biến pi mang kiểu double nhưng printf lại dùng đặc tả %d dành cho số nguyên; cần đổi sang %f."
        ),
        BugHuntQuestion(
            id = "bh_c_26",
            language = "c",
            level = 1,
            title = "Gán chuỗi cho mảng char",
            code = "#include <stdio.h>\nint main() {\n    char name[10];\n    name = \"Lan\";\n}",
            buggyLine = 4,
            bugName = "Không thể gán trực tiếp mảng bằng '='",
            explanation = "Trong C không được gán chuỗi vào mảng đã khai báo bằng dấu '='; hãy dùng hàm strcpy(name, \"Lan\")."
        ),
        BugHuntQuestion(
            id = "bh_c_27",
            language = "c",
            level = 1,
            title = "Phép chia số nguyên",
            code = "#include <stdio.h>\nint main() {\n    float half = 1 / 2;\n    printf(\"%.1f\", half);\n}",
            buggyLine = 3,
            bugName = "Chia hai số nguyên 1/2 cho kết quả bằng 0",
            explanation = "Cả 1 và 2 đều là số nguyên nên 1 / 2 bị cắt thành 0 trước khi gán; cần viết 1.0 / 2."
        ),
        BugHuntQuestion(
            id = "bh_c_28",
            language = "c",
            level = 1,
            title = "Khai báo biến trùng tên",
            code = "int main() {\n    int count = 5;\n    int count = 10;\n    return count;\n}",
            buggyLine = 3,
            bugName = "Khai báo lại biến trong cùng phạm vi",
            explanation = "Biến count đã được khai báo ở dòng 2; khai báo lại int count trong cùng block gây lỗi biên dịch."
        ),
        BugHuntQuestion(
            id = "bh_c_29",
            language = "c",
            level = 1,
            title = "Gọi hàm chưa khai báo",
            code = "int main() {\n    return double_val(5);\n}\nint double_val(int x) { return x * 2; }",
            buggyLine = 2,
            bugName = "Gọi hàm khi chưa có prototype khai báo trước",
            explanation = "Trình biên dịch đọc từ trên xuống chưa biết hàm double_val; cần khai báo prototype phía trên main()."
        ),
        BugHuntQuestion(
            id = "bh_c_30",
            language = "c",
            level = 1,
            title = "Biến cục bộ trong khối if",
            code = "int main() {\n    if (1) { int temp = 7; }\n    return temp;\n}",
            buggyLine = 3,
            bugName = "Truy cập biến ngoài phạm vi block scope",
            explanation = "Biến temp chỉ tồn tại bên trong cặp ngoặc nhọn của lệnh if và không còn hiệu lực ở dòng return."
        ),
        BugHuntQuestion(
            id = "bh_c_31",
            language = "c",
            level = 1,
            title = "Chia lấy dư trên số thực",
            code = "int main() {\n    double x = 5.5;\n    double r = x % 2;\n    return 0;\n}",
            buggyLine = 3,
            bugName = "Toán tử '%' không áp dụng cho số thực",
            explanation = "Toán tử modulo '%' chỉ dùng cho số nguyên; với số thực phải dùng hàm fmod(x, 2.0)."
        ),
        BugHuntQuestion(
            id = "bh_c_32",
            language = "c",
            level = 1,
            title = "Nhầm nháy đơn và nháy kép",
            code = "#include <stdio.h>\nint main() {\n    printf('%s', \"Hi\");\n    return 0;\n}",
            buggyLine = 3,
            bugName = "Chuỗi định dạng của printf phải dùng nháy kép",
            explanation = "Nháy đơn chỉ dùng cho một ký tự char; tham số đầu của printf bắt buộc là chuỗi nháy kép \"%s\"."
        ),
        BugHuntQuestion(
            id = "bh_c_33",
            language = "c",
            level = 2,
            title = "Thiếu break trong switch",
            code = "int x = 1;\nswitch (x) {\n    case 1: x = 10;\n    case 2: x = 20; break;\n}",
            buggyLine = 3,
            bugName = "Thiếu break gây rơi xuống nhánh kế tiếp",
            explanation = "Nhánh case 1 không có lệnh break nên tiếp tục chạy qua case 2 và ghi đè x thành 20."
        ),
        BugHuntQuestion(
            id = "bh_c_34",
            language = "c",
            level = 2,
            title = "Mảng char thiếu ký tự NULL",
            code = "#include <stdio.h>\nint main() {\n    char s[4] = {'a', 'b', 'c', 'd'};\n    printf(\"%s\", s);\n}",
            buggyLine = 3,
            bugName = "Chuỗi thiếu ký tự kết thúc '\\0' ở cuối",
            explanation = "Mảng s không đủ chỗ cho ký tự '\\0', khiến printf(\"%s\", s) đọc tràn bộ nhớ kế tiếp."
        ),
        BugHuntQuestion(
            id = "bh_c_35",
            language = "c",
            level = 2,
            title = "Rò rỉ bộ nhớ (Memory Leak)",
            code = "#include <stdlib.h>\nvoid run() {\n    int *p = malloc(sizeof(int));\n    *p = 42;\n}",
            buggyLine = 3,
            bugName = "Cấp phát malloc nhưng không gọi free()",
            explanation = "Bộ nhớ Heap được cấp phát qua malloc nhưng không được giải phóng trước khi thoát hàm run()."
        ),
        BugHuntQuestion(
            id = "bh_c_36",
            language = "c",
            level = 2,
            title = "Không kiểm tra con trỏ malloc",
            code = "#include <stdlib.h>\nint *alloc_zero() {\n    int *p = malloc(sizeof(int) * 100);\n    *p = 0;\n    return p;\n}",
            buggyLine = 4,
            bugName = "Dereference con trỏ trước khi kiểm tra NULL",
            explanation = "Khi cấp phát thất bại malloc trả về NULL; ghi vào *p mà chưa kiểm tra if (p == NULL) dễ gây crash."
        ),
        BugHuntQuestion(
            id = "bh_c_37",
            language = "c",
            level = 2,
            title = "So sánh hai chuỗi bằng ==",
            code = "#include <stdio.h>\nint main() {\n    char a[] = \"abc\", b[] = \"abc\";\n    if (a == b) printf(\"Same\");\n    return 0;\n}",
            buggyLine = 4,
            bugName = "Dùng '==' so sánh địa chỉ thay vì strcmp()",
            explanation = "a == b so sánh địa chỉ vùng nhớ của hai mảng khác nhau chứ không so sánh nội dung; hãy dùng strcmp(a, b) == 0."
        ),
        BugHuntQuestion(
            id = "bh_c_38",
            language = "c",
            level = 2,
            title = "Truyền tham trị khi hoán đổi",
            code = "void swap(int a, int b) {\n    int t = a; a = b; b = t;\n}\nint main() { int x = 1, y = 2; swap(x, y); }",
            buggyLine = 1,
            bugName = "Truyền tham trị không đổi được biến gốc",
            explanation = "Hàm swap chỉ đổi giá trị trên bản sao cục bộ; cần nhận tham số con trỏ (int *a, int *b)."
        ),
        BugHuntQuestion(
            id = "bh_c_39",
            language = "c",
            level = 2,
            title = "Dùng sizeof trên tham số mảng",
            code = "int count(int arr[]) {\n    return sizeof(arr) / sizeof(arr[0]);\n}",
            buggyLine = 2,
            bugName = "sizeof(arr) trong hàm trả kích thước con trỏ",
            explanation = "Tham số mảng suy biến thành con trỏ int*, nên sizeof(arr) cho kích thước con trỏ thay vì kích thước mảng."
        ),
        BugHuntQuestion(
            id = "bh_c_40",
            language = "c",
            level = 2,
            title = "Thiếu 1 byte khi cấp phát chuỗi",
            code = "#include <stdlib.h>\n#include <string.h>\nchar *dup(const char *s) {\n    char *p = malloc(strlen(s));\n    strcpy(p, s);\n    return p;\n}",
            buggyLine = 4,
            bugName = "Thiếu +1 byte cho ký tự kết thúc '\\0'",
            explanation = "strlen(s) không tính ký tự NULL cuối chuỗi nên phải cấp phát malloc(strlen(s) + 1) để tránh ghi tràn."
        ),
        BugHuntQuestion(
            id = "bh_c_41",
            language = "c",
            level = 3,
            title = "Giải phóng con trỏ đã dịch chuyển",
            code = "#include <stdlib.h>\nvoid work() {\n    int *p = malloc(4 * sizeof(int));\n    p++;\n    free(p);\n}",
            buggyLine = 5,
            bugName = "Gọi free() trên con trỏ không ở đầu vùng nhớ",
            explanation = "Con trỏ p đã bị tăng sang phần tử kế tiếp; truyền địa chỉ lệch vào free() gây lỗi hỏng Heap."
        ),
        BugHuntQuestion(
            id = "bh_c_42",
            language = "c",
            level = 3,
            title = "Thứ tự ưu tiên * và ++",
            code = "void inc_val(int *p) {\n    *p++;\n}\nint main() { int x = 5; inc_val(&x); }",
            buggyLine = 2,
            bugName = "*p++ tăng con trỏ p thay vì giá trị (*p)++",
            explanation = "Toán tử hậu tố ++ ưu tiên cao hơn *, nên *p++ dịch con trỏ thay vì tăng giá trị mà p trỏ tới."
        ),
        BugHuntQuestion(
            id = "bh_c_43",
            language = "c",
            level = 3,
            title = "Macro thiếu ngoặc bao tham số",
            code = "#define DOUBLE(x) x + x\nint main() {\n    return 2 * DOUBLE(3);\n}",
            buggyLine = 1,
            bugName = "Macro thiếu ngoặc quanh (x + x) gây sai ưu tiên",
            explanation = "2 * DOUBLE(3) mở rộng thành 2 * 3 + 3 = 9 thay vì 12; cần định nghĩa #define DOUBLE(x) ((x) + (x))."
        ),
        BugHuntQuestion(
            id = "bh_c_44",
            language = "c",
            level = 3,
            title = "Tràn số nguyên có dấu",
            code = "#include <limits.h>\nint next_val() {\n    int x = INT_MAX;\n    return x + 1;\n}",
            buggyLine = 4,
            bugName = "Tràn số nguyên có dấu (Undefined Behavior)",
            explanation = "Cộng thêm 1 vào INT_MAX vượt giới hạn biểu diễn của int có dấu, gây hành vi không xác định."
        ),
        BugHuntQuestion(
            id = "bh_c_45",
            language = "c",
            level = 3,
            title = "Ưu tiên toán tử == và &",
            code = "int is_odd(int n) {\n    if (n & 1 == 0) return 0;\n    return 1;\n}",
            buggyLine = 2,
            bugName = "'==' ưu tiên hơn '&', phải viết (n & 1) == 0",
            explanation = "Do '==' có độ ưu tiên cao hơn '&', biểu thức bị hiểu thành n & (1 == 0) tức n & 0 luôn sai."
        ),
        BugHuntQuestion(
            id = "bh_c_46",
            language = "c",
            level = 3,
            title = "Hiệu ứng phụ trong sizeof",
            code = "#include <stdio.h>\nint main() {\n    int x = 5;\n    int sz = sizeof(x++);\n    printf(\"%d %d\", sz, x);\n}",
            buggyLine = 4,
            bugName = "Biểu thức trong sizeof() không được thực thi",
            explanation = "sizeof được tính toán ở thời điểm biên dịch nên phép tăng x++ bên trong không bao giờ chạy."
        ),
        BugHuntQuestion(
            id = "bh_c_47",
            language = "c",
            level = 3,
            title = "Giải phóng mảng bộ nhớ Stack",
            code = "#include <stdlib.h>\nint main() {\n    int arr[3] = {1, 2, 3};\n    free(arr);\n    return 0;\n}",
            buggyLine = 4,
            bugName = "Gọi free() trên vùng nhớ tĩnh (Stack)",
            explanation = "Hàm free() chỉ giải phóng bộ nhớ cấp phát động từ Heap; truyền mảng cục bộ arr sẽ gây crash."
        ),
        BugHuntQuestion(
            id = "bh_c_48",
            language = "c",
            level = 3,
            title = "Kiểu char nhận EOF từ getchar",
            code = "#include <stdio.h>\nint main() {\n    char c;\n    while ((c = getchar()) != EOF) {}\n    return 0;\n}",
            buggyLine = 3,
            bugName = "char không chứa đủ EOF (-1), phải dùng int",
            explanation = "EOF mang giá trị nguyên âm -1; lưu vào char dễ gây so sánh sai hoặc loop vô tận trên hệ thống char không dấu."
        )
    )

    fun forLanguage(language: String): List<BugHuntQuestion> =
        ALL.filter { it.language.equals(language, ignoreCase = true) }
}
