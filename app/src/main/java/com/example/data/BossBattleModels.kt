package com.example.data

import com.example.R

// ============================================================================
// FILE: BossBattleModels.kt
// MÔ TẢ: Định nghĩa cấu trúc dữ liệu cho Minigame RPG "DIỆT TRÙM BUG MONSTER"
// CHUYÊN BIỆT: Phân tách độc lập 100% C và Python, độ khó tăng dần từ Lv.1 đến Lv.4
// ============================================================================

enum class BossBattleState {
    SELECTING_BOSS,  // Màn hình chọn Trùm
    INTRO,           // Hoạt cảnh Boss xuất hiện và khiêu khích
    PLAYER_TURN,     // Lượt người chơi: Giải câu đố hoặc kích hoạt Skill
    RESOLVING,       // Hoạt cảnh sát thương / tung chiêu / phản công
    VICTORY,         // Chiến thắng: Nhận Kim Cương, XP và Danh hiệu
    DEFEAT           // Thất bại: Bị Crash ứng dụng
}

/**
 * Dữ liệu của một Boss Bug Monster trong Game
 */
data class BossData(
    val id: String,
    val name: String,
    val title: String,
    val level: Int,
    val maxHp: Int,
    val imageRes: Int,
    val themeColorHex: Long,
    val description: String,
    val weakSpot: String,
    val specialAttackName: String,
    val baseDamage: Int,
    val rewardXp: Int,
    val rewardGems: Int,
    val introQuote: String,
    val hurtQuotes: List<String>,
    val attackQuotes: List<String>,
    val defeatQuote: String,
    val quizzes: List<BugQuiz>
)

/**
 * Một thử thách Debugging trong hiệp đấu với Boss
 */
