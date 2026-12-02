ALTER TABLE study_sessions
    DROP CONSTRAINT study_sessions_task_id_fkey;

ALTER TABLE study_sessions
    ADD CONSTRAINT study_sessions_task_id_fkey
    FOREIGN KEY (task_id) REFERENCES tasks(task_id)
    ON DELETE SET NULL;