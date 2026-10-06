BEGIN;
ALTER TABLE users ADD COLUMN IF NOT EXISTS state_revision BIGINT NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN IF NOT EXISTS double_xp_end_at TIMESTAMPTZ;
ALTER TABLE users ADD COLUMN IF NOT EXISTS double_xp_started_at TIMESTAMPTZ;
ALTER TABLE user_mistakes ADD COLUMN IF NOT EXISTS question_snapshot JSONB;
ALTER TABLE courses ADD COLUMN IF NOT EXISTS revision BIGINT;
UPDATE courses SET revision = FLOOR(EXTRACT(EPOCH FROM updated_at)) WHERE revision IS NULL;
ALTER TABLE courses ALTER COLUMN revision SET DEFAULT 1;
ALTER TABLE courses ALTER COLUMN revision SET NOT NULL;
ALTER TABLE chapters ADD COLUMN IF NOT EXISTS is_archived BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE lessons ADD COLUMN IF NOT EXISTS is_archived BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE questions ADD COLUMN IF NOT EXISTS is_archived BOOLEAN NOT NULL DEFAULT FALSE;
CREATE TABLE IF NOT EXISTS curriculum_snapshots (
  course_id VARCHAR(50) NOT NULL REFERENCES courses(id),
  revision BIGINT NOT NULL,
  chapters JSONB NOT NULL,
  PRIMARY KEY (course_id, revision)
);
CREATE TABLE IF NOT EXISTS progress_events (
  user_id UUID NOT NULL REFERENCES users(id),
  event_id UUID NOT NULL,
  kind TEXT NOT NULL,
  payload JSONB NOT NULL,
  result JSONB NOT NULL,
  occurred_at TIMESTAMPTZ NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (user_id, event_id)
);
CREATE TABLE IF NOT EXISTS quest_activity (
  user_id UUID NOT NULL REFERENCES users(id),
  day DATE NOT NULL,
  lessons INT NOT NULL DEFAULT 0,
  correct_answers INT NOT NULL DEFAULT 0,
  mistakes_fixed INT NOT NULL DEFAULT 0,
  perfect_lessons INT NOT NULL DEFAULT 0,
  claimed INT[] NOT NULL DEFAULT '{}',
  PRIMARY KEY (user_id, day)
);
CREATE TABLE IF NOT EXISTS reward_sources (
  user_id UUID NOT NULL REFERENCES users(id),
  source TEXT NOT NULL,
  PRIMARY KEY (user_id, source)
);
CREATE TABLE IF NOT EXISTS api_rate_limits (
  bucket TEXT NOT NULL,
  window_start BIGINT NOT NULL,
  hits INT NOT NULL DEFAULT 1,
  PRIMARY KEY (bucket, window_start)
);
CREATE INDEX IF NOT EXISTS idx_progress_events_date ON progress_events(user_id, occurred_at);
CREATE INDEX IF NOT EXISTS idx_progress_answer_attempt ON progress_events(user_id,(payload->>'attemptId')) WHERE kind='answer';
COMMIT;
