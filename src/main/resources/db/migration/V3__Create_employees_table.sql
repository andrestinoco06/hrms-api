-- Create employees table
CREATE TABLE employees (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),
    gender VARCHAR(10) NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
    hire_date DATE NOT NULL,
    annual_salary DECIMAL(15,2) NOT NULL,
    deleted BOOLEAN NOT NULL DEFAULT false,
    department_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    CONSTRAINT fk_employees_department FOREIGN KEY (department_id) REFERENCES departments(id)
);

-- Create indexes
CREATE INDEX idx_employees_email ON employees(email);
CREATE INDEX idx_employees_status ON employees(status);
CREATE INDEX idx_employees_department ON employees(department_id);
CREATE INDEX idx_employees_deleted ON employees(deleted);
CREATE INDEX idx_employees_hire_date ON employees(hire_date);

-- Add check constraints
ALTER TABLE employees ADD CONSTRAINT chk_employees_gender 
CHECK (gender IN ('MALE', 'FEMALE', 'OTHER'));

ALTER TABLE employees ADD CONSTRAINT chk_employees_status 
CHECK (status IN ('ACTIVE', 'INACTIVE'));

ALTER TABLE employees ADD CONSTRAINT chk_employees_salary 
CHECK (annual_salary > 0);
