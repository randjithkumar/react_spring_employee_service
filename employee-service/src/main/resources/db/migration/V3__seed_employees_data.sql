INSERT INTO employees (
    id,
    name,
    email,
    department
)
SELECT
    gen_random_uuid(),
    'Performance Employee ' || n,
    'perf-test-' || n || '@example.com',
    (ARRAY[
         'IT',
     'Finance',
     'HR',
     'Engineering',
     'Operations'
         ])[1 + (n % 5)]
FROM generate_series(1, 1000) AS n
WHERE (SELECT COUNT(*) FROM employees) < 10
ON CONFLICT (email) DO NOTHING;