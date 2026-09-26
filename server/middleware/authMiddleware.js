const jwt = require('jsonwebtoken');
require('dotenv').config();

// ============================================================================
// FILE: authMiddleware.js
// MÔ TẢ: Middleware xác thực và phân quyền bằng JWT Token
// ============================================================================

const JWT_SECRET = process.env.JWT_SECRET || 'codelingo_jwt_super_secret_key_graduation_thesis_2026';

/**
 * Middleware kiểm tra JWT Token từ Header 'Authorization: Bearer <token>'
 */
function verifyToken(req, res, next) {
  const authHeader = req.headers['authorization'];
  if (!authHeader) {
    return res.status(401).json({ success: false, error: 'Vui lòng cung cấp token xác thực!' });
  }

  const parts = authHeader.split(' ');
  if (parts.length !== 2 || parts[0] !== 'Bearer') {
    return res.status(401).json({ success: false, error: 'Định dạng token không hợp lệ (Bearer token)!' });
  }

  const token = parts[1];

  jwt.verify(token, JWT_SECRET, (err, decoded) => {
    if (err) {
      return res.status(403).json({ success: false, error: 'Token không hợp lệ hoặc đã hết hạn!' });
    }
    req.user = decoded; // Gắn thông tin user { id, email, role } vào request
    next();
  });
}

/**
 * Middleware phân quyền theo danh sách Role cho phép
 * @param  {...string} allowedRoles Ví dụ: 'ADMIN', 'TEACHER'
 */
function requireRole(...allowedRoles) {
  return (req, res, next) => {
    if (!req.user || !allowedRoles.includes(req.user.role)) {
      return res.status(403).json({ 
        success: false, 
        error: `Bạn không có quyền thực hiện hành động này. Yêu cầu vai trò: ${allowedRoles.join(', ')}` 
      });
    }
    next();
  };
}

module.exports = {
  verifyToken,
  requireRole,
  JWT_SECRET
};
