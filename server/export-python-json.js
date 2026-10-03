const fs = require('fs');
const path = require('path');

const ktPath = path.resolve(__dirname, '../app/src/main/java/com/example/data/PythonLessonData.kt');
const jsonPath = path.resolve(__dirname, '../app/src/main/assets/lessons/python_lessons.json');

const ktSource = fs.readFileSync(ktPath, 'utf8').replace(/\r\n/g, '\n');

// Hàm trích xuất chuỗi có escape an toàn từ vị trí bắt đầu
function extractKotlinString(source, startIndex) {
    // startIndex phải trỏ tới ký tự '"' mở đầu
    if (source[startIndex] !== '"') return null;
    let res = '';
    let i = startIndex + 1;
    while (i < source.length) {
        if (source[i] === '\\') {
            const nextChar = source[i + 1];
            if (nextChar === '"') {
                res += '"';
                i += 2;
            } else if (nextChar === '\\') {
                res += '\\';
                i += 2;
            } else if (nextChar === 'n') {
                res += '\n';
                i += 2;
            } else if (nextChar === 't') {
                res += '\t';
                i += 2;
            } else if (nextChar === 'r') {
                res += '\r';
                i += 2;
            } else {
                res += nextChar;
                i += 2;
            }
        } else if (source[i] === '"') {
            // Đóng chuỗi
            return { value: res, endIndex: i };
        } else {
            res += source[i];
            i++;
        }
    }
    return null;
}

// Hàm trích xuất giá trị trường theo key (ví dụ: 'id = "')
function extractFieldString(block, key) {
    const keyIdx = block.indexOf(key);
    if (keyIdx === -1) return '';
    const quoteIdx = block.indexOf('"', keyIdx + key.length - 1);
    if (quoteIdx === -1) return '';
    const parsed = extractKotlinString(block, quoteIdx);
    return parsed ? parsed.value : '';
}

function extractOptions(block) {
    const key = 'options = listOf(';
    const startIdx = block.indexOf(key);
    if (startIdx === -1) return [];
    let i = startIdx + key.length;
    const options = [];
    while (i < block.length) {
        while (i < block.length && (block[i] === ' ' || block[i] === '\n' || block[i] === '\t' || block[i] === ',')) {
            i++;
        }
        if (block[i] === ')') break;
        if (block[i] === '"') {
            const strParsed = extractKotlinString(block, i);
            if (strParsed) {
                options.push(strParsed.value);
                i = strParsed.endIndex + 1;
            } else {
                break;
            }
        } else {
            i++;
        }
    }
    return options;
}

function extractNumber(block, key) {
    const idx = block.indexOf(key);
    if (idx === -1) return 0;
    const sub = block.substring(idx + key.length).trim();
    const match = sub.match(/^(-?\d+)/);
    return match ? parseInt(match[1], 10) : 0;
}

// Tách theo Question(
const chapters = [];
let currentChapter = null;
let currentLesson = null;

// Quét toàn bộ source theo từng dòng và cấu trúc
const lines = ktSource.split('\n');
let i = 0;
while (i < lines.length) {
    const line = lines[i].trim();
    if (line.startsWith('Chapter(')) {
        // Gom block chapter
        let block = '';
        while (i < lines.length && !lines[i].includes('lessons = listOf(')) {
            block += lines[i] + '\n';
            i++;
        }
        const id = extractFieldString(block, 'id = ');
        const title = extractFieldString(block, 'title = ');
        const subtitle = extractFieldString(block, 'subtitle = ');
        currentChapter = { id, title, subtitle, lessons: [] };
        chapters.push(currentChapter);
    } else if (line.startsWith('Lesson(')) {
        let block = '';
        while (i < lines.length && !lines[i].includes('questions = listOf(')) {
            block += lines[i] + '\n';
            i++;
        }
        const id = extractFieldString(block, 'id = ');
        const title = extractFieldString(block, 'title = ');
        const description = extractFieldString(block, 'description = ');
        currentLesson = { id, title, description, questions: [] };
        if (currentChapter) {
            currentChapter.lessons.push(currentLesson);
        }
    } else if (line.startsWith('Question(')) {
        let block = '';
        let depth = 0;
        let startLine = i;
        while (i < lines.length) {
            block += lines[i] + '\n';
            for (let c of lines[i]) {
                if (c === '(') depth++;
                if (c === ')') depth--;
            }
            if (depth <= 0) break;
            i++;
        }
        const id = extractFieldString(block, 'id = ');
        const questionText = extractFieldString(block, 'questionText = ');
        const codeSnippet = extractFieldString(block, 'codeSnippet = ');
        const options = extractOptions(block);
        const correctAnswerIdx = extractNumber(block, 'correctAnswerIdx = ');
        const explanation = extractFieldString(block, 'explanation = ');

        if (currentLesson) {
            currentLesson.questions.push({
                id,
                questionText,
                codeSnippet,
                options,
                correctAnswerIdx,
                explanation
            });
        }
    }
    i++;
}

console.log(`Đã phân tích thành công: ${chapters.length} Chương, tổng cộng ${chapters.reduce((sum, ch) => sum + ch.lessons.reduce((lsum, l) => lsum + l.questions.length, 0), 0)} câu hỏi.`);

// Kiểm tra chi tiết Bài 1.1:
const b1_1 = chapters[0]?.lessons[0];
if (b1_1) {
    console.log(`\n=== KIỂM TRA BÀI 1.1: ${b1_1.title} (${b1_1.questions.length} câu) ===`);
    b1_1.questions.forEach((q, idx) => {
        console.log(`Câu ${idx + 1} (${q.id}): ${q.questionText}`);
        if (q.codeSnippet) console.log(`   Code: ${JSON.stringify(q.codeSnippet)}`);
        console.log(`   Options (${q.options.length}): ${JSON.stringify(q.options)}`);
        console.log(`   Đáp án đúng [${q.correctAnswerIdx}]: ${q.correctAnswerIdx >= 0 ? q.options[q.correctAnswerIdx] : '(Gõ phím: ' + q.options[0] + ')'}`);
        console.log(`   Giải thích: ${q.explanation}\n`);
    });
}

// Lưu ra file JSON
fs.writeFileSync(jsonPath, JSON.stringify(chapters, null, 2), 'utf8');
console.log('Đã ghi thành công vào:', jsonPath);
