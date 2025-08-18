-- Create employee_projects table (many-to-many with attributes)
CREATE TABLE employee_projects (
    id BIGSERIAL PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    project_id BIGINT NOT NULL,
    role VARCHAR(10) NOT NULL,
    allocation_percentage INTEGER NOT NULL,
    assignment_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    CONSTRAINT fk_employee_projects_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT fk_employee_projects_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    CONSTRAINT uk_employee_projects_unique UNIQUE (employee_id, project_id)
);

-- Create indexes
CREATE INDEX idx_employee_projects_employee ON employee_projects(employee_id);
CREATE INDEX idx_employee_projects_project ON employee_projects(project_id);
CREATE INDEX idx_employee_projects_assignment_date ON employee_projects(assignment_date);

-- Add check constraints
ALTER TABLE employee_projects ADD CONSTRAINT chk_employee_projects_role 
CHECK (role IN ('DEV', 'QA', 'TL', 'PM'));

ALTER TABLE employee_projects ADD CONSTRAINT chk_employee_projects_allocation 
CHECK (allocation_percentage >= 0 AND allocation_percentage <= 100);
