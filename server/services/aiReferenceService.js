/**
 * MODULE: aiReferenceService.js
 * MÔ TẢ: Chuẩn hóa, ánh xạ và bảo đảm nguồn tham khảo cho cả Gia sư AI và Trình soạn câu hỏi AI Admin.
 */

const OFFICIAL_DOCS = {
  python: [
    {
      keywords: ['print', 'input', 'int(', 'float(', 'str(', 'type(', 'ép kiểu', 'casting', 'nhập xuất', 'built-in', 'len('],
      title: 'Python Docs — Built-in Functions',
      detail: 'Đặc tả các hàm chuẩn như print(), input(), int(), str(), len(), type()',
      url: 'https://docs.python.org/3/library/functions.html'
    },
    {
      keywords: ['if', 'elif', 'else', 'for', 'while', 'range', 'break', 'continue', 'vòng lặp', 'điều kiện', 'rẽ nhánh', 'indentation', 'thụt lề', 'luồng'],
      title: 'Python Tutorial — More Control Flow Tools',
      detail: 'Cấu trúc rẽ nhánh if/elif/else, vòng lặp for/while, range(), break và continue',
      url: 'https://docs.python.org/3/tutorial/controlflow.html'
    },
    {
      keywords: ['def', 'return', 'lambda', 'hàm', 'function', 'tham số', 'đối số', 'scope'],
      title: 'Python Tutorial — Defining Functions',
      detail: 'Định nghĩa hàm bằng def, câu lệnh return và cơ chế truyền tham số',
      url: 'https://docs.python.org/3/tutorial/controlflow.html#defining-functions'
    },
    {
      keywords: ['list', 'dict', 'dictionary', 'tuple', 'set', 'append', 'pop', 'cấu trúc dữ liệu', 'danh sách', 'từ điển'],
      title: 'Python Tutorial — Data Structures',
      detail: 'Thao tác với List, Tuple, Set và Dictionary (Key-Value)',
      url: 'https://docs.python.org/3/tutorial/datastructures.html'
    },
    {
      keywords: ['string', 'chuỗi', 'f-string', 'split', 'join', 'replace', 'slice', 'văn bản'],
      title: 'Python Library — Text Sequence Type (str)',
      detail: 'Xử lý chuỗi ký tự str, cắt chuỗi và các phương thức định dạng chuỗi',
      url: 'https://docs.python.org/3/library/stdtypes.html#text-sequence-type-str'
    },
    {
      keywords: ['try', 'except', 'finally', 'raise', 'ngoại lệ', 'exception', 'error', 'valueerror', 'typeerror'],
      title: 'Python Tutorial — Errors and Exceptions',
      detail: 'Bắt và xử lý ngoại lệ với khối try/except/else/finally và raise',
      url: 'https://docs.python.org/3/tutorial/errors.html'
    },
    {
      keywords: ['with', 'open(', 'file', 'đọc file', 'ghi file', 'tập tin'],
      title: 'Python Tutorial — Reading and Writing Files',
      detail: 'Mở, đọc và ghi tệp tin an toàn bằng context manager with open()',
      url: 'https://docs.python.org/3/tutorial/inputoutput.html#reading-and-writing-files'
    },
    {
      keywords: ['class', 'object', 'oop', '__init__', 'self', 'hướng đối tượng', 'kế thừa'],
      title: 'Python Tutorial — Classes',
      detail: 'Khai báo lớp class, hàm khởi tạo __init__ và lập trình hướng đối tượng',
      url: 'https://docs.python.org/3/tutorial/classes.html'
    },
    {
      keywords: ['import', 'module', 'math', 'random', 'thư viện'],
      title: 'Python Tutorial — Modules',
      detail: 'Nạp và tái sử dụng các module trong thư viện chuẩn Python',
      url: 'https://docs.python.org/3/tutorial/modules.html'
    },
    {
      keywords: ['biến', 'variable', 'toán tử', 'số', 'bool', 'true', 'false', 'and', 'or', 'not', 'hello'],
      title: 'Python Tutorial — An Informal Introduction to Python',
      detail: 'Cú pháp cơ bản, biến số, toán tử và kiểu dữ liệu nền tảng trong Python',
      url: 'https://docs.python.org/3/tutorial/introduction.html'
    }
  ],
  c: [
    {
      keywords: ['printf', 'scanf', 'stdio', 'specifier', 'định dạng', '%d', '%f', '%c', '%s', 'nhập xuất', 'hello'],
      title: 'cppreference C — Standard Input/Output (stdio.h)',
      detail: 'Chuẩn nhập xuất printf(), scanf() và các mã định dạng format specifiers',
      url: 'https://en.cppreference.com/w/c/io'
    },
    {
      keywords: ['if', 'else', 'switch', 'case', 'rẽ nhánh', 'điều kiện'],
      title: 'cppreference C — Selection Statements',
      detail: 'Câu lệnh điều kiện rẽ nhánh if-else và switch-case theo chuẩn ISO C',
      url: 'https://en.cppreference.com/w/c/language/if'
    },
    {
      keywords: ['for', 'while', 'do', 'break', 'continue', 'vòng lặp'],
      title: 'cppreference C — Iteration Statements',
      detail: 'Cấu trúc vòng lặp for, while, do-while và lệnh điều hướng break/continue',
      url: 'https://en.cppreference.com/w/c/language/for'
    },
    {
      keywords: ['function', 'hàm', 'return', 'void', 'tham trị', 'prototype'],
      title: 'cppreference C — Functions',
      detail: 'Khai báo nguyên mẫu, định nghĩa hàm và cơ chế trả về giá trị trong C',
      url: 'https://en.cppreference.com/w/c/language/functions'
    },
    {
      keywords: ['con trỏ', 'pointer', 'null', 'địa chỉ', 'toán tử &', 'int *', 'char *', 'dereference'],
      title: 'cppreference C — Pointer Declarations',
      detail: 'Địa chỉ bộ nhớ, toán tử & / * và quy tắc an toàn với con trỏ NULL',
      url: 'https://en.cppreference.com/w/c/language/pointer'
    },
    {
      keywords: ['malloc', 'calloc', 'realloc', 'free', 'bộ nhớ động', 'heap', 'stdlib'],
      title: 'cppreference C — Dynamic Memory Management',
      detail: 'Cấp phát và giải phóng vùng nhớ động với malloc(), calloc(), free()',
      url: 'https://en.cppreference.com/w/c/memory'
    },
    {
      keywords: ['string.h', 'strlen', 'strcpy', 'strcmp', 'strcat', 'chuỗi', '\\0'],
      title: 'cppreference C — Null-terminated Byte Strings',
      detail: 'Chuỗi ký tự kết thúc bằng null (\\0) và các hàm thư viện <string.h>',
      url: 'https://en.cppreference.com/w/c/string/byte'
    },
    {
      keywords: ['mảng', 'array', 'chỉ số', '[]'],
      title: 'cppreference C — Array Declarations',
      detail: 'Khai báo mảng, chỉ số bắt đầu từ 0 và vùng nhớ liên tiếp trong C',
      url: 'https://en.cppreference.com/w/c/language/array'
    },
    {
      keywords: ['struct', 'typedef', '->', 'bản ghi'],
      title: 'cppreference C — Struct Declarations',
      detail: 'Kiểu dữ liệu cấu trúc struct, typedef và truy cập qua toán tử (.) hoặc (->)',
      url: 'https://en.cppreference.com/w/c/language/struct'
    },
    {
      keywords: ['int', 'float', 'double', 'char', 'sizeof', 'biến', 'kiểu', 'toán tử'],
      title: 'cppreference C — Types & Expressions',
      detail: 'Kiểu dữ liệu cơ bản, kích thước bộ nhớ và toán tử theo tiêu chuẩn ISO C',
      url: 'https://en.cppreference.com/w/c/language/types'
    }
  ]
};

