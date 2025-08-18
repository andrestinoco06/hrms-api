package com.manager.people.hrms.application.service;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willDoNothing;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.manager.people.hrms.application.service.assignment.EmployeeProjectFactory;
import com.manager.people.hrms.domain.model.Employee;
import com.manager.people.hrms.domain.model.EmployeeProject;
import com.manager.people.hrms.domain.model.Project;
import com.manager.people.hrms.domain.model.ProjectRole;
import com.manager.people.hrms.domain.repository.EmployeeProjectRepository;
import com.manager.people.hrms.domain.repository.EmployeeRepository;
import com.manager.people.hrms.domain.repository.ProjectRepository;
import com.manager.people.hrms.shared.exception.BusinessRuleViolationException;
import com.manager.people.hrms.shared.exception.EntityNotFoundException;
import com.manager.people.hrms.shared.exception.ErrorCode;

@ExtendWith(MockitoExtension.class)
class ProjectAssignmentServiceTest {
    @Mock EmployeeProjectRepository employeeProjectRepository;
    @Mock EmployeeRepository employeeRepository;
    @Mock ProjectRepository projectRepository;
    @Mock EmployeeProjectFactory employeeProjectFactory;
    @InjectMocks ProjectAssignmentService projectAssignmentService;

    private static Employee setId(Employee employee, Long id) {
        try {
            Class<?> clazz = employee.getClass();
            while (clazz != null) {
                try {
                    Field idField = clazz.getDeclaredField("id");
                    idField.setAccessible(true);
                    idField.set(employee, id);
                    return employee;
                } catch (NoSuchFieldException e) {
                    clazz = clazz.getSuperclass();
                }
            }
            throw new RuntimeException("Field 'id' not found in class hierarchy");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    private static Project setId(Project project, Long id) {
        try {
            Class<?> clazz = project.getClass();
            while (clazz != null) {
                try {
                    Field idField = clazz.getDeclaredField("id");
                    idField.setAccessible(true);
                    idField.set(project, id);
                    return project;
                } catch (NoSuchFieldException e) {
                    clazz = clazz.getSuperclass();
                }
            }
            throw new RuntimeException("Field 'id' not found in class hierarchy");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    private static EmployeeProject setId(EmployeeProject ep, Long id) {
        try {
            Class<?> clazz = ep.getClass();
            while (clazz != null) {
                try {
                    Field idField = clazz.getDeclaredField("id");
                    idField.setAccessible(true);
                    idField.set(ep, id);
                    return ep;
                } catch (NoSuchFieldException e) {
                    clazz = clazz.getSuperclass();
                }
            }
            throw new RuntimeException("Field 'id' not found in class hierarchy");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Nested
    @DisplayName("assignEmployeeToProject")
    class AssignEmployeeToProject {
        @Test
        void should_assign_employee_when_valid() {
            given(employeeProjectRepository.existsByEmployeeIdAndProjectId(1L, 2L)).willReturn(false);
            Employee emp = setId(Employee.builder().name("John").build(), 1L);
            Project proj = setId(Project.builder().name("HRMS").build(), 2L);
            given(employeeRepository.findById(1L)).willReturn(Optional.of(emp));
            given(projectRepository.findById(2L)).willReturn(Optional.of(proj));
            EmployeeProject assignment = setId(EmployeeProject.builder().employee(emp).project(proj).role(ProjectRole.DEV).allocationPercentage(50).assignmentDate(LocalDate.now()).build(), 100L);
            given(employeeProjectFactory.createAssignment(emp, proj, ProjectRole.DEV, 50, LocalDate.now())).willReturn(assignment);
            given(employeeProjectRepository.save(any(EmployeeProject.class))).willReturn(assignment);
            EmployeeProject result = projectAssignmentService.assignEmployeeToProject(1L, 2L, ProjectRole.DEV, 50, LocalDate.now());
            assertThat(result.getId()).isEqualTo(100L);
            assertThat(result.getRole()).isEqualTo(ProjectRole.DEV);
        }
        @Test
        void should_throw_when_already_assigned() {
            given(employeeProjectRepository.existsByEmployeeIdAndProjectId(1L, 2L)).willReturn(true);
            assertThatThrownBy(() -> projectAssignmentService.assignEmployeeToProject(1L, 2L, ProjectRole.DEV, 50, LocalDate.now()))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.BUSINESS_RULE_VIOLATION)
                .hasMessageContaining("already assigned");
        }
        @Test
        void should_throw_when_employee_not_found() {
            given(employeeProjectRepository.existsByEmployeeIdAndProjectId(1L, 2L)).willReturn(false);
            given(employeeRepository.findById(1L)).willReturn(Optional.empty());
            assertThatThrownBy(() -> projectAssignmentService.assignEmployeeToProject(1L, 2L, ProjectRole.DEV, 50, LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employee not found with ID: 1");
        }
        @Test
        void should_throw_when_project_not_found() {
            given(employeeProjectRepository.existsByEmployeeIdAndProjectId(1L, 2L)).willReturn(false);
            Employee emp = setId(Employee.builder().name("John").build(), 1L);
            given(employeeRepository.findById(1L)).willReturn(Optional.of(emp));
            given(projectRepository.findById(2L)).willReturn(Optional.empty());
            assertThatThrownBy(() -> projectAssignmentService.assignEmployeeToProject(1L, 2L, ProjectRole.DEV, 50, LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Project not found with ID: 2");
        }
        @Test
        void should_throw_when_role_is_null() {
            assertThatThrownBy(() -> projectAssignmentService.assignEmployeeToProject(1L, 2L, null, 50, LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Project role cannot be null");
        }
        @Test
        void should_use_today_when_assignmentDate_is_null() {
            given(employeeProjectRepository.existsByEmployeeIdAndProjectId(1L, 2L)).willReturn(false);
            Employee emp = setId(Employee.builder().name("John").build(), 1L);
            Project proj = setId(Project.builder().name("HRMS").build(), 2L);
            given(employeeRepository.findById(1L)).willReturn(Optional.of(emp));
            given(projectRepository.findById(2L)).willReturn(Optional.of(proj));
            EmployeeProject assignment = setId(EmployeeProject.builder().employee(emp).project(proj).role(ProjectRole.DEV).allocationPercentage(50).assignmentDate(LocalDate.now()).build(), 100L);
            given(employeeProjectFactory.createAssignment(any(), any(), any(), any(), any())).willReturn(assignment);
            given(employeeProjectRepository.save(any(EmployeeProject.class))).willReturn(assignment);
            EmployeeProject result = projectAssignmentService.assignEmployeeToProject(1L, 2L, ProjectRole.DEV, 50, null);
            assertThat(result.getId()).isEqualTo(100L);
        }
        @Test
        void should_throw_when_employeeId_or_projectId_is_null() {
            assertThatThrownBy(() -> projectAssignmentService.assignEmployeeToProject(null, 2L, ProjectRole.DEV, 50, LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employee ID and Project ID cannot be null");
            assertThatThrownBy(() -> projectAssignmentService.assignEmployeeToProject(1L, null, ProjectRole.DEV, 50, LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employee ID and Project ID cannot be null");
        }
    }

    @Nested
    @DisplayName("removeEmployeeFromProject")
    class RemoveEmployeeFromProject {
        @Test
        void should_remove_assignment_when_exists() {
            given(employeeProjectRepository.existsByEmployeeIdAndProjectId(1L, 2L)).willReturn(true);
            willDoNothing().given(employeeProjectRepository).deleteByEmployeeIdAndProjectId(1L, 2L);
            projectAssignmentService.removeEmployeeFromProject(1L, 2L);
            then(employeeProjectRepository).should().deleteByEmployeeIdAndProjectId(1L, 2L);
        }
        @Test
        void should_throw_when_assignment_not_found() {
            given(employeeProjectRepository.existsByEmployeeIdAndProjectId(1L, 2L)).willReturn(false);
            assertThatThrownBy(() -> projectAssignmentService.removeEmployeeFromProject(1L, 2L))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.BUSINESS_RULE_VIOLATION)
                .hasMessageContaining("No assignment found");
        }
        @Test
        void should_throw_when_employeeId_or_projectId_is_null() {
            assertThatThrownBy(() -> projectAssignmentService.removeEmployeeFromProject(null, 2L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employee ID and Project ID cannot be null");
            assertThatThrownBy(() -> projectAssignmentService.removeEmployeeFromProject(1L, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employee ID and Project ID cannot be null");
        }
    }

    @Nested
    @DisplayName("updateAssignment")
    class UpdateAssignment {
        @Test
        void should_update_assignment_when_valid() {
            willDoNothing().given(employeeProjectRepository).deleteByEmployeeIdAndProjectId(1L, 2L);
            given(employeeProjectRepository.existsByEmployeeIdAndProjectId(1L, 2L)).willReturn(true, false);
            Employee emp = setId(Employee.builder().name("John").build(), 1L);
            Project proj = setId(Project.builder().name("HRMS").build(), 2L);
            given(employeeRepository.findById(1L)).willReturn(Optional.of(emp));
            given(projectRepository.findById(2L)).willReturn(Optional.of(proj));
            EmployeeProject assignment = setId(EmployeeProject.builder().employee(emp).project(proj).role(ProjectRole.PM).allocationPercentage(80).assignmentDate(LocalDate.now()).build(), 200L);
            given(employeeProjectFactory.createAssignment(emp, proj, ProjectRole.PM, 80, LocalDate.now())).willReturn(assignment);
            given(employeeProjectRepository.save(any(EmployeeProject.class))).willReturn(assignment);
            EmployeeProject result = projectAssignmentService.updateAssignment(1L, 2L, ProjectRole.PM, 80, LocalDate.now());
            assertThat(result.getId()).isEqualTo(200L);
            assertThat(result.getRole()).isEqualTo(ProjectRole.PM);
        }
        @Test
        void should_throw_when_assignment_not_found_on_update() {
            given(employeeProjectRepository.existsByEmployeeIdAndProjectId(1L, 2L)).willReturn(false);
            assertThatThrownBy(() -> projectAssignmentService.updateAssignment(1L, 2L, ProjectRole.PM, 80, LocalDate.now()))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.BUSINESS_RULE_VIOLATION)
                .hasMessageContaining("No assignment found");
        }
    }

    @Nested
    @DisplayName("getProjectAssignments")
    class GetProjectAssignments {
        @Test
        void should_return_assignments_when_project_exists() {
            Project proj = setId(Project.builder().name("HRMS").build(), 2L);
            given(projectRepository.findById(2L)).willReturn(Optional.of(proj));
            EmployeeProject ep1 = setId(EmployeeProject.builder().role(ProjectRole.DEV).build(), 1L);
            EmployeeProject ep2 = setId(EmployeeProject.builder().role(ProjectRole.QA).build(), 2L);
            Page<EmployeeProject> page = new PageImpl<>(List.of(ep1, ep2));
            Pageable pageable = PageRequest.of(0, 10);
            given(employeeProjectRepository.findByProjectId(2L, pageable)).willReturn(page);
            Page<EmployeeProject> result = projectAssignmentService.getProjectAssignments(2L, pageable);
            assertThat(result.getContent()).containsExactly(ep1, ep2);
        }
        @Test
        void should_throw_when_project_not_found() {
            given(projectRepository.findById(99L)).willReturn(Optional.empty());
            Pageable pageable = PageRequest.of(0, 10);
            assertThatThrownBy(() -> projectAssignmentService.getProjectAssignments(99L, pageable))
                .isInstanceOf(EntityNotFoundException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PROJECT_NOT_FOUND)
                .hasMessageContaining("Project not found with ID: 99");
        }
    }
}
