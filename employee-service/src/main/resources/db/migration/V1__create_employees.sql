
CREATE TABLE employees (

                           id UUID PRIMARY KEY,

                           name VARCHAR(100) NOT NULL,

                           email VARCHAR(255) NOT NULL,

                           department VARCHAR(100) NOT NULL,

                           CONSTRAINT uk_employees_email UNIQUE (email),

                           CONSTRAINT chk_employees_email_lowercase
                               CHECK (email = LOWER(email))

);
