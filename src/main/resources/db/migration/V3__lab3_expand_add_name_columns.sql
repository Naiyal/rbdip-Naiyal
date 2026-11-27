
-- ЛР3: Expand and Backfill

ALTER TABLE customers
    ADD COLUMN first_name VARCHAR(255),
    ADD COLUMN last_name VARCHAR(255);

UPDATE customers
SET first_name = split_part(full_name, ' ', 1),
    last_name = CASE
        WHEN strpos(full_name, ' ') > 0
        THEN substring(full_name FROM strpos(full_name, ' ') + 1)
        ELSE ''
    END
WHERE full_name IS NOT NULL;
