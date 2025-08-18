package com.manager.people.hrms.application.service;

import java.lang.reflect.Field;
import java.math.BigDecimal;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.manager.people.hrms.domain.model.Department;
import com.manager.people.hrms.domain.model.Employee;
import com.manager.people.hrms.domain.model.EmployeeStatus;
import com.manager.people.hrms.domain.model.Gender;
import com.manager.people.hrms.domain.model.Skill;
import com.manager.people.hrms.domain.repository.DepartmentRepository;
import com.manager.people.hrms.domain.repository.EmployeeRepository;
import com.manager.people.hrms.domain.repository.SkillRepository;
import com.manager.people.hrms.shared.exception.BusinessRuleViolationException;
import com.manager.people.hrms.shared.exception.ErrorCode;
import com.manager.people.hrms.shared.exception.UniqueConstraintViolationException;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock EmployeeRepository employeeRepository;
    @Mock DepartmentRepository departmentRepository;
    @Mock SkillRepository skillRepository;
    @InjectMocks EmployeeService employeeService;

    // Métodos setId para cada tipo
    private static Employee setEmployeeId(Employee employee, Long id) {
        return setIdGeneric(employee, id);
    }
    private static Department setDepartmentId(Department department, Long id) {
        return setIdGeneric(department, id);
    }
    private static Skill setSkillId(Skill skill, Long id) {
        return setIdGeneric(skill, id);
    }
    private static <T> T setIdGeneric(T entity, Long id) {
        try {
            Class<?> clazz = entity.getClass();
            while (clazz != null) {
                try {
                    Field idField = clazz.getDeclaredField("id");
                    idField.setAccessible(true);
                    idField.set(entity, id);
                    return entity;
                } catch (NoSuchFieldException e) {
                    clazz = clazz.getSuperclass();
                }
            }
            throw new RuntimeException("Field 'id' not found in class hierarchy");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Subclase pública para exponer validateAndGetSkills
    public static class EmployeeServiceTestable extends EmployeeService {
        public EmployeeServiceTestable(EmployeeRepository er, DepartmentRepository dr, SkillRepository sr) {
            super(er, dr, sr);
        }
    }

    @Nested
    @DisplayName("createEmployee")
    class CreateEmployee {
        @Test
        void should_create_employee_when_email_is_unique_and_dept_and_skills_exist() {
            given(employeeRepository.existsByEmail("john@company.com")).willReturn(false);
            Department dept = Department.builder().name("IT").build();
            setDepartmentId(dept, 10L);
            given(departmentRepository.findById(10L)).willReturn(Optional.of(dept));
            Skill skill = Skill.builder().name("Java").build();
            setSkillId(skill, 1L);
            given(skillRepository.findAllById(List.of(1L))).willReturn(List.of(skill));
            Employee saved = setEmployeeId(Employee.builder().name("John").email("john@company.com").department(dept).skills(new java.util.ArrayList<>(List.of(skill))).status(EmployeeStatus.ACTIVE).hireDate(LocalDate.now()).annualSalary(BigDecimal.TEN).deleted(false).build(), 1L);
            given(employeeRepository.save(any(Employee.class))).willReturn(saved);

            Employee result = employeeService.createEmployee("John", "john@company.com", "123", Gender.MALE, LocalDate.now(), BigDecimal.TEN, 10L, List.of(1L));
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getEmail()).isEqualTo("john@company.com");
            assertThat(result.getDepartment().getId()).isEqualTo(10L);
            assertThat(result.getSkills()).hasSize(1);
        }
        @Test
        void should_throw_when_email_exists() {
            given(employeeRepository.existsByEmail("john@company.com")).willReturn(true);
            assertThatThrownBy(() -> employeeService.createEmployee("John", "john@company.com", "123", Gender.MALE, LocalDate.now(), BigDecimal.TEN, 10L, List.of(1L)))
                .isInstanceOf(UniqueConstraintViolationException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.EMAIL_ALREADY_EXISTS);
        }
        @Test
        void should_throw_when_department_not_found() {
            given(employeeRepository.existsByEmail("john@company.com")).willReturn(false);
            given(departmentRepository.findById(10L)).willReturn(Optional.empty());
            assertThatThrownBy(() -> employeeService.createEmployee("John", "john@company.com", "123", Gender.MALE, LocalDate.now(), BigDecimal.TEN, 10L, List.of(1L)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Department not found with ID: 10");
        }
        @Test
        void should_throw_when_skills_not_found() {
            given(employeeRepository.existsByEmail("john@company.com")).willReturn(false);
            Department dept = Department.builder().name("IT").build();
            setDepartmentId(dept, 10L);
            given(departmentRepository.findById(10L)).willReturn(Optional.of(dept));
            given(skillRepository.findAllById(List.of(1L))).willReturn(List.of());
            assertThatThrownBy(() -> employeeService.createEmployee("John", "john@company.com", "123", Gender.MALE, LocalDate.now(), BigDecimal.TEN, 10L, List.of(1L)))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.BUSINESS_RULE_VIOLATION)
                .hasMessageContaining("One or more skills not found");
        }
    }

    @Nested
    @DisplayName("updateEmployee")
    class UpdateEmployee {
        @Test
        void should_update_employee_when_valid() {
            Department dept = Department.builder().name("IT").build();
            setDepartmentId(dept, 10L);
            Skill skill = Skill.builder().name("Java").build();
            setSkillId(skill, 1L);
            Employee existing = setEmployeeId(Employee.builder().name("John").email("john@company.com").department(dept).skills(new java.util.ArrayList<>(List.of(skill))).status(EmployeeStatus.ACTIVE).hireDate(LocalDate.now()).annualSalary(BigDecimal.TEN).deleted(false).build(), 1L);
            given(employeeRepository.findById(1L)).willReturn(Optional.of(existing));
            given(employeeRepository.existsByEmailAndIdNot("john2@company.com", 1L)).willReturn(false);
            Department newDept = Department.builder().name("HR").build();
            setDepartmentId(newDept, 20L);
            given(departmentRepository.findById(20L)).willReturn(Optional.of(newDept));
            Skill newSkill = Skill.builder().name("Spring").build();
            setSkillId(newSkill, 2L);
            given(skillRepository.findAllById(List.of(2L))).willReturn(List.of(newSkill));
            Employee updated = setEmployeeId(Employee.builder().name("John Updated").email("john2@company.com").department(newDept).skills(new java.util.ArrayList<>(List.of(newSkill))).status(EmployeeStatus.INACTIVE).hireDate(LocalDate.now()).annualSalary(BigDecimal.ONE).deleted(false).build(), 1L);
            given(employeeRepository.save(any(Employee.class))).willReturn(updated);

            Employee result = employeeService.updateEmployee(1L, "John Updated", "john2@company.com", "321", Gender.FEMALE, LocalDate.now(), BigDecimal.ONE, EmployeeStatus.INACTIVE, 20L, List.of(2L));
            assertThat(result.getName()).isEqualTo("John Updated");
            assertThat(result.getEmail()).isEqualTo("john2@company.com");
            assertThat(result.getDepartment().getId()).isEqualTo(20L);
            assertThat(result.getSkills()).hasSize(1);
            assertThat(result.getStatus()).isEqualTo(EmployeeStatus.INACTIVE);
        }
        @Test
        void should_throw_when_email_duplicate() {
            Employee existing = setEmployeeId(Employee.builder().name("John").email("john@company.com").department(null).skills(new java.util.ArrayList<>()).status(EmployeeStatus.ACTIVE).hireDate(LocalDate.now()).annualSalary(BigDecimal.TEN).deleted(false).build(), 1L);
            given(employeeRepository.findById(1L)).willReturn(Optional.of(existing));
            given(employeeRepository.existsByEmailAndIdNot("john2@company.com", 1L)).willReturn(true);
            assertThatThrownBy(() -> employeeService.updateEmployee(1L, "John Updated", "john2@company.com", "321", Gender.FEMALE, LocalDate.now(), BigDecimal.ONE, EmployeeStatus.INACTIVE, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employee with email 'john2@company.com' already exists");
        }
        @Test
        void should_throw_when_employee_not_found() {
            given(employeeRepository.findById(99L)).willReturn(Optional.empty());
            assertThatThrownBy(() -> employeeService.updateEmployee(99L, "John Updated", "john2@company.com", "321", Gender.FEMALE, LocalDate.now(), BigDecimal.ONE, EmployeeStatus.INACTIVE, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employee not found with ID: 99");
        }
        @Test
        void should_throw_when_department_not_found_on_update() {
            Employee existing = setEmployeeId(Employee.builder().name("John").email("john@company.com").department(null).skills(new java.util.ArrayList<>()).status(EmployeeStatus.ACTIVE).hireDate(LocalDate.now()).annualSalary(BigDecimal.TEN).deleted(false).build(), 1L);
            given(employeeRepository.findById(1L)).willReturn(Optional.of(existing));
            given(employeeRepository.existsByEmailAndIdNot("john2@company.com", 1L)).willReturn(false);
            given(departmentRepository.findById(20L)).willReturn(Optional.empty());
            assertThatThrownBy(() -> employeeService.updateEmployee(1L, "John Updated", "john2@company.com", "321", Gender.FEMALE, LocalDate.now(), BigDecimal.ONE, EmployeeStatus.INACTIVE, 20L, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Department not found with ID: 20");
        }
        @Test
        void should_throw_when_skills_not_found_on_update() {
            Employee existing = setEmployeeId(Employee.builder().name("John").email("john@company.com").department(null).skills(new java.util.ArrayList<>()).status(EmployeeStatus.ACTIVE).hireDate(LocalDate.now()).annualSalary(BigDecimal.TEN).deleted(false).build(), 1L);
            given(employeeRepository.findById(1L)).willReturn(Optional.of(existing));
            given(employeeRepository.existsByEmailAndIdNot("john2@company.com", 1L)).willReturn(false);
            given(skillRepository.findAllById(List.of(2L))).willReturn(List.of());
            assertThatThrownBy(() -> employeeService.updateEmployee(1L, "John Updated", "john2@company.com", "321", Gender.FEMALE, LocalDate.now(), BigDecimal.ONE, EmployeeStatus.INACTIVE, null, List.of(2L)))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.BUSINESS_RULE_VIOLATION)
                .hasMessageContaining("One or more skills not found");
        }
        @Test
        void should_throw_when_employee_is_soft_deleted() {
            Employee existing = setEmployeeId(Employee.builder().name("John").email("john@company.com").department(null).skills(new java.util.ArrayList<>()).status(EmployeeStatus.ACTIVE).hireDate(LocalDate.now()).annualSalary(BigDecimal.TEN).deleted(true).build(), 1L);
            given(employeeRepository.findById(1L)).willReturn(Optional.of(existing));
            assertThatThrownBy(() -> employeeService.updateEmployee(1L, "John Updated", "john2@company.com", "321", Gender.FEMALE, LocalDate.now(), BigDecimal.ONE, EmployeeStatus.INACTIVE, null, null))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.DELETED_ENTITY_OPERATION)
                .hasMessageContaining("has been deleted");
        }
    }

    @Nested
    @DisplayName("deleteEmployee")
    class DeleteEmployee {
        @Test
        void should_soft_delete_employee_when_exists_and_not_deleted() {
            Employee existing = setEmployeeId(Employee.builder().name("John").email("john@company.com").department(null).skills(new java.util.ArrayList<>()).status(EmployeeStatus.ACTIVE).hireDate(LocalDate.now()).annualSalary(BigDecimal.TEN).deleted(false).build(), 1L);
            given(employeeRepository.findById(1L)).willReturn(Optional.of(existing));
            given(employeeRepository.save(any(Employee.class))).willReturn(existing);
            employeeService.deleteEmployee(1L);
            assertThat(existing.getDeleted()).isTrue();
        }
        @Test
        void should_throw_when_employee_is_already_deleted() {
            Employee existing = setEmployeeId(Employee.builder().name("John").email("john@company.com").department(null).skills(new java.util.ArrayList<>()).status(EmployeeStatus.ACTIVE).hireDate(LocalDate.now()).annualSalary(BigDecimal.TEN).deleted(true).build(), 1L);
            given(employeeRepository.findById(1L)).willReturn(Optional.of(existing));
            assertThatThrownBy(() -> employeeService.deleteEmployee(1L))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.DELETED_ENTITY_OPERATION)
                .hasMessageContaining("has been deleted");
        }
        @Test
        void should_throw_when_employee_not_found_on_delete() {
            given(employeeRepository.findById(99L)).willReturn(Optional.empty());
            assertThatThrownBy(() -> employeeService.deleteEmployee(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employee not found with ID: 99");
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {
        @Test
        void should_return_employee_when_found() {
            Employee employee = setEmployeeId(Employee.builder().name("John").email("john@company.com").department(null).skills(new java.util.ArrayList<>()).status(EmployeeStatus.ACTIVE).hireDate(LocalDate.now()).annualSalary(BigDecimal.TEN).deleted(false).build(), 1L);
            given(employeeRepository.findById(1L)).willReturn(Optional.of(employee));
            Optional<Employee> result = employeeService.findById(1L);
            assertThat(result).isPresent();
            assertThat(result.get().getEmail()).isEqualTo("john@company.com");
        }
        @Test
        void should_return_empty_when_not_found() {
            given(employeeRepository.findById(99L)).willReturn(Optional.empty());
            Optional<Employee> result = employeeService.findById(99L);
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findActiveEmployees")
    class FindActiveEmployees {
        @Test
        void should_return_page_of_active_employees() {
            Employee emp1 = setEmployeeId(Employee.builder().name("John").email("john@company.com").department(null).skills(new java.util.ArrayList<>()).status(EmployeeStatus.ACTIVE).hireDate(LocalDate.now()).annualSalary(BigDecimal.TEN).deleted(false).build(), 1L);
            Employee emp2 = setEmployeeId(Employee.builder().name("Jane").email("jane@company.com").department(null).skills(new java.util.ArrayList<>()).status(EmployeeStatus.ACTIVE).hireDate(LocalDate.now()).annualSalary(BigDecimal.ONE).deleted(false).build(), 2L);
            List<Employee> employees = List.of(emp1, emp2);
            Page<Employee> page = new PageImpl<>(employees);
            Pageable pageable = PageRequest.of(0, 10);
            given(employeeRepository.findByDeletedFalse(pageable)).willReturn(page);
            Page<Employee> result = employeeService.findActiveEmployees(pageable);
            assertThat(result.getContent()).containsExactly(emp1, emp2);
            assertThat(result.getTotalElements()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("findByFilters")
    class FindByFilters {
        @Test
        void should_delegate_to_repository_findAll_with_specification() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Employee> page = new PageImpl<>(List.of());
            given(employeeRepository.findAll(any(), eq(pageable))).willReturn(page);
            Page<Employee> result = employeeService.findByFilters("Java", EmployeeStatus.ACTIVE, 1L, LocalDate.now(), LocalDate.now(), pageable);
            assertThat(result).isNotNull();
        }
    }

    @Nested
    @DisplayName("validateAndGetSkills")
    class ValidateAndGetSkills {
        @Test
        void should_return_skills_when_all_exist() throws Exception {
            Skill skill = Skill.builder().name("Java").build();
            setSkillId(skill, 1L);
            given(skillRepository.findAllById(List.of(1L))).willReturn(List.of(skill));
            List<Long> ids = List.of(1L);
            // Usar reflexión para invocar el método privado
            var method = EmployeeService.class.getDeclaredMethod("validateAndGetSkills", List.class);
            method.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Skill> result = (List<Skill>) method.invoke(employeeService, ids);
            assertThat(result).hasSize(1);
        }
        @Test
        void should_throw_when_some_skills_missing() throws Exception {
            given(skillRepository.findAllById(List.of(1L, 2L))).willReturn(List.of());
            List<Long> ids = List.of(1L, 2L);
            var method = EmployeeService.class.getDeclaredMethod("validateAndGetSkills", List.class);
            method.setAccessible(true);
            assertThatThrownBy(() -> method.invoke(employeeService, ids))
                .hasRootCauseInstanceOf(BusinessRuleViolationException.class)
                .hasRootCauseMessage("One or more skills not found");
        }
    }
}
