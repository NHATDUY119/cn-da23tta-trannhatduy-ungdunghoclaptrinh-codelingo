const express = require('express');
const { verifyToken, requireRole } = require('../middleware/authMiddleware');
const {
  buildSuggestedReferencesPromptBlock,
  normalizeQuestionSources,
  ensureQuestionExplanationHasSources,
  ensureExplainSources
} = require('../services/aiReferenceService');
require('dotenv').config();

const router = express.Router();

// ============================================================================
// FILE: aiRoutes.js
// MÔ TẢ: Tích hợp Google Gemini AI - Trợ lý Soạn câu hỏi & Luyện tập thông minh
// ============================================================================

const CANDIDATE_MODELS = [
  'gemini-3.5-flash-lite',
  'gemini-3.1-flash-lite',
  'gemini-flash-lite-latest',
  'gemini-2.5-flash-lite'
];

function parseAiJsonPayload(rawText) {
  const cleanJson = String(rawText || '').replace(/```json/gi, '').replace(/```/g, '').trim();
  try {
    return JSON.parse(cleanJson);
  } catch (parseErr) {
    const arrStart = cleanJson.indexOf('[');
    const arrEnd = cleanJson.lastIndexOf(']');
    const objStart = cleanJson.indexOf('{');
    const objEnd = cleanJson.lastIndexOf('}');
    if (arrStart !== -1 && arrEnd > arrStart) {
      return JSON.parse(cleanJson.slice(arrStart, arrEnd + 1));
    }
    if (objStart !== -1 && objEnd > objStart) {
      return JSON.parse(cleanJson.slice(objStart, objEnd + 1));
    }
    throw parseErr;
  }
}

async function callGeminiJson(apiKey, systemPrompt, maxOutputTokens = 4000) {
  const aiDeadline = Date.now() + 8500;
  let rawText = null;
  let lastFinishReason = null;
  for (const model of CANDIDATE_MODELS) {
    const remaining = aiDeadline - Date.now();
    if (remaining < 1500) break;
    try {
      const apiUrl = `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`;
      const response = await fetch(apiUrl, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', 'x-goog-api-key': apiKey },
        body: JSON.stringify({
          contents: [{ role: 'user', parts: [{ text: systemPrompt }] }],
          generationConfig: {
            temperature: 0.7,
            maxOutputTokens,
            responseMimeType: 'application/json'
          }
        }),
        signal: AbortSignal.timeout(Math.min(4500, remaining))
      });
      const data = await response.json();
      if (!response.ok) {
        console.warn(`[Gemini Warn] Model ${model} trả về lỗi ${response.status}: ${data.error?.message}. Đang thử model tiếp theo...`);
        continue;
      }
      const candidate = data.candidates?.[0];
      lastFinishReason = candidate?.finishReason || null;
      const parts = candidate?.content?.parts || [];
      rawText = parts.filter(p => p.text && !p.thought).map(p => p.text).join('\n').trim();
      if (rawText) {
        console.log(`[Gemini Success] Đã sinh đề thành công qua model: ${model}`);
        break;
      }
    } catch (err) {
      console.warn(`[Gemini Error] Lỗi khi gọi model ${model}: ${err.message}. Đang thử model tiếp theo...`);
    }
  }
  return { rawText, lastFinishReason };
}

/**
 * SINH CÂU HỎI TRÒ CHƠI (Đoán nhanh Output / Săn lỗi Code) BẰNG AI (POST /api/ai/generate-game-questions)
 * Yêu cầu quyền ADMIN
 */
