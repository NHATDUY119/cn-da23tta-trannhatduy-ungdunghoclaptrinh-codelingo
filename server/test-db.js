const { testConnection } = require('./db');

async function run() {
  console.log('🔄 Đang thử nghiệm kết nối đến Supabase PostgreSQL Cloud...');
  const result = await testConnection();
  if (result.success) {
    console.log('✅ KẾT NỐI POSTGRESQL THÀNH CÔNG RỰC RỠ! 🚀');
    console.log('   • Thời gian máy chủ DB:', result.currentTime);
    console.log('   • Tên Database:', result.database);
    console.log('   • Phiên bản:', result.version.split(' ')[0]);
    process.exit(0);
  } else {
    console.error('❌ KẾT NỐI THẤT BẠI:', result.error);
    process.exit(1);
  }
}

run();
