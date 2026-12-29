-- ============================================================================
-- CODELINGO DATABASE SCHEMA (POSTGRESQL 15+)
-- ĐỒ ÁN TỐT NGHIỆP: NỀN TẢNG HỌC LẬP TRÌNH GAMIFICATION & AI ASSISTANT
-- ============================================================================
-- Mô hình: 3-Tier Enterprise Architecture (Relational 3NF + JSONB + pgvector)
-- Hệ CSDL mục tiêu: PostgreSQL (Hỗ trợ chạy trên Supabase, Neon hoặc Local)
-- ============================================================================

-- BẬT CÁC EXTENSION CẦN THIẾT
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
-- Extension phục vụ AI Embeddings (Nếu hệ thống có hỗ trợ pgvector)
DO $$
BEGIN
    CREATE EXTENSION IF NOT EXISTS "vector";
EXCEPTION
    WHEN OTHERS THEN
        RAISE NOTICE 'Extension vector chưa khả dụng, bỏ qua (không ảnh hưởng các bảng khác).';
END $$;

-- ============================================================================
-- 1. HÀM TIỆN ÍCH TỰ ĐỘNG CẬP NHẬT UPDATED_AT (TRIGGER FUNCTION)
-- ============================================================================
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- ============================================================================
-- 2. BẢNG NGƯỜI DÙNG & PHÂN QUYỀN (USERS & AUTHENTICATION)
-- ============================================================================
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    avatar_url TEXT DEFAULT '',
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT' CHECK (role IN ('STUDENT', 'TEACHER', 'ADMIN')),
    
    -- Thống kê Gamification
    xp INT NOT NULL DEFAULT 0 CHECK (xp >= 0),
    gems INT NOT NULL DEFAULT 100 CHECK (gems >= 0),
    hearts INT NOT NULL DEFAULT 10 CHECK (hearts >= 0 AND hearts <= 10),
    max_hearts INT NOT NULL DEFAULT 10,
    last_heart_lost_at TIMESTAMPTZ, -- Mốc thời gian để tính hồi 1 mạng/10 phút
    
    -- Trạng thái học tập
    current_language VARCHAR(50) NOT NULL DEFAULT 'Python',
    streak INT NOT NULL DEFAULT 0 CHECK (streak >= 0),
    last_active_date DATE,
    streak_freeze_count INT NOT NULL DEFAULT 0, -- Số lượng bảo vệ chuỗi ngày
    
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_xp ON users(xp DESC);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);

