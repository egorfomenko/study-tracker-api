ALTER TABLE tags
    ADD COLUMN daily_goal_minutes integer NOT NULL DEFAULT 0,
    ADD CONSTRAINT tags_daily_goal_minutes_range CHECK (daily_goal_minutes BETWEEN 0 AND 1440);
