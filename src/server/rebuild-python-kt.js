const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

const targetKtPath = path.resolve(__dirname, '../app/src/main/java/com/example/data/PythonLessonData.kt');

// Lấy trực tiếp từ git show bằng UTF-8
console.log('Lấy PythonLessonData.kt gốc từ Git HEAD...');
let headContent = execSync('git show HEAD:app/src/main/java/com/example/data/PythonLessonData.kt', {
    cwd: path.resolve(__dirname, '..'),
    encoding: 'utf8',
    maxBuffer: 10 * 1024 * 1024
});

headContent = headContent.replace(/\r\n/g, '\n');

// Tìm vị trí đóng của Chương 5
const cutIndex = headContent.lastIndexOf('        )\n    )\n}');
if (cutIndex === -1) {
    console.error('Không tìm thấy điểm cắt!');
    process.exit(1);
}

const chapters1to5Kt = headContent.substring(0, cutIndex) + '        ),\n';

const chapters6and7Kt = `        Chapter(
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
                            codeSnippet = "try:\\n    x = 10 / 0\\nexcept:\\n    print(\\"Co loi xay ra!\\")",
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
                            codeSnippet = "try:\\n    val = int(\\"CodeLingo\\")\\n    print(\\"Thanh cong\\")\\nexcept ValueError:\\n    print(\\"Sai dinh dang!\\")",
                            options = listOf("Thanh cong", "Sai dinh dang!", "CodeLingo", "Báo lỗi crash"),
                            correctAnswerIdx = 1,
                            explanation = "Chuỗi 'CodeLingo' không thể ép sang số nguyên, nên phát sinh ngoại lệ ValueError, điều hướng luồng chương trình vào nhánh except."
                        ),
                        Question(
                            id = "py_q6_1_4",
                            questionText = "Làm thế nào để lấy thông điệp chi tiết của lỗi vào một biến trong khối except?",
                            codeSnippet = "try:\\n    x = 1 / 0\\nexcept ZeroDivisionError as e:\\n    print(e)",
                            options = listOf("as", "in", "to", "with"),
                            correctAnswerIdx = 0,
                            explanation = "Cú pháp except ExceptionType as e: cho phép lưu đối tượng lỗi vào biến e để đọc thông điệp lỗi chi tiết."
                        ),
                        Question(
                            id = "py_q6_1_5",
                            questionText = "Một khối try có thể đi kèm với nhiều khối except khác nhau để bắt từng loại lỗi cụ thể không?",
                            codeSnippet = "try:\\n    # code ...\\nexcept ValueError:\\n    # ...\\nexcept IndexError:\\n    # ...",
                            options = listOf("Có, có thể định nghĩa nhiều khối except liên tiếp cho từng loại lỗi", "Không thể, chỉ được 1 except duy nhất", "Tối đa chỉ được 2 except", "Báo lỗi cú pháp"),
                            correctAnswerIdx = 0,
                            explanation = "Python cho phép đặt nhiều khối except liên tiếp để bắt riêng biệt từng loại ngoại lệ cụ thể, giúp xử lý lỗi chính xác theo ngữ cảnh."
                        ),
                        Question(
                            id = "py_q6_1_6",
                            questionText = "Nếu gặp lỗi IndexError: list index out of range, nguyên nhân thường là do đâu?",
                            codeSnippet = "colors = [\\"red\\", \\"green\\"]\\nprint(colors[5])",
                            options = listOf("Truy cập vào chỉ số (index) vượt quá kích thước của danh sách", "Tên biến danh sách không tồn tại", "Gán giá trị sai kiểu vào mảng", "Danh sách có quá nhiều phần tử"),
                            correctAnswerIdx = 0,
                            explanation = "Danh sách colors chỉ có 2 phần tử (index 0 và 1). Việc gọi colors[5] vượt khỏi độ dài mảng nên gây ra lỗi IndexError."
                        ),
                        Question(
                            id = "py_q6_1_7",
                            questionText = "Lớp ngoại lệ gốc chung của hầu hết các lỗi tiêu chuẩn trong Python là gì?",
                            codeSnippet = "try:\\n    # do something\\nexcept ...:\\n    print(\\"Lỗi chung\\")",
                            options = listOf("Exception", "BaseError", "Runtime", "AllErrors"),
                            correctAnswerIdx = 0,
                            explanation = "Lớp Exception là lớp cha của hầu hết các ngoại lệ thông thường trong ứng dụng Python."
                        ),
                        Question(
                            id = "py_q6_1_8",
                            questionText = "Khối except trần không có tên lỗi except: có nhược điểm gì mà các chuyên gia khuyên nên hạn chế?",
                            codeSnippet = "try:\\n    do_work()\\nexcept:\\n    pass",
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
                            codeSnippet = "try:\\n    # ...\\nfinally:\\n    print(\\"Don dep tai nguyen\\")",
                            options = listOf("Luôn luôn được thực thi dù try có bị lỗi hay không", "Chỉ chạy khi có lỗi xảy ra", "Chỉ chạy khi không có lỗi nào", "Chỉ chạy khi hàm return"),
                            correctAnswerIdx = 0,
                            explanation = "Khối finally đảm bảo chạy 100% trong mọi tình huống, cực kỳ thích hợp để giải phóng tài nguyên, đóng file hoặc đóng kết nối mạng."
                        ),
                        Question(
                            id = "py_q6_2_2",
                            questionText = "Khối lệnh else đặt sau các khối except sẽ được thực thi khi nào?",
                            codeSnippet = "try:\\n    x = 10 / 2\\nexcept ZeroDivisionError:\\n    print(\\"Loi chia 0\\")\\nelse:\\n    print(\\"Thanh cong\\")",
                            options = listOf("Chỉ chạy khi khối try hoàn thành suôn sẻ và KHÔNG có lỗi nào", "Luôn luôn chạy", "Chỉ chạy khi có lỗi xảy ra", "Không hợp lệ trong Python"),
                            correctAnswerIdx = 0,
                            explanation = "Khối else chỉ được kích hoạt khi phần thân trong khối try thực thi hoàn tất mà không phát sinh bất kỳ ngoại lệ nào."
                        ),
                        Question(
                            id = "py_q6_2_3",
                            questionText = "Từ khóa nào trong Python được dùng để chủ động phát sinh (ném) một ngoại lệ?",
                            codeSnippet = "if age < 0:\\n    ... ValueError(\\"Tuoi khong hop le\\")",
                            options = listOf("throw", "raise", "error", "catch"),
                            correctAnswerIdx = 1,
                            explanation = "Trong Python, từ khóa raise được dùng để ném ngoại lệ (tương tự như throw trong Java/C++)."
                        ),
                        Question(
                            id = "py_q6_2_4",
                            questionText = "Đoạn code sau in ra những dòng nào?",
                            codeSnippet = "try:\\n    print(\\"A\\")\\n    x = 1 / 0\\nexcept:\\n    print(\\"B\\")\\nfinally:\\n    print(\\"C\\")",
                            options = listOf("A, B, C", "A, C", "B, C", "A, B"),
                            correctAnswerIdx = 0,
                            explanation = "1. In 'A' -> 2. Gặp lỗi chia 0 nhảy vào except in 'B' -> 3. Cuối cùng finally luôn luôn chạy in 'C'. Kết quả là A, B, C."
                        ),
                        Question(
                            id = "py_q6_2_5",
                            questionText = "Làm thế nào để tạo một lớp ngoại lệ tự định nghĩa (Custom Exception) trong Python?",
                            codeSnippet = "class TaiKhoanBiKhoaError(...):\\n    pass",
                            options = listOf("Tạo class kế thừa từ Exception", "Tạo biến kiểu Error", "Khai báo hàm với từ khóa raise", "Dùng thẻ @exception"),
                            correctAnswerIdx = 0,
                            explanation = "Để tạo ngoại lệ riêng, ta định nghĩa một class kế thừa từ lớp cha Exception: class TaiKhoanBiKhoaError(Exception): pass."
                        ),
                        Question(
                            id = "py_q6_2_6",
                            questionText = "Câu lệnh assert trong Python thường dùng để làm gì?",
                            codeSnippet = "assert x > 0, \\"x phai lon hon 0\\"",
                            options = listOf("Kiểm tra một điều kiện logic giả định, nếu False sẽ tự ném AssertionError", "Khai báo kiểu dữ liệu cho biến", "Tăng hiệu năng của vòng lặp", "Bắt buộc người dùng nhập từ bàn phím"),
                            correctAnswerIdx = 0,
                            explanation = "Cú pháp assert <điều_kiện>, <thông_điệp> giúp debug và kiểm tra tính đúng đắn của dữ liệu giả định trong quá trình phát triển mã nguồn."
                        ),
                        Question(
                            id = "py_q6_2_7",
                            questionText = "Đoạn code sau in ra gì khi gọi kiem_tra_diem(11)?",
                            codeSnippet = "def kiem_tra_diem(d):\\n    if d > 10:\\n        raise ValueError(\\"Diem qua cao\\")\\ntry:\\n    kiem_tra_diem(11)\\nexcept ValueError as e:\\n    print(e)",
                            options = listOf("Diem qua cao", "11", "None", "Báo lỗi crash"),
                            correctAnswerIdx = 0,
                            explanation = "Hàm chủ động raise ValueError('Diem qua cao') khi d > 10, khối except bắt được và in ra thông điệp 'Diem qua cao'."
                        ),
                        Question(
                            id = "py_q6_2_8",
                            questionText = "Nếu khối try có lệnh return, khối finally có được thực thi trước khi hàm thực sự trả về không?",
                            codeSnippet = "def test():\\n    try:\\n        return 1\\n    finally:\\n        print(\\"Done\\")",
                            options = listOf("Có, khối finally vẫn được bảo đảm thực thi trước khi hàm kết thúc", "Không, return sẽ bỏ qua khối finally", "Báo lỗi cú pháp", "Hàm trả về None thay vì giá trị return"),
                            correctAnswerIdx = 0,
                            explanation = "Ngay cả khi gặp lệnh return trong try, Python vẫn luôn luôn thực thi khối finally xong xuôi rồi mới hoàn tất trả giá trị ra ngoài."
                        ),
                        Question(
                            id = "py_q6_2_9",
                            questionText = "GÕ PHÍM: Gõ lệnh chủ động ném lỗi ValueError với thông điệp Loi (có nháy kép và ngoặc tròn).",
                            codeSnippet = "...",
                            options = listOf("raise ValueError(\\"Loi\\")"),
                            correctAnswerIdx = -1,
                            explanation = "Cú pháp là raise ValueError(\\"Loi\\") để chủ động phát sinh ngoại lệ."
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
                            codeSnippet = "... NguoiDung:\\n    pass",
                            options = listOf("struct", "class", "object", "interface"),
                            correctAnswerIdx = 1,
                            explanation = "Từ khóa class dùng để khai báo một khuôn mẫu lớp đối tượng trong Python."
                        ),
                        Question(
                            id = "py_q7_1_2",
                            questionText = "Phương thức đặc biệt nào đóng vai trò là hàm khởi tạo (Constructor) của một Class trong Python?",
                            codeSnippet = "class Dog:\\n    def ...(self, name):\\n        self.name = name",
                            options = listOf("__construct__", "__init__", "__start__", "__create__"),
                            correctAnswerIdx = 1,
                            explanation = "Phương thức def __init__(self, ...): được tự động gọi khi một thực thể (instance) mới của class được khởi tạo."
                        ),
                        Question(
                            id = "py_q7_1_3",
                            questionText = "Tham số đầu tiên self trong các phương thức của Class đại diện cho cái gì?",
                            codeSnippet = "def sua(self):\\n    print(self.name)",
                            options = listOf("Đại diện cho chính đối tượng (instance) đang gọi phương thức", "Đại diện cho class cha", "Là một biến toàn cục (global)", "Là tham số tĩnh bắt buộc không đổi"),
                            correctAnswerIdx = 0,
                            explanation = "self tham chiếu đến chính đối tượng hiện tại, cho phép truy cập và sửa đổi các thuộc tính của đối tượng đó."
                        ),
                        Question(
                            id = "py_q7_1_4",
                            questionText = "Làm thế nào để tạo ra một đối tượng (object) từ class Car?",
                            codeSnippet = "class Car:\\n    pass",
                            options = listOf("my_car = Car()", "my_car = new Car()", "Car my_car = Car.create()", "my_car = class(Car)"),
                            correctAnswerIdx = 0,
                            explanation = "Trong Python không cần từ khóa new. Để tạo object, chỉ cần gọi tên class kèm cặp ngoặc tròn như một hàm: my_car = Car()."
                        ),
                        Question(
                            id = "py_q7_1_5",
                            questionText = "Đoạn code sau in ra giá trị gì?",
                            codeSnippet = "class Robot:\\n    def __init__(self, name):\\n        self.name = name\\nr = Robot(\\"LingoBot\\")\\nprint(r.name)",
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
                            codeSnippet = "class Student(Person):\\n    def __init__(self, name, id):\\n        super().__init__(name)\\n        self.id = id",
                            options = listOf("Gọi phương thức hoặc hàm khởi tạo của lớp cha", "Xóa lớp cha khỏi bộ nhớ", "Đóng băng các biến trong lớp", "Chuyển đổi thành lớp trừu tượng"),
                            correctAnswerIdx = 0,
                            explanation = "super() trả về một đối tượng đại diện cho lớp cha, giúp tái sử dụng mã nguồn khởi tạo của lớp cha."
                        ),
                        Question(
                            id = "py_q7_1_8",
                            questionText = "Phương thức đặc biệt __str__(self) được dùng để làm gì?",
                            codeSnippet = "class Book:\\n    def __str__(self):\\n        return \\"Lap trinh Python\\"",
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
                            codeSnippet = "... open(\\"data.txt\\", \\"r\\") as f:\\n    content = f.read()",
                            options = listOf("with", "try", "using", "for"),
                            correctAnswerIdx = 0,
                            explanation = "Cú pháp with open(...) as f: (Context Manager) tự động đóng file an toàn ngay cả khi có ngoại lệ xảy ra trong quá trình đọc/ghi."
                        ),
                        Question(
                            id = "py_q7_2_2",
                            questionText = "Chế độ (mode) 'w' khi mở file có đặc điểm gì cần lưu ý?",
                            codeSnippet = "with open(\\"out.txt\\", \\"w\\") as f:\\n    f.write(\\"Hello\\")",
                            options = listOf("Mở để ghi; nếu file đã tồn tại nó sẽ XÓA SẠCH nội dung cũ để ghi đè", "Chỉ mở để đọc", "Ghi nối tiếp vào cuối file", "Chỉ đọc số nguyên"),
                            correctAnswerIdx = 0,
                            explanation = "Chế độ 'w' (write) sẽ tạo file mới nếu chưa có, hoặc ghi đè (overwrite) xóa sạch toàn bộ nội dung cũ."
                        ),
                        Question(
                            id = "py_q7_2_3",
                            questionText = "Để ghi thêm dữ liệu vào cuối file mà KHÔNG làm mất nội dung cũ, ta dùng chế độ nào?",
                            codeSnippet = "with open(\\"log.txt\\", ...) as f:\\n    f.write(\\"New log entry\\\\n\\")",
                            options = listOf("'a'", "'w'", "'r'", "'x'"),
                            correctAnswerIdx = 0,
                            explanation = "Chế độ 'a' (Append) mở file để ghi nối tiếp thêm dữ liệu vào cuối tệp mà không làm ảnh hưởng nội dung cũ."
                        ),
                        Question(
                            id = "py_q7_2_4",
                            questionText = "Phương thức nào dùng để đọc từng dòng một của file thành một danh sách (List) các chuỗi?",
                            codeSnippet = "with open(\\"data.txt\\") as f:\\n    lines = ...",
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
                            codeSnippet = "f = open(\\"not_exist.txt\\", \\"r\\")",
                            options = listOf("Ném ra ngoại lệ FileNotFoundError", "Tự động tạo file rỗng mới", "Trả về chuỗi rỗng", "Treo chương trình"),
                            correctAnswerIdx = 0,
                            explanation = "Mở file không tồn tại ở mode 'r' lập tức ném ra ngoại lệ FileNotFoundError."
                        ),
                        Question(
                            id = "py_q7_2_7",
                            questionText = "Tại sao nên thêm tham số encoding=\\"utf-8\\" khi mở tệp văn bản?",
                            codeSnippet = "open(\\"vanban.txt\\", \\"r\\", encoding=\\"utf-8\\")",
                            options = listOf("Để đọc và ghi đúng các ký tự tiếng Việt có dấu và Unicode, tránh lỗi font", "Để file nhẹ hơn", "Để tăng tốc độ đọc", "Bắt buộc theo chuẩn POSIX"),
                            correctAnswerIdx = 0,
                            explanation = "Chỉ định encoding=\\"utf-8\\" giúp xử lý chuẩn xác các ký tự tiếng Việt và ký tự quốc tế đặc biệt, tránh lỗi UnicodeDecodeError trên Windows."
                        ),
                        Question(
                            id = "py_q7_2_8",
                            questionText = "Thư viện có sẵn nào trong Python giúp thao tác với đường dẫn tệp tin đa nền tảng hiện đại?",
                            codeSnippet = "from ... import Path\\np = Path(\\"folder/file.txt\\")",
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
`;

const finalKt = chapters1to5Kt + chapters6and7Kt;
fs.writeFileSync(targetKtPath, finalKt, 'utf8');
console.log('Đã cập nhật thành công PythonLessonData.kt!');
