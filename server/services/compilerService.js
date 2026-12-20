const JUDGE0_URL = 'https://ce.judge0.com/submissions?base64_encoded=false&wait=true';
const WANDBOX_URL = 'https://wandbox.org/api/compile.json';

const JUDGE0_LANGUAGE_IDS = {
  python: 71,
  c: 50
};

const WANDBOX_COMPILERS = {
  python: ['cpython-3.14.10', 'cpython-3.10.22', 'cpython-3.12.16'],
  c: ['gcc-13.2.0-c', 'gcc-12.3.0-c']
};

const MAX_RESPONSE_BYTES = 1000000;
const WANDBOX_INFRA_ERROR_RE = /OCI runtime error|crun:|catatonit:|Unknown compiler/i;

function normalizeOutput(stdout, stderr, fallbackMsg = '(Chương trình không có output)') {
  return [stdout, stderr].filter(Boolean).join('\n') || fallbackMsg;
}

async function runWithJudge0({ language, code, stdin }, fetchImpl, start) {
  const response = await fetchImpl(JUDGE0_URL, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      source_code: code,
      language_id: JUDGE0_LANGUAGE_IDS[language],
      stdin,
      cpu_time_limit: 5,
      wall_time_limit: 8
    }),
    signal: AbortSignal.timeout(8000)
  });
  if (!response.ok) throw new Error(`Judge0 HTTP ${response.status || 'error'}`);
  const raw = await response.text();
  if (raw.length > MAX_RESPONSE_BYTES) throw new Error('Kết quả vượt giới hạn.');
  const data = JSON.parse(raw);
  const statusId = data?.status && typeof data.status === 'object' ? Number(data.status.id) : NaN;
  if (!Number.isInteger(statusId)) throw new Error('Thiếu mã trạng thái Judge0 hợp lệ.');
  if (statusId === 13 || statusId === 14 || statusId < 3) {
    throw new Error(data.status.description || 'Lỗi hạ tầng Judge0.');
  }

  const stdout = typeof data.stdout === 'string' ? data.stdout : '';
  const compileOut = typeof data.compile_output === 'string' ? data.compile_output : '';
  const runtimeErr = typeof data.stderr === 'string' ? data.stderr : '';
  const stderr = [compileOut, runtimeErr].filter(Boolean).join('\n');

  if (statusId === 5) {
    return {
      success: false,
      status: 'TIMEOUT',
      stdout,
      stderr,
      exitCode: null,
      output: 'Chương trình chạy quá thời gian giới hạn. Vui lòng kiểm tra vòng lặp.',
      executionTimeMs: Date.now() - start,
      engine: 'Judge0 Cloud Sandbox'
    };
  }

  const status = statusId === 3 ? 'COMPLETED' : statusId === 6 ? 'COMPILE_ERROR' : 'RUNTIME_ERROR';
  const exitCode = statusId === 3 ? 0 : 1;
  return {
    success: status === 'COMPLETED',
    status,
    stdout,
    stderr,
    exitCode,
    output: normalizeOutput(stdout, stderr),
    executionTimeMs: Date.now() - start,
    engine: 'Judge0 Cloud Sandbox'
  };
}

async function runWithWandboxCompiler({ compiler, code, stdin }, fetchImpl, start) {
  const response = await fetchImpl(WANDBOX_URL, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ compiler, code, stdin }),
    signal: AbortSignal.timeout(9000)
  });
  if (!response.ok) throw new Error(`Wandbox HTTP ${response.status || 'error'}`);
  const raw = await response.text();
  if (raw.length > MAX_RESPONSE_BYTES) throw new Error('Kết quả vượt giới hạn.');
  const data = JSON.parse(raw);
  if (!['string', 'number'].includes(typeof data.status) || !/^-?\d+$/.test(String(data.status))) {
    throw new Error('Thiếu mã kết thúc hợp lệ.');
  }
  const exitCode = Number(data.status);
  if (!Number.isSafeInteger(exitCode)) throw new Error('Mã kết thúc không hợp lệ.');

  const stdout = typeof data.program_output === 'string' ? data.program_output : '';
  const compilerError = typeof data.compiler_error === 'string' ? data.compiler_error : '';
  const programError = typeof data.program_error === 'string' ? data.program_error : '';
  const stderr = [compilerError, programError].filter(Boolean).join('\n');

  if (exitCode === 126 || WANDBOX_INFRA_ERROR_RE.test(stderr)) {
    throw new Error(`Lỗi container Wandbox (${compiler}).`);
  }

  const status = exitCode === 0 ? 'COMPLETED' : compilerError ? 'COMPILE_ERROR' : 'RUNTIME_ERROR';
  return {
    success: status === 'COMPLETED',
    status,
    stdout,
    stderr,
    exitCode,
    output: normalizeOutput(stdout, stderr),
    executionTimeMs: Date.now() - start,
    engine: 'Wandbox Cloud Sandbox'
  };
}

async function executeCode({ language, code, stdin = '' }, fetchImpl = fetch) {
  if (!['python', 'c'].includes(language) || typeof code !== 'string' || !code.trim() ||
      code.length > 50000 || typeof stdin !== 'string' || stdin.length > 10000) {
    throw Object.assign(new Error('Ngôn ngữ hoặc mã nguồn/stdin không hợp lệ.'), { statusCode: 400 });
  }

  const start = Date.now();
  let sawTimeout = false;

  // 1. Ưu tiên Judge0 CE (phản hồi ~1s, ổn định cho cả Python 3 và C GCC)
  try {
    return await runWithJudge0({ language, code, stdin }, fetchImpl, start);
  } catch (error) {
    if (['TimeoutError', 'AbortError'].includes(error.name)) sawTimeout = true;
  }

  // 2. Dự phòng tự động sang Wandbox (thử tuần tự các compiler còn hoạt động)
  for (const compiler of WANDBOX_COMPILERS[language]) {
    try {
      return await runWithWandboxCompiler({ compiler, code, stdin }, fetchImpl, start);
    } catch (error) {
      if (['TimeoutError', 'AbortError'].includes(error.name)) sawTimeout = true;
    }
  }

  const status = sawTimeout ? 'TIMEOUT' : 'UNAVAILABLE';
  return {
    success: false,
    status,
    stdout: '',
    stderr: '',
    exitCode: null,
    output: status === 'TIMEOUT'
      ? 'Dịch vụ thực thi quá thời gian chờ. Vui lòng chạy lại.'
      : 'Không nhận được kết quả thực thi hợp lệ. Vui lòng chạy lại.',
    executionTimeMs: Date.now() - start,
    engine: 'Cloud Sandbox'
  };
}

module.exports = { executeCode, JUDGE0_LANGUAGE_IDS, WANDBOX_COMPILERS };