data class BugQuiz(
    val id: String,
    val question: String,
    val codeSnippet: String,
    val language: String, // "Python" hoặc "C"
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

/**
 * Ngân hàng Boss & Câu đố Debugging tách bạch theo Python & C
 */
object BossBattleRepository {

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║ BOSS 1: SYNTAX GOBLIN (Level 1 - DỄ / CƠ BẢN)                        ║
    // ║ Chủ đề: Cú pháp cơ bản, dấu chấm phẩy, thụt lề, định dạng            ║
    // ╚══════════════════════════════════════════════════════════════════════╝
    val BOSS_SYNTAX_GOBLIN = BossData(
        id = "boss_syntax_goblin",
        name = "Syntax Goblin",
        title = "Yêu Tinh Cú Pháp Cẩu Thả",
        level = 1,
        maxHp = 120,
        imageRes = R.drawable.boss_syntax_goblin,
        themeColorHex = 0xFF00E676, // Neon Green
        description = "Chuyên gia ăn cắp dấu chấm phẩy (;), làm rơi ngoặc nhọn ({}) và xáo trộn thụt lề tab/space khiến code compile thất bại ngay từ dòng đầu tiên!",
        weakSpot = "Kiểm tra cú pháp nghiêm ngặt, dấu câu, thụt lề PEP8 và khai báo header chuẩn trong C.",
        specialAttackName = "Indentation Scratch (Cào Thụt Lề)",
        baseDamage = 20,
        rewardXp = 35,
        rewardGems = 20,
        introQuote = "Hehehe! Dấu hai chấm ':' trong Python và dấu ';' trong C của ngươi đâu rồi? Đừng hòng biên dịch được dòng nào!",
        hurtQuotes = listOf(
            "Ối! Ngươi thêm dấu chấm phẩy ';' khi nào vậy?!",
            "Aaa! Ai đã căn chỉnh lại thụt lề Indentation thế này?!",
            "Cú pháp của ta... đang bị chuẩn hóa sạch sẽ!"
        ),
        attackQuotes = listOf(
            "SyntaxError: unexpected EOF while parsing! Ăn đòn đi!",
            "IndentationError: unindent does not match any outer indentation level!",
            "error: expected ';' before '}' token! Quên chấm phẩy rồi kìa nhóc!"
        ),
        defeatQuote = "Không thể nào... Code của ngươi đã được format không còn một lỗi cú pháp...",
        quizzes = listOf(
            // ── PYTHON LEVEL 1 ──
            BugQuiz(
                id = "sg_py_1",
                question = "Đoạn code Python sau đây gặp lỗi cú pháp gì ở dòng khai báo hàm?",
                codeSnippet = "def calculate_sum(a, b)\n    return a + b\n\nprint(calculate_sum(5, 10))",
                language = "Python",
                options = listOf(
                    "Thiếu dấu hai chấm ':' ở cuối định nghĩa hàm",
                    "Hàm không thể trả về phép cộng a + b",
                    "Cần thêm từ khóa 'function' trước tên hàm",
                    "Lệnh print không hợp lệ"
                ),
                correctIndex = 0,
                explanation = "Trong Python, mọi định nghĩa hàm bắt buộc phải kết thúc bằng dấu hai chấm ':'. Sửa thành: 'def calculate_sum(a, b):'."
            ),
            BugQuiz(
                id = "sg_py_2",
                question = "Lỗi thụt lề (IndentationError) nào xảy ra trong khối lệnh Python sau?",
                codeSnippet = "score = 85\nif score >= 80:\nprint(\"Chúc mừng, bạn đã qua môn!\")",
                language = "Python",
                options = listOf(
                    "Biến score không được gán số nguyên",
                    "IndentationError: Thân khối if bắt buộc phải được thụt lề vào trong",
                    "Phải có dấu ngoặc tròn bao quanh điều kiện if",
                    "Phải có dấu chấm phẩy sau lệnh print"
                ),
                correctIndex = 1,
                explanation = "Python dùng khoảng thụt lề (Indentation) để phân định khối lệnh. Câu lệnh bên trong 'if' phải thụt vào ít nhất 4 dấu cách."
            ),
            BugQuiz(
                id = "sg_py_3",
                question = "Đoạn code Python sau đây gặp lỗi gì khi chạy?",
                codeSnippet = "greeting = \"Chào bạn'\nprint(greeting)",
                language = "Python",
                options = listOf(
                    "Thiếu từ khóa var",
                    "SyntaxError: Dấu mở chuỗi là nháy kép (\") nhưng đóng chuỗi lại là nháy đơn (')",
                    "Lệnh print không nhận biến greeting",
                    "Không có lỗi nào"
                ),
                correctIndex = 1,
                explanation = "Chuỗi trong Python phải được đóng mở bằng cùng một loại dấu nháy (cùng là nháy kép \"...\" hoặc cùng là nháy đơn '...')."
            ),
            BugQuiz(
                id = "sg_py_4",
                question = "Tên biến nào sau đây vi phạm quy tắc đặt tên trong Python?",
                codeSnippet = "1st_player = \"Alex\"\nprint(1st_player)",
                language = "Python",
                options = listOf(
                    "SyntaxError: Tên biến không được phép bắt đầu bằng chữ số (1st_player)",
                    "Dấu gạch dưới không được dùng trong tên biến",
                    "Không thể gán chuỗi cho biến",
                    "Tên biến quá ngắn"
                ),
                correctIndex = 0,
                explanation = "Trong Python và hầu hết các ngôn ngữ, tên định danh (identifier) không được bắt đầu bằng chữ số. Nên đổi thành: 'first_player' hoặc 'player_1st'."
            ),

            // ── C LEVEL 1 ──
            BugQuiz(
                id = "sg_c_1",
                question = "Đoạn code C sau bị lỗi biên dịch gì?",
                codeSnippet = "#include <stdio.h>\n\nint main() {\n    printf(\"Hello CodeLingo\")\n    return 0;\n}",
                language = "C",
                options = listOf(
                    "Hàm main không thể trả về số 0",
                    "Lệnh printf thiếu dấu chấm phẩy ';' ở cuối câu lệnh",
                    "Phải dùng std::cout thay vì printf",
                    "Chuỗi ký tự bắt buộc phải dùng nháy đơn ''"
                ),
                correctIndex = 1,
                explanation = "Trong C, mỗi câu lệnh bắt buộc phải kết thúc bằng dấu chấm phẩy ';'. Dòng lệnh printf thiếu ';' sẽ gây lỗi compile error."
            ),
            BugQuiz(
                id = "sg_c_2",
                question = "Biểu thức điều kiện sau đây gặp lỗi cú pháp/logic gì trong C?",
                codeSnippet = "int status = 1;\nif (status = 2) {\n    printf(\"Trạng thái hoạt động\\n\");\n}",
                language = "C",
                options = listOf(
                    "Dùng nhầm toán tử gán '=' thay vì so sánh bằng '=='",
                    "Điều kiện trong if không thể nhận số nguyên",
                    "Lệnh printf không hỗ trợ in chuỗi",
                    "Biến status không được bằng 1"
                ),
                correctIndex = 0,
                explanation = "Toán tử '=' là phép gán. Biểu thức 'status = 2' gán giá trị 2 cho status (khác 0 nên luôn true). Để so sánh bằng, phải dùng '=='."
            ),
            BugQuiz(
                id = "sg_c_3",
                question = "Đoạn code C sau thiếu điều gì để hàm printf hoạt động hợp lệ?",
                codeSnippet = "int main() {\n    printf(\"Tong: %d\\n\", 10 + 20);\n    return 0;\n}",
                language = "C",
                options = listOf(
                    "Thiếu thư viện tiêu chuẩn #include <stdio.h>",
                    "Hàm main bắt buộc phải có tham số",
                    "Không thể cộng trực tiếp 10 + 20 trong printf",
                    "Phải return 1 thay vì return 0"
                ),
                correctIndex = 0,
                explanation = "Hàm printf được khai báo trong <stdio.h>. Nếu không include thư viện này, compiler sẽ cảnh báo hoặc báo lỗi hàm chưa được khai báo."
            ),
            BugQuiz(
                id = "sg_c_4",
                question = "Đoạn code C sau bị lỗi ép kiểu / khai báo biến nào?",
                codeSnippet = "int age = \"Hai mươi\";\nprintf(\"%d\", age);",
                language = "C",
                options = listOf(
                    "error: initialization of 'int' from 'char *' makes integer from pointer without a cast",
                    "Biến age không thể in bằng %d",
                    "Hàm printf không thể in số nguyên",
                    "Không có lỗi nào"
                ),
                correctIndex = 0,
                explanation = "Kiểu 'int' chỉ nhận số nguyên, không thể gán trực tiếp một chuỗi ký tự (con trỏ char*). Để lưu chuỗi, cần khai báo 'char age[] = ...' hoặc 'const char* age'."
            )
        )
    )

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║ BOSS 2: NULL PHANTOM (Level 2 - TRUNG BÌNH)                          ║
    // ║ Chủ đề: Con trỏ NULL trong C & Lỗi NoneType/Index/Key trong Python   ║
    // ╚══════════════════════════════════════════════════════════════════════╝
    val BOSS_NULL_PHANTOM = BossData(
        id = "boss_null_phantom",
        name = "Null Phantom",
        title = "Hồn Ma Con Trỏ Rỗng",
        level = 2,
        maxHp = 180,
        imageRes = R.drawable.boss_null_phantom,
        themeColorHex = 0xFF2979FF, // Cyber Blue Neon
        description = "Bóng ma phát ra năng lượng hư vô tử thần. Hắn rình rập những con trỏ NULL chưa khởi tạo trong C và giá trị None trong Python để kích nổ cú sập 'Segmentation Fault' hoặc 'AttributeError'!",
        weakSpot = "Kiểm tra 'ptr != NULL' trước khi dereference trong C, dùng 'is not None' và hàm 'dict.get()' trong Python.",
        specialAttackName = "Null Dereference Wave (Sóng Hư Vô Con Trỏ)",
        baseDamage = 25,
        rewardXp = 65,
        rewardGems = 35,
        introQuote = "Ngươi dám chạm vào hư không? Một cú dereference rỗng hoặc NoneType là chương trình của ngươi sẽ sập ngay!",
        hurtQuotes = listOf(
            "Grrr! Sao ngươi lại kiểm tra if (ptr != NULL) trước khi dùng?!",
            "Hàm dict.get() của Python chết tiệt! Ngươi đã tránh được KeyError!",
            "Toán tử 'is not None' của ngươi đã ngăn chặn đòn của ta!"
        ),
        attackQuotes = listOf(
            "Segmentation fault (core dumped): Con trỏ NULL bị dereference đâm xuyên bộ nhớ!",
            "AttributeError: 'NoneType' object has no attribute 'x'!",
            "KeyError: Khóa không tồn tại trong từ điển! Tan biến đi!"
        ),
        defeatQuote = "Linh hồn ta bị phong ấn bởi khả năng kiểm tra NULL và NoneType tuyệt đối của ngươi...",
        quizzes = listOf(
            // ── PYTHON LEVEL 2 ──
            BugQuiz(
                id = "np_py_1",
                question = "Đoạn code Python sau sẽ phát sinh ngoại lệ nào?",
                codeSnippet = "def get_username():\n    return None\n\nuser = get_username()\nprint(user.upper())",
                language = "Python",
                options = listOf(
                    "In ra chuỗi 'NONE'",
                    "AttributeError: 'NoneType' object has no attribute 'upper'",
                    "TypeError: không thể in None",
                    "In ra chuỗi rỗng \"\""
                ),
                correctIndex = 1,
                explanation = "Biến 'user' mang giá trị None (thuộc NoneType). Gọi .upper() trên None sẽ quăng ngoại lệ AttributeError vì None không có phương thức này."
            ),
            BugQuiz(
                id = "np_py_2",
                question = "Trong Python, làm thế nào để lấy giá trị từ Dictionary mà không bị lỗi KeyError nếu khóa không tồn tại?",
                codeSnippet = "profile = {\"name\": \"Alex\", \"xp\": 250}\n# Cần lấy 'email' an toàn, nếu không có thì trả về 'Chưa có'",
                language = "Python",
                options = listOf(
                    "profile[\"email\"]",
                    "profile.get(\"email\", \"Chưa có\")",
                    "profile.find(\"email\")",
                    "profile.read(\"email\")"
                ),
                correctIndex = 1,
                explanation = "Hàm 'profile.get(key, default)' trả về giá trị mặc định nếu key không tồn tại, an toàn và không bao giờ quăng KeyError."
            ),
            BugQuiz(
                id = "np_py_3",
                question = "Đoạn code Python sau gặp hiện tượng nguy hiểm nào khi gọi hàm nhiều lần?",
                codeSnippet = "def add_item(item, items_list=[]):\n    items_list.append(item)\n    return items_list",
                language = "Python",
                options = listOf(
                    "Lỗi cú pháp định nghĩa hàm",
                    "Lỗi Mutable Default Argument: items_list dùng chung một danh sách qua các lần gọi",
                    "Danh sách luôn bị reset về rỗng ở mỗi lần gọi",
                    "Quăng ngoại lệ IndexError"
                ),
                correctIndex = 1,
                explanation = "Đối số mặc định '[]' chỉ được khởi tạo một lần khi hàm được load. Mọi lời gọi không truyền danh sách sẽ dùng chung đối tượng list này, gây sai lệch dữ liệu."
            ),
            BugQuiz(
                id = "np_py_4",
                question = "Khối lệnh Python sau quăng ngoại lệ gì khi chia cho số 0?",
                codeSnippet = "total = 100\ncount = 0\naverage = total / count",
                language = "Python",
                options = listOf(
                    "Trả về giá trị vô cùng Infinity",
                    "ZeroDivisionError: division by zero",
                    "Tự động làm tròn về 0",
                    "ValueError: số không hợp lệ"
                ),
                correctIndex = 1,
                explanation = "Trong Python, phép chia cho 0 không trả về Inf mà ném ra ngoại lệ ZeroDivisionError. Cần kiểm tra 'if count != 0:' trước khi chia."
            ),

            // ── C LEVEL 2 ──
            BugQuiz(
                id = "np_c_1",
                question = "Đoạn code C sau sẽ gây ra lỗi nghiêm trọng gì khi chạy?",
                codeSnippet = "int *ptr = NULL;\n*ptr = 100;\nprintf(\"%d\", *ptr);",
                language = "C",
                options = listOf(
                    "In ra số 0",
                    "In ra số 100",
                    "Segmentation Fault (Crash ứng dụng do cố ghi giá trị vào địa chỉ con trỏ NULL)",
                    "Biên dịch lỗi cú pháp"
                ),
                correctIndex = 2,
                explanation = "ptr đang trỏ tới NULL (địa chỉ 0x0). Phép gán '*ptr = 100' là lỗi Null Pointer Dereference, hệ điều hành sẽ lập tức ngắt tiến trình bằng lỗi Segmentation Fault."
            ),
            BugQuiz(
                id = "np_c_2",
                question = "Trong C, đoạn mã nhập dữ liệu sau mắc lỗi con trỏ/địa chỉ nào?",
                codeSnippet = "int age;\nscanf(\"%d\", age); // Nhập tuổi từ bàn phím",
                language = "C",
                options = listOf(
                    "scanf không hỗ trợ đọc số nguyên %d",
                    "Thiếu toán tử lấy địa chỉ '&age' khiến scanf ghi đè vào địa chỉ ngẫu nhiên gây crash",
                    "Biến age bắt buộc phải là float",
                    "Phải dùng hàm cin thay thế"
                ),
                correctIndex = 1,
                explanation = "scanf yêu cầu con trỏ địa chỉ để lưu dữ liệu. Truyền 'age' (giá trị rác) thay vì '&age' sẽ khiến scanf ghi dữ liệu vào vùng nhớ không hợp lệ."
            ),
            BugQuiz(
                id = "np_c_3",
                question = "Trong C, hành động an toàn nhất sau khi gọi malloc cấp phát bộ nhớ là gì?",
                codeSnippet = "int *arr = (int*)malloc(1000 * sizeof(int));\n// Cần làm gì tiếp theo?",
                language = "C",
                options = listOf(
                    "Dùng ngay lập tức không cần kiểm tra",
                    "Kiểm tra if (arr == NULL) để xử lý trường hợp hệ thống hết RAM",
                    "Gọi free(arr) ngay lập tức",
                    "Ép kiểu về char*"
                ),
                correctIndex = 1,
                explanation = "Khi bộ nhớ RAM cạn kiệt, malloc sẽ trả về NULL. Nếu không kiểm tra 'if (arr == NULL)', truy cập vào mảng sẽ gây lỗi dereference NULL và crash app."
            ),
            BugQuiz(
                id = "np_c_4",
                question = "Hiện tượng 'Wild Pointer' (Con trỏ hoang) trong C xảy ra khi nào?",
                codeSnippet = "int *p;\n*p = 50;",
                language = "C",
                options = listOf(
                    "Con trỏ chưa được khởi tạo mang giá trị rác ngẫu nhiên",
                    "Con trỏ được gán NULL",
                    "Con trỏ trỏ vào biến hằng số",
                    "Con trỏ có kiểu void*"
                ),
                correctIndex = 0,
                explanation = "Khai báo con trỏ cục bộ mà không khởi tạo (ví dụ 'int *p = NULL;') sẽ khiến nó mang địa chỉ rác ngẫu nhiên, ghi vào '*p' có thể phá hỏng bộ nhớ hệ thống."
            )
        )
    )

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║ BOSS 3: SEGFAULT TITAN (Level 3 - NÂNG CAO / KHÓ)                    ║
    // ║ Chủ đề: Bộ nhớ Heap/Stack trong C & Đệ quy sâu/Mutation trong Python ║
    // ╚══════════════════════════════════════════════════════════════════════╝
    val BOSS_SEGFAULT_TITAN = BossData(
        id = "boss_segfault_titan",
        name = "Segfault Titan",
        title = "Gã Khổng Lồ Rò Rỉ Bộ Nhớ",
        level = 3,
        maxHp = 260,
        imageRes = R.drawable.boss_segfault_titan,
        themeColorHex = 0xFFFF9100, // Cyber Neon Orange
        description = "Được tạo từ các phiến đá bán dẫn và rò rỉ RAM (Memory Leak). Hắn kích nổ Buffer Overflow, tràn ngăn xếp Stack và lỗi giải phóng con trỏ trái phép nghiền nát hệ thống!",
        weakSpot = "Kiểm tra giới hạn mảng trong C, giải phóng malloc đúng cách (free & gán NULL), cẩn trọng với đệ quy sâu và sửa list khi đang lặp trong Python.",
        specialAttackName = "Memory Leak Earthquake (Động Đất Tràn RAM)",
        baseDamage = 30,
        rewardXp = 100,
        rewardGems = 55,
        introQuote = "RẮC RẮC! Ta nuốt chửng từng Megabyte RAM của ngươi! Hãy chuẩn bị tinh thần đón nhận Buffer Overflow và RecursionError!",
        hurtQuotes = listOf(
            "Cái gì?! Ngươi vừa giải phóng con trỏ bằng free() và gán NULL sao?!",
            "Mảng của ta... sao ngươi lại kiểm tra bounds kích thước chặt chẽ thế?!",
            "Bộ nhớ rò rỉ của ta đang bị vá lại từng byte!"
        ),
        attackQuotes = listOf(
            "Buffer Overflow: Dữ liệu ghi đè nát bộ nhớ đệm kề bên!",
            "free(): double free or corruption (out)! Crash ngay lập tức!",
            "RecursionError: maximum recursion depth exceeded in comparison!"
        ),
        defeatQuote = "Bộ nhớ đã được dọn sạch hoàn toàn... Titan ta đành tan biến thành hư vô...",
        quizzes = listOf(
            // ── PYTHON LEVEL 3 ──
            BugQuiz(
                id = "st_py_1",
                question = "Hàm đệ quy Python sau gặp lỗi nghiêm trọng nào khi gọi calculate_factorial(5)?",
                codeSnippet = "def calculate_factorial(n):\n    return n * calculate_factorial(n - 1)",
                language = "Python",
                options = listOf(
                    "Thiếu điều kiện dừng cơ sở (Base case n <= 1) gây RecursionError: maximum recursion depth exceeded",
                    "Phép nhân không hợp lệ trong Python",
                    "Hàm không thể nhận tham số n",
                    "Số nguyên không thể tính giai thừa"
                ),
                correctIndex = 0,
                explanation = "Hàm không có điểm dừng cơ sở. Lời gọi đệ quy sẽ diễn ra vô hạn (5 -> 4 -> 3 -> ... -> -1000) làm đầy Call Stack và quăng lỗi RecursionError."
            ),
            BugQuiz(
                id = "st_py_2",
                question = "Đoạn code Python sau gặp lỗi logic gì khi vừa lặp vừa xóa phần tử khỏi list?",
                codeSnippet = "numbers = [1, 2, 3, 4, 5]\nfor num in numbers:\n    if num % 2 != 0:\n        numbers.remove(num)\nprint(numbers)",
                language = "Python",
                options = listOf(
                    "Xóa sạch toàn bộ mảng thành công",
                    "Sửa đổi danh sách (mutate) trong lúc đang lặp làm nhảy cóc chỉ số index, kết quả in ra không chính xác",
                    "SyntaxError: remove không thể dùng trong vòng lặp",
                    "Quăng ngoại lệ ZeroDivisionError"
                ),
                correctIndex = 1,
                explanation = "Xóa phần tử khỏi list đang lặp khiến các phần tử phía sau bị dịch chuyển sang trái, trong khi con trỏ lặp vẫn tăng, làm bỏ sót phần tử kế tiếp."
            ),
            BugQuiz(
                id = "st_py_3",
                question = "Đoạn code Python sau đây in ra kết quả gì do vấn đề sao chép nông (Shallow Copy)?",
                codeSnippet = "matrix = [[1, 2], [3, 4]]\nclone = matrix.copy()\nclone[0][0] = 99\nprint(matrix[0][0])",
                language = "Python",
                options = listOf(
                    "In ra 1 (matrix gốc không bị ảnh hưởng)",
                    "In ra 99 (copy() chỉ là shallow copy, các list con bên trong vẫn dùng chung tham chiếu)",
                    "Quăng ngoại lệ IndexError",
                    "In ra [99, 2]"
                ),
                correctIndex = 1,
                explanation = "Hàm copy() tạo shallow copy: nó tạo list mới ở tầng ngoài, nhưng các list con bên trong vẫn trỏ cùng địa chỉ bộ nhớ. Muốn độc lập, phải dùng copy.deepcopy(matrix)."
            ),
            BugQuiz(
                id = "st_py_4",
                question = "Truy cập mảng Python sau đây sẽ quăng ngoại lệ gì?",
                codeSnippet = "items = [\"Python\", \"C\", \"Rust\"]\nprint(items[3])",
                language = "Python",
                options = listOf(
                    "In ra None",
                    "IndexError: list index out of range",
                    "In ra chuỗi rỗng",
                    "Tự động mở rộng danh sách"
                ),
                correctIndex = 1,
                explanation = "Danh sách có 3 phần tử chỉ có chỉ số hợp lệ từ 0 đến 2 (items[0], items[1], items[2]). Truy cập items[3] vượt quá phạm vi và quăng ngoại lệ IndexError."
            ),

            // ── C LEVEL 3 ──
            BugQuiz(
                id = "st_c_1",
                question = "Trong C, đoạn mã sau mắc lỗi gì về bộ nhớ và chuỗi?",
                codeSnippet = "#include <string.h>\n\nchar buffer[5];\nstrcpy(buffer, \"CodeLingo\");",
                language = "C",
                options = listOf(
                    "Lỗi cú pháp khai báo mảng",
                    "Buffer Overflow: Chuỗi dài 9 ký tự (kèm ký tự '\\0') ghi đè vào mảng chỉ có 5 bytes",
                    "Hàm strcpy không hỗ trợ sao chép chữ cái",
                    "Thiếu thư viện stdlib.h"
                ),
                correctIndex = 1,
                explanation = "buffer chỉ có 5 bytes, nhưng 'CodeLingo' cần ít nhất 10 bytes (9 ký tự + ký tự kết thúc '\\0'). strcpy sẽ ghi đè vào các ô nhớ kế tiếp gây lỗi Buffer Overflow."
            ),
            BugQuiz(
                id = "st_c_2",
                question = "Đoạn code C sau đây gặp lỗi nguy hiểm nào liên quan đến con trỏ sau khi free?",
                codeSnippet = "int *arr = (int*)malloc(sizeof(int) * 10);\nfree(arr);\narr[0] = 50;\nprintf(\"%d\", arr[0]);",
                language = "C",
                options = listOf(
                    "Lỗi rò rỉ bộ nhớ (Memory Leak)",
                    "Lỗi Use-After-Free / Dangling Pointer (Truy cập con trỏ vào vùng nhớ đã bị giải phóng)",
                    "Lỗi ép kiểu malloc",
                    "Không thể in số nguyên"
                ),
                correctIndex = 1,
                explanation = "Sau khi free(arr), vùng nhớ đã được trả lại cho OS. Việc tiếp tục truy cập arr[0] là lỗi Use-After-Free cực kỳ nguy hiểm, có thể dẫn đến crash hoặc lỗ hổng bảo mật."
            ),
            BugQuiz(
                id = "st_c_3",
                question = "Trong C, đoạn mã sau có trả về con trỏ hợp lệ hay không?",
                codeSnippet = "int* get_secret_number() {\n    int num = 99;\n    return &num;\n}",
                language = "C",
                options = listOf(
                    "Hợp lệ, luôn trả về số 99",
                    "Không hợp lệ: Trả về địa chỉ của biến cục bộ trên Stack (bị hủy ngay khi hàm kết thúc)",
                    "Hàm không thể trả về con trỏ",
                    "Biến num phải khai báo bằng const"
                ),
                correctIndex = 1,
                explanation = "Biến 'num' là biến cục bộ nằm trên Stack và sẽ bị thu hồi ngay khi hàm kết thúc. Con trỏ trả về trỏ vào vùng nhớ không xác định (Dangling Pointer)."
            ),
            BugQuiz(
                id = "st_c_4",
                question = "Hậu quả của việc gọi free() hai lần liên tiếp trên cùng một con trỏ trong C là gì?",
                codeSnippet = "int *p = (int*)malloc(sizeof(int));\nfree(p);\nfree(p);",
                language = "C",
                options = listOf(
                    "Không có vấn đề gì",
                    "Lỗi Double Free: Làm hỏng bảng quản lý Heap và làm crash chương trình lập tức",
                    "Tự động cấp phát lại bộ nhớ",
                    "Chương trình chạy nhanh hơn"
                ),
                correctIndex = 1,
                explanation = "Giải phóng 2 lần cùng một vùng nhớ mà không gán 'p = NULL' sẽ gây lỗi 'double free or corruption', làm hỏng cấu trúc bộ nhớ Heap và gây crash ứng dụng."
            )
        )
    )

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║ BOSS 4: INFINITE LOOP OVERLORD (Level 4 - CỰC KHÓ / TRÙM CUỐI)       ║
    // ║ Chủ đề: Vòng lặp vô hạn, tràn số unsigned, sai số float & logic sâu  ║
    // ╚══════════════════════════════════════════════════════════════════════╝
    val BOSS_INFINITE_LOOP = BossData(
        id = "boss_infinite_loop",
        name = "Infinite Loop Overlord",
        title = "Đại Ma Vương Vòng Lặp Vô Hạn",
        level = 4,
        maxHp = 350,
        imageRes = R.drawable.boss_infinite_loop,
        themeColorHex = 0xFFFF0055, // Cyber Crimson Red
        description = "Trùm cuối tối thượng cai quản lãnh địa Vô Tận. Hắn tạo ra các bẫy vòng lặp vô cực tinh vi bằng kiểu số unsigned trong C, bẫy so sánh số thực float và đệ quy ẩn chiếm dụng 100% CPU!",
        weakSpot = "Kiểm tra kiểu dữ liệu unsigned trong C (luôn >= 0), tránh so sánh float với '==', cập nhật biến đếm bước nhảy chính xác.",
        specialAttackName = "100% CPU Meltdown (Thiêu Đốt Vi Xử Lý)",
        baseDamage = 35,
        rewardXp = 200,
        rewardGems = 100,
        introQuote = "WHILE (TRUE) TRIỆU HỒI! Thời gian và vi xử lý của ngươi sẽ bị đóng băng vĩnh viễn trong vòng lặp vô cực của ta!",
        hurtQuotes = listOf(
            "Cái gì?! Ngươi đã phát hiện ra kiểu unsigned int không bao giờ âm sao?!",
            "Sai số float 0.1 của ta... ngươi đã dùng ngưỡng epsilon để né tránh?!",
            "Ánh sáng của Kill -9 đang giải phóng tài nguyên CPU của ta!"
        ),
        attackQuotes = listOf(
            "CPU 100% USAGE! Thiết bị của ngươi đang bốc khói!",
            "Vòng lặp unsigned int i >= 0 chạy mãi mãi không có hồi kết!",
            "while (x != 1.0f): Sai số nhị phân giam cầm ngươi đến thiên thu!"
        ),
        defeatQuote = "Vòng lặp vĩnh hằng của ta... đã bị ngắt bởi lệnh RETURN và BREAK dứt khoát của một Master Coder đích thực...",
        quizzes = listOf(
            // ── PYTHON LEVEL 4 ──
            BugQuiz(
                id = "il_py_1",
                question = "Vòng lặp while Python sau gặp lỗi logic gì khiến chương trình bị treo?",
                codeSnippet = "num = 1\nwhile num < 10:\n    if num % 2 == 0:\n        num += 1\n    print(\"Num:\", num)",
                language = "Python",
                options = listOf(
                    "In ra các số từ 1 đến 9",
                    "Vòng lặp vô hạn vì ban đầu num = 1 (lẻ), khối if sai nên num không bao giờ được tăng giá trị",
                    "In ra số 1 rồi dừng",
                    "Lỗi cú pháp toán tử %"
                ),
                correctIndex = 1,
                explanation = "Khi num = 1 (số lẻ), biểu thức 'num % 2 == 0' là false nên lệnh 'num += 1' bị bỏ qua. Giá trị num mãi mãi là 1 (< 10), in ra 'Num: 1' vô hạn làm treo chương trình."
            ),
            BugQuiz(
                id = "il_py_2",
                question = "Đoạn mã Python sau gặp vấn đề gì với vòng lặp while pop phần tử?",
                codeSnippet = "items = [1, 2, 3]\nwhile items:\n    items = items.pop()\nprint(\"Hoàn tất\")",
                language = "Python",
                options = listOf(
                    "In ra Hoàn tất",
                    "TypeError: Lần lặp đầu items.pop() trả về số 3, gán lại items = 3; lần lặp sau 'while 3:' sẽ lỗi hoặc lặp vô tận",
                    "Xóa sạch mảng an toàn",
                    "Lỗi cú pháp hàm pop"
                ),
                correctIndex = 1,
                explanation = "Hàm 'items.pop()' trả về phần tử bị lấy ra (số nguyên 3), gán đè lại vào 'items = 3'. Ở lần lặp sau, 'while 3:' là true nhưng số 3 không có hàm pop() $\rightarrow$ crash TypeError hoặc lặp vô hạn."
            ),
            BugQuiz(
                id = "il_py_3",
                question = "Đoạn code Python sau có dừng lại được không?",
                codeSnippet = "step = 0\nwhile step != 10:\n    step += 3\nprint(\"Đã tới đích\")",
                language = "Python",
                options = listOf(
                    "Dừng lại khi step đạt 10",
                    "Vòng lặp vô hạn vì step tăng theo dãy (0, 3, 6, 9, 12, 15...) nhảy cóc qua số 10",
                    "Dừng lại ở step = 9",
                    "Lỗi cú pháp toán tử +="
                ),
                correctIndex = 1,
                explanation = "Biến step tăng mỗi lần 3 đơn vị (0 -> 3 -> 6 -> 9 -> 12...). Biểu thức so sánh 'step != 10' không bao giờ bắt trúng số 10, nên lặp vô hạn. Cần sửa thành 'while step < 10:'."
            ),
            BugQuiz(
                id = "il_py_4",
                question = "Đoạn code Python sau dùng vòng lặp for và range() có dừng lại không?",
                codeSnippet = "x = 0\nfor i in range(10):\n    x += 1\n    i = 0 # Cố ý reset biến i về 0",
                language = "Python",
                options = listOf(
                    "Vòng lặp chạy vô hạn vì i bị reset về 0 liên tục",
                    "Vòng lặp vẫn kết thúc bình thường sau 10 lần vì for-in trong Python lấy giá trị kế tiếp từ iterator của range()",
                    "Lỗi cú pháp không thể gán biến i trong for",
                    "Vòng lặp dừng sau 1 lần"
                ),
                correctIndex = 1,
                explanation = "Trong Python, vòng lặp 'for i in range(10)' lấy phần tử tiếp theo từ iterator range(10) ở mỗi lượt, việc gán 'i = 0' trong thân vòng lặp không ảnh hưởng tới iterator. Vòng lặp vẫn chạy đủ 10 lần."
            ),

            // ── C LEVEL 4 ──
            BugQuiz(
                id = "il_c_1",
                question = "Vòng lặp C sau đây chạy bao nhiêu lần?",
                codeSnippet = "unsigned int i;\nfor (i = 5; i >= 0; i--) {\n    printf(\"%u \", i);\n}",
                language = "C",
                options = listOf(
                    "6 lần (từ 5 về 0)",
                    "5 lần (từ 5 về 1)",
                    "Vô hạn lần vì unsigned int không bao giờ âm (khi i = 0, i-- sẽ tràn số thành 4,294,967,295 >= 0)",
                    "0 lần"
                ),
                correctIndex = 2,
                explanation = "'unsigned int' luôn >= 0. Khi i về 0, phép trừ 'i--' gây tràn số (underflow) biến i thành 4,294,967,295, khiến điều kiện i >= 0 luôn luôn đúng -> Vòng lặp vô tận!"
            ),
            BugQuiz(
                id = "il_c_2",
                question = "Đoạn code C sau sẽ gặp vấn đề gì nghiêm trọng?",
                codeSnippet = "float x = 0.0f;\nwhile (x != 1.0f) {\n    x += 0.1f;\n}",
                language = "C",
                options = listOf(
                    "Dừng lại chính xác sau 10 bước lặp",
                    "Vòng lặp vô hạn vì số 0.1 không thể biểu diễn chính xác ở dạng nhị phân float, x không bao giờ bằng đúng 1.0f",
                    "Lỗi cú pháp float",
                    "Tự động làm tròn sau 5 bước"
                ),
                correctIndex = 1,
                explanation = "Trong máy tính, 0.1 ở hệ nhị phân là số vô hạn tuần hoàn. Khi cộng dồn 10 lần, sai số dấu phẩy động khiến x = 0.999999... hoặc 1.000001..., không bao giờ bằng đúng 1.0f -> Loop vô hạn."
            ),
            BugQuiz(
                id = "il_c_3",
                question = "Vòng lặp for lồng nhau trong C sau đây mắc lỗi nghiêm trọng nào?",
                codeSnippet = "int i, j;\nfor (i = 0; i < 5; i++) {\n    for (i = 0; i < 3; i++) {\n        printf(\"*\");\n    }\n}",
                language = "C",
                options = listOf(
                    "In ra 15 dấu * rồi dừng",
                    "Vòng lặp trong dùng nhầm biến 'i' thay vì 'j', liên tục reset biến đếm của vòng ngoài khiến vòng ngoài chạy vô tận",
                    "Lỗi biên dịch biến i khai báo 2 lần",
                    "In ra 3 dấu *"
                ),
                correctIndex = 1,
                explanation = "Vòng lặp trong ghi đè và đặt lại giá trị biến 'i' (0 đến 2). Khi vòng ngoài tăng i lên, nó lại bị vòng trong reset về 0, khiến điều kiện 'i < 5' không bao giờ sai -> Vòng lặp vô tận."
            ),
            BugQuiz(
                id = "il_c_4",
                question = "Đoạn code C sau có in ra chữ 'Done' hay không?",
                codeSnippet = "int count = 0;\nwhile (count < 5);\n{\n    count++;\n}\nprintf(\"Done\");",
                language = "C",
                options = listOf(
                    "In ra Done sau 5 bước lặp",
                    "Vòng lặp vô hạn ngay tại dòng while vì có dấu chấm phẩy ';' ở cuối (vòng lặp thân rỗng, count không tăng)",
                    "Lỗi cú pháp dấu ngoặc nhọn",
                    "In ra Done ngay lập tức"
                ),
                correctIndex = 1,
                explanation = "Dấu chấm phẩy ';' ngay sau 'while (count < 5);' biến vòng lặp thành thân rỗng. count mãi mãi bằng 0 (< 5), chương trình bị treo đơ ngay tại dòng while mà không bao giờ thực hiện khối lệnh bên dưới."
            )
        )
    )

    val ALL_BOSSES = listOf(
        BOSS_SYNTAX_GOBLIN,
        BOSS_NULL_PHANTOM,
        BOSS_SEGFAULT_TITAN,
        BOSS_INFINITE_LOOP
    )

    fun getBossById(id: String): BossData {
        return ALL_BOSSES.find { it.id == id } ?: BOSS_SYNTAX_GOBLIN
    }
}
