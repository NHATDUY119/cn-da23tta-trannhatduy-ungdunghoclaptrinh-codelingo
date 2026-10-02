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
  const { language = 'Python', topic, difficulty = 'Trung bình', questionType = 'MULTIPLE_CHOICE' } = req.body;

  if (!topic) {
    return res.status(400).json({ success: false, error: 'Vui lòng nhập chủ đề cần sinh câu hỏi (Ví dụ: Vòng lặp For, Con trỏ)!' });
  }

  const DEFAULT_GEMINI_KEY = 'AQ.Ab8RN6JY2V2eAISW8iuZmXS18Hkbxj-o4o5DYLU6_XSsY0LOGA';
  const apiKey = process.env.GEMINI_API_KEY || DEFAULT_GEMINI_KEY;

  // Prompt kỹ thuật chuyên sâu (System Prompt Engineering)
  const systemPrompt = `
Bạn là một Giảng viên CNTT và Chuyên gia biên soạn bài tập lập trình của nền tảng CodeLingo.
Hãy sinh MỘT câu hỏi lập trình bằng ngôn ngữ ${language} với các yêu cầu sau:
- Chủ đề: ${topic}
- Độ khó: ${difficulty}
- Định dạng câu hỏi: ${questionType} (MULTIPLE_CHOICE, FILL_BLANK, hoặc CODE_RUN)

BẮT BUỘC trả về duy nhất một đối tượng JSON hợp lệ (không kèm markdown \`\`\`json hoặc bất kỳ lời dẫn giải nào khác ngoài chuỗi JSON) theo đúng cấu trúc sau:
{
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
}
Lưu ý:
- Nếu questionType là 'FILL_BLANK': options[0] là đáp án đúng, correctAnswerIdx là -1.
- Nếu questionType là 'MULTIPLE_CHOICE': options gồm 4 đáp án, correctAnswerIdx là chỉ số từ 0 đến 3.
- Nếu questionType là 'CODE_RUN': testCases phải có ít nhất 1-2 bộ test case hợp lệ.
`;

  // Nếu chưa cấu hình GEMINI_API_KEY, trả về dữ liệu mẫu thông minh để demo
  if (!apiKey || apiKey === 'MY_GEMINI_API_KEY') {
    return res.json({
      success: true,
      isDemo: true,
      message: '⚠️ Chưa cấu hình GEMINI_API_KEY trong file .env. Hệ thống đang hiển thị bản mẫu gợi ý AI:',
      question: {
        questionText: `[Bản mẫu AI] Trong ngôn ngữ ${language}, đoạn mã sau xử lý chủ đề "${topic}" sẽ in ra kết quả gì?`,
        codeSnippet: language.toLowerCase() === 'c' 
          ? `// Ví dụ minh họa chủ đề: ${topic}\n#include <stdio.h>\nint main() {\n    printf("Xin chao CodeLingo\\n");\n    return 0;\n}`
          : `# Ví dụ minh họa chủ đề: ${topic}\nval = [x * 2 for x in range(3)]\nprint(val)`,
        questionType: questionType,
        options: language.toLowerCase() === 'c' 
          ? ["Xin chao CodeLingo", "Báo lỗi cú pháp", "Không in ra gì", "0"]
          : ["[0, 2, 4]", "[2, 4, 6]", "[0, 1, 2]", "Báo lỗi cú pháp"],
        correctAnswerIdx: 0,
        explanation: `Đây là câu hỏi mẫu cho chủ đề ${topic} (${difficulty}). Khi bạn thêm khóa GEMINI_API_KEY vào server/.env, Gemini sẽ tự động sáng tạo nội dung câu hỏi mới 100% trong vòng 1 giây!`,
        starterCode: "",
        testCases: []
      }
    });
  }

  // Danh sách các model Gemini ưu tiên tối đa tốc độ (Đo đạc thực tế: 1.4s - 2.5s, tránh dính 503)
  const CANDIDATE_MODELS = [
    'gemini-flash-lite-latest',
    'gemini-3.5-flash-lite',
    'gemini-3.5-flash',
    'gemini-3.8-flash',
    'gemini-3.7-flash'
  ];

  let rawText = null;
  let lastError = null;

  for (const model of CANDIDATE_MODELS) {
    try {
      const apiUrl = `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${apiKey}`;
      const response = await fetch(apiUrl, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          contents: [
            { role: 'user', parts: [{ text: systemPrompt }] }
          ],
          generationConfig: {
            temperature: 0.7,
            maxOutputTokens: 4000,
            responseMimeType: 'application/json',
            thinkingConfig: {
              thinkingBudget: 0
            }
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
    const generatedQuestion = JSON.parse(cleanJson);

    res.json({
      success: true,
      message: 'Google Gemini AI đã tạo câu hỏi thành công! 🤖✨',
      question: generatedQuestion
    });
  } catch (err) {
    console.error('[AI Parse Error]:', err, rawText);
    res.status(500).json({ success: false, error: 'Lỗi xử lý dữ liệu JSON từ AI: ' + err.message });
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

  const DEFAULT_GEMINI_KEY = 'AQ.Ab8RN6JY2V2eAISW8iuZmXS18Hkbxj-o4o5DYLU6_XSsY0LOGA';
  const apiKey = process.env.GEMINI_API_KEY || DEFAULT_GEMINI_KEY;

  if (!apiKey || apiKey === 'MY_GEMINI_API_KEY') {
    return res.json({
      success: true,
      isDemo: true,
      tutorResponse: followUpQuestion
        ? `🤖 [Gia sư AI CodeLingo - Phản hồi tiếp nối]\n\nCảm ơn bạn đã hỏi sâu hơn về: **${followUpQuestion}**!\n\n- **Giải đáp:** Trong ${language}, việc nắm vững nguyên lý này giúp bạn viết code sạch và tránh lỗi tiềm ẩn khi triển khai hệ thống thực tế.\n- **Đoạn mã ví dụ cụ thể:**\n\`\`\`${language.toLowerCase()}\n# Ví dụ thực hành liên quan đến ${followUpQuestion}\nval = 15\nprint(f"Ket qua tinh toan: {val}")\n\`\`\`\n\n💡 *Mẹo thực chiến:* Bạn có thể bấm nút **"Chạy thử trong Sân chơi Code"** bên dưới để tự tay thay đổi biến số và chạy thử nghiệm ngay lập tức!`
        : `🤖 [Gia sư AI CodeLingo]\n\nChào bạn! Đối với câu hỏi về **${language}**:\n- **Khái niệm cốt lõi:** Lệnh hoặc biểu thức trong câu hỏi đang kiểm tra kiến thức nền tảng về cú pháp và luồng điều khiển của ${language}.\n- **Vì sao đáp án đúng là "${correctAnswer || 'lựa chọn chính xác'}":** ${explanation || 'Quy tắc này giúp tối ưu hóa hiệu năng và tránh lỗi thời gian chạy (runtime error).'}\n${userAnswer ? `- **Phân tích lựa chọn của bạn ("${userAnswer}"):** Đây là một lỗi phổ biến của người mới bắt đầu. Bạn hãy chú ý đến phạm vi biến và kiểu dữ liệu nhé!` : ''}\n\n💡 *Mẹo ghi nhớ:* Luôn đọc kỹ thông báo lỗi và kiểm tra thứ tự thực thi của chương trình!`
    });
  }

  const prompt = followUpQuestion ? `
Bạn là một Gia sư lập trình AI thông minh, tận tâm của ứng dụng CodeLingo.
Học viên đang học về ngôn ngữ ${language}, liên quan đến bài tập sau:
- Câu hỏi gốc: ${questionText}
${codeSnippet ? `- Đoạn mã nguồn liên quan:\n${codeSnippet}` : ''}
- Đáp án chính xác: ${correctAnswer}

Học viên vừa gửi thêm câu hỏi đào sâu hoặc yêu cầu làm rõ:
"${followUpQuestion}"

Yêu cầu phản hồi:
- Viết 100% bằng tiếng Việt với phong cách thân thiện, khích lệ và chuẩn mực sư phạm.
- Trả lời trực tiếp và rõ ràng câu hỏi trên của học viên.
- BẮT BUỘC cung cấp một đoạn mã ví dụ ngắn gọn, chuẩn cú pháp ${language}.
- Đưa ra 1 mẹo thực chiến (Pro Tip) dễ nhớ.
- Dùng gạch đầu dòng rõ ràng, in đậm **từ khóa**, dùng \`code\` cho các biến hoặc hàm.
` : `
Bạn là một Gia sư lập trình AI thông minh, tận tâm của ứng dụng CodeLingo.
Một học viên vừa làm câu hỏi sau về ngôn ngữ ${language} và cần bạn giải thích chi tiết:

- Câu hỏi: ${questionText}
${codeSnippet ? `- Đoạn mã nguồn liên quan:\n${codeSnippet}` : ''}
${userAnswer ? `- Đáp án học viên chọn (hoặc đã gõ): ${userAnswer}` : ''}
- Đáp án chính xác: ${correctAnswer}
- Gợi ý sẵn có: ${explanation}

Yêu cầu phản hồi:
- Viết 100% bằng tiếng Việt với phong cách thân thiện, truyền cảm hứng và đậm chất công nghệ (Cyberpunk Mentor).
- Giải thích rõ tại sao đáp án đúng lại chính xác theo quy chuẩn của ${language}.
${userAnswer ? `- Nếu học viên chọn sai, giải thích nhẹ nhàng vì sao lựa chọn đó chưa đúng và cách khắc phục.` : ''}
- Đưa ra 1 mẹo lập trình (Pro Tip) ngắn gọn dễ nhớ.
- Trình bày ngắn gọn từ 3 đến 5 đoạn văn, dùng gạch đầu dòng rõ ràng.
`;

  // Danh sách các model Gemini ưu tiên tối đa tốc độ (Đo đạc thực tế: 1.4s - 2.5s, không dính 503)
  const CANDIDATE_MODELS = [
    'gemini-flash-lite-latest',
    'gemini-3.5-flash-lite',
    'gemini-3.5-flash',
    'gemini-3.8-flash',
    'gemini-3.7-flash'
  ];

  let tutorResponse = null;

  for (const model of CANDIDATE_MODELS) {
    try {
      const apiUrl = `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${apiKey}`;
      const response = await fetch(apiUrl, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          contents: [
            { role: 'user', parts: [{ text: prompt }] }
          ],
          generationConfig: {
            temperature: 0.7,
            maxOutputTokens: 4000,
            thinkingConfig: {
              thinkingBudget: 0
            }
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
    return res.json({
      success: true,
      tutorResponse: tutorResponse.trim()
    });
  }

  // Nếu tất cả các model đều quá tải, fallback nhẹ nhàng
  res.json({
    success: true,
    isDemo: true,
    tutorResponse: `🤖 [Gia sư AI CodeLingo]\n\n${explanation || 'Đáp án này tuân theo đúng quy tắc cú pháp và cấu trúc ngữ nghĩa của ' + language + '.'}\n\n💡 *Mẹo:* Đối với ngôn ngữ ${language}, hãy luôn nắm chắc cú pháp cơ bản và chạy thử code từng bước để hiểu rõ luồng dữ liệu!`
  });
});

module.exports = router;
