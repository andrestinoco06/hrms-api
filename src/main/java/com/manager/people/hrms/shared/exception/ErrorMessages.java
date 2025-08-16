package com.manager.people.hrms.shared.exception;

public final class ErrorMessages {
    public static final String DEPARTMENT_NOT_FOUND = "Department not found with ID: %d";
    public static final String DEPARTMENT_NAME_EXISTS = "Department with name '%s' already exists";
    public static final String EMPLOYEE_NOT_FOUND = "Employee not found with ID: %d";
    public static final String EMPLOYEE_EMAIL_EXISTS = "Employee with email '%s' already exists";
    public static final String PROJECT_NOT_FOUND = "Project not found with ID: %d";
    public static final String PROJECT_NAME_EXISTS = "Project with name '%s' already exists";
    public static final String INVALID_DATE_RANGE = "End date cannot be before start date";
    public static final String SKILLS_NOT_FOUND = "One or more skills not found";
    public static final String ENTITY_DELETED = "%s with ID %d has been deleted";
    public static final String ALLOCATION_PERCENTAGE_INVALID = "Allocation percentage must be between %d and %d";
    public static final String ALLOCATION_LIMIT_EXCEEDED = "Total allocation percentage for employee exceeds 100%% in overlapping date ranges";
    public static final String ASSIGNMENT_ALREADY_EXISTS = "Employee is already assigned to this project";
    public static final String ASSIGNMENT_NOT_FOUND = "No assignment found for employee %d and project %d";
    public static final String EMPLOYEE_PROJECT_ID_NULL = "Employee ID and Project ID cannot be null";
    public static final String PROJECT_ROLE_NULL = "Project role cannot be null";
    public static final String PROJECT_NULL_FOR_ASSIGNMENT = "Project cannot be null for assignment";
    public static final String EMPLOYEE_ID_NULL_FOR_ALLOCATION = "Employee ID cannot be null for allocation validation";
    public static final String ASSIGNMENT_DATE_NULL = "Assignment date cannot be null";
    public static final String EMPLOYEE_NULL_FOR_ASSIGNMENT = "Employee cannot be null for assignment";
    public static final String INVALID_EMPLOYEE_STATUS = "Invalid status value: %s. Valid values: ACTIVE, INACTIVE";
    public static final String SKILL_NOT_FOUND = "Skill not found with ID: %d";
    public static final String SKILL_NAME_EXISTS = "Skill with name '%s' already exists";
    public static final String USER_NOT_FOUND = "User not found: %s";

    private ErrorMessages() {}
}
