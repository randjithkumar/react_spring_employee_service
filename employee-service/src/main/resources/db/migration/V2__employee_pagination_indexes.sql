CREATE INDEX IF NOT EXISTS idx_employees_name_id
    ON employees (name, id);

CREATE INDEX IF NOT EXISTS idx_employees_department_id
    ON employees (department, id);

CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX IF NOT EXISTS idx_employee_name_trgm
    ON employees
    USING GIN (LOWER(name) gin_trgm_ops);

-- EXPLAIN (ANALYZE, BUFFERS)
-- SELECT *
-- FROM employees
-- ORDER BY name, id
-- LIMIT 20 OFFSET 0;

-- EXPLAIN (ANALYZE, BUFFERS)
-- SELECT *
-- FROM employees
-- ORDER BY name, id
-- LIMIT 20 OFFSET 50000;