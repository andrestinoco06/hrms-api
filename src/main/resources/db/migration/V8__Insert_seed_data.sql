-- Seed data for HRMS API testing
-- This script provides initial data for manual testing and demonstration

-- Insert Departments with explicit IDs
INSERT INTO departments (id, name, location, phone, active, created_at, updated_at, created_by, updated_by) VALUES
(1, 'Engineering', 'Bogotá, Colombia', '+57-1-234-5678', true, NOW(), NOW(), 'system', 'system'),
(2, 'Marketing', 'Medellín, Colombia', '+57-4-987-6543', true, NOW(), NOW(), 'system', 'system'),
(3, 'Human Resources', 'Cali, Colombia', '+57-2-456-7890', true, NOW(), NOW(), 'system', 'system'),
(4, 'Sales', 'Barranquilla, Colombia', '+57-5-321-9876', true, NOW(), NOW(), 'system', 'system'),
(5, 'Operations', 'Cartagena, Colombia', '+57-5-654-3210', false, NOW(), NOW(), 'system', 'system');

-- Insert Skills with explicit IDs
INSERT INTO skills (id, name, category, created_at, updated_at, created_by, updated_by) VALUES
(1, 'Java', 'BACKEND', NOW(), NOW(), 'system', 'system'),
(2, 'Spring Boot', 'BACKEND', NOW(), NOW(), 'system', 'system'),
(3, 'React', 'FRONTEND', NOW(), NOW(), 'system', 'system'),
(4, 'Angular', 'FRONTEND', NOW(), NOW(), 'system', 'system'),
(5, 'PostgreSQL', 'DATA', NOW(), NOW(), 'system', 'system'),
(6, 'Docker', 'OPS', NOW(), NOW(), 'system', 'system'),
(7, 'Kubernetes', 'OPS', NOW(), NOW(), 'system', 'system'),
(8, 'JUnit', 'QA', NOW(), NOW(), 'system', 'system'),
(9, 'Selenium', 'QA', NOW(), NOW(), 'system', 'system'),
(10, 'Python', 'BACKEND', NOW(), NOW(), 'system', 'system'),
(11, 'JavaScript', 'FRONTEND', NOW(), NOW(), 'system', 'system'),
(12, 'AWS', 'OPS', NOW(), NOW(), 'system', 'system');

-- Insert Employees with explicit IDs
INSERT INTO employees (id, name, email, phone, gender, status, hire_date, annual_salary, department_id, deleted, created_at, updated_at, created_by, updated_by) VALUES
(1, 'Juan Carlos Pérez', 'juan.perez@company.com', '+57-300-123-4567', 'MALE', 'ACTIVE', '2023-01-15', 120000000.00, 1, false, NOW(), NOW(), 'system', 'system'),
(2, 'María González', 'maria.gonzalez@company.com', '+57-310-987-6543', 'FEMALE', 'ACTIVE', '2023-02-20', 95000000.00, 1, false, NOW(), NOW(), 'system', 'system'),
(3, 'Carlos Rodriguez', 'carlos.rodriguez@company.com', '+57-320-456-7890', 'MALE', 'ACTIVE', '2023-03-10', 85000000.00, 2, false, NOW(), NOW(), 'system', 'system'),
(4, 'Ana Martínez', 'ana.martinez@company.com', '+57-315-321-9876', 'FEMALE', 'ACTIVE', '2023-04-05', 75000000.00, 3, false, NOW(), NOW(), 'system', 'system'),
(5, 'Luis Herrera', 'luis.herrera@company.com', '+57-301-654-3210', 'MALE', 'INACTIVE', '2022-12-01', 90000000.00, 1, false, NOW(), NOW(), 'system', 'system'),
(6, 'Sofia López', 'sofia.lopez@company.com', '+57-312-111-2222', 'FEMALE', 'ACTIVE', '2023-05-15', 110000000.00, 4, false, NOW(), NOW(), 'system', 'system'),
(7, 'Diego Vargas', 'diego.vargas@company.com', '+57-305-333-4444', 'MALE', 'ACTIVE', '2023-06-01', 100000000.00, 1, false, NOW(), NOW(), 'system', 'system'),
(8, 'Camila Torres', 'camila.torres@company.com', '+57-318-555-6666', 'FEMALE', 'ACTIVE', '2023-07-10', 80000000.00, 2, false, NOW(), NOW(), 'system', 'system');