const CODELINGO_CURRICULUM = {
  python: [
    {
      chapter: 'Chương 1: Biến số & Nhập xuất (py_ch1)',
      keywords: ['print', 'input', 'biến', 'ép kiểu', 'casting', 'int(', 'float(', 'str(', 'hello', 'kiểu dữ liệu']
    },
    {
      chapter: 'Chương 2: Điều khiển luồng (py_ch2)',
      keywords: ['if', 'elif', 'else', 'thụt lề', 'indentation', 'so sánh', 'logic', 'and', 'or', 'not', 'rẽ nhánh']
    },
    {
      chapter: 'Chương 3: Vòng lặp siêu tốc (py_ch3)',
      keywords: ['for', 'while', 'range', 'break', 'continue', 'vòng lặp']
    },
    {
      chapter: 'Chương 4: Hàm và Đóng gói logic (py_ch4)',
      keywords: ['def', 'return', 'hàm', 'tham số', 'module', 'import']
    },
    {
      chapter: 'Chương 5: Cấu trúc dữ liệu (py_ch5)',
      keywords: ['list', 'dict', 'tuple', 'set', 'danh sách', 'từ điển', 'cấu trúc dữ liệu']
    },
    {
      chapter: 'Chương 6: Bắt lỗi & Xử lý Ngoại lệ (py_ch6)',
      keywords: ['try', 'except', 'finally', 'raise', 'ngoại lệ', 'lỗi']
    },
    {
      chapter: 'Chương 7: Hướng đối tượng OOP & Đọc ghi File (py_ch7)',
      keywords: ['class', 'object', 'oop', 'self', '__init__', 'with', 'open', 'file']
    }
  ],
  c: [
    {
      chapter: 'Chương 1: Cú pháp & Khai báo C (c_ch1)',
      keywords: ['printf', 'scanf', 'stdio', 'main', 'specifier', '%d', '%f', '%s', 'biến', 'hello', 'cú pháp']
    },
    {
      chapter: 'Chương 2: Điều khiển luồng trong C (c_ch2)',
      keywords: ['if', 'else', 'switch', 'case', 'for', 'while', 'do', 'break', 'continue', 'vòng lặp', 'rẽ nhánh']
    },
    {
      chapter: 'Chương 3: Hàm & Cơ chế truyền tham số (c_ch3)',
      keywords: ['hàm', 'function', 'return', 'void', 'tham trị', 'tham chiếu']
    },
    {
      chapter: 'Chương 4: Mảng & Chuỗi ký tự (c_ch4)',
      keywords: ['mảng', 'array', 'chuỗi', 'string', 'strlen', 'strcpy', '\\0']
    },
    {
      chapter: 'Chương 5: Con trỏ & Quản lý bộ nhớ (c_ch5)',
      keywords: ['con trỏ', 'pointer', 'malloc', 'calloc', 'free', 'null', 'địa chỉ']
    },
    {
      chapter: 'Chương 6: Cấu trúc Struct & Bản ghi (c_ch6)',
      keywords: ['struct', 'typedef', '->', 'bản ghi']
    }
  ]
};

