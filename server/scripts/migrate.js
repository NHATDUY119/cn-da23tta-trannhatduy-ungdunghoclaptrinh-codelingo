const fs = require('node:fs');
const path = require('node:path');
const { pool } = require('../db');
// Chỉ chạy khi đã chọn database và xác nhận bằng CLI; không tự migrate khi server khởi động.
async function main() {
  if (!process.argv.includes('--apply') || !process.env.DATABASE_URL) throw new Error('Cần DATABASE_URL và tham số --apply. Sao lưu database trước khi chạy.');
  const client = await pool.connect();
  try {
    const dir=path.join(__dirname,'../database/migrations');
    for(const name of fs.readdirSync(dir).filter(n=>/^\d+.*\.sql$/.test(n)).sort()){
      await client.query(fs.readFileSync(path.join(dir,name),'utf8'));console.log('Đã áp dụng '+name);
    }
  }
  finally { client.release(); await pool.end(); }
}
main().catch(async error => { console.error(error.message); await pool.end(); process.exitCode=1; });
