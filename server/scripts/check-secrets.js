const fs = require('node:fs'), path = require('node:path');
const root = path.join(__dirname, '../..');
const violations = [];
function scan(dir) {
  for (const item of fs.readdirSync(dir, { withFileTypes: true })) {
    const file = path.join(dir, item.name);
    if (item.isDirectory()) scan(file);
    else if (/\.(js|kt|html|kts)$/.test(file)) {
      const content = fs.readFileSync(file, 'utf8');
      if (/AIza[\w-]{30,}/.test(content) || /(?:JWT_SECRET|jwtSecret)\s*=.*\|\|\s*['"]/.test(content)) violations.push(path.relative(root, file));
    }
  }
}
for (const dir of ['app/src/main', 'server/routes', 'server/services', 'server/middleware', 'server/public']) scan(path.join(root, dir));
if (/libs\.plugins\.secrets|propertiesFileName\s*=\s*"\.env"/.test(fs.readFileSync(path.join(root, 'app/build.gradle.kts'), 'utf8'))) violations.push('app/build.gradle.kts: đóng gói secret vào APK');
if (violations.length) { console.error('Cần loại bỏ secret trong: ' + violations.join(', ')); process.exitCode = 1; }
else console.log('Không phát hiện Gemini key hoặc JWT fallback trong mã nguồn phát hành.');
