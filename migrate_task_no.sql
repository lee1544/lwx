-- 任务组改造：允许一天多组
ALTER TABLE daily_task DROP INDEX uk_user_date;
ALTER TABLE daily_task ADD COLUMN task_no INT NULL AFTER user_id;
UPDATE daily_task SET task_no = 1 WHERE task_no IS NULL;
SELECT id, task_no, task_date, completed FROM daily_task;