function normalizeLangKey(language) {
  return String(language || '').trim().toLowerCase() === 'c' ? 'c' : 'python';
}

function sanitizeUrl(rawUrl) {
  if (typeof rawUrl !== 'string') return '';
  const cleaned = rawUrl.trim().replace(/[).,;]+$/, '');
  if (!cleaned) return '';
  try {
    const parsed = new URL(cleaned);
    if (parsed.protocol === 'http:' || parsed.protocol === 'https:') {
      return parsed.toString();
    }
  } catch (_) {}
  return '';
}

function buildSearchCorpus(parts) {
  return parts.filter(Boolean).join(' \n ').toLowerCase();
}

function scoreMatches(corpus, keywords) {
  let score = 0;
  for (const kw of keywords) {
    const lowerKw = kw.toLowerCase();
    const matched = /^[a-z0-9_]{1,3}$/.test(lowerKw)
      ? new RegExp(`\\b${lowerKw}\\b`).test(corpus)
      : corpus.includes(lowerKw);
    if (matched) {
      score += kw.length >= 5 ? 2 : 1;
    }
  }
  return score;
}

/**
 * Ánh xạ ngữ cảnh câu hỏi / code sang danh sách tài liệu tham khảo chính xác theo ngôn ngữ & chủ đề.
 */
