const crypto = require('crypto');

const GODBOLT_BASE_URL = 'https://godbolt.org/api/compiler';
const JUDGE0_URL = 'https://ce.judge0.com/submissions?base64_encoded=true&wait=true';
const WANDBOX_URL = 'https://wandbox.org/api/compile.json';

const GODBOLT_COMPILERS = {
  python: 'python312',
  c: 'cg132'
};

const JUDGE0_LANGUAGE_IDS = {
  python: 71,
  c: 50
};

const WANDBOX_COMPILERS = {
  python: ['cpython-3.14.10', 'cpython-3.10.22', 'cpython-3.12.16'],
  c: ['gcc-13.2.0-c', 'gcc-12.3.0-c']
};

const MAX_RESPONSE_BYTES = 1000000;
const TOTAL_BUDGET_MS = 8500;
const GODBOLT_TIMEOUT_MS = 5000;
const JUDGE0_TIMEOUT_MS = 3500;
const WANDBOX_TIMEOUT_MS = 3000;
const MIN_ATTEMPT_MS = 1500;
const BREAKER_COOLDOWN_MS = 60000;
const CACHE_TTL_MS = 5 * 60 * 1000;
const CACHE_MAX_ENTRIES = 200;
const CACHE_MAX_OUTPUT_CHARS = 8000;
const NON_DETERMINISTIC_RE = /\b(?:random|secrets|uuid|datetime|time|clock|gettimeofday|rand|srand|arc4random|urandom|localtime|gmtime)\b/;
const WANDBOX_INFRA_ERROR_RE = /OCI runtime error|crun:|catatonit:|Unknown compiler/i;
const ANSI_ESCAPE_RE = /\x1B\[[0-9;?]*[ -/]*[@-~]/g;

const resultCache = new Map();
const breakerUntil = new Map();

function resetCompilerState() {
  resultCache.clear();
  breakerUntil.clear();
}

function isTimeoutError(error) {
  return Boolean(error && (error.name === 'TimeoutError' || error.name === 'AbortError'));
}

function isCacheableCode(code) {
  return !NON_DETERMINISTIC_RE.test(code);
}

function makeCacheKey(language, code, stdin) {
  return crypto.createHash('sha256').update(`${language}\0${code}\0${stdin}`).digest('hex');
}

function readCache(key, nowMs) {
  const entry = resultCache.get(key);
  if (!entry) return null;
  if (entry.expiresAt <= nowMs) {
    resultCache.delete(key);
    return null;
  }
  // Đưa entry vừa dùng về cuối Map để giữ thứ tự LRU đơn giản
  resultCache.delete(key);
  resultCache.set(key, entry);
  return entry.result;
}

function writeCache(key, result, nowMs) {
  if (!['COMPLETED', 'COMPILE_ERROR'].includes(result.status)) return;
  if (typeof result.output !== 'string' || result.output.length > CACHE_MAX_OUTPUT_CHARS) return;
  if (resultCache.size >= CACHE_MAX_ENTRIES && !resultCache.has(key)) {
    const oldestKey = resultCache.keys().next().value;
    if (oldestKey !== undefined) resultCache.delete(oldestKey);
  }
  resultCache.set(key, { result: { ...result }, expiresAt: nowMs + CACHE_TTL_MS });
}

function isProviderCoolingDown(name, nowMs) {
  const until = breakerUntil.get(name) || 0;
  if (until <= nowMs) {
    if (until > 0) breakerUntil.delete(name);
    return false;
  }
  return true;
}

function tripBreaker(name, nowMs) {
  breakerUntil.set(name, nowMs + BREAKER_COOLDOWN_MS);
}

function clearBreaker(name) {
  breakerUntil.delete(name);
}

function normalizeOutput(stdout, stderr, fallbackMsg = '(Chương trình không có output)') {
  return [stdout, stderr].filter(Boolean).join('\n') || fallbackMsg;
}

function stripAnsi(value) {
  return String(value ?? '').replace(ANSI_ESCAPE_RE, '');
}

function joinGodboltLines(items) {
  if (!Array.isArray(items)) return '';
  return stripAnsi(items.map(item => (item && typeof item.text === 'string' ? item.text : '')).join('\n'));
}

function encodeBase64(value) {
  return Buffer.from(String(value ?? ''), 'utf8').toString('base64');
}

function decodeBase64(value) {
  if (typeof value !== 'string' || !value) return '';
  return Buffer.from(value, 'base64').toString('utf8');
}

async function runWithGodbolt({ language, code, stdin }, fetchImpl, start, timeoutMs) {
  const compiler = GODBOLT_COMPILERS[language];
  const response = await fetchImpl(`${GODBOLT_BASE_URL}/${compiler}/compile`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Accept: 'application/json'
    },
    body: JSON.stringify({
      source: code,
      options: {
        userArguments: '',
        executeParameters: { args: '', stdin },
        compilerOptions: { executorRequest: true }
      }
    }),
    signal: AbortSignal.timeout(timeoutMs)
  });
  if (!response.ok) throw new Error(`Godbolt HTTP ${response.status || 'error'}`);
  const raw = await response.text();
  if (raw.length > MAX_RESPONSE_BYTES) throw new Error('Kết quả vượt giới hạn.');
  const data = JSON.parse(raw);

  if (data?.timedOut === true || data?.buildResult?.timedOut === true) {
    return {
      success: false,
      status: 'TIMEOUT',
      stdout: joinGodboltLines(data.stdout),
      stderr: joinGodboltLines(data.stderr),
      exitCode: null,
      output: 'Chương trình chạy quá thời gian giới hạn. Vui lòng kiểm tra vòng lặp.',
      executionTimeMs: Date.now() - start,
      engine: 'Godbolt Cloud Sandbox'
    };
  }

  const didExecute = data?.didExecute === true;
  if (!didExecute) {
    const buildCode = data?.buildResult && typeof data.buildResult.code === 'number' ? data.buildResult.code : NaN;
    if (Number.isInteger(buildCode) && buildCode !== 0) {
      const stderr = joinGodboltLines(data.buildResult.stderr) || joinGodboltLines(data.stderr);
      return {
        success: false,
        status: 'COMPILE_ERROR',
        stdout: '',
        stderr,
        exitCode: buildCode,
        output: normalizeOutput('', stderr, 'Lỗi biên dịch.'),
        executionTimeMs: Date.now() - start,
        engine: 'Godbolt Cloud Sandbox'
      };
    }
    throw new Error('Phản hồi Godbolt thiếu trạng thái thực thi hợp lệ.');
  }

  if (typeof data.code !== 'number' || !Number.isInteger(data.code)) {
    throw new Error('Thiếu mã kết thúc Godbolt hợp lệ.');
  }
  const exitCode = data.code;
  const stdout = joinGodboltLines(data.stdout);
  const stderr = joinGodboltLines(data.stderr);
  const status = exitCode === 0 ? 'COMPLETED' : 'RUNTIME_ERROR';
  return {
    success: status === 'COMPLETED',
    status,
    stdout,
    stderr,
    exitCode,
    output: normalizeOutput(stdout, stderr),
    executionTimeMs: Date.now() - start,
    engine: 'Godbolt Cloud Sandbox'
  };
}

