const fs = require('node:fs');
const path = require('node:path');

function parseKotlinBlocks(content, blockName) {
  const results = [];
  const startTag = blockName + '(';
  let pos = 0;

  while ((pos = content.indexOf(startTag, pos)) !== -1) {
    const startPos = pos + startTag.length;
    let depth = 1;
    let inString = false;
    let isTriple = false;
    let endPos = startPos;

    for (let i = startPos; i < content.length; i++) {
      const c = content[i];
      if (!inString) {
        if (content.startsWith('"""', i)) {
          inString = true;
          isTriple = true;
          i += 2;
        } else if (c === '"') {
          inString = true;
          isTriple = false;
        } else if (c === '(') {
          depth++;
        } else if (c === ')') {
          depth--;
          if (depth === 0) {
            endPos = i;
            break;
          }
        }
      } else {
        if (isTriple) {
          if (content.startsWith('"""', i)) {
            inString = false;
            i += 2;
          }
        } else {
          if (c === '\\') {
            i++; // skip escaped char
          } else if (c === '"') {
            inString = false;
          }
        }
      }
    }

    const blockText = content.slice(startPos, endPos);
    pos = endPos;

    // Trích xuất các fields từ blockText
    const extractStringField = (fieldName) => {
      const m = blockText.match(new RegExp(fieldName + '\\s*=\\s*("""([\\s\\S]*?)"""|"((?:\\\\.|[^"\\\\])*)")'));
      if (!m) return '';
      if (m[2] !== undefined) return m[2];
      return (m[3] || '')
        .replace(/\\"/g, '"')
        .replace(/\\n/g, '\n')
        .replace(/\\t/g, '\t')
        .replace(/\\\\/g, '\\');
    };

    const extractIntField = (fieldName) => {
      const m = blockText.match(new RegExp(fieldName + '\\s*=\\s*(\\d+)'));
      return m ? parseInt(m[1], 10) : 0;
    };

    const extractListField = (fieldName) => {
      const m = blockText.match(new RegExp(fieldName + '\\s*=\\s*listOf\\(([^)]+)\\)'));
      if (!m) return [];
      const listContent = m[1];
      const items = [];
      const itemRegex = /"((?:\\.|[^"\\])*)"/g;
      let im;
      while ((im = itemRegex.exec(listContent)) !== null) {
        items.push(im[1].replace(/\\"/g, '"').replace(/\\n/g, '\n').replace(/\\\\/g, '\\'));
      }
      return items;
    };

    const id = extractStringField('id');
    const language = extractStringField('language');
    const level = extractIntField('level');

    if (blockName === 'RushQuestion') {
      const code = extractStringField('code');
      const answer = extractStringField('answer');
      const wrongAnswers = extractListField('wrongAnswers');
      const explanation = extractStringField('explanation');
      results.push({ id, language, level, code, answer, wrongAnswers, explanation });
    } else if (blockName === 'BugHuntQuestion') {
      const title = extractStringField('title');
      const code = extractStringField('code');
      const buggyLine = extractIntField('buggyLine');
      const bugName = extractStringField('bugName');
      const explanation = extractStringField('explanation');
      results.push({ id, language, level, title, code, buggyLine, bugName, explanation });
    }
  }

  return results;
}

const rushKtPath = path.join(__dirname, '../../app/src/main/java/com/example/data/OutputRushQuestionBank.kt');
const rushContent = fs.readFileSync(rushKtPath, 'utf8');
const rushQuestions = parseKotlinBlocks(rushContent, 'RushQuestion');

const rushTiers = [
  { rank: 1, label: 'Đồng', minCorrect: 4, xp: 10, gems: 5 },
  { rank: 2, label: 'Bạc', minCorrect: 8, xp: 20, gems: 10 },
  { rank: 3, label: 'Vàng', minCorrect: 12, xp: 35, gems: 20 }
];

fs.writeFileSync(
  path.join(__dirname, '../data/output_rush_full.json'),
  JSON.stringify({ roundSeconds: 75, maxLives: 3, maxAnswers: 30, tiers: rushTiers, questions: rushQuestions }, null, 2),
  'utf8'
);
console.log('Output Rush extracted:', rushQuestions.length);

const bugHuntKtPath = path.join(__dirname, '../../app/src/main/java/com/example/data/BugHuntQuestionBank.kt');
const bugHuntContent = fs.readFileSync(bugHuntKtPath, 'utf8');
const bugHuntQuestions = parseKotlinBlocks(bugHuntContent, 'BugHuntQuestion');

fs.writeFileSync(
  path.join(__dirname, '../data/bug_hunt_full.json'),
  JSON.stringify({ roundSeconds: 75, maxLives: 3, maxAnswers: 30, tiers: rushTiers, questions: bugHuntQuestions }, null, 2),
  'utf8'
);
console.log('Bug Hunt extracted:', bugHuntQuestions.length);