router.post('/generate-game-questions', verifyToken, requireRole('ADMIN'), async (req, res) => {
  const {
    gameType: rawGameType = 'rush',
    language: rawLanguage = 'python',
    topic = '',
    level: rawLevel = 1,
    count: rawCount = 3,
    excludeCodes = []
  } = req.body || {};

  const gameType = String(rawGameType).toLowerCase().replace(/[-_]/g, '');
  const normGame = gameType === 'rush' || gameType === 'outputrush' ? 'rush' : gameType === 'bughunt' ? 'bughunt' : null;
  const normLang = ['python', 'c'].includes(String(rawLanguage).toLowerCase()) ? String(rawLanguage).toLowerCase() : null;
  if (!normGame || !normLang) {
    return res.status(400).json({ success: false, error: 'Loại trò chơi hoặc ngôn ngữ không hợp lệ.' });
  }

  const count = Math.min(Math.max(parseInt(rawCount, 10) || 1, 1), 10);
  const level = Math.min(Math.max(parseInt(rawLevel, 10) || 1, 1), 3);
  const cleanTopic = typeof topic === 'string' && topic.trim() ? topic.trim().slice(0, 500) : (normLang === 'c' ? 'Cú pháp cơ bản ngôn ngữ C' : 'Cú pháp cơ bản Python');
  const langLabel = normLang === 'c' ? 'C (chuẩn C11, có #include <stdio.h> và int main())' : 'Python 3';
  const cleanExclude = Array.isArray(excludeCodes)
    ? excludeCodes.filter(c => typeof c === 'string' && c.trim()).map(c => c.trim().slice(0, 140)).slice(0, 20)
    : [];

  const apiKey = require('../config').geminiKey;
  if (!apiKey) return res.status(503).json({ success: false, error: 'Chưa cấu hình dịch vụ AI.' });

  const schemaPrompt = normGame === 'rush'
    ? `[
  {
    "code": "Đoạn mã ngắn gọn 2-8 dòng (dùng \\n xuống dòng) in ra kết quả rõ ràng",
    "answer": "Chuỗi output chính xác duy nhất mà đoạn code in ra (không thêm dấu ngoặc kép thừa)",
    "wrongAnswers": ["Đáp án nhiễu 1", "Đáp án nhiễu 2", "Đáp án nhiễu 3"],
    "level": ${level},
    "explanation": "Giải thích ngắn gọn bằng tiếng Việt vì sao ra kết quả này"
  }
]
Lưu ý bắt buộc cho Đoán nhanh Output:
- Code PHẢI biên dịch/chạy được không lỗi, không dùng input() / scanf() / số ngẫu nhiên.
- "wrongAnswers" PHẢI có đúng 3 chuỗi khác rỗng, khác nhau đôi một và KHÁC "answer".
- "answer" và "wrongAnswers" là chuỗi ngắn (1 dòng), đúng sát output thực tế.`
    : `[
  {
    "title": "Chủ đề ngắn gọn (2-5 từ)",
    "code": "Đoạn mã 3-8 dòng (dùng \\n xuống dòng) chứa ĐÚNG 1 dòng lỗi rõ ràng",
    "buggyLine": 2,
    "bugName": "Tên lỗi ngắn gọn bằng tiếng Việt",
    "level": ${level},
    "explanation": "Giải thích ngắn gọn vì sao dòng đó sai và cách sửa"
  }
]
Lưu ý bắt buộc cho Săn lỗi Code:
- Mỗi đoạn mã chỉ chứa ĐÚNG 1 lỗi cú pháp hoặc lỗi logic rõ ràng (dễ chỉ ra duy nhất 1 dòng gây lỗi).
- "buggyLine" là số nguyên đếm từ 1 (dòng đầu tiên của "code" là dòng 1) và không vượt quá tổng số dòng của "code".
- Các dòng khác trong code phải hợp lệ hoàn toàn.`;

  const levelDesc = level === 1 ? 'Cấp 1 (Dễ — cú pháp cơ bản)' : level === 2 ? 'Cấp 2 (Vừa — vòng lặp, hàm, chuỗi/mảng)' : 'Cấp 3 (Khó — bẫy logic, phạm vi biến, con trỏ/list)';
  const systemPrompt = `
Bạn là Giảng viên CNTT thiết kế ngân hàng câu hỏi minigame lập trình CodeLingo.
Hãy sinh đúng ${count} câu hỏi KHÁC NHAU cho trò chơi "${normGame === 'rush' ? 'Đoán nhanh Output' : 'Săn lỗi Code'}" bằng ${langLabel}.
- Chủ đề trọng tâm: ${cleanTopic}
- Độ khó: ${levelDesc}

Trả về duy nhất một mảng JSON hợp lệ (không kèm markdown hay lời dẫn) theo đúng cấu trúc:
${schemaPrompt}
${cleanExclude.length ? `
KHÔNG tạo đoạn mã trùng lặp hoặc quá giống với các mẫu đã có sau:
${cleanExclude.map((c, idx) => `${idx + 1}. ${c.replace(/\n/g, ' | ')}`).join('\n')}
` : ''}
`;

  const { rawText, lastFinishReason } = await callGeminiJson(apiKey, systemPrompt, 4000);
  if (!rawText) {
    return res.status(503).json({
      success: false,
      error: 'Hệ thống AI tạm thời chưa phản hồi kịp. Vui lòng thử lại sau ít giây.'
    });
  }

  try {
    const parsed = parseAiJsonPayload(rawText);
    const list = Array.isArray(parsed) ? parsed : (Array.isArray(parsed?.questions) ? parsed.questions : (parsed && typeof parsed === 'object' ? [parsed] : []));
    const valid = [];
    const prefix = normGame === 'rush' ? (normLang === 'c' ? 'c_ai_' : 'py_ai_') : (normLang === 'c' ? 'bh_c_ai_' : 'bh_py_ai_');
    const stamp = Date.now().toString(36);

    list.forEach((raw, idx) => {
      if (!raw || typeof raw !== 'object') return;
      const code = typeof raw.code === 'string' ? raw.code.replace(/\r\n/g, '\n').trim() : '';
      if (!code) return;
      const itemLevel = Math.min(Math.max(parseInt(raw.level, 10) || level, 1), 3);
      const explanation = typeof raw.explanation === 'string' ? raw.explanation.trim() : '';
      const id = `${prefix}${stamp}_${idx}`;

      if (normGame === 'rush') {
        const answer = raw.answer !== undefined && raw.answer !== null ? String(raw.answer).trim() : '';
        const wrongAnswers = Array.isArray(raw.wrongAnswers)
          ? raw.wrongAnswers.map(w => String(w ?? '').trim()).filter(Boolean)
          : [];
        if (!answer || wrongAnswers.length < 3) return;
        const uniqueWrongs = [];
        for (const w of wrongAnswers) {
          if (w !== answer && !uniqueWrongs.includes(w)) uniqueWrongs.push(w);
          if (uniqueWrongs.length === 3) break;
        }
        if (uniqueWrongs.length < 3) return;
        valid.push({ id, language: normLang, level: itemLevel, code, answer, wrongAnswers: uniqueWrongs, explanation });
      } else {
        const lineCount = code.split('\n').length;
        const buggyLine = parseInt(raw.buggyLine, 10);
        const title = typeof raw.title === 'string' && raw.title.trim() ? raw.title.trim() : 'Tìm dòng lỗi';
        const bugName = typeof raw.bugName === 'string' ? raw.bugName.trim() : '';
        if (!Number.isInteger(buggyLine) || buggyLine < 1 || buggyLine > lineCount || !bugName) return;
        valid.push({ id, language: normLang, level: itemLevel, code, title, buggyLine, bugName, explanation });
      }
    });

    if (!valid.length) {
      throw new Error('Không câu hỏi nào đạt chuẩn cấu trúc trò chơi.');
    }

    res.json({
      success: true,
      questions: valid,
      skippedCount: Math.max(0, list.length - valid.length)
    });
  } catch (err) {
    console.error('[AI Game Parse Error]:', err.message, 'finishReason:', lastFinishReason);
    if (lastFinishReason === 'MAX_TOKENS') {
      return res.status(500).json({ success: false, error: 'Phản hồi AI bị cắt ngắn do quá dài. Hãy giảm số câu mỗi lần tạo.' });
    }
    res.status(500).json({ success: false, error: 'Câu hỏi trò chơi AI trả về chưa đúng định dạng yêu cầu. Vui lòng thử lại.' });
  }
});