async function runWithJudge0({ language, code, stdin }, fetchImpl, start, timeoutMs) {
  const response = await fetchImpl(JUDGE0_URL, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      source_code: encodeBase64(code),
      language_id: JUDGE0_LANGUAGE_IDS[language],
      stdin: encodeBase64(stdin),
      cpu_time_limit: 5,
      wall_time_limit: 8
    }),
    signal: AbortSignal.timeout(timeoutMs)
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

  const stdout = decodeBase64(data.stdout);
  const compileOut = decodeBase64(data.compile_output);
  const runtimeErr = decodeBase64(data.stderr);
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

async function runWithWandboxCompiler({ compiler, code, stdin }, fetchImpl, start, timeoutMs) {
  const response = await fetchImpl(WANDBOX_URL, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ compiler, code, stdin }),
    signal: AbortSignal.timeout(timeoutMs)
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

async function executeCode({ language, code, stdin = '' }, fetchImpl = fetch, options = {}) {
  if (!['python', 'c'].includes(language) || typeof code !== 'string' || !code.trim() ||
      code.length > 50000 || typeof stdin !== 'string' || stdin.length > 10000) {
    throw Object.assign(new Error('Ngôn ngữ hoặc mã nguồn/stdin không hợp lệ.'), { statusCode: 400 });
  }

  const nowFn = typeof options.now === 'function' ? options.now : Date.now;
  const useCache = options.useCache ?? (fetchImpl === fetch);
  const useBreaker = options.useBreaker ?? (fetchImpl === fetch);

  const start = nowFn();
  const canCache = useCache && isCacheableCode(code);
  const cacheKey = canCache ? makeCacheKey(language, code, stdin) : null;
  if (cacheKey) {
    const cached = readCache(cacheKey, start);
    if (cached) {
      return { ...cached, cached: true, executionTimeMs: Math.max(0, nowFn() - start) };
    }
  }

  const deadline = start + TOTAL_BUDGET_MS;
  let sawTimeout = false;

  // Nếu cả 3 tầng đều đang trong thời gian tạm nghỉ thì bỏ qua breaker để tránh tự khóa cứng
  const godboltDown = useBreaker && isProviderCoolingDown('godbolt', start);
  const judge0Down = useBreaker && isProviderCoolingDown('judge0', start);
  const wandboxDown = useBreaker && isProviderCoolingDown('wandbox', start);
  const ignoreBreaker = godboltDown && judge0Down && wandboxDown;

  // 1. Ưu tiên Compiler Explorer / Godbolt (ổn định, ~0.5-1.1s cho Python 3.12 và C GCC 13.2)
  if (!godboltDown || ignoreBreaker) {
    try {
      const remaining = deadline - nowFn();
      const result = await runWithGodbolt({ language, code, stdin }, fetchImpl, start, Math.min(GODBOLT_TIMEOUT_MS, Math.max(MIN_ATTEMPT_MS, remaining)));
      if (useBreaker) clearBreaker('godbolt');
      if (cacheKey) writeCache(cacheKey, result, nowFn());
      return result;
    } catch (error) {
      if (isTimeoutError(error)) {
        // Không mở circuit breaker vì có thể do vòng lặp vô hạn của học viên; cắt sớm để tránh chờ hết 8.5s
        return {
          success: false,
          status: 'TIMEOUT',
          stdout: '',
          stderr: '',
          exitCode: null,
          output: 'Chương trình chạy quá thời gian chờ hoặc gặp vòng lặp vô hạn. Vui lòng kiểm tra lại và thử lại.',
          executionTimeMs: Math.max(0, nowFn() - start),
          engine: 'Godbolt Cloud Sandbox'
        };
      }
      if (useBreaker) tripBreaker('godbolt', nowFn());
    }
  }

  // 2. Dự phòng sang Judge0 CE nếu Godbolt gặp lỗi hạ tầng
  if (!judge0Down || ignoreBreaker) {
    try {
      const remaining = deadline - nowFn();
      if (remaining >= MIN_ATTEMPT_MS) {
        const result = await runWithJudge0({ language, code, stdin }, fetchImpl, start, Math.min(JUDGE0_TIMEOUT_MS, remaining));
        if (useBreaker) clearBreaker('judge0');
        if (cacheKey) writeCache(cacheKey, result, nowFn());
        return result;
      }
    } catch (error) {
      if (isTimeoutError(error)) {
        sawTimeout = true;
      } else if (useBreaker) {
        tripBreaker('judge0', nowFn());
      }
    }
  }

  // 3. Dự phòng cuối sang Wandbox trong ngân sách thời gian còn lại (tránh vượt timeout Vercel 10s)
  if (!wandboxDown || ignoreBreaker) {
    let wandboxSawInfraError = false;
    let wandboxSawTimeout = false;
    for (const compiler of WANDBOX_COMPILERS[language]) {
      const remaining = deadline - nowFn();
      if (remaining < MIN_ATTEMPT_MS) break;
      try {
        const result = await runWithWandboxCompiler({ compiler, code, stdin }, fetchImpl, start, Math.min(WANDBOX_TIMEOUT_MS, remaining));
        if (useBreaker) clearBreaker('wandbox');
        if (cacheKey) writeCache(cacheKey, result, nowFn());
        return result;
      } catch (error) {
        if (isTimeoutError(error)) {
          sawTimeout = true;
          wandboxSawTimeout = true;
        } else {
          wandboxSawInfraError = true;
        }
      }
    }
    if (useBreaker && wandboxSawInfraError && !wandboxSawTimeout) {
      tripBreaker('wandbox', nowFn());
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
    executionTimeMs: Math.max(0, nowFn() - start),
    engine: 'Cloud Sandbox'
  };
}

module.exports = { executeCode, resetCompilerState, GODBOLT_COMPILERS, JUDGE0_LANGUAGE_IDS, WANDBOX_COMPILERS };
