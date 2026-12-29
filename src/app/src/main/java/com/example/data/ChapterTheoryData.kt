package com.example.data

/**
 * [TheorySection] - Đại diện cho một phần kiến thức trong cẩm nang của chương.
 * Bao gồm tiêu đề mục, giải thích lý thuyết, code ví dụ thực tế, kết quả output và mẹo nhớ.
 */
data class TheorySection(
    val title: String,
    val content: String,
    val codeExample: String? = null,
    val output: String? = null,
    val tip: String? = null
)

/**
 * [ChapterTheory] - Cẩm nang tài liệu lý thuyết trọn gói của một chương.
 */
data class ChapterTheory(
    val chapterId: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val subtitle: String,
    val language: String,
    val summary: String,
    val sections: List<TheorySection>,
    val commonMistakes: List<String> = emptyList()
)

object ChapterTheoryData {

    private val pythonTheories = listOf(
        // ── PYTHON CHƯƠNG 1 ──
        ChapterTheory(
            chapterId = "py_ch1",
            chapterNumber = 1,
            chapterTitle = "Biến số & Nhập xuất",
            subtitle = "Khai phá cú pháp & Variables",
            language = "Python",
            summary = "Khởi đầu hành trình lập trình Python với cú pháp in dữ liệu, cơ chế gán biến linh hoạt (Dynamic Typing) và kỹ thuật chuyển đổi kiểu dữ liệu (Type Casting).",
            sections = listOf(
                TheorySection(
                    title = "1. Cú pháp in dữ liệu với hàm print()",
                    content = "Hàm `print()` là công cụ cơ bản nhất dùng để xuất dữ liệu ra màn hình console. Bạn có thể in chuỗi chữ đặt trong nháy kép `\"\"` hoặc nháy đơn `''`, in số học hoặc in nhiều giá trị ngăn cách nhau bởi dấu phẩy.",
                    codeExample = "# In chuỗi đơn giản\nprint(\"Xin chào CodeLingo!\")\n\n# In nhiều giá trị kèm tham số sep và end\nprint(\"Python\", 3, sep=\" - \", end=\"!\n\")",
                    output = "Xin chào CodeLingo!\nPython - 3!",
                    tip = "Dấu phẩy `,` trong print() mặc định sẽ tự động thêm một khoảng trắng giữa các đối số."
                ),
                TheorySection(
                    title = "2. Khai báo biến & Kiểu dữ liệu cơ bản",
                    content = "Python là ngôn ngữ kiểu động (Dynamically Typed). Bạn không cần chỉ định trước kiểu dữ liệu như int hay float; trình thông dịch sẽ tự suy luận kiểu khi bạn gán giá trị bằng dấu `=`. Các kiểu thông dụng gồm:\n• int: Số nguyên (ví dụ: 10, -5)\n• float: Số thực dấu phẩy động (ví dụ: 3.14, 0.5)\n• str: Chuỗi văn bản (ví dụ: \"CodeLingo\")\n• bool: Giá trị logic (True hoặc False)",
                    codeExample = "level = 1           # int\nxp = 150.5          # float\nhero_name = \"Alex\"  # str\nis_online = True    # bool\n\nprint(type(level))  # Kiểm tra kiểu của biến",
                    output = "<class 'int'>",
                    tip = "Tên biến trong Python phân biệt chữ hoa chữ thường (`score` khác `Score`). Không bắt đầu bằng chữ số."
                ),
                TheorySection(
                    title = "3. Nhập dữ liệu input() & Ép kiểu Type Casting",
                    content = "Hàm `input()` nhận dữ liệu người dùng gõ từ bàn phím. **Lưu ý tối quan trọng**: `input()` luôn trả về kiểu chuỗi ký tự (`str`). Muốn tính toán số học, bắt buộc phải ép kiểu sang số nguyên `int()` hoặc số thực `float()`.",
                    codeExample = "raw_score = \"100\"\n# Ép kiểu từ str sang int để cộng điểm thưởng\nscore = int(raw_score)\nprint(\"Điểm tổng:\", score + 50)",
                    output = "Điểm tổng: 150",
                    tip = "Nếu cố ép chuỗi không phải chữ số như int(\"hello\") thì Python sẽ báo lỗi ValueError ngay lập tức!"
                )
            ),
            commonMistakes = listOf(
                "Cộng trực tiếp chuỗi với số: 'Điểm: ' + 10 gây ra TypeError. Cần viết: 'Điểm: ' + str(10) hoặc dùng F-string: f'Điểm: {10}'.",
                "Quên đóng ngoặc đơn tròn `()` cho hàm print() (cách viết print 'text' chỉ có ở Python 2 cũ, Python 3 bắt buộc có ngoặc).",
                "Viết sai chữ hoa/thường của giá trị Boolean: trong Python phải viết hoa chữ cái đầu là `True` và `False` (không phải true/false)."
            )
        ),

        // ── PYTHON CHƯƠNG 2 ──
        ChapterTheory(
            chapterId = "py_ch2",
            chapterNumber = 2,
            chapterTitle = "Điều khiển luồng",
            subtitle = "Sức mạnh rẽ nhánh If-Else",
            language = "Python",
            summary = "Làm chủ logic ra quyết định của chương trình với cấu trúc điều kiện if, elif, else và các toán tử so sánh, logic.",
            sections = listOf(
                TheorySection(
                    title = "1. Cấu trúc rẽ nhánh if - elif - else",
                    content = "Dùng để thực thi các khối mã lệnh khác nhau dựa trên điều kiện đúng (True) hoặc sai (False). Thứ tự kiểm tra từ trên xuống dưới; khi một điều kiện thỏa mãn, các nhánh còn lại sẽ bị bỏ qua.",
                    codeExample = "score = 85\n\nif score >= 90:\n    print(\"Hạng S: Huyền thoại\")\nelif score >= 80:\n    print(\"Hạng A: Cao thủ\")\nelse:\n    print(\"Hạng B: Tân thủ\")",
                    output = "Hạng A: Cao thủ",
                    tip = "Luôn có dấu hai chấm `:` ở cuối mỗi mệnh đề if, elif và else."
                ),
                TheorySection(
                    title = "2. Quy tắc Thụt lề (Indentation)",
                    content = "Khác với C hay Java dùng ngoặc nhọn `{}`, Python dùng khoảng thụt lề (thường là 4 dấu cách Space) để xác định khối mã thuộc về câu lệnh nào.",
                    codeExample = "hp = 0\nif hp <= 0:\n    print(\"Game Over!\")      # Thuộc khối if\n    print(\"Hồi sinh tại trạm\") # Thuộc khối if\nprint(\"Tiếp tục chạy\")         # Nằm ngoài khối if",
                    output = "Game Over!\nHồi sinh tại trạm\nTiếp tục chạy",
                    tip = "Tránh trộn lẫn phím Tab và phím Space để không bị lỗi cú pháp IndentationError."
                ),
                TheorySection(
                    title = "3. Toán tử so sánh & Toán tử logic",
                    content = "• Toán tử so sánh: `==` (bằng), `!=` (khác), `>`, `<`, `>=`, `<=`\n• Toán tử logic: `and` (đồng thời đúng), `or` (ít nhất một đúng), `not` (phủ định nghịch đảo).",
                    codeExample = "age = 20\nhas_ticket = True\n\nif age >= 18 and has_ticket:\n    print(\"Đủ điều kiện vào rạp!\")",
                    output = "Đủ điều kiện vào rạp!",
                    tip = "Toán tử so sánh bằng là hai dấu bằng `==`. Dấu một bằng `=` là phép gán biến."
                )
            ),
            commonMistakes = listOf(
                "Nhầm lẫn giữa phép gán `=` và phép so sánh bằng `==` trong biểu thức điều kiện.",
                "Quên dấu hai chấm `:` ở cuối dòng chứa if/elif/else.",
                "Thụt lề không đều giữa các dòng trong cùng một khối lệnh."
            )
        ),

        // ── PYTHON CHƯƠNG 3 ──
        ChapterTheory(
            chapterId = "py_ch3",
            chapterNumber = 3,
            chapterTitle = "Vòng lặp siêu tốc",
            subtitle = "Lặp tuần tự & Điều kiện dừng",
            language = "Python",
            summary = "Tự động hóa các tác vụ lặp đi lặp lại với vòng lặp for, hàm sinh chuỗi số range() và vòng lặp while kèm lệnh break/continue.",
            sections = listOf(
                TheorySection(
                    title = "1. Vòng lặp for & hàm range()",
                    content = "Vòng lặp `for` trong Python duyệt qua từng phần tử của một tập hợp hoặc chuỗi số sinh bởi `range(start, stop, step)`. Lưu ý: tham số `stop` là biên mở, không bao gồm chính nó.",
                    codeExample = "# Duyệt từ 1 đến 5 (bước nhảy mặc định = 1)\nfor i in range(1, 6):\n    print(i, end=\" \")",
                    output = "1 2 3 4 5 ",
                    tip = "range(5) tương đương range(0, 5) -> sinh các số từ 0 đến 4."
                ),
                TheorySection(
                    title = "2. Vòng lặp while kiểm tra điều kiện",
                    content = "Vòng lặp `while` lặp lại khối lệnh liên tục chừng nào biểu thức điều kiện vẫn mang giá trị `True`.",
                    codeExample = "mana = 3\nwhile mana > 0:\n    print(f\"Bắn cầu lửa! (Mana còn {mana})\")\n    mana -= 1\nprint(\"Hết mana!\")",
                    output = "Bắn cầu lửa! (Mana còn 3)\nBắn cầu lửa! (Mana còn 2)\nBắn cầu lửa! (Mana còn 1)\nHết mana!",
                    tip = "Luôn đảm bảo biến điều kiện được cập nhật trong thân vòng lặp để tránh lặp vô tận (Infinite Loop)."
                ),
                TheorySection(
                    title = "3. Lệnh can thiệp: break & continue",
                    content = "• `break`: Ngắt và thoát ngay lập tức khỏi vòng lặp gần nhất.\n• `continue`: Bỏ qua các câu lệnh còn lại của lượt hiện tại, nhảy ngay sang lượt lặp kế tiếp.",
                    codeExample = "for num in range(1, 6):\n    if num == 3:\n        continue # Bỏ qua số 3\n    if num == 5:\n        break    # Dừng hẳn khi gặp 5\n    print(num, end=\" \")",
                    output = "1 2 4 ",
                    tip = "Dùng break khi tìm thấy kết quả sớm để tiết kiệm tài nguyên xử lý."
                )
            ),
            commonMistakes = listOf(
                "Quên tăng/giảm biến đếm trong vòng lặp while, làm treo ứng dụng do vòng lặp vô tận.",
                "Nhầm lẫn điểm kết thúc của range: range(1, 10) chỉ chạy đến 9, không đến 10."
            )
        ),

        // ── PYTHON CHƯƠNG 4 ──
        ChapterTheory(
            chapterId = "py_ch4",
            chapterNumber = 4,
            chapterTitle = "Hàm và Đóng gói logic",
            subtitle = "Tái sử dụng mã nguồn tối ưu",
            language = "Python",
            summary = "Tổ chức mã nguồn chuyên nghiệp bằng cách chia nhỏ logic thành các hàm (Functions), quản lý tham số, giá trị trả về và mô-đun hóa.",
            sections = listOf(
                TheorySection(
                    title = "1. Định nghĩa hàm với def & lệnh return",
                    content = "Hàm là một khối lệnh có tên, thực hiện một nhiệm vụ cụ thể và có thể gọi lại nhiều lần. Dùng từ khóa `def` để khai báo hàm và `return` để trả kết quả về cho nơi gọi.",
                    codeExample = "def tinh_sat_thuong(tan_cong, giap):\n    sat_thuong = tan_cong - giap\n    return max(sat_thuong, 1) # Tối thiểu 1 sát thương\n\nkq = tinh_sat_thuong(50, 20)\nprint(\"Máu mất:\", kq)",
                    output = "Máu mất: 30",
                    tip = "Nếu hàm không có lệnh return, Python sẽ ngầm trả về giá trị None."
                ),
                TheorySection(
                    title = "2. Tham số mặc định (Default Parameters)",
                    content = "Python cho phép gán giá trị mặc định cho tham số. Nếu khi gọi hàm không truyền giá trị, tham số sẽ tự lấy giá trị mặc định này.",
                    codeExample = "def chao_mung(ten, vai_tro=\"Chiến binh\"):\n    return f\"Chào {ten} ({vai_tro})!\"\n\nprint(chao_mung(\"Alex\"))\nprint(chao_mung(\"Bob\", \"Pháp sư\"))",
                    output = "Chào Alex (Chiến binh)!\nChào Bob (Pháp sư)!",
                    tip = "Các tham số có giá trị mặc định bắt buộc phải nằm ở sau cùng trong danh sách tham số."
                ),
                TheorySection(
                    title = "3. Thư viện tích hợp (Built-in Modules)",
                    content = "Dùng từ khóa `import` để mang các tính năng mạnh mẽ từ các thư viện có sẵn vào chương trình như `math`, `random`, `datetime`.",
                    codeExample = "import math\n\ncan_bac_hai = math.sqrt(25)\nprint(\"Căn bậc 2 của 25:\", can_bac_hai)",
                    output = "Căn bậc 2 của 25: 5.0",
                    tip = "Có thể import một hàm cụ thể: `from math import sqrt` để gọi trực tiếp `sqrt(25)`."
                )
            ),
            commonMistakes = listOf(
                "Đặt tham số mặc định trước tham số bắt buộc: def fn(a=1, b) sẽ bị SyntaxError.",
                "Cố gắng truy cập biến cục bộ (Local variable) từ bên ngoài phạm vi thân hàm."
            )
        ),

        // ── PYTHON CHƯƠNG 5 ──
        ChapterTheory(
            chapterId = "py_ch5",
            chapterNumber = 5,
            chapterTitle = "Cấu trúc dữ liệu",
            subtitle = "Danh sách (List) & Từ điển (Dict)",
            language = "Python",
            summary = "Nắm vững 2 cấu trúc dữ liệu cốt lõi nhất của Python: List (danh sách có thứ tự, thay đổi được) và Dictionary (tập hợp cặp Khóa - Giá trị tra cứu siêu tốc O(1)).",
            sections = listOf(
                TheorySection(
                    title = "1. Danh sách (List) & Các thao tác thông dụng",
                    content = "List đặt trong ngoặc vuông `[]`. Các phần tử được đánh chỉ số từ 0 (hoặc số âm đếm ngược từ cuối: -1 là phần tử cuối cùng).\n• `.append(x)`: Thêm vào cuối\n• `.pop()`: Xóa và lấy phần tử cuối\n• `len(list)`: Đếm số lượng phần tử",
                    codeExample = "items = [\"Kiếm sét\", \"Khiên bạc\"]\nitems.append(\"Bình máu\")\nprint(\"Món đầu tiên:\", items[0])\nprint(\"Món cuối cùng:\", items[-1])",
                    output = "Món đầu tiên: Kiếm sét\nMón cuối cùng: Bình máu",
                    tip = "Kỹ thuật Slicing: `items[0:2]` cắt lấy 2 phần tử đầu; `items[::-1]` đảo ngược danh sách."
                ),
                TheorySection(
                    title = "2. Từ điển (Dictionary) - Key : Value",
                    content = "Dictionary đặt trong ngoặc nhọn `{}` chứa các cặp Khóa: Giá trị. Cho phép tra cứu giá trị cực nhanh thông qua tên Khóa.",
                    codeExample = "hero = {\n    \"name\": \"LingoBot\",\n    \"hp\": 100,\n    \"mana\": 50\n}\n# Truy cập và cập nhật\nprint(hero[\"name\"])\nhero[\"hp\"] = 80 # Giảm máu\nhero[\"level\"] = 2 # Thêm thuộc tính mới",
                    output = "LingoBot",
                    tip = "Dùng `hero.get('xp', 0)` an toàn hơn `hero['xp']` vì không văng lỗi KeyError nếu khóa chưa tồn tại."
                )
            ),
            commonMistakes = listOf(
                "Truy cập index vượt quá độ dài danh sách gây IndexError: list index out of range.",
                "Tra cứu khóa không tồn tại trong Dict bằng `dict[key]` gây KeyError."
            )
        ),

        // ── PYTHON CHƯƠNG 6 ──
        ChapterTheory(
            chapterId = "py_ch6",
            chapterNumber = 6,
            chapterTitle = "Bắt lỗi & Xử lý Ngoại lệ",
            subtitle = "Lá chắn an toàn Try - Except",
            language = "Python",
            summary = "Xây dựng ứng dụng chống sập (crash-proof) bằng cách đón đầu và xử lý các tình huống lỗi runtime với khối lệnh try, except, else, finally.",
            sections = listOf(
                TheorySection(
                    title = "1. Cấu trúc Try - Except cơ bản",
                    content = "Đặt đoạn mã có nguy cơ phát sinh lỗi vào trong khối `try`. Nếu có lỗi xảy ra, Python lập tức nhảy sang khối `except` tương ứng thay vì làm crash chương trình.",
                    codeExample = "try:\n    ket_qua = 10 / 0\nexcept ZeroDivisionError:\n    print(\"Lỗi toán học: Không thể chia cho số 0!\")",
                    output = "Lỗi toán học: Không thể chia cho số 0!",
                    tip = "Nên chỉ định rõ loại ngoại lệ (như ValueError, ZeroDivisionError) thay vì dùng khối except chung chung."
                ),
                TheorySection(
                    title = "2. Khối Else, Finally & Lệnh Raise",
                    content = "• `else`: Chạy khi khối `try` KHÔNG phát sinh bất kỳ lỗi nào.\n• `finally`: Luôn luôn chạy dù có lỗi hay không (rất thích hợp đóng kết nối file, socket).\n• `raise`: Chủ động ném ra một ngoại lệ khi dữ liệu không hợp lệ.",
                    codeExample = "def set_tuoi(age):\n    if age < 0:\n        raise ValueError(\"Tuổi không thể là số âm!\")\n    return age\n\ntry:\n    print(set_tuoi(-5))\nexcept ValueError as e:\n    print(\"Bắt được ngoại lệ:\", e)",
                    output = "Bắt được ngoại lệ: Tuổi không thể là số âm!",
                    tip = "Khối finally đảm bảo việc giải phóng tài nguyên luôn được diễn ra an toàn."
                )
            ),
            commonMistakes = listOf(
                "Dùng `except:` trống không chỉ rõ loại lỗi, làm che giấu các lỗi nghiêm trọng như KeyboardInterrupt hay SystemExit.",
                "Để lỗi trôi tự do mà không log lại thông báo lỗi `as e` để phục vụ gỡ lỗi (debug)."
            )
        ),

        // ── PYTHON CHƯƠNG 7 ──
        ChapterTheory(
            chapterId = "py_ch7",
            chapterNumber = 7,
            chapterTitle = "Hướng đối tượng OOP & Đọc ghi File",
            subtitle = "Lập trình hiện đại & Quản lý dữ liệu",
            language = "Python",
            summary = "Mô hình hóa thế giới thực bằng Lớp (Class), Đối tượng (Object), hàm khởi tạo __init__, và thao tác tệp tin an toàn với Context Manager with open().",
            sections = listOf(
                TheorySection(
                    title = "1. Lập trình Hướng đối tượng (Class & Object)",
                    content = "Class là bản thiết kế (blueprint), còn Object là thực thể cụ thể sinh ra từ class đó. Phương thức `__init__` là hàm khởi tạo, tham số đầu tiên `self` đại diện cho chính đối tượng đó.",
                    codeExample = "class Player:\n    def __init__(self, name, role):\n        self.name = name\n        self.role = role\n    \n    def introduce(self):\n        return f\"{self.name} - Hệ {self.role}\"\n\np1 = Player(\"Nguyen\", \"Sát thủ\")\nprint(p1.introduce())",
                    output = "Nguyen - Hệ Sát thủ",
                    tip = "Không cần từ khóa new như Java/C++. Khởi tạo object chỉ cần gọi: obj = ClassName()."
                ),
                TheorySection(
                    title = "2. Đọc & Ghi File với with open()",
                    content = "Cú pháp `with open(...) as f` (Context Manager) là chuẩn mực tốt nhất để làm việc với file vì nó tự động đóng file an toàn ngay cả khi có ngoại lệ xảy ra.",
                    codeExample = "# Ghi dữ liệu ra file\nwith open(\"savegame.txt\", \"w\", encoding=\"utf-8\") as f:\n    f.write(\"Level: 99\nScore: 5000\")\n\n# Đọc dữ liệu từ file\nwith open(\"savegame.txt\", \"r\", encoding=\"utf-8\") as f:\n    noi_dung = f.read()\nprint(noi_dung)",
                    output = "Level: 99\nScore: 5000",
                    tip = "Chế độ 'w' sẽ ghi đè xóa sạch nội dung cũ; muốn ghi nối tiếp vào cuối file hãy dùng chế độ 'a' (append)."
                )
            ),
            commonMistakes = listOf(
                "Quên tham số `self` trong định nghĩa các phương thức của class.",
                "Mở file bằng `open()` thủ công mà quên gọi `f.close()`, gây rò rỉ tài nguyên hệ thống."
            )
        )
    )