CREATE TRIGGER trg_users_updated_at
BEFORE UPDATE ON users
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- 3. BẢNG KHÓA HỌC (COURSES - Python, C, Java...)
-- ============================================================================
CREATE TABLE IF NOT EXISTS courses (
    id VARCHAR(50) PRIMARY KEY, -- 'python', 'c'
    title VARCHAR(100) NOT NULL,
    description TEXT,
    icon_name VARCHAR(50) DEFAULT 'code',
    color_hex VARCHAR(20) DEFAULT '#00E5FF',
    order_index INT NOT NULL DEFAULT 0,
    is_published BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TRIGGER trg_courses_updated_at
BEFORE UPDATE ON courses
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- 4. BẢNG CHƯƠNG HỌC (CHAPTERS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS chapters (
    id VARCHAR(50) PRIMARY KEY, -- 'py_ch1', 'c_ch1'
    course_id VARCHAR(50) NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    title VARCHAR(150) NOT NULL,
    subtitle VARCHAR(255),
    order_index INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_chapters_course_id ON chapters(course_id);

CREATE TRIGGER trg_chapters_updated_at
BEFORE UPDATE ON chapters
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- 5. BẢNG BÀI HỌC (LESSONS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS lessons (
    id VARCHAR(50) PRIMARY KEY, -- 'py_ch1_l1'
    chapter_id VARCHAR(50) NOT NULL REFERENCES chapters(id) ON DELETE CASCADE,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    estimated_minutes INT NOT NULL DEFAULT 5,
    xp_reward INT NOT NULL DEFAULT 15,
    order_index INT NOT NULL DEFAULT 0,
    is_published BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_lessons_chapter_id ON lessons(chapter_id);

CREATE TRIGGER trg_lessons_updated_at
BEFORE UPDATE ON lessons
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- 6. BẢNG CÂU HỎI (QUESTIONS - TẬN DỤNG JSONB CHO BÀI TẬP ĐA DẠNG)
-- ============================================================================
CREATE TABLE IF NOT EXISTS questions (
    id VARCHAR(50) PRIMARY KEY, -- 'py_ch1_l1_q1'
    lesson_id VARCHAR(50) NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    question_type VARCHAR(30) NOT NULL CHECK (question_type IN ('MULTIPLE_CHOICE', 'FILL_BLANK', 'CODE_RUN', 'MATCHING')),
    order_index INT NOT NULL DEFAULT 0,
    
    prompt TEXT NOT NULL,                -- Đề bài câu hỏi
    code_snippet TEXT DEFAULT '',         -- Đoạn code mẫu hiển thị trong khung
    
    -- Dữ liệu bán cấu trúc linh hoạt theo từng loại câu hỏi:
    -- • Trắc nghiệm: ["print()", "printf()", "echo"]
    -- • Điền từ: [0] = đáp án chuẩn
    options JSONB DEFAULT '[]'::jsonb,
    
    -- Đáp án đúng (Index số nguyên với MCQ, hoặc chuỗi text với Fill Blank)
    correct_answer JSONB NOT NULL,
    
    -- Dành riêng cho dạng bài tập lập trình thực tế (CODE_RUN):
    starter_code TEXT DEFAULT '',        -- Mã nguồn mồi cho sinh viên
    -- Mảng Test Cases: [{"input": "2 3", "expected_output": "5", "is_hidden": false}]
    test_cases JSONB DEFAULT '[]'::jsonb,
    
    explanation TEXT DEFAULT '',         -- Lời giải thích chi tiết
    
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_questions_lesson_id ON questions(lesson_id);
-- Đánh chỉ mục GIN Index trên cột JSONB để truy vấn siêu tốc thuộc tính con
CREATE INDEX IF NOT EXISTS idx_questions_options_gin ON questions USING GIN (options);
CREATE INDEX IF NOT EXISTS idx_questions_test_cases_gin ON questions USING GIN (test_cases);

CREATE TRIGGER trg_questions_updated_at
BEFORE UPDATE ON questions
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- 7. BẢNG TIẾN ĐỘ HỌC TẬP (USER_LESSON_PROGRESS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS user_lesson_progress (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    lesson_id VARCHAR(50) NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    best_score INT NOT NULL DEFAULT 0 CHECK (best_score >= 0 AND best_score <= 100),
    completed_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, lesson_id)
);

CREATE INDEX IF NOT EXISTS idx_progress_user ON user_lesson_progress(user_id);
CREATE INDEX IF NOT EXISTS idx_progress_completed ON user_lesson_progress(user_id, is_completed);

CREATE TRIGGER trg_user_progress_updated_at
BEFORE UPDATE ON user_lesson_progress
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- 8. BẢNG SỔ LỖI SAI (USER_MISTAKES - ÔN TẬP CÁ NHÂN HÓA)
-- ============================================================================
CREATE TABLE IF NOT EXISTS user_mistakes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    question_id VARCHAR(50) NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    user_wrong_answer TEXT,
    is_resolved BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMPTZ,
    UNIQUE (user_id, question_id)
);

CREATE INDEX IF NOT EXISTS idx_mistakes_user_active ON user_mistakes(user_id, is_resolved);

-- ============================================================================
-- 9. BẢNG LỊCH SỬ NỘP CODE & CHẤM MÃ NGUỒN (CODE_SUBMISSIONS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS code_submissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    question_id VARCHAR(50) NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    code TEXT NOT NULL,
    language VARCHAR(20) NOT NULL, -- 'python', 'c'
    status VARCHAR(30) NOT NULL CHECK (status IN ('PENDING', 'ACCEPTED', 'WRONG_ANSWER', 'COMPILE_ERROR', 'RUNTIME_ERROR', 'TIME_LIMIT_EXCEEDED')),
    passed_cases INT NOT NULL DEFAULT 0,
    total_cases INT NOT NULL DEFAULT 0,
    execution_time_ms INT DEFAULT 0,
    stdout TEXT,
    stderr TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_submissions_user ON code_submissions(user_id, question_id);
CREATE INDEX IF NOT EXISTS idx_submissions_created_at ON code_submissions(created_at DESC);

-- ============================================================================
-- 10. BẢNG NHIỆM VỤ HÀNG NGÀY (DAILY_QUESTS & USER_DAILY_QUESTS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS daily_quests (
    id INT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    target_count INT NOT NULL,
    quest_type VARCHAR(30) NOT NULL CHECK (quest_type IN ('LESSONS_COMPLETED', 'CORRECT_ANSWERS', 'MISTAKES_FIXED', 'PERFECT_LESSONS')),
    reward_type VARCHAR(20) NOT NULL CHECK (reward_type IN ('XP', 'HEARTS', 'GEMS')),
    reward_amount INT NOT NULL
);

CREATE TABLE IF NOT EXISTS user_daily_quests (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    quest_id INT NOT NULL REFERENCES daily_quests(id) ON DELETE CASCADE,
    quest_date DATE NOT NULL,
    progress INT NOT NULL DEFAULT 0,
    is_claimed BOOLEAN NOT NULL DEFAULT FALSE,
    claimed_at TIMESTAMPTZ,
    PRIMARY KEY (user_id, quest_id, quest_date)
);

CREATE INDEX IF NOT EXISTS idx_user_quests_date ON user_daily_quests(user_id, quest_date);

-- ============================================================================
-- 11. BẢNG CỬA HÀNG VẬT PHẨM & LỊCH SỬ GIAO DỊCH (SHOP & TRANSACTIONS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS shop_items (
    id VARCHAR(50) PRIMARY KEY, -- 'refill_heart_10', 'streak_freeze'
    name VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    price_gems INT NOT NULL CHECK (price_gems >= 0),
    item_type VARCHAR(30) NOT NULL CHECK (item_type IN ('REFILL_HEARTS', 'STREAK_FREEZE', 'PREMIUM_AVATAR', 'CHEST', 'XP_BOOSTER')),
    icon_name VARCHAR(50) DEFAULT 'store'
);

CREATE TABLE IF NOT EXISTS user_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    item_id VARCHAR(50) NOT NULL REFERENCES shop_items(id) ON DELETE RESTRICT,
    cost_gems INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS' CHECK (status IN ('SUCCESS', 'FAILED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_transactions_user ON user_transactions(user_id);

-- ============================================================================
-- 12. BẢNG XẾP HẠNG TUẦN (WEEKLY_LEAGUES - GIẢI ĐẤU ĐUA TOP)
-- ============================================================================
CREATE TABLE IF NOT EXISTS user_weekly_stats (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    year INT NOT NULL,
    week_number INT NOT NULL,
    weekly_xp INT NOT NULL DEFAULT 0,
    league_tier VARCHAR(20) NOT NULL DEFAULT 'BRONZE' CHECK (league_tier IN ('BRONZE', 'SILVER', 'GOLD', 'DIAMOND', 'CHALLENGER')),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, year, week_number)
);

CREATE INDEX IF NOT EXISTS idx_weekly_leaderboard ON user_weekly_stats(year, week_number, weekly_xp DESC);

-- ============================================================================
-- 13. BẢNG NGÂN HÀNG CÂU HỎI VÀ LỊCH SỬ CHƠI MINIGAME (OTA & GAME SESSIONS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS game_catalogs (
    game_type VARCHAR(20) NOT NULL CHECK (game_type IN ('rush', 'bughunt')),
    language VARCHAR(20) NOT NULL CHECK (language IN ('python', 'c')),
    revision INT NOT NULL DEFAULT 1 CHECK (revision >= 1),
    catalog JSONB NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (game_type, language)
);

CREATE TABLE IF NOT EXISTS game_sessions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    game_type VARCHAR(20) NOT NULL CHECK (game_type IN ('rush', 'bughunt')),
    language VARCHAR(20) NOT NULL CHECK (language IN ('python', 'c')),
    score INT NOT NULL DEFAULT 0 CHECK (score >= 0),
    correct_count INT NOT NULL DEFAULT 0 CHECK (correct_count >= 0),
    wrong_count INT NOT NULL DEFAULT 0 CHECK (wrong_count >= 0),
    best_streak INT NOT NULL DEFAULT 0 CHECK (best_streak >= 0),
    end_reason VARCHAR(30) NOT NULL,
    tier_rank INT NOT NULL DEFAULT 0 CHECK (tier_rank >= 0),
    commands JSONB NOT NULL DEFAULT '[]'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_game_sessions_user_date ON game_sessions(user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_game_sessions_leaderboard ON game_sessions(game_type, language, score DESC);

ALTER TABLE game_catalogs ENABLE ROW LEVEL SECURITY;
ALTER TABLE game_sessions ENABLE ROW LEVEL SECURITY;

-- ============================================================================
-- DỮ LIỆU KHỞI TẠO BAN ĐẦU (SEED DATA MẪU)
-- ============================================================================

-- Tạo tài khoản qua API đăng ký; cấp quyền ADMIN bằng script riêng.

-- 2. Khóa học mặc định
INSERT INTO courses (id, title, description, icon_name, color_hex, order_index)
VALUES 
    ('python', 'Lập trình Python 3', 'Học ngôn ngữ lập trình đa năng, trí tuệ nhân tạo và xử lý dữ liệu hàng đầu.', 'snake', '#306998', 1),
    ('c', 'Lập trình C Căn Bản', 'Nền tảng kiến trúc máy tính, giải thuật và quản lý bộ nhớ hệ thống.', 'bolt', '#00E5FF', 2)
ON CONFLICT (id) DO NOTHING;

-- 3. Chương học mẫu (Python)
INSERT INTO chapters (id, course_id, title, subtitle, order_index)
VALUES 
    ('py_ch1', 'python', 'Chương 1: Khởi Đầu & Cú Pháp Cơ Bản', 'Làm quen với print, biến và các kiểu dữ liệu', 1),
    ('py_ch2', 'python', 'Chương 2: Cấu Trúc Rẽ Nhánh', 'Câu lệnh điều kiện If - Elif - Else', 2)
ON CONFLICT (id) DO NOTHING;

-- 4. Bài học mẫu
INSERT INTO lessons (id, chapter_id, title, description, estimated_minutes, xp_reward, order_index)
VALUES 
    ('py_ch1_l1', 'py_ch1', 'Bài 1: Lệnh in print() đầu tiên', 'Xuất thông điệp ra màn hình console', 3, 15, 1),
    ('py_ch1_l2', 'py_ch1', 'Bài 2: Biến và Phép gán', 'Lưu trữ giá trị số và chuỗi vào bộ nhớ', 5, 20, 2)
ON CONFLICT (id) DO NOTHING;

-- 5. Câu hỏi mẫu (Bao gồm cả Trắc nghiệm, Điền text và Bài tập Code thực tế)
INSERT INTO questions (id, lesson_id, question_type, order_index, prompt, code_snippet, options, correct_answer, explanation)
VALUES 
    (
        'py_ch1_l1_q1', 
        'py_ch1_l1', 
        'MULTIPLE_CHOICE', 
        1, 
        'Hàm nào trong Python được sử dụng để xuất dữ liệu ra màn hình terminal?', 
        '', 
        '["printf()", "print()", "console.log()", "echo"]'::jsonb, 
        '1'::jsonb, 
        'Trong Python, hàm print() là hàm tích hợp sẵn để hiển thị thông tin ra output chuẩn.'
    ),
    (
        'py_ch1_l1_q2', 
        'py_ch1_l1', 
        'FILL_BLANK', 
        2, 
        'Điền từ khóa chính xác để in chuỗi chữ "Hello World" ra màn hình:', 
        '____("Hello World")', 
        '["print"]'::jsonb, 
        '"print"'::jsonb, 
        'Chính xác! Cú pháp hoàn chỉnh là print("Hello World").'
    ),
    (
        'py_ch1_l1_q3', 
        'py_ch1_l1', 
        'FILL_BLANK', 
        3, 
        'Điền toán tử để in tổng hai biến a = 5 và b = 10:', 
        'a = 5\nb = 10\nprint(a ... b)', 
        '["+"]'::jsonb, 
        '"+"'::jsonb, 
        'Trong Python, toán tử + dùng để cộng hai giá trị số.'
    )
ON CONFLICT (id) DO NOTHING;

-- 6. Danh mục Nhiệm vụ hàng ngày mặc định (khớp 4 nhiệm vụ trong runtime)
INSERT INTO daily_quests (id, title, description, target_count, quest_type, reward_type, reward_amount)
VALUES 
    (1, 'Hoàn thành bài học', 'Hoàn thành 2 bài học trong ngày', 2, 'LESSONS_COMPLETED', 'HEARTS', 1),
    (2, 'Luyện tập chính xác', 'Trả lời đúng 10 câu hỏi bất kỳ', 10, 'CORRECT_ANSWERS', 'XP', 10),
    (3, 'Ôn tập Sổ lỗi', 'Khắc phục 2 câu sai trong Sổ lỗi', 2, 'MISTAKES_FIXED', 'XP', 5),
    (4, 'Bài học điểm tuyệt đối', 'Đạt 100% độ chính xác ở 1 bài học', 1, 'PERFECT_LESSONS', 'GEMS', 20)
ON CONFLICT (id) DO NOTHING;

-- 7. Danh mục Vật phẩm trong Shop (khớp ID & giá trong runtime)
INSERT INTO shop_items (id, name, description, price_gems, item_type, icon_name)
VALUES 
    ('heart', 'Hồi một tim', 'Nạp nhanh 1 tim để tiếp tục trả lời câu hỏi.', 15, 'REFILL_HEARTS', 'heart'),
    ('refill', 'Hồi đầy tim', 'Hồi phục toàn bộ tim tối đa (10/10) ngay lập tức.', 100, 'REFILL_HEARTS', 'heart_pulse'),
    ('chest', 'Rương may mắn', 'Mở rương ngẫu nhiên nhận XP, Kim cương hoặc Tim.', 30, 'CHEST', 'gift'),
    ('freeze', 'Đóng băng chuỗi', 'Bảo vệ chuỗi ngày học nếu lỡ quên học một ngày (tối đa 2 lượt).', 50, 'STREAK_FREEZE', 'snowflake'),
    ('booster', 'Nhân đôi XP', 'Nhân đôi toàn bộ XP kiếm được từ bài học trong 15 phút.', 45, 'XP_BOOSTER', 'bolt')
ON CONFLICT (id) DO NOTHING;
