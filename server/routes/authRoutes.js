const express = require('express');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const { query } = require('../db');
const { verifyToken, JWT_SECRET } = require('../middleware/authMiddleware');

const router = express.Router();
function validCredentials(email,password) {
 return typeof email==='string' && email.length<=255 && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim()) && typeof password==='string' && password.length>=6 && Buffer.byteLength(password,'utf8')<=72;
}

// ============================================================================
// FILE: authRoutes.js
// MÔ TẢ: API Đăng ký, Đăng nhập, Hồ sơ cá nhân với mã hóa mật khẩu bcrypt & JWT
// ============================================================================

/**
 * 1. ĐĂNG KÝ HỌC VIÊN MỚI (POST /api/auth/register)
 */
router.post('/register', async (req, res) => {
  const { email, password, fullName } = req.body || {};
  if (!validCredentials(email,password) || typeof fullName !== 'string' || !fullName.trim() || fullName.length>100) return res.status(400).json({success:false,error:'Thông tin đăng ký không hợp lệ.'});

  if (!email || !password || !fullName) {
    return res.status(400).json({ success: false, error: 'Vui lòng cung cấp đầy đủ email, mật khẩu và họ tên!' });
  }

  if (password.length < 6) {
    return res.status(400).json({ success: false, error: 'Mật khẩu phải có độ dài tối thiểu 6 ký tự!' });
  }

  try {
    // Kiểm tra email đã tồn tại chưa
    const existing = await query('SELECT id FROM users WHERE email = $1', [email.trim().toLowerCase()]);
    if (existing.rows.length > 0) {
      return res.status(409).json({ success: false, error: 'Email này đã được sử dụng!' });
    }

    // Băm mật khẩu bằng bcrypt (10 rounds)
    const salt = await bcrypt.genSalt(10);
    const passwordHash = await bcrypt.hash(password, salt);

    // Chèn người dùng mới vào PostgreSQL
    const insertSql = `
      INSERT INTO users (email, password_hash, full_name, role, xp, gems, hearts, streak)
      VALUES ($1, $2, $3, 'STUDENT', 0, 100, 10, 0)
      RETURNING id, email, full_name, role, xp, gems, hearts, streak, current_language, created_at;
    `;
    const result = await query(insertSql, [email.trim().toLowerCase(), passwordHash, fullName.trim()]);
    const newUser = result.rows[0];

    // Cấp phát JWT Token (hạn dùng 30 ngày)
    const token = jwt.sign(
      { id: newUser.id, email: newUser.email, role: newUser.role },
      JWT_SECRET,
      { expiresIn: '30d' }
    );

    res.status(201).json({
      success: true,
      message: 'Đăng ký tài khoản thành công! Chào mừng đến với CodeLingo 🚀',
      token,
      user: newUser
    });
  } catch (err) {
    console.error('[Auth Error - Register]:', err);
    res.status(err.code==='23505'?409:500).json({success:false,error:err.code==='23505'?'Email đã được sử dụng.':'Không thể đăng ký. Vui lòng thử lại.'});
  }
});

/**
 * 2. ĐĂNG NHẬP (POST /api/auth/login)
 */
router.post('/login', async (req, res) => {
  const { email, password } = req.body || {};
  if (!validCredentials(email,password)) return res.status(400).json({success:false,error:'Email hoặc mật khẩu không hợp lệ.'});

  if (!email || !password) {
    return res.status(400).json({ success: false, error: 'Vui lòng nhập email và mật khẩu!' });
  }

  try {
    const userResult = await query(
      `SELECT id, email, password_hash, full_name, role, xp, gems, hearts, streak, current_language, is_active
       FROM users WHERE email = $1`,
      [email.trim().toLowerCase()]
    );

    if (userResult.rows.length === 0) {
      return res.status(401).json({ success: false, error: 'Email hoặc mật khẩu không chính xác!' });
    }

    const user = userResult.rows[0];

    if (!user.is_active) {
      return res.status(403).json({ success: false, error: 'Tài khoản của bạn đã bị khóa!' });
    }

    // So sánh mật khẩu bằng bcrypt
    const isMatch = await bcrypt.compare(password, user.password_hash);
    if (!isMatch) {
      return res.status(401).json({ success: false, error: 'Email hoặc mật khẩu không chính xác!' });
    }

    // Cấp phát token
    const token = jwt.sign(
      { id: user.id, email: user.email, role: user.role },
      JWT_SECRET,
      { expiresIn: '30d' }
    );

    delete user.password_hash; // Loại bỏ hash trước khi gửi về client

    res.json({
      success: true,
      message: 'Đăng nhập thành công!',
      token,
      user
    });
  } catch (err) {
    console.error('[Auth Error - Login]:', err);
    res.status(500).json({ success: false, error: 'Không thể đăng nhập. Vui lòng thử lại.' });
  }
});

/**
 * 3. LẤY THÔNG TIN TÀI KHOẢN HIỆN TẠI (GET /api/auth/me)
 */
router.get('/me', verifyToken, async (req, res) => {
  try {
    const result = await query(
      `SELECT id, email, full_name, avatar_url, role, xp, gems, hearts, streak, current_language, last_active_date, created_at
       FROM users WHERE id = $1`,
      [req.user.id]
    );

    if (result.rows.length === 0) {
      return res.status(404).json({ success: false, error: 'Không tìm thấy người dùng!' });
    }

    res.json({
      success: true,
      user: result.rows[0]
    });
  } catch (err) {
    console.error('[Auth Error - Me]:', err);
    res.status(500).json({ success: false, error: 'Không thể tải hồ sơ. Vui lòng thử lại.' });
  }
});

module.exports = router;
