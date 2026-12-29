// ============================================================================
// FILE: api/index.js
// MÔ TẢ: Điểm vào (Entrypoint) cho Vercel Serverless Functions
//        Chuyển tiếp mọi yêu cầu HTTP tới ứng dụng Express trung tâm
// ============================================================================

const app = require('../src/server/server');

module.exports = app;
