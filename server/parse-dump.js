const fs = require('fs');
const content = fs.readFileSync('window_dump.xml', 'utf8');
const regex = /text="([^"]+)"/g;
let m;
while ((m = regex.exec(content)) !== null) {
    console.log(m[1]);
}
