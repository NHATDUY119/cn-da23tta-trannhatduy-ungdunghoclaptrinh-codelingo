async function executeCode({ language, code, stdin = '' }, fetchImpl = fetch) {
  if (!['python', 'c'].includes(language) || typeof code !== 'string' || !code.trim() ||
      code.length > 50000 || typeof stdin !== 'string' || stdin.length > 10000) {
    throw Object.assign(new Error('Ngôn ngữ hoặc mã nguồn/stdin không hợp lệ.'), { statusCode: 400 });
  }
  const start = Date.now();
  try {
    const response = await fetchImpl('https://wandbox.org/api/compile.json', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ compiler: language === 'c' ? 'gcc-13.2.0-c' : 'cpython-3.12.7', code, stdin }),
      signal: AbortSignal.timeout(10000)
    });
    if (!response.ok) throw new Error('Dịch vụ thực thi không khả dụng.');
    const raw = await response.text();
    if (raw.length > 1000000) throw new Error('Kết quả vượt giới hạn.');
    const data = JSON.parse(raw);
    if (!['string', 'number'].includes(typeof data.status) || !/^-?\d+$/.test(String(data.status))) throw new Error('Thiếu mã kết thúc hợp lệ.');
    const exitCode = Number(data.status);
    if (!Number.isSafeInteger(exitCode)) throw new Error('Mã kết thúc không hợp lệ.');
    const stdout = typeof data.program_output === 'string' ? data.program_output : '';
    const stderr = [data.compiler_error, data.program_error].filter(v => typeof v === 'string' && v).join('\n');
    const status = exitCode === 0 ? 'COMPLETED' : data.compiler_error ? 'COMPILE_ERROR' : 'RUNTIME_ERROR';
    return { success: status === 'COMPLETED', status, stdout, stderr, exitCode,
      output: [stdout, stderr].filter(Boolean).join('\n') || '(Chương trình không có output)',
      executionTimeMs: Date.now() - start, engine: 'Wandbox Cloud Sandbox' };
  } catch (error) {
    const status = ['TimeoutError', 'AbortError'].includes(error.name) ? 'TIMEOUT' : 'UNAVAILABLE';
    return { success: false, status, stdout: '', stderr: '', exitCode: null,
      output: status === 'TIMEOUT' ? 'Dịch vụ thực thi quá thời gian chờ. Vui lòng chạy lại.' : 'Không nhận được kết quả thực thi hợp lệ. Vui lòng chạy lại.',
      executionTimeMs: Date.now() - start, engine: 'Wandbox Cloud Sandbox' };
  }
}
module.exports = { executeCode };
