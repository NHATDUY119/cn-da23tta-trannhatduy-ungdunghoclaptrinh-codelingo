BEGIN;
-- Chỉ khóa fixture có đúng email và hash mặc định đã công khai.
-- Tài khoản đã đổi mật khẩu hoặc người dùng thật không bị tác động.
UPDATE users SET is_active=FALSE
WHERE email IN ('admin@codelingo.edu.vn','student@codelingo.edu.vn')
AND password_hash='$2b$10$epRsf42tO7Suq5/W8W/n5exz.eCgL0nvy5Z0y52zU4yYw0NqvqQ2S';
COMMIT;