function suggestReferenceCatalog({ language = 'Python', topic = '', questionText = '', codeSnippet = '', explanation = '', followUpQuestion = '' } = {}) {
  const langKey = normalizeLangKey(language);
  const langLabel = langKey === 'c' ? 'C' : 'Python';
  const corpus = buildSearchCorpus([topic, questionText, codeSnippet, explanation, followUpQuestion]);

  const docs = OFFICIAL_DOCS[langKey] || [];
  const rankedDocs = docs
    .map(item => ({ item, score: scoreMatches(corpus, item.keywords) }))
    .filter(x => x.score > 0)
    .sort((a, b) => b.score - a.score)
    .slice(0, 2)
    .map(({ item }) => ({
      title: item.title,
      detail: item.detail,
      url: item.url,
      type: 'OFFICIAL_DOC'
    }));

  if (!rankedDocs.length) {
    rankedDocs.push(langKey === 'c'
      ? {
          title: 'cppreference C Reference (ISO C99/C11)',
          detail: 'Tài liệu đặc tả cú pháp và thư viện chuẩn ngôn ngữ C',
          url: 'https://en.cppreference.com/w/c',
          type: 'OFFICIAL_DOC'
        }
      : {
          title: 'Python 3 Official Documentation',
          detail: 'Tài liệu hướng dẫn và tham chiếu chuẩn ngôn ngữ Python 3',
          url: 'https://docs.python.org/3/',
          type: 'OFFICIAL_DOC'
        }
    );
  }

  const chapters = CODELINGO_CURRICULUM[langKey] || [];
  const matchedChapter = chapters
    .map(ch => ({ ch, score: scoreMatches(corpus, ch.keywords) }))
    .filter(x => x.score > 0)
    .sort((a, b) => b.score - a.score)[0];

  const curriculumRef = matchedChapter
    ? {
        title: `Cẩm nang CodeLingo (${langLabel}) — ${matchedChapter.ch.chapter}`,
        detail: 'Đối chiếu lý thuyết và ví dụ chuẩn trong lộ trình học CodeLingo',
        url: '',
        type: 'CURRICULUM'
      }
    : {
        title: `Giáo trình lý thuyết CodeLingo (${langLabel})`,
        detail: 'Hệ thống kiến thức nền tảng và quy chuẩn bài tập CodeLingo',
        url: '',
        type: 'CURRICULUM'
      };

  return [...rankedDocs, curriculumRef];
}

function buildSuggestedReferencesPromptBlock(context) {
  const suggested = suggestReferenceCatalog(context);
  return suggested.map(s => `- ${s.title}${s.url ? ` (${s.url})` : ''}: ${s.detail}`).join('\n');
}

