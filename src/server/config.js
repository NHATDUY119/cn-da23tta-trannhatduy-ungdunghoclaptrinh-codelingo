const path = require('node:path');
require('dotenv').config({ path: path.join(__dirname, '.env'), quiet: true });
const jwtSecret = process.env.JWT_SECRET;
if (!jwtSecret || jwtSecret.length < 32 || /^(CHANGE_ME|MY_|YOUR_)/.test(jwtSecret)) {
  throw new Error('JWT_SECRET phải được cấu hình riêng, dài ít nhất 32 ký tự.');
}
module.exports = Object.freeze({ jwtSecret,
  geminiKey: process.env.GEMINI_API_KEY === 'MY_GEMINI_API_KEY' ? null : process.env.GEMINI_API_KEY,
  seedEnabled: process.env.ENABLE_CURRICULUM_SEED === 'true' });
