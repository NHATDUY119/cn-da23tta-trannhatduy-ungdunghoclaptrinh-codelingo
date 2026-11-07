const express = require('express');
const { verifyToken, requireRole } = require('../middleware/authMiddleware');
require('dotenv').config();

const router = express.Router();

// ============================================================================
// FILE: aiRoutes.js
// MÔ TẢ: Tích hợp Google Gemini AI - Trợ lý Soạn câu hỏi & Luyện tập thông minh
// ============================================================================

/**
 * SINH CÂU HỎI TỰ ĐỘNG BẰNG GOOGLE GEMINI AI (POST /api/ai/generate-question)
 * Yêu cầu quyền ADMIN
 */
router.post('/generate-question', verifyToken, requireRole('ADMIN'), async (req, res) => {
  const { language = 'Python', topic = '', difficulty = 'Trung bình', questionType = 'MULTIPLE_CHOICE', sourceText = '', count: rawCount = 1 } = req.body;
  const count = Math.min(Math.max(parseInt(rawCount, 10) || 1, 1), 10);

  const cleanSourceText = typeof sourceText === 'string' ? sourceText.trim().slice(0, 50000) : '';
  const cleanTopic = typeof topic === 'string' ? topic.trim().slice(0, 2000) : '';

  if (!cleanTopic && !cleanSourceText) {
    return res.status(400).json({ success: false, error: 'Vui lòng nhập chủ đề hoặc cung cấp nội dung tài liệu nguồn để tạo câu hỏi!' });
  }

  if (!['Python','C'].includes(language) || !['MULTIPLE_CHOICE','FILL_BLANK'].includes(questionType)) {
    return res.status(400).json({ success: false, error: 'Ngôn ngữ hoặc định dạng câu hỏi không hợp lệ!' });
  }

  const finalTopic = cleanTopic || 'Kiến thức cốt lõi từ tài liệu nguồn';
  const apiKey = require('../config').geminiKey;

  // Prompt kỹ thuật chuyên sâu (System Prompt Engineering)
  const systemPrompt = `
Bạn là một Giảng viên CNTT và Chuyên gia biên soạn bài tập lập trình của nền tảng CodeLingo.
Hãy sinh ${count === 1 ? 'MỘT câu hỏi' : `${count} CÂU HỎI KHÁC NHAU`} lập trình bằng ngôn ngữ ${language} với các yêu cầu sau:
- Chủ đề / Định hướng: ${finalTopic}
- Độ khó: ${difficulty}
- Định dạng câu hỏi: ${questionType} (MULTIPLE_CHOICE hoặc FILL_BLANK)
- Số lượng: ${count} câu hỏi
${cleanSourceText ? `
DƯỚI ĐÂY LÀ NỘI DUNG TÀI LIỆU NGUỒN (TEXT / FILE) BẮT BUỘC PHẢI BÁM SÁT:
"""
${cleanSourceText}
"""
YÊU CẦU ĐẶC BIỆT KHI CÓ TÀI LIỆU NGUỒN:
- Tất cả câu hỏi, đoạn mã minh họa và các phương án lựa chọn BẮT BUỘC phải trích xuất trực tiếp từ các khái niệm, cú pháp hoặc logic trong tài liệu nguồn ở trên.
- Trong trường "explanation", hãy giải thích vì sao đáp án đó đúng và trích dẫn hoặc nêu rõ căn cứ dựa trên tài liệu nguồn.
` : ''}

BẮT BUỘC trả về duy nhất một đối tượng JSON hợp lệ (không kèm markdown \`\`\`json hoặc bất kỳ lời dẫn giải nào khác ngoài chuỗi JSON) theo đúng cấu trúc sau:
${count === 1 ? `{
  "questionText": "Nội dung câu hỏi rõ ràng, dễ hiểu bằng tiếng Việt",
  "codeSnippet": "Đoạn code minh họa (nếu có, không có thì để rỗng)",
  "questionType": "${questionType}",
  "options": ["Lựa chọn 1", "Lựa chọn 2", "Lựa chọn 3", "Lựa chọn 4"],
  "correctAnswerIdx": 0,
  "explanation": "Giải thích chi tiết tại sao đáp án đó đúng bằng tiếng Việt",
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
    "starterCode": "",
    "testCases": []
  }
]`}
Lưu ý:
- Nếu questionType là 'FILL_BLANK': options[0] là đáp án đúng, correctAnswerIdx là -1.
- Nếu questionType là 'MULTIPLE_CHOICE': options gồm 4 đáp án, correctAnswerIdx là chỉ số từ 0 đến 3.
- Nếu questionType là 'CODE_RUN': testCases phải có ít nhất 1-2 bộ test case hợp lệ.
${count > 1 ? `- Hãy sinh đúng ${count} câu hỏi phong phú, không trùng lặp nhau.` : ''}
`;

  // Dịch vụ AI chỉ hoạt động khi có cấu hình hợp lệ.
  if (!apiKey) return res.status(503).json({ success: false, error: 'Chưa cấu hình dịch vụ AI.' });

  // Các model dự phòng khi dịch vụ chưa phản hồi.
  const CANDIDATE_MODELS = [
    'gemini-3.5-flash-lite',
    'gemini-3.1-flash-lite',
    'gemini-flash-lite-latest',
    'gemini-2.5-flash-lite'
  ];

  let rawText = null;
  let lastError = null;

  for (const model of CANDIDATE_MODELS) {
    try {
      const apiUrl = `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`;
      const response = await fetch(apiUrl, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', 'x-goog-api-key':apiKey },
        body: JSON.stringify({
          contents: [
            { role: 'user', parts: [{ text: systemPrompt }] }
          ],
          generationConfig: {
            temperature: 0.7,
            maxOutputTokens: 4000,
            responseMimeType: 'application/json'
          }
        }),
        signal: AbortSignal.timeout(6000)
      });

      const data = await response.json();

      if (!response.ok) {
        console.warn(`[Gemini Warn] Model ${model} trả về lỗi ${response.status}: ${data.error?.message}. Đang thử model tiếp theo...`);
        lastError = data.error?.message || `Lỗi HTTP ${response.status}`;
        continue;
      }

      const parts = data.candidates?.[0]?.content?.parts || [];
      const textList = parts.filter(p => p.text && !p.thought).map(p => p.text);
      rawText = textList.join('\n').trim();
      if (rawText) {
        console.log(`[Gemini Success] Đã sinh đề thành công qua model: ${model}`);
        break;
      }
    } catch (err) {
      console.warn(`[Gemini Error] Lỗi khi gọi model ${model}: ${err.message}. Đang thử model tiếp theo...`);
      lastError = err.message;
    }
  }

  if (!rawText) {
    return res.status(500).json({
      success: false,
      error: `Hệ thống AI đang quá tải trên toàn bộ máy chủ Google. Chi tiết: ${lastError || 'Không có phản hồi'}`
    });
  }

  try {
    const cleanJson = rawText.replace(/```json/g, '').replace(/```/g, '').trim();
    const parsed = JSON.parse(cleanJson);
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
      }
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
      questions: questionList
    });
  } catch (err) {
    console.error('[AI Parse Error]:', err.message);
    res.status(500).json({ success: false, error: 'Câu hỏi AI trả về không đúng định dạng: ' + err.message });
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

  const prompt = followUpQuestion ? `
Bạn là một Gia sư lập trình AI thông minh, tận tâm của ứng dụng CodeLingo.
Học viên đang học về ngôn ngữ ${language}, liên quan đến bài tập sau:
- Câu hỏi gốc: ${questionText}
${codeSnippet ? `- Đoạn mã nguồn liên quan:\n${codeSnippet}` : ''}
- Đáp án chính xác: ${correctAnswer}

Học viên vừa gửi thêm câu hỏi đào sâu hoặc yêu cầu làm rõ:
"${followUpQuestion}"

Yêu cầu phản hồi:
- Viết 100% bằng tiếng Việt ngắn gọn, súc tích, đi thẳng vào câu hỏi của học viên (TUYỆT ĐỐI KHÔNG chào hỏi dài dòng).
- Trả lời trực tiếp và rõ ràng câu hỏi trên của học viên.
- BẮT BUỘC cung cấp một đoạn mã ví dụ ngắn gọn, chuẩn cú pháp ${language}.
- Đưa ra 1 mẹo thực chiến (Pro Tip) ngắn 1 dòng.
- BẮT BUỘC có mục "📚 **Nguồn tham khảo & kiểm chứng:**" ở cuối bài, trích dẫn tài liệu chính thống tương ứng với ${language} (ví dụ: Python Docs docs.python.org hoặc Tiêu chuẩn C cppreference.com kèm mục cụ thể).
- Dùng gạch đầu dòng rõ ràng, in đậm **từ khóa**, dùng \`code\` cho các biến hoặc hàm.
` : `
Bạn là một Gia sư lập trình AI thông minh, tận tâm của ứng dụng CodeLingo.
Một học viên vừa làm câu hỏi sau về ngôn ngữ ${language} và cần bạn giải thích:

- Câu hỏi: ${questionText}
${codeSnippet ? `- Đoạn mã nguồn liên quan:\n${codeSnippet}` : ''}
${userAnswer ? `- Đáp án học viên chọn (hoặc đã gõ): ${userAnswer}` : ''}
- Đáp án chính xác: ${correctAnswer}
- Gợi ý sẵn có: ${explanation}

Yêu cầu phản hồi:
- Viết 100% bằng tiếng Việt với phong cách sư phạm hiện đại, ngắn gọn, súc tích và ĐI THẲNG VÀO TRỌNG TÂM.
- TUYỆT ĐỐI KHÔNG mở đầu bằng các câu chào dài dòng, hoa mỹ (KHÔNG viết "Chào hacker tương lai...", "Chào mừng bạn đến với thế giới cyberpunk...").
- Mở đầu ngay bằng một câu ngắn gọn khẳng định và giải thích tại sao đáp án "${correctAnswer}" là chính xác trong ${language}.
${userAnswer ? `- Phân tích ngắn gọn vì sao lựa chọn "${userAnswer}" của học viên chưa đúng và cách khắc phục.` : '- Nhắc nhở ngắn về lỗi sai phổ biến mà người mới học hay mắc phải ở câu này.'}
- Cung cấp một đoạn mã ví dụ minh họa ngắn gọn, chuẩn cú pháp ${language}.
- Đưa ra 1 mẹo lập trình (Pro Tip) ngắn gọn dễ nhớ trong 1 dòng.
- BẮT BUỘC có mục "📚 **Nguồn tham khảo & kiểm chứng:**" ở cuối bài:
  + Nếu là Python: trích dẫn tài liệu chính thức Python Docs (docs.python.org) hoặc tài liệu chuẩn PEP / Standard Library liên quan.
  + Nếu là C: trích dẫn tiêu chuẩn C (ISO C99/C11) hoặc cppreference.com/w/c với tên hàm / toán tử tương ứng.
  + Ghi chú đối chiếu với Giáo trình chuẩn CodeLingo.
- Dùng gạch đầu dòng rõ ràng, in đậm **từ khóa**, dùng \`code\` cho các biến hoặc hàm.
`;

  // Các model dự phòng khi dịch vụ chưa phản hồi.
  const CANDIDATE_MODELS = [
    'gemini-3.5-flash-lite',
    'gemini-3.1-flash-lite',
    'gemini-flash-lite-latest',
    'gemini-2.5-flash-lite'
  ];

  let tutorResponse = null;

  for (const model of CANDIDATE_MODELS) {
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
        signal: AbortSignal.timeout(6000)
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
    if (!tutorResponse.includes('Nguồn tham khảo') && !tutorResponse.includes('docs.python.org') && !tutorResponse.includes('cppreference')) {
      const langLower = (language || '').toLowerCase();
      const defaultSource = langLower === 'c'
        ? '\n\n📚 **Nguồn tham khảo & kiểm chứng:**\n- Tiêu chuẩn ISO C (C99/C11) · https://en.cppreference.com/w/c\n- Đối chiếu: Giáo trình lý thuyết CodeLingo (C)'
        : '\n\n📚 **Nguồn tham khảo & kiểm chứng:**\n- Tài liệu chính thức Python Docs · https://docs.python.org/3/\n- Đối chiếu: Giáo trình lý thuyết CodeLingo (Python)';
      tutorResponse += defaultSource;
    }
    return res.json({
      success: true,
      tutorResponse: tutorResponse.trim()
    });
  }

  res.status(503).json({success:false,error:'Dịch vụ AI chưa phản hồi. Có thể xem giải thích sẵn trong bài học.'});
});

module.exports = router;
