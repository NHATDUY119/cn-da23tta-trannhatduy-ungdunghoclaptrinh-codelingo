require('dotenv').config({ path: require('node:path').join(__dirname,'../.env'), quiet:true });
const { pool }=require('../db');
async function main() {
  const email=process.env.ADMIN_EMAIL?.trim().toLowerCase();
  if(!process.argv.includes('--apply') || !email || !process.env.DATABASE_URL) throw new Error('Cần --apply, ADMIN_EMAIL và DATABASE_URL. Tài khoản phải đăng ký trước.');
  try {
    const result=await pool.query("UPDATE users SET role='ADMIN' WHERE email=$1 AND is_active RETURNING id",[email]);
    if(result.rowCount!==1) throw new Error('Không tìm thấy tài khoản hoạt động.');
    console.log('Đã cấp quyền ADMIN cho tài khoản được chỉ định.');
  } finally { await pool.end(); }
}
main().catch(e=>{console.error(e.message);process.exitCode=1;});