function summarizeSourceExcerpt(sourceText = '') {
  const lines = String(sourceText || '')
    .split(/\r?\n/)
    .map(l => l.trim())
    .filter(Boolean);
  if (!lines.length) return '';
  const heading = lines.find(l => l.startsWith('#') || l.length <= 90) || lines[0];
  return heading.replace(/^#+\s*/, '').slice(0, 140);
}

function normalizeSourceItem(raw, fallbackType = 'OFFICIAL_DOC') {
  if (!raw) return null;
  if (typeof raw === 'string') {
    const trimmed = raw.trim();
    if (!trimmed) return null;
    const urlMatch = trimmed.match(/https?:\/\/[^\s)]+/);
    const url = urlMatch ? sanitizeUrl(urlMatch[0]) : '';
    const title = trimmed.replace(urlMatch?.[0] || '', '').replace(/[()\-:–]+$/g, '').trim() || url || 'Tài liệu tham khảo';
    return {
      title: title.slice(0, 160),
      detail: '',
      url,
      type: url ? 'OFFICIAL_DOC' : fallbackType
    };
  }
  if (typeof raw !== 'object') return null;
  const title = typeof raw.title === 'string' ? raw.title.trim().slice(0, 160) : (typeof raw.name === 'string' ? raw.name.trim().slice(0, 160) : '');
  const detail = typeof raw.detail === 'string'
    ? raw.detail.trim().slice(0, 260)
    : (typeof raw.note === 'string' ? raw.note.trim().slice(0, 260) : (typeof raw.section === 'string' ? raw.section.trim().slice(0, 260) : ''));
  const url = sanitizeUrl(raw.url || raw.link || '');
  const allowedTypes = new Set(['USER_DOCUMENT', 'OFFICIAL_DOC', 'CURRICULUM']);
  const type = allowedTypes.has(raw.type)
    ? raw.type
    : (url ? 'OFFICIAL_DOC' : fallbackType);
  if (!title && !url) return null;
  return {
    title: title || url,
    detail,
    url,
    type
  };
}

function deduplicateSources(sources, limit = 4) {
  const seen = new Set();
  const result = [];
  for (const item of sources) {
    if (!item) continue;
    const key = `${item.title.toLowerCase()}|${(item.url || '').toLowerCase()}`;
    if (seen.has(key)) continue;
    seen.add(key);
    result.push(item);
    if (result.length >= limit) break;
  }
  return result;
}

/**
 * Bảo đảm mỗi câu hỏi Admin tạo bằng AI đều có danh sách nguồn `sources` hợp lệ
 * và có dòng dẫn nguồn rõ ràng trong `explanation` (tồn tại bền vững khi xuất bản DB).
 */
function normalizeQuestionSources({
  rawSources,
  language = 'Python',
  topic = '',
  questionText = '',
  codeSnippet = '',
  explanation = '',
  sourceText = '',
  sourceName = ''
} = {}) {
  const cleanedRaw = (Array.isArray(rawSources) ? rawSources : (rawSources ? [rawSources] : []))
    .map(item => normalizeSourceItem(item, sourceText ? 'USER_DOCUMENT' : 'OFFICIAL_DOC'))
    .filter(Boolean);

  const catalogSuggestions = suggestReferenceCatalog({
    language,
    topic,
    questionText,
    codeSnippet,
    explanation
  });

  const combined = [];
  if (sourceText && sourceText.trim()) {
    const cleanName = typeof sourceName === 'string' && sourceName.trim()
      ? sourceName.trim().slice(0, 140)
      : 'Tài liệu nguồn Admin cung cấp';
    const hasDocFromAi = cleanedRaw.some(s => (
      s.title.toLowerCase().includes(cleanName.toLowerCase()) ||
      (!s.url && !/không hợp lệ|lỗi/i.test(s.detail || ''))
    ));
    if (!cleanedRaw.some(s => s.title.toLowerCase().includes(cleanName.toLowerCase())) && (!hasDocFromAi || sourceName)) {
      const excerpt = summarizeSourceExcerpt(sourceText);
      combined.push({
        title: cleanName,
        detail: excerpt ? `Trích xuất từ nội dung: "${excerpt}"` : 'Trích xuất trực tiếp từ nội dung văn bản/file nguồn do Admin cung cấp',
        url: '',
        type: 'USER_DOCUMENT'
      });
    }
    cleanedRaw.forEach(s => {
      combined.push(!s.url ? { ...s, type: 'USER_DOCUMENT' } : s);
    });
    // Bổ sung 1 nguồn tài liệu chuẩn hoặc giáo trình nếu cần kiểm chứng thêm
    if (combined.length < 2) {
      combined.push(catalogSuggestions[0]);
    }
  } else {
    combined.push(...cleanedRaw);
    if (!combined.length || !combined.some(s => s.url)) {
      combined.push(...catalogSuggestions);
    } else if (!combined.some(s => s.type === 'CURRICULUM' || /codelingo/i.test(s.title))) {
      const curriculumItem = catalogSuggestions.find(s => s.type === 'CURRICULUM');
      if (curriculumItem) combined.push(curriculumItem);
    }
  }

  return deduplicateSources(combined, 4);
}