-- Insert Employee-Skills relationships
INSERT INTO employee_skills (employee_id, skill_id) VALUES
-- Juan Carlos Pérez (Backend Developer)
(1, 1), (1, 2), (1, 5), (1, 6), (1, 8),
-- María González (Frontend Developer)
(2, 3), (2, 4), (2, 11), (2, 9),
-- Carlos Rodriguez (Marketing - some tech skills)
(3, 11), (3, 3),
-- Ana Martínez (HR - no technical skills for this example)
-- Luis Herrera (Full Stack Developer - inactive)
(5, 1), (5, 2), (5, 3), (5, 5), (5, 6),
-- Sofia López (Sales Manager)
(6, 11),
-- Diego Vargas (DevOps Engineer)
(7, 1), (7, 6), (7, 7), (7, 12), (7, 5),
-- Camila Torres (Frontend/Marketing)
(8, 3), (8, 4), (8, 11);

-- Insert Projects with explicit IDs
INSERT INTO projects (id, name, client, start_date, end_date, status, deleted, created_at, updated_at, created_by, updated_by) VALUES
(1, 'E-commerce Platform', 'ACME Corporation', '2024-01-01', '2024-06-30', 'IN_PROGRESS', false, NOW(), NOW(), 'system', 'system'),
(2, 'Mobile Banking App', 'Banco Nacional', '2024-02-15', '2024-08-15', 'IN_PROGRESS', false, NOW(), NOW(), 'system', 'system'),
(3, 'CRM System', 'TechSolutions SAS', '2023-11-01', '2024-03-31', 'CLOSED', false, NOW(), NOW(), 'system', 'system'),
(4, 'Data Analytics Dashboard', 'Analytics Plus', '2024-03-01', '2024-09-01', 'PLANNED', false, NOW(), NOW(), 'system', 'system'),
(5, 'Legacy System Migration', 'Old Corp', '2023-08-01', '2024-01-31', 'PAUSED', false, NOW(), NOW(), 'system', 'system'),
(6, 'AI Customer Service', 'Future Tech', '2024-04-01', '2024-12-31', 'IN_PROGRESS', false, NOW(), NOW(), 'system', 'system');

-- Insert Employee-Project assignments
INSERT INTO employee_projects (employee_id, project_id, role, allocation_percentage, assignment_date, created_at, updated_at, created_by, updated_by) VALUES
-- E-commerce Platform (Project 1)
(1, 1, 'TL', 80, '2024-01-01', NOW(), NOW(), 'system', 'system'),
(2, 1, 'DEV', 70, '2024-01-05', NOW(), NOW(), 'system', 'system'),
(7, 1, 'DEV', 60, '2024-01-10', NOW(), NOW(), 'system', 'system'),

-- Mobile Banking App (Project 2)
(1, 2, 'DEV', 20, '2024-02-15', NOW(), NOW(), 'system', 'system'),
(6, 2, 'PM', 50, '2024-02-15', NOW(), NOW(), 'system', 'system'),
(7, 2, 'DEV', 40, '2024-02-20', NOW(), NOW(), 'system', 'system'),

-- CRM System (Project 3) - Closed project
(2, 3, 'DEV', 30, '2023-11-01', NOW(), NOW(), 'system', 'system'),
(8, 3, 'DEV', 100, '2023-11-01', NOW(), NOW(), 'system', 'system'),

-- Data Analytics Dashboard (Project 4) - Planned
-- No assignments yet for planned project

-- AI Customer Service (Project 6)
(6, 6, 'PM', 50, '2024-04-01', NOW(), NOW(), 'system', 'system');

-- Reset sequences to continue from next available ID
SELECT setval('departments_id_seq', (SELECT MAX(id) FROM departments));
SELECT setval('skills_id_seq', (SELECT MAX(id) FROM skills));
SELECT setval('employees_id_seq', (SELECT MAX(id) FROM employees));
SELECT setval('projects_id_seq', (SELECT MAX(id) FROM projects));
