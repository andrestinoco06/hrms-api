-- Create projects table
CREATE TABLE projects (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    client VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'PLANNED',
    deleted BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
);

-- Create indexes
CREATE INDEX idx_projects_name ON projects(name);
CREATE INDEX idx_projects_client ON projects(client);
CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_projects_deleted ON projects(deleted);
CREATE INDEX idx_projects_start_date ON projects(start_date);
CREATE INDEX idx_projects_end_date ON projects(end_date);

-- Add check constraints
ALTER TABLE projects ADD CONSTRAINT chk_projects_status 
CHECK (status IN ('PLANNED', 'IN_PROGRESS', 'PAUSED', 'CLOSED'));

ALTER TABLE projects ADD CONSTRAINT chk_projects_dates 
CHECK (end_date IS NULL OR end_date >= start_date);