function formatQuestionSourcesForExplanation(sources = []) {
  if (!Array.isArray(sources) || !sources.length) return '';
  const lines = sources.map(s => {
    const detailPart = s.detail ? ` — ${s.detail}` : '';
    const urlPart = s.url ? ` (${s.url})` : '';
    return `• ${s.title}${detailPart}${urlPart}`;
  });
  return `📚 Nguồn tham khảo:\n${lines.join('\n')}`;
}

function ensureQuestionExplanationHasSources(explanation = '', sources = []) {
  const trimmed = String(explanation || '').trim();
  if (!sources.length) return trimmed;
  if (/nguồn tham khảo/i.test(trimmed)) return trimmed;
  const block = formatQuestionSourcesForExplanation(sources);
  return trimmed ? `${trimmed}\n\n${block}` : block;
}

/**
 * Rút trích URL / trích dẫn từ phản hồi Gia sư AI và bảo đảm luôn có mục "Nguồn tham khảo & kiểm chứng" kèm URL hợp lệ.
 */
function ensureExplainSources({
  tutorResponse = '',
  language = 'Python',
  questionText = '',
  codeSnippet = '',
  explanation = '',
  followUpQuestion = ''
} = {}) {
  const responseText = String(tutorResponse || '').trim();
  const catalog = suggestReferenceCatalog({
    language,
    questionText,
    codeSnippet,
    explanation,
    followUpQuestion
  });

  // Trích các đường dẫn có trong phản hồi của AI để tạo danh sách structured `sources`
  const extracted = [];
  const mdLinkRegex = /\[([^\]]+)\]\((https?:\/\/[^\s)]+)\)/g;
  let match;
  while ((match = mdLinkRegex.exec(responseText)) !== null) {
    const url = sanitizeUrl(match[2]);
    if (url) {
      extracted.push({
        title: match[1].trim().slice(0, 140),
        detail: 'Tài liệu được Gia sư AI trích dẫn trong câu trả lời',
        url,
        type: 'OFFICIAL_DOC'
      });
    }
  }

  const bareUrlRegex = /https?:\/\/[^\s)>]+/g;
  while ((match = bareUrlRegex.exec(responseText)) !== null) {
    const url = sanitizeUrl(match[0]);
    if (url && !extracted.some(e => e.url === url)) {
      const matchedKnown = catalog.find(c => c.url && url.startsWith(c.url.split('#')[0]));
      extracted.push({
        title: matchedKnown?.title || new URL(url).hostname,
        detail: matchedKnown?.detail || 'Liên kết tham khảo từ Gia sư AI',
        url,
        type: 'OFFICIAL_DOC'
      });
    }
  }

  const finalSources = deduplicateSources([...extracted, ...catalog], 3);

  const hasSourceHeading = /nguồn tham khảo/i.test(responseText);
  const hasRealUrl = /https?:\/\/[^\s)>]+/i.test(responseText);

  let finalText = responseText;
  if (!hasSourceHeading || !hasRealUrl) {
    const formattedLines = finalSources.map(s => (
      s.url
        ? `- [${s.title}](${s.url}) — ${s.detail}`
        : `- **${s.title}** — ${s.detail}`
    ));
    if (!hasSourceHeading) {
      finalText = `${finalText}\n\n📚 **Nguồn tham khảo & kiểm chứng:**\n${formattedLines.join('\n')}`;
    } else {
      finalText = `${finalText}\n${formattedLines.join('\n')}`;
    }
  }

  return {
    tutorResponse: finalText.trim(),
    sources: finalSources
  };
}

module.exports = {
  suggestReferenceCatalog,
  buildSuggestedReferencesPromptBlock,
  normalizeQuestionSources,
  ensureQuestionExplanationHasSources,
  ensureExplainSources,
  sanitizeUrl
};
