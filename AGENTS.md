# PROJECT RULES & CONVENTIONS - CODELINGO

## 1. Writing & Documentation Style (Quy tắc soạn thảo)
* **Tinh gọn & Gãy gọn:** Sử dụng câu ngắn, có cấu trúc rõ ràng (bullet points), đọc 30 giây là hiểu ngay ý chính.
* **Bám sát mã nguồn thực tế (Code-First / No-Fluff):** Tuyệt đối không bịa đặt hay phóng đại tính năng. Chỉ viết những gì codebase thực sự có hoặc đang phát triển (Terminal chạy code, Sổ lỗi, Biểu đồ radar, Boss battle, OTA, cẩm nang lý thuyết; KHÔNG có kéo thả khối lệnh, KHÔNG có thuật toán lặp lại ngắt quãng Spaced Repetition).
* **Không đao to búa lớn:** Dùng từ ngữ tự nhiên, trực diện, chuẩn kỹ thuật; bỏ các từ hoa mỹ, đệm sáo rỗng hoặc từ Hán-Việt rườm rà.
* **Phân biệt rõ Mục tiêu vs Nội dung:**
  - Mục tiêu (Objectives): Đích đến, sản phẩm đầu ra (What).
  - Nội dung (Contents): Các bước/gói công việc kỹ thuật cần làm (How).
* **Ngôn ngữ:** 100% tiếng Việt, giữ nguyên thuật ngữ chuyên ngành CNTT (MVVM, Kotlin, Jetpack Compose, REST API, OTA, APK, UML, ERD, Gamification, AI Tutor...).

## 2. Technical Constraints
* Không chạy lệnh ADB can thiệp/tự ý tương tác trực tiếp lên thiết bị di động thật của người dùng.
* Luôn tuân thủ Clean Code và kiến trúc MVVM của dự án.
