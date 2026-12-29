# CodeLingo — Ứng dụng học lập trình trên Android tích hợp trợ lý AI

**Đồ án Chuyên ngành — Khoa Công nghệ Thông tin, Trường Kỹ thuật và Công nghệ, Đại học Trà Vinh (2026)**

CodeLingo là hệ thống hỗ trợ người mới bắt đầu tự học hai ngôn ngữ **Python** và **C** trên thiết bị Android, kết hợp lộ trình bài học ngắn, bài tập tương tác (trắc nghiệm, điền khuyết), cẩm nang lý thuyết theo chương, trình chạy thử mã nguồn Terminal, Sổ lỗi cá nhân, cơ chế trò chơi hóa (XP, kim cương, lượt thử tim, chuỗi ngày học, nhiệm vụ hằng ngày, cửa hàng vật phẩm, bảng xếp hạng, hai trò chơi *Đoán nhanh Output* và *Săn lỗi Code*), trợ lý AI (Google Gemini API) giải thích lỗi kèm nguồn tài liệu chính thức và trang quản trị Web Admin xuất bản học liệu trực tuyến.

---

## 1. Thông tin tác giả & liên hệ

- **Sinh viên thực hiện:** Trần Nhật Duy
- **MSSV:** `110123008`
- **Lớp:** `DA23TTA`
- **Giảng viên hướng dẫn:** ThS. Nguyễn Hoàng Duy Thiện
- **Email liên hệ:** `<dien-email-cua-ban@email.com>` *(cập nhật trước khi nộp)*
- **Số điện thoại:** `<dien-so-dien-thoai>` *(cập nhật trước khi nộp)*

---

## 2. Cấu trúc cây thư mục Repository

```text
.
├── README.md                  # Tài liệu giới thiệu, hướng dẫn cài đặt & thông tin liên hệ
├── vercel.json                # Cấu hình triển khai Backend & Web Admin trên Vercel Serverless
├── package.json               # Khai báo script chạy & dependencies cho môi trường triển khai
├── api/
│   └── index.js               # Entrypoint chuyển tiếp Vercel Serverless -> src/server/server.js
├── setup/                     # Tài liệu hướng dẫn cài đặt, script khởi tạo CSDL & tệp APK cài đặt
│   ├── README.md
│   └── schema.sql
├── src/                       # Toàn bộ mã nguồn chương trình & kiểm thử tự động
│   ├── app/                   # Ứng dụng Android (Kotlin, Jetpack Compose, MVVM, Room SQLite)
│   ├── server/                # Máy chủ REST API (Node.js/Express, PostgreSQL) & Web Admin CMS
│   ├── gradle/                # Cấu hình Gradle Wrapper & Version Catalog
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   └── gradlew / gradlew.bat
├── progress-report/           # [Bắt buộc] Các báo cáo tiến độ thực hiện đồ án
└── thesis/                    # [Bắt buộc] Tài liệu báo cáo đồ án
    ├── doc/                   # Tệp báo cáo định dạng .DOC / .DOCX
    ├── pdf/                   # Tệp báo cáo & poster định dạng .PDF
    ├── html/                  # Tài liệu định dạng web (.HTML)
    ├── abs/                   # Slide thuyết trình (.PPTX), video demo / tóm tắt
    └── refs/                  # Danh mục và tài liệu tham khảo chính thức
```

---

## 3. Kiến trúc & Sơ đồ triển khai

```text
┌────────────────────────────────────┐      REST API (JSON / JWT)      ┌───────────────────────────────────┐
│  TẦNG KHÁCH (CLIENT)               │ ◄─────────────────────────────► │  TẦNG MÁY CHỦ (NODE.JS / EXPRESS) │
│  • Android App (Kotlin + Compose)  │                                 │  • Triển khai trên Vercel         │
│    Room SQLite (9 bảng, offline)   │                                 │  • Xác thực JWT & bcrypt          │
│  • Web Admin CMS (Trình duyệt)     │                                 │  • Đồng bộ chống trùng eventId    │
└────────────────────────────────────┘                                 │  • Điều phối AI & Cô lập chạy mã  │
                                                                       └───────────────┬───────────────────┘
                                                                                       │
                                                 ┌─────────────────────────────────────┼───────────────────────────────────┐
                                                 ▼                                     ▼                                   ▼
                                     ┌───────────────────────┐             ┌───────────────────────┐           ┌───────────────────────┐
                                     │ PostgreSQL (Supabase) │             │  Google Gemini API    │           │ Dịch vụ chạy mã cách  │
                                     │ 20 bảng vật lý        │             │  Giải thích lỗi &     │           │ ly (Python / GCC 13)  │
                                     └───────────────────────┘             │  Sinh câu hỏi JSON    │           └───────────────────────┘
                                                                           └───────────────────────┘
```

- **Địa chỉ Web Admin & REST API trực tuyến:** `https://codelingo-server.vercel.app/admin`

---

## 4. Hướng dẫn cài đặt và chạy lại chương trình

Chi tiết từng bước cấu hình cơ sở dữ liệu và triển khai xem thêm tại [setup/README.md](setup/README.md).

### 4.1. Chạy máy chủ Backend & Web Admin cục bộ
Yêu cầu: **Node.js 20+** và **PostgreSQL 15+** (hoặc Supabase).

```powershell
# 1. Cài đặt thư viện
npm --prefix src/server ci

# 2. Tạo tệp cấu hình môi trường từ mẫu
Copy-Item src/server/.env.example src/server/.env
# Điền DATABASE_URL, JWT_SECRET (>= 32 ký tự ngẫu nhiên) và GEMINI_API_KEY vào src/server/.env

# 3. Khởi tạo cơ sở dữ liệu PostgreSQL bằng tệp setup/schema.sql (hoặc src/server/database/schema.sql)

# 4. Khởi động máy chủ (mặc định cổng 3000)
npm start
# Truy cập Web Admin tại: http://localhost:3000/admin
```

### 4.2. Mở và biên dịch ứng dụng Android
Yêu cầu: **Android Studio** (JDK 17, Android SDK 36, hỗ trợ thiết bị Android 8.0+ / `minSdk 24`).

1. Mở Android Studio → chọn **Open** → trỏ thẳng vào thư mục **`src/`**.
2. Đợi Gradle Sync hoàn tất, sau đó chọn **Run** để cài đặt lên thiết bị/máy ảo hoặc build APK debug:

```powershell
cd src
.\gradlew.bat :app:assembleDebug
```

### 4.3. Chạy kiểm thử tự động

```powershell
# Kiểm thử Backend & Web Admin (69 test tích hợp PGlite + JSDOM)
npm test

# Kiểm tra không lộ API key / JWT secret trong mã nguồn phát hành
node src/server/scripts/check-secrets.js

# Kiểm thử ứng dụng Android
cd src
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
```
