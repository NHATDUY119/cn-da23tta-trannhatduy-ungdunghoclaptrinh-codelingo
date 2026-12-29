BEGIN;

-- 1. Bổ sung CHECK constraints cho bảng game_catalogs
ALTER TABLE game_catalogs DROP CONSTRAINT IF EXISTS chk_game_catalogs_type;
ALTER TABLE game_catalogs ADD CONSTRAINT chk_game_catalogs_type CHECK (game_type IN ('rush', 'bughunt'));

ALTER TABLE game_catalogs DROP CONSTRAINT IF EXISTS chk_game_catalogs_lang;
ALTER TABLE game_catalogs ADD CONSTRAINT chk_game_catalogs_lang CHECK (language IN ('python', 'c'));

ALTER TABLE game_catalogs DROP CONSTRAINT IF EXISTS chk_game_catalogs_revision;
ALTER TABLE game_catalogs ADD CONSTRAINT chk_game_catalogs_revision CHECK (revision >= 1);

-- 2. Bổ sung CHECK constraints cho bảng game_sessions
ALTER TABLE game_sessions DROP CONSTRAINT IF EXISTS chk_game_sessions_type;
ALTER TABLE game_sessions ADD CONSTRAINT chk_game_sessions_type CHECK (game_type IN ('rush', 'bughunt'));

ALTER TABLE game_sessions DROP CONSTRAINT IF EXISTS chk_game_sessions_lang;
ALTER TABLE game_sessions ADD CONSTRAINT chk_game_sessions_lang CHECK (language IN ('python', 'c'));

ALTER TABLE game_sessions DROP CONSTRAINT IF EXISTS chk_game_sessions_score;
ALTER TABLE game_sessions ADD CONSTRAINT chk_game_sessions_score CHECK (score >= 0);

ALTER TABLE game_sessions DROP CONSTRAINT IF EXISTS chk_game_sessions_correct;
ALTER TABLE game_sessions ADD CONSTRAINT chk_game_sessions_correct CHECK (correct_count >= 0);

ALTER TABLE game_sessions DROP CONSTRAINT IF EXISTS chk_game_sessions_wrong;
ALTER TABLE game_sessions ADD CONSTRAINT chk_game_sessions_wrong CHECK (wrong_count >= 0);

ALTER TABLE game_sessions DROP CONSTRAINT IF EXISTS chk_game_sessions_streak;
ALTER TABLE game_sessions ADD CONSTRAINT chk_game_sessions_streak CHECK (best_streak >= 0);

ALTER TABLE game_sessions DROP CONSTRAINT IF EXISTS chk_game_sessions_tier;
ALTER TABLE game_sessions ADD CONSTRAINT chk_game_sessions_tier CHECK (tier_rank >= 0);

-- 3. Kích hoạt Row Level Security (RLS) bảo vệ Supabase PostgREST
ALTER TABLE game_catalogs ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS "Allow public read game_catalogs" ON game_catalogs;
CREATE POLICY "Allow public read game_catalogs" ON game_catalogs FOR SELECT USING (true);

ALTER TABLE game_sessions ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS "Users can read own game sessions" ON game_sessions;
CREATE POLICY "Users can read own game sessions" ON game_sessions FOR SELECT USING (auth.uid() = user_id);

COMMIT;

