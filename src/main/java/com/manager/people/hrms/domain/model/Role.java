package com.manager.people.hrms.domain.model;

/**
 * User roles enumeration for authorization.
 * Defines the different access levels in the system.
 */
public enum Role {
    /**
     * Administrator - Full access to all operations including:
     * - Create/delete Departments and Skills
     * - Soft delete Employee and Project
     * - All CRUD operations
     */
    ADMIN,
    
    /**
     * Manager - Operational access including:
     * - Manage assignments (employee-project)
     * - Project CRUD (no hard delete)
     * - Employee management
     */
    MANAGER,
    
    /**
     * Viewer - Read-only access:
     * - View all entities
     * - Generate reports
     * - No write operations
     */
    VIEWER
}