/**
 * SINH CÂU HỎI TỰ ĐỘNG BẰNG GOOGLE GEMINI AI (POST /api/ai/generate-question)
 * Yêu cầu quyền ADMIN
 */
router.post('/generate-question', verifyToken, requireRole('ADMIN'), async (req, res) => {
  const {
    language = 'Python',
    topic = '',
    difficulty = 'Trung bình',
    questionType = 'MULTIPLE_CHOICE',
    sourceText = '',
    sourceName = '',
    count: rawCount = 1,
    excludeQuestions = []
  } = req.body;
  const count = Math.min(Math.max(parseInt(rawCount, 10) || 1, 1), 10);

  const cleanSourceText = typeof sourceText === 'string' ? sourceText.trim().slice(0, 50000) : '';
  const cleanSourceName = typeof sourceName === 'string' ? sourceName.trim().slice(0, 200) : '';
  const cleanTopic = typeof topic === 'string' ? topic.trim().slice(0, 2000) : '';
  const cleanExclude = Array.isArray(excludeQuestions)
    ? excludeQuestions
        .filter(item => typeof item === 'string' && item.trim())
        .map(item => item.trim().slice(0, 160))
        .slice(0, 30)
    : [];

  if (!cleanTopic && !cleanSourceText) {
    return res.status(400).json({ success: false, error: 'Vui lòng nhập chủ đề hoặc cung cấp nội dung tài liệu nguồn để tạo câu hỏi!' });
  }

  if (!['Python','C'].includes(language) || !['MULTIPLE_CHOICE','FILL_BLANK'].includes(questionType)) {
    return res.status(400).json({ success: false, error: 'Ngôn ngữ hoặc định dạng câu hỏi không hợp lệ!' });
  }

  const finalTopic = cleanTopic || 'Kiến thức cốt lõi từ tài liệu nguồn';
  const apiKey = require('../config').geminiKey;
  const suggestedRefsBlock = buildSuggestedReferencesPromptBlock({
    language,
    topic: finalTopic,
    explanation: cleanSourceText.slice(0, 1200)
  });

  // Prompt kỹ thuật chuyên sâu (System Prompt Engineering)
  const systemPrompt = `
Bạn là một Giảng viên CNTT và Chuyên gia biên soạn bài tập lập trình của nền tảng CodeLingo.
Hãy sinh ${count === 1 ? 'MỘT câu hỏi' : `${count} CÂU HỎI KHÁC NHAU`} lập trình bằng ngôn ngữ ${language} với các yêu cầu sau:
- Chủ đề / Định hướng: ${finalTopic}
- Độ khó: ${difficulty}
- Định dạng câu hỏi: ${questionType} (MULTIPLE_CHOICE hoặc FILL_BLANK)
- Số lượng: ${count} câu hỏi
${cleanSourceText ? `
DƯỚI ĐÂY LÀ NỘI DUNG TÀI LIỆU NGUỒN (${cleanSourceName || 'TEXT / FILE'}) BẮT BUỘC PHẢI BÁM SÁT:
"""
${cleanSourceText}
"""
YÊU CẦU ĐẶC BIỆT KHI CÓ TÀI LIỆU NGUỒN:
- Tất cả câu hỏi, đoạn mã minh họa và các phương án lựa chọn BẮT BUỘC dựa trên các khái niệm, cú pháp hoặc logic trong tài liệu nguồn ở trên.
- Trong "questionText" và "explanation", viết tự nhiên, độc lập như câu hỏi bài học chính thức; HẠN CHẾ/TRÁNH hoàn toàn các cụm như "Theo tài liệu...", "Theo file...", "Dựa vào tài liệu...", "Trong tài liệu ${cleanSourceName || 'trên'}..." hoặc nhắc trực tiếp tên file. Giải thích trực tiếp bản chất kiến thức.
- Trong mảng "sources" của TỪNG câu hỏi, PHẢI ghi rõ tên tài liệu nguồn (${cleanSourceName || 'Tài liệu nguồn Admin cung cấp'}) kèm đoạn/mục cụ thể đã trích dẫn, cộng thêm tài liệu chuẩn ngôn ngữ nếu cần kiểm chứng cú pháp.
` : `
NGUỒN THAM KHẢO CHÍNH THỐNG GỢI Ý CHO CHỦ ĐỀ NÀY:
${suggestedRefsBlock}

YÊU CẦU BẮT BUỘC VỀ TRÍCH DẪN NGUỒN:
- Mỗi câu hỏi PHẢI có mảng "sources" nêu rõ tài liệu kỹ thuật chính thống mà bạn dựa vào (${language === 'C' ? 'cppreference.com/w/c hoặc tiêu chuẩn ISO C' : 'docs.python.org/3 hoặc Python PEPs'}). KHÔNG tự trích dẫn ngược tên app/giáo trình nội bộ CodeLingo.
- URL trong "sources" phải là liên kết chính thống, chính xác.
`}

BẮT BUỘC trả về duy nhất một đối tượng JSON hợp lệ (không kèm markdown \`\`\`json hoặc bất kỳ lời dẫn giải nào khác ngoài chuỗi JSON) theo đúng cấu trúc sau:
${count === 1 ? `{
  "questionText": "Nội dung câu hỏi rõ ràng, dễ hiểu bằng tiếng Việt",
  "codeSnippet": "Đoạn code minh họa (nếu có, không có thì để rỗng)",
  "questionType": "${questionType}",
  "options": ["Lựa chọn 1", "Lựa chọn 2", "Lựa chọn 3", "Lựa chọn 4"],
  "correctAnswerIdx": 0,
  "explanation": "Giải thích chi tiết tại sao đáp án đó đúng bằng tiếng Việt",
  "sources": [
    {
      "title": "Tên tài liệu / mục tham khảo cụ thể",
      "detail": "Nội dung / mục / chương đã đối chiếu",
      "url": "https://... hoặc để rỗng nếu là tài liệu nội bộ"
    }
  ],
  "starterCode": "Đoạn code mẫu cho sinh viên (nếu là dạng CODE_RUN, còn lại để rỗng)",
  "testCases": [
    {"input": "dữ liệu đầu vào", "expected_output": "kết quả mong đợi", "is_hidden": false}
  ]
}` : `[
  {
    "questionText": "Nội dung câu hỏi rõ ràng, dễ hiểu bằng tiếng Việt",
    "codeSnippet": "Đoạn code minh họa (nếu có, không có thì để rỗng)",
    "questionType": "${questionType}",
    "options": ["Lựa chọn 1", "Lựa chọn 2", "Lựa chọn 3", "Lựa chọn 4"],
    "correctAnswerIdx": 0,
    "explanation": "Giải thích chi tiết tại sao đáp án đó đúng bằng tiếng Việt",
    "sources": [
      {
        "title": "Tên tài liệu / mục tham khảo cụ thể",
        "detail": "Nội dung / mục / chương đã đối chiếu",
        "url": "https://... hoặc để rỗng nếu là tài liệu nội bộ"
      }
    ],
    "starterCode": "",
    "testCases": []
  }
]`}
Lưu ý:
- Nếu questionType là 'FILL_BLANK': options[0] là đáp án đúng, correctAnswerIdx là -1.
- Nếu questionType là 'MULTIPLE_CHOICE': options gồm 4 đáp án, correctAnswerIdx là chỉ số từ 0 đến 3.
- Nếu questionType là 'CODE_RUN': testCases phải có ít nhất 1-2 bộ test case hợp lệ.
- Trường "sources" KHÔNG ĐƯỢC RỖNG; mỗi câu hỏi phải có từ 1 đến 3 nguồn tham khảo tương ứng chính xác với nội dung câu hỏi.
${count > 1 ? `- Hãy sinh đúng ${count} câu hỏi phong phú, không trùng lặp nhau.` : ''}
${cleanExclude.length ? `
KHÔNG lặp lại nội dung hoặc ý tưởng quá giống với các câu hỏi đã tạo trước đó sau đây:
${cleanExclude.map((text, idx) => `${idx + 1}. ${text}`).join('\n')}
` : ''}
`;

  // Dịch vụ AI chỉ hoạt động khi có cấu hình hợp lệ.
  if (!apiKey) return res.status(503).json({ success: false, error: 'Chưa cấu hình dịch vụ AI.' });

  const { rawText, lastFinishReason } = await callGeminiJson(apiKey, systemPrompt, 4000);

  if (!rawText) {
    return res.status(503).json({
      success: false,
      error: 'Hệ thống AI tạm thời chưa phản hồi kịp. Vui lòng thử lại sau ít giây.'
    });
  }

  try {
    const parsed = parseAiJsonPayload(rawText);
    let questionList = [];
    if (Array.isArray(parsed)) {
      questionList = parsed;
    } else if (parsed && Array.isArray(parsed.questions)) {
      questionList = parsed.questions;
    } else if (parsed && typeof parsed === 'object') {
      questionList = [parsed];
    }

    if (!questionList.length) {
      throw new Error('Không có câu hỏi nào trong phản hồi từ AI.');
    }

    questionList.forEach(q => {
      q.questionType = questionType;
      if (questionType === 'FILL_BLANK') {
        q.correctAnswerIdx = -1;
      } else if (typeof q.correctAnswerIdx === 'string' && /^\d+$/.test(q.correctAnswerIdx.trim())) {
        q.correctAnswerIdx = Number(q.correctAnswerIdx.trim());
      }
      q.sources = normalizeQuestionSources({
        rawSources: q.sources,
        language,
        topic: finalTopic,
        questionText: q.questionText,
        codeSnippet: q.codeSnippet,
        explanation: q.explanation,
        sourceText: cleanSourceText,
        sourceName: cleanSourceName
      });
      q.explanation = ensureQuestionExplanationHasSources(q.explanation, q.sources);
    });

    require('../services/curriculumService').validateCurriculum([{
      id: "validation_ch",
      title: "Kiểm tra",
      lessons: [{
        id: "validation_l",
        title: "Kiểm tra",
        questions: questionList.map((q, idx) => ({ ...q, id: `validation_q_${idx}` }))
      }]
    }]);

    res.json({
      success: true,
      message: `Google Gemini AI đã tạo thành công ${questionList.length} câu hỏi! 🤖✨`,
      question: questionList[0],
      questions: questionList,
      sources: questionList[0].sources || []
    });
  } catch (err) {
    console.error('[AI Parse Error]:', err.message, 'finishReason:', lastFinishReason);
    if (lastFinishReason === 'MAX_TOKENS') {
      return res.status(500).json({ success: false, error: 'Phản hồi AI bị cắt ngắn do quá dài. Hãy giảm số câu mỗi lần hoặc rút gọn tài liệu nguồn.' });
    }
    const isValidation = err?.statusCode === 400;
    res.status(500).json({
      success: false,
      error: isValidation
        ? `Câu hỏi AI trả về chưa hợp lệ (${err.message}). Vui lòng thử lại.`
        : 'Câu hỏi AI trả về chưa đúng định dạng JSON yêu cầu. Vui lòng thử lại hoặc kiểm tra lại nội dung nguồn.'
    });
  }
});

