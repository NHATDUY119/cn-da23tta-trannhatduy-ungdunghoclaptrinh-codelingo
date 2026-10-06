const { Pool } = require('pg');
const path = require('path');
require('dotenv').config({ path: path.join(__dirname, '.env') });

// ============================================================================
// FILE: db.js
// MÔ TẢ: Quản lý kết nối Database PostgreSQL (Supabase Cloud) thông qua Pool
// ============================================================================

const connectionString = process.env.DATABASE_URL;

if (!connectionString || connectionString.includes('[YOUR-PASSWORD]')) throw new Error('DATABASE_URL chưa được cấu hình.');
const localDatabase=['localhost','127.0.0.1','::1','[::1]'].includes(new URL(connectionString).hostname);

const pool = new Pool({
  connectionString: connectionString,
  ssl: localDatabase ? false : { rejectUnauthorized:true, ...(process.env.DATABASE_CA_CERT ? {ca:process.env.DATABASE_CA_CERT} : {}) },
  max: process.env.VERCEL ? 3 : 20, // Tối ưu số kết nối cho Serverless (tránh quá tải Supabase)
  idleTimeoutMillis: 30000,
  connectionTimeoutMillis: 10000
});

// Bắt sự kiện lỗi đột xuất của client trong pool
pool.on('error', (err) => {
  console.error('❌ [DB Error] Lỗi kết nối PostgreSQL Pool bất ngờ:', err.message);
});

module.exports = {
  pool,
  query: (text, params) => pool.query(text, params),
  
  // Hàm kiểm tra sức khỏe kết nối CSDL (Health check)
  testConnection: async () => {
    try {
      const res = await pool.query('SELECT NOW() as current_time, current_database() as db_name, version() as pg_version');
      return {
        success: true,
        currentTime: res.rows[0].current_time,
        database: res.rows[0].db_name,
        version: res.rows[0].pg_version
      };
    } catch (error) {
      return {
        success: false,
        error: error.message
      };
    }
  }
};
