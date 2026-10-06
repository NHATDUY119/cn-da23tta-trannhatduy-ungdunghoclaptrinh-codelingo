const assert=require('node:assert/strict');
const {executeCode}=require('../services/compilerService');
async function main() {
  if(!process.argv.includes('--remote'))throw new Error('Cần --remote để gửi hai mẫu nhỏ tới Wandbox.');
  const samples=[{language:'python',code:'print(1 + 2)'},{language:'c',code:'#include <stdio.h>\nint main(void){printf("3\\n");return 0;}'}];
  for(const sample of samples) {
    const result=await executeCode(sample);
    console.log(sample.language+': '+result.status);
    assert.equal(result.success,true);
    assert.equal(result.stdout.trim(),'3');
  }
}
main().catch(error=>{console.error(error.message);process.exitCode=1;});