/**
 * GIẢI THÍCH CÂU HỎI & HƯỚNG DẪN TƯ DUY CHO HỌC VIÊN (POST /api/ai/explain)
 * Dành cho ứng dụng di động Android khi học viên làm sai hoặc muốn hiểu sâu
 */
router.post('/explain', async (req, res) => {
  const { 
    questionText, 
    codeSnippet = '', 
    userAnswer = '', 
    correctAnswer = '', 
    explanation = '', 
    language = 'Python',
    followUpQuestion = ''
  } = req.body;

  if (!questionText) {
    return res.status(400).json({ success: false, error: 'Thiếu thông tin câu hỏi!' });
  }

  const apiKey = require('../config').geminiKey;

  if (!apiKey) return res.status(503).json({ success: false, error: 'Chưa cấu hình dịch vụ AI.' });

  const suggestedRefsBlock = buildSuggestedReferencesPromptBlock({
    language,
    questionText,
    codeSnippet,
    explanation,
    followUpQuestion
  });

  const prompt = followUpQuestion ? `
Bạn là một Gia sư lập trình AI thông minh, tận tâm của ứng dụng CodeLingo.
Học viên đang học về ngôn ngữ ${language}, liên quan đến bài tập sau:
- Câu hỏi gốc: ${questionText}
${codeSnippet ? `- Đoạn mã nguồn liên quan:\n${codeSnippet}` : ''}
- Đáp án chính xác: ${correctAnswer}

Học viên vừa gửi thêm câu hỏi đào sâu hoặc yêu cầu làm rõ:
"${followUpQuestion}"

NGUỒN THAM KHẢO CHÍNH THỐNG ĐỐI CHIẾU:
${suggestedRefsBlock}

Yêu cầu phản hồi:
- Viết 100% bằng tiếng Việt ngắn gọn, súc tích, đi thẳng vào câu hỏi của học viên (TUYỆT ĐỐI KHÔNG chào hỏi dài dòng).
- Trả lời trực tiếp và rõ ràng câu hỏi trên của học viên.
- BẮT BUỘC cung cấp một đoạn mã ví dụ ngắn gọn, chuẩn cú pháp ${language}.
- Đưa ra 1 mẹo thực chiến (Pro Tip) ngắn 1 dòng.
- BẮT BUỘC có mục "📚 **Nguồn tham khảo & kiểm chứng:**" ở cuối bài, trích dẫn rõ tên tài liệu chính thống kèm link Markdown dạng \`[Tên tài liệu](https://...)\` tương ứng với ${language} (sử dụng danh sách đối chiếu ở trên). Không tự trích nguồn giáo trình/cẩm nang nội bộ của app.
- Dùng gạch đầu dòng rõ ràng, in đậm **từ khóa**, dùng \`code\` cho các biến hoặc hàm.
` : `
Bạn là một Gia sư lập trình AI thông minh, tận tâm của ứng dụng CodeLingo.
Một học viên vừa làm câu hỏi sau về ngôn ngữ ${language} và cần bạn giải thích:

- Câu hỏi: ${questionText}
${codeSnippet ? `- Đoạn mã nguồn liên quan:\n${codeSnippet}` : ''}
${userAnswer ? `- Đáp án học viên chọn (hoặc đã gõ): ${userAnswer}` : ''}
- Đáp án chính xác: ${correctAnswer}
- Gợi ý sẵn có: ${explanation}

NGUỒN THAM KHẢO CHÍNH THỐNG ĐỐI CHIẾU:
${suggestedRefsBlock}

Yêu cầu phản hồi:
- Viết 100% bằng tiếng Việt với phong cách sư phạm hiện đại, ngắn gọn, súc tích và ĐI THẲNG VÀO TRỌNG TÂM.
- TUYỆT ĐỐI KHÔNG mở đầu bằng các câu chào dài dòng, hoa mỹ (KHÔNG viết "Chào hacker tương lai...", "Chào mừng bạn đến với thế giới cyberpunk...").
- Mở đầu ngay bằng một câu ngắn gọn khẳng định và giải thích tại sao đáp án "${correctAnswer}" là chính xác trong ${language}.
${userAnswer ? `- Phân tích ngắn gọn vì sao lựa chọn "${userAnswer}" của học viên chưa đúng và cách khắc phục.` : '- Nhắc nhở ngắn về lỗi sai phổ biến mà người mới học hay mắc phải ở câu này.'}
- Cung cấp một đoạn mã ví dụ minh họa ngắn gọn, chuẩn cú pháp ${language}.
- Đưa ra 1 mẹo lập trình (Pro Tip) ngắn gọn dễ nhớ trong 1 dòng.
- BẮT BUỘC có mục "📚 **Nguồn tham khảo & kiểm chứng:**" ở cuối bài:
  + Trích dẫn tài liệu kỹ thuật chính thống tương ứng với ${language} bằng link Markdown \`[Tên tài liệu](https://...)\` (chọn đúng mục từ danh sách đối chiếu trên).
  + KHÔNG trích nguồn nội bộ như "Giáo trình CodeLingo" hay "Cẩm nang CodeLingo".
- Dùng gạch đầu dòng rõ ràng, in đậm **từ khóa**, dùng \`code\` cho các biến hoặc hàm.
`;

  // Các model dự phòng với ngân sách tổng 8.5s (tránh vượt giới hạn timeout Vercel Serverless)
  const CANDIDATE_MODELS = [
    'gemini-3.5-flash-lite',
    'gemini-3.1-flash-lite',
    'gemini-flash-lite-latest',
    'gemini-2.5-flash-lite'
  ];

  const aiDeadline = Date.now() + 8500;
  let tutorResponse = null;

  for (const model of CANDIDATE_MODELS) {
    const remaining = aiDeadline - Date.now();
    if (remaining < 1500) break;
    try {
      const apiUrl = `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`;
      const response = await fetch(apiUrl, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', 'x-goog-api-key':apiKey },
        body: JSON.stringify({
          contents: [
            { role: 'user', parts: [{ text: prompt }] }
          ],
          generationConfig: {
            temperature: 0.7,
            maxOutputTokens: 2500
          }
        }),
        signal: AbortSignal.timeout(Math.min(4500, remaining))
      });

      const data = await response.json();
      if (!response.ok) {
        console.warn(`[Gemini Explain Warn] Model ${model} lỗi ${response.status}: ${data.error?.message}. Đang thử model tiếp theo...`);
        continue;
      }

      const parts = data.candidates?.[0]?.content?.parts || [];
      const textList = parts.filter(p => p.text && !p.thought).map(p => p.text);
      tutorResponse = textList.join('\n').trim();
      if (tutorResponse) {
        console.log(`[Gemini Explain Success] Đã giải thích thành công qua model: ${model}`);
        break;
      }
    } catch (err) {
      console.warn(`[Gemini Explain Error] Model ${model}: ${err.message}. Đang thử model tiếp theo...`);
    }
  }

  if (tutorResponse) {
    const resolved = ensureExplainSources({
      tutorResponse,
      language,
      questionText,
      codeSnippet,
      explanation,
      followUpQuestion
    });
    return res.json({
      success: true,
      tutorResponse: resolved.tutorResponse,
      sources: resolved.sources
    });
  }

  res.status(503).json({success:false,error:'Dịch vụ AI chưa phản hồi. Có thể xem giải thích sẵn trong bài học.'});
});

module.exports = router;