    private val cTheories = listOf(
        // ── C CHƯƠNG 1 ──
        ChapterTheory(
            chapterId = "c_ch1",
            chapterNumber = 1,
            chapterTitle = "Cú pháp & Khai báo C",
            subtitle = "Nhập môn biên dịch cơ bản",
            language = "C",
            summary = "Khám phá cấu trúc của một chương trình C tiêu chuẩn, hàm entry main(), thư viện nhập xuất stdio.h và các định dạng format specifier trong printf.",
            sections = listOf(
                TheorySection(
                    title = "1. Cấu trúc chương trình C tiêu chuẩn",
                    content = "Một chương trình C luôn bắt đầu thực thi từ hàm `main()`. Để sử dụng các hàm in ấn dữ liệu như `printf()`, ta phải nạp thư viện tiêu chuẩn `#include <stdio.h>`.",
                    codeExample = "#include <stdio.h>\n\nint main() {\n    printf(\"Xin chào ngôn ngữ C!\\n\");\n    return 0; // Báo hiệu chương trình kết thúc thành công\n}",
                    output = "Xin chào ngôn ngữ C!",
                    tip = "Mỗi câu lệnh đơn trong C bắt buộc phải kết thúc bằng dấu chấm phẩy `;`."
                ),
                TheorySection(
                    title = "2. Hàm printf() & Định dạng Specifiers",
                    content = "Trong hàm `printf()`, các ký tự định dạng đóng vai trò vị trí giữ chỗ cho giá trị của biến:\n• `%d` hoặc `%i`: Số nguyên có dấu (int)\n• `%f`: Số thực (float, double)\n• `%c`: Ký tự đơn (char)\n• `%s`: Chuỗi ký tự (string)",
                    codeExample = "int level = 5;\nfloat win_rate = 92.5f;\nchar rank = 'S';\n\nprintf(\"Level: %d | Rank: %c | Win: %.1f%%\\n\", level, rank, win_rate);",
                    output = "Level: 5 | Rank: S | Win: 92.5%",
                    tip = "Dùng `%.2f` để khống chế chỉ in 2 chữ số sau dấu thập phân của số thực."
                )
            ),
            commonMistakes = listOf(
                "Quên dấu chấm phẩy `;` ở cuối dòng lệnh – lỗi phổ biến nhất của người mới học C.",
                "Dùng sai định dạng specifier (ví dụ: dùng %d cho số thực float làm hiển thị giá trị rác trong bộ nhớ)."
            )
        ),

        // ── C CHƯƠNG 2 ──
        ChapterTheory(
            chapterId = "c_ch2",
            chapterNumber = 2,
            chapterTitle = "Điều khiển luồng trong C",
            subtitle = "Rẽ nhánh If-Else & Vòng lặp",
            language = "C",
            summary = "Làm chủ các cấu trúc điều khiển luồng lệnh trong C: if-else, switch-case và 3 dạng vòng lặp kinh điển for, while, do-while.",
            sections = listOf(
                TheorySection(
                    title = "1. Rẽ nhánh if-else & switch-case",
                    content = "Cấu trúc `if-else` dùng ngoặc nhọn `{}` để bao bọc khối lệnh. Khi cần so sánh một giá trị số nguyên với nhiều hằng số, cấu trúc `switch-case` mang lại tốc độ thực thi rất cao.",
                    codeExample = "int choice = 2;\nswitch(choice) {\n    case 1: printf(\"Chế độ Dễ\\n\"); break;\n    case 2: printf(\"Chế độ Khó\\n\"); break;\n    default: printf(\"Không hợp lệ\\n\");\n}",
                    output = "Chế độ Khó",
                    tip = "Đừng bao giờ quên từ khóa `break;` ở cuối mỗi case trong switch, nếu không chương trình sẽ bị trôi lệnh (fall-through)."
                ),
                TheorySection(
                    title = "2. Vòng lặp: for, while, do-while",
                    content = "• `for (khởi_tạo; điều_kiện; bước_nhảy)`: Dùng khi biết trước số lần lặp.\n• `while (điều_kiện)`: Kiểm tra điều kiện trước khi chạy.\n• `do { ... } while (điều_kiện);`: Luôn chạy khối lệnh ít nhất 1 lần trước khi kiểm tra điều kiện.",
                    codeExample = "for (int i = 1; i <= 3; i++) {\n    printf(\"%d \", i);\n}",
                    output = "1 2 3 ",
                    tip = "Dấu chấm phẩy bắt buộc phải có ở cuối vòng lặp do-while: `do { ... } while (cond);`."
                )
            ),
            commonMistakes = listOf(
                "Viết `if (x = 5)` (toán tử gán) thay vì `if (x == 5)` (so sánh bằng). Trong C điều này vẫn biên dịch được nhưng logic sai hoàn toàn!",
                "Đặt dấu chấm phẩy ngay sau biểu thức vòng lặp: `for (int i=0; i<5; i++);` làm thân vòng lặp bị rỗng."
            )
        ),

        // ── C CHƯƠNG 3 ──
        ChapterTheory(
            chapterId = "c_ch3",
            chapterNumber = 3,
            chapterTitle = "Hàm & Cơ chế truyền tham số",
            subtitle = "Tách module & Con trỏ hàm",
            language = "C",
            summary = "Xây dựng các module hàm độc lập, phân biệt sự khác nhau sống còn giữa Truyền tham trị (Pass by Value) và Truyền tham chiếu qua con trỏ (Pass by Reference).",
            sections = listOf(
                TheorySection(
                    title = "1. Khai báo & Định nghĩa hàm trong C",
                    content = "Trong C, kiểu trả về của hàm được đặt trước tên hàm. Nếu hàm không trả về giá trị gì, sử dụng kiểu `void`. Khai báo nguyên mẫu hàm (Prototype) giúp gọi hàm trước khi định nghĩa phần thân.",
                    codeExample = "int tinh_tong(int a, int b) {\n    return a + b;\n}\n\nint main() {\n    printf(\"Tổng: %d\\n\", tinh_tong(15, 25));\n    return 0;\n}",
                    output = "Tổng: 40",
                    tip = "Hàm main() trả về 0 quy ước là chương trình kết thúc êm đẹp không lỗi."
                ),
                TheorySection(
                    title = "2. Truyền tham trị vs Truyền con trỏ",
                    content = "Mặc định C truyền tham số theo cơ chế Truyền tham trị (tạo một bản sao mới). Muốn hàm thay đổi trực tiếp giá trị của biến gốc bên ngoài, ta bắt buộc phải truyền địa chỉ biến (con trỏ).",
                    codeExample = "void tang_mau(int *hp) {\n    *hp += 50; // Thay đổi trực tiếp tại ô nhớ gốc\n}\n\nint main() {\n    int player_hp = 100;\n    tang_mau(&player_hp); // Truyền địa chỉ qua toán tử &\n    printf(\"Máu mới: %d\\n\", player_hp);\n    return 0;\n}",
                    output = "Máu mới: 150",
                    tip = "Toán tử `&` dùng lấy địa chỉ ô nhớ; toán tử `*` dùng để truy xuất/giải tham chiếu giá trị tại địa chỉ đó."
                )
            ),
            commonMistakes = listOf(
                "Truyền trực tiếp biến thường vào hàm swap(a, b) mà không dùng con trỏ, dẫn đến giá trị không hề được hoán đổi.",
                "Quên khai báo nguyên mẫu hàm (Function Prototype) khi định nghĩa hàm ở bên dưới hàm main()."
            )
        ),

        // ── C CHƯƠNG 4 ──
        ChapterTheory(
            chapterId = "c_ch4",
            chapterNumber = 4,
            chapterTitle = "Mảng & Chuỗi ký tự",
            subtitle = "Xử lý tập hợp ô nhớ liên tiếp",
            language = "C",
            summary = "Nắm vững mảng 1 chiều, mảng 2 chiều và cơ chế xử lý chuỗi ký tự kết thúc bằng null character '\\0' với thư viện string.h.",
            sections = listOf(
                TheorySection(
                    title = "1. Mảng 1 chiều (Array) trong C",
                    content = "Mảng là tập hợp các phần tử cùng kiểu dữ liệu nằm ở các ô nhớ liên tiếp nhau. Chỉ số mảng bắt đầu từ 0 đến N-1.",
                    codeExample = "int scores[3] = {10, 20, 30};\nscores[1] = 25; // Cập nhật phần tử thứ hai\nfor (int i = 0; i < 3; i++) {\n    printf(\"%d \", scores[i]);\n}",
                    output = "10 25 30 ",
                    tip = "Tên mảng trong C (ví dụ: `scores`) thực chất đóng vai trò là một con trỏ hằng trỏ đến phần tử đầu tiên `&scores[0]`."
                ),
                TheorySection(
                    title = "2. Chuỗi ký tự (String) & Thư viện string.h",
                    content = "Trong C không có kiểu dữ liệu `string` nguyên thủy. Chuỗi thực chất là một mảng các ký tự `char[]` kết thúc bằng ký tự đặc biệt null `\\0`.",
                    codeExample = "#include <stdio.h>\n#include <string.h>\n\nchar name[20] = \"CodeLingo\";\nprintf(\"Độ dài chuỗi: %zu\\n\", strlen(name));",
                    output = "Độ dài chuỗi: 9",
                    tip = "Khi khai báo kích thước mảng cho chuỗi N ký tự, luôn phải cộng thêm 1 ô để chứa ký tự kết thúc '\\0'."
                )
            ),
            commonMistakes = listOf(
                "Truy cập vượt quá chỉ số mảng (Out of bounds) gây lỗi phá hỏng bộ nhớ lân cận (Memory Corruption).",
                "Dùng toán tử so sánh `s1 == s2` để so sánh nội dung hai chuỗi (đây là so sánh 2 địa chỉ ô nhớ). Cần dùng `strcmp(s1, s2) == 0`."
            )
        ),

        // ── C CHƯƠNG 5 ──
        ChapterTheory(
            chapterId = "c_ch5",
            chapterNumber = 5,
            chapterTitle = "Con trỏ & Quản lý bộ nhớ",
            subtitle = "Sức mạnh thao tác phần cứng",
            language = "C",
            summary = "Chinh phục khái niệm con trỏ Pointer - chìa khóa tạo nên sức mạnh vô song của C, cùng các hàm cấp phát bộ nhớ động malloc(), free().",
            sections = listOf(
                TheorySection(
                    title = "1. Bản chất của Con trỏ (Pointer)",
                    content = "Biến con trỏ là một biến đặc biệt dùng để lưu trữ địa chỉ của một ô nhớ khác trong RAM. Dấu `*` dùng để khai báo con trỏ hoặc giải tham chiếu lấy giá trị.",
                    codeExample = "int val = 99;\nint *ptr = &val; // ptr giữ địa chỉ của val\n\nprintf(\"Giá trị val: %d\\n\", *ptr);\n*ptr = 100; // Thay đổi val thông qua con trỏ\nprintf(\"Giá trị mới của val: %d\\n\", val);",
                    output = "Giá trị val: 99\nGiá trị mới của val: 100",
                    tip = "Luôn khởi tạo con trỏ bằng `NULL` nếu chưa trỏ tới vùng nhớ cụ thể nào để tránh con trỏ rác (Wild Pointer)."
                ),
                TheorySection(
                    title = "2. Cấp phát động: malloc() & free()",
                    content = "Hàm `malloc(size)` trong thư viện `<stdlib.h>` xin hệ điều hành cấp phát một vùng nhớ trên Heap. Sau khi sử dụng xong, bắt buộc phải giải phóng bằng `free()`.",
                    codeExample = "#include <stdlib.h>\n\nint *arr = (int*)malloc(3 * sizeof(int));\narr[0] = 7; arr[1] = 8; arr[2] = 9;\n\n// Giải phóng bộ nhớ và gán NULL\nfree(arr);\narr = NULL;",
                    output = "// Đã cấp phát và giải phóng an toàn",
                    tip = "Quên gọi free() sẽ dẫn đến rò rỉ bộ nhớ (Memory Leak), làm cạn kiệt RAM của thiết bị."
                )
            ),
            commonMistakes = listOf(
                "Dereference con trỏ NULL hoặc con trỏ chưa khởi tạo gây lỗi Crash tức thì (Segmentation Fault).",
                "Dùng lại vùng nhớ đã giải phóng (Dangling Pointer / Use-after-free)."
            )
        ),

        // ── C CHƯƠNG 6 ──
        ChapterTheory(
            chapterId = "c_ch6",
            chapterNumber = 6,
            chapterTitle = "Cấu trúc Struct & Bản ghi",
            subtitle = "Tạo kiểu dữ liệu phức hợp",
            language = "C",
            summary = "Gom nhóm các dữ liệu thuộc nhiều kiểu khác nhau vào một cấu trúc thống nhất với struct, toán tử dấu chấm (.) và toán tử mũi tên (->).",
            sections = listOf(
                TheorySection(
                    title = "1. Định nghĩa Struct & Toán tử dấu chấm (.)",
                    content = "`struct` cho phép tự định nghĩa kiểu dữ liệu mới gom nhiều thuộc tính. Truy cập vào các thuộc tính thông qua toán tử dấu chấm `.`. Thường dùng kèm `typedef` để viết code ngắn gọn.",
                    codeExample = "typedef struct {\n    int id;\n    char name[30];\n    float gpa;\n} Student;\n\nStudent s1 = {101, \"Minh\", 3.8f};\nprintf(\"SV: %s (GPA: %.1f)\\n\", s1.name, s1.gpa);",
                    output = "SV: Minh (GPA: 3.8)",
                    tip = "typedef struct giúp bạn khai báo `Student s1;` thay vì phải viết `struct Student s1;`."
                ),
                TheorySection(
                    title = "2. Con trỏ Struct & Toán tử mũi tên (->)",
                    content = "Khi làm việc với con trỏ trỏ đến một struct, ta sử dụng toán tử mũi tên `->` để truy xuất thuộc tính thay vì viết `(*ptr).field`.",
                    codeExample = "Student s = {102, \"Lan\", 3.9f};\nStudent *p = &s;\n\n// Dùng toán tử mũi tên ->\nprintf(\"Tên qua con trỏ: %s\\n\", p->name);",
                    output = "Tên qua con trỏ: Lan",
                    tip = "`p->name` hoàn toàn tương đương với cú pháp `(*p).name`."
                )
            ),
            commonMistakes = listOf(
                "Quên dấu chấm phẩy `;` ở cuối định nghĩa struct: `struct MyStruct { ... };`.",
                "Dùng nhầm toán tử `.` thay vì `->` khi biến đang thao tác là một con trỏ struct."
            )
        )
    )

    /**
     * Lấy cẩm nang lý thuyết của một chương theo ID.
     */
    fun getTheory(chapterId: String): ChapterTheory? {
        val cleanId = chapterId.lowercase().trim()
        val found = (pythonTheories + cTheories).firstOrNull { it.chapterId.lowercase() == cleanId }
        if (found != null) return found

        // Tìm kiếm tương đối nếu ID có tiền tố/hậu tố khác
        if (cleanId.contains("py") || cleanId.contains("python")) {
            val num = cleanId.filter { it.isDigit() }.toIntOrNull() ?: 1
            return pythonTheories.firstOrNull { it.chapterNumber == num } ?: pythonTheories.firstOrNull()
        } else {
            val num = cleanId.filter { it.isDigit() }.toIntOrNull() ?: 1
            return cTheories.firstOrNull { it.chapterNumber == num } ?: cTheories.firstOrNull()
        }
    }

    /**
     * Lấy toàn bộ danh sách cẩm nang lý thuyết theo ngôn ngữ.
     */
    fun getTheoriesByLanguage(language: String): List<ChapterTheory> {
        return if (language.lowercase().trim() == "c") cTheories else pythonTheories
    }
}
