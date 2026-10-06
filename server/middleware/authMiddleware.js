const jwt = require('jsonwebtoken');
const { query } = require('../db');
const { jwtSecret: JWT_SECRET } = require('../config');
async function verifyToken(req, res, next) {
  const match = /^Bearer ([^\s]+)$/.exec(req.headers.authorization || '');
  if (!match) return res.status(401).json({ success: false, error: 'Vui lòng đăng nhập.' });
  let claims;
  try {
    claims = jwt.verify(match[1], JWT_SECRET, { algorithms: ['HS256'] });
    if (typeof claims.id !== 'string') throw new Error('Token thiếu định danh.');
  } catch {
    return res.status(401).json({ success: false, error: 'Phiên đăng nhập không hợp lệ hoặc đã hết hạn.' });
  }
  try {
    const result = await query('SELECT id, email, role, is_active FROM users WHERE id = $1', [claims.id]);
    const user = result.rows[0];
    if (!user) return res.status(401).json({ success: false, error: 'Phiên đăng nhập không hợp lệ hoặc đã hết hạn.' });
    if (!user.is_active) return res.status(403).json({ success: false, code: 'ACCOUNT_DISABLED', error: 'Tài khoản đã bị khóa.' });
    req.user = user;
    next();
  } catch (error) { next(error); }
}
function requireRole(...roles) {
  return (req, res, next) => {
    if (!req.user || !roles.includes(req.user.role)) return res.status(403).json({ success: false, error: 'Bạn không có quyền thực hiện thao tác này.' });
    next();
  };
}
module.exports = { verifyToken, requireRole, JWT_SECRET };
