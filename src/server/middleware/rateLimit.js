const { createHash } = require('node:crypto');
const { query } = require('../db');
function rateLimit(scope, limit, seconds = 60) {
  return async (req, res, next) => {
    const identity = req.user?.id || req.ip;
    const bucket = createHash('sha256').update(scope + ':' + identity).digest('hex');
    const window = Math.floor(Date.now() / (seconds * 1000));
    try {
      const result = await query(`INSERT INTO api_rate_limits(bucket,window_start) VALUES($1,$2)
        ON CONFLICT(bucket,window_start) DO UPDATE SET hits=api_rate_limits.hits+1 RETURNING hits`,[bucket,window]);
      if (result.rows[0].hits > limit) {
        res.set('Retry-After', String(seconds));
        return res.status(429).json({ success: false, error: 'Bạn gửi yêu cầu quá nhanh. Vui lòng thử lại sau.' });
      }
      if(Math.random()<0.01) await query('DELETE FROM api_rate_limits WHERE window_start<$1',[window-2]);
      next();
    } catch(error) { next(error); }
  };
}
module.exports = { rateLimit };
