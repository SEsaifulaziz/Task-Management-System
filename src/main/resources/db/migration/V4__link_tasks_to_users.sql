ALTER TABLE tasks ADD COLUMN created_by BIGINT NULL;
ALTER TABLE tasks ADD COLUMN updated_at DATETIME(6) NULL;

-- Task made before accounts existed are given to the earliest account.
-- If there are no accounts at all, they cannot belong to anyone and are removed

UPDATE tasks SET tasks.created_by = (SELECT  MIN(id) FROM  users) WHERE tasks.created_by IS NULL;
DELETE FROM tasks WHERE tasks.created_by IS  NULL;

UPDATE tasks SET tasks.updated_at = created_at WHERE  tasks.updated_at IS NULL;
UPDATE tasks SET status = 'TODO' WHERE status IS  NULL;
UPDATE tasks SET priority = 'MEDIUM' WHERE priority IS  NULL;

ALTER TABLE tasks
    MODIFY COLUMN created_by BIGINT NOT NULL,
    MODIFY COLUMN updated_at DATETIME(6) NOT NULL,
    MODIFY COLUMN status VARCHAR(20) NOT NULL,
    MODIFY COLUMN priority VARCHAR(20) NOT NULL;

-- Serves "my tasks, filtered by status" and foreign key below.
CREATE INDEX idx_tasks_created_by_status ON tasks (created_by, status);

-- RESTRICT: a user who still has tasks cannot be deleted.
ALTER TABLE tasks
    ADD CONSTRAINT fk_tasks_created_by FOREIGN KEY (created_by) REFERENCES users (id) ON DELETE RESTRICT;