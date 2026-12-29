BEGIN;
CREATE TABLE IF NOT EXISTS game_catalogs (
  game_type VARCHAR(20) NOT NULL,
  language VARCHAR(20) NOT NULL,
  revision INT NOT NULL DEFAULT 1,
  catalog JSONB NOT NULL,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (game_type, language)
);

CREATE TABLE IF NOT EXISTS game_sessions (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  game_type VARCHAR(20) NOT NULL,
  language VARCHAR(20) NOT NULL,
  score INT NOT NULL DEFAULT 0,
  correct_count INT NOT NULL DEFAULT 0,
  wrong_count INT NOT NULL DEFAULT 0,
  best_streak INT NOT NULL DEFAULT 0,
  end_reason VARCHAR(30) NOT NULL,
  tier_rank INT NOT NULL DEFAULT 0,
  commands JSONB NOT NULL DEFAULT '[]'::jsonb,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_game_sessions_user_date ON game_sessions(user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_game_sessions_leaderboard ON game_sessions(game_type, language, score DESC);
COMMIT;

