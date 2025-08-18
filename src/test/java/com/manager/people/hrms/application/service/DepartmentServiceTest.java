package com.manager.people.hrms.application.service;

import java.lang.reflect.Field;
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

import com.manager.people.hrms.domain.model.Department;
import com.manager.people.hrms.domain.repository.DepartmentRepository;
import com.manager.people.hrms.shared.exception.ErrorCode;
import com.manager.people.hrms.shared.exception.UniqueConstraintViolationException;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    DepartmentRepository departmentRepository;

    @InjectMocks
    DepartmentService departmentService;

    // Utility to set id via reflection for test entities (searches superclasses)
    private static Department setId(Department department, Long id) {
        try {
            Class<?> clazz = department.getClass();
            while (clazz != null) {
                try {
                    Field idField = clazz.getDeclaredField("id");
                    idField.setAccessible(true);
                    idField.set(department, id);
                    return department;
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
    @DisplayName("createDepartment")
    class CreateDepartment {
        @Test
        void should_create_department_when_name_is_unique() {
            // Arrange
            given(departmentRepository.existsByName("Engineering")).willReturn(false);
            Department toSave = Department.builder().name("Engineering").location("HQ").phone("123456789").active(true).build();
            Department saved = setId(Department.builder().name("Engineering").location("HQ").phone("123456789").active(true).build(), 1L);
            given(departmentRepository.save(any(Department.class))).willReturn(saved);

            // Act
            Department result = departmentService.createDepartment("Engineering", "HQ", "123456789", true);

            // Assert
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("Engineering");
            assertThat(result.getLocation()).isEqualTo("HQ");
            assertThat(result.getPhone()).isEqualTo("123456789");
            assertThat(result.getActive()).isTrue();
        }

        @Test
        void should_throw_UniqueConstraintViolationException_when_name_exists() {
            // Arrange
            given(departmentRepository.existsByName("Engineering")).willReturn(true);

            // Act + Assert
            assertThatThrownBy(() -> departmentService.createDepartment("Engineering", "HQ", "123456789", true))
                .isInstanceOf(UniqueConstraintViolationException.class)
                .hasMessageContaining("Department with name 'Engineering' already exists")
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.NAME_ALREADY_EXISTS);
        }
    }

    @Nested
    @DisplayName("updateDepartment")
    class UpdateDepartment {
        @Test
        void should_update_department_when_name_is_unique() {
            // Arrange
            Department existing = setId(Department.builder().name("Engineering").location("HQ").phone("123456789").active(true).build(), 1L);
            given(departmentRepository.findById(1L)).willReturn(Optional.of(existing));
            given(departmentRepository.existsByNameAndIdNot("Marketing", 1L)).willReturn(false);
            Department updated = setId(Department.builder().name("Marketing").location("HQ").phone("555123456").active(true).build(), 1L);
            given(departmentRepository.save(any(Department.class))).willReturn(updated);

            // Act
            Department result = departmentService.updateDepartment(1L, "Marketing", "HQ", "555123456", true);

            // Assert
            assertThat(result.getName()).isEqualTo("Marketing");
            assertThat(result.getPhone()).isEqualTo("555123456");
            assertThat(result.getActive()).isTrue();
        }

        @Test
        void should_throw_when_updating_to_duplicate_name() {
            // Arrange
            Department existing = setId(Department.builder().name("Engineering").location("HQ").phone("123456789").active(true).build(), 1L);
            given(departmentRepository.findById(1L)).willReturn(Optional.of(existing));
            given(departmentRepository.existsByNameAndIdNot("Marketing", 1L)).willReturn(true);

            // Act + Assert
            assertThatThrownBy(() -> departmentService.updateDepartment(1L, "Marketing", "HQ", "555123456", true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Department with name 'Marketing' already exists");
        }

        @Test
        void should_throw_when_department_not_found() {
            // Arrange
            given(departmentRepository.findById(99L)).willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> departmentService.updateDepartment(99L, "Marketing", "HQ", "555123456", true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Department not found with ID: 99");
        }
    }

    @Nested
    @DisplayName("deleteDepartment")
    class DeleteDepartment {
        @Test
        void should_delete_department_when_exists() {
            // Arrange
            Department existing = setId(Department.builder().name("Engineering").location("HQ").phone("123456789").active(true).build(), 1L);
            given(departmentRepository.findById(1L)).willReturn(Optional.of(existing));
            willDoNothing().given(departmentRepository).deleteById(1L);

            // Act
            departmentService.deleteDepartment(1L);

            // Assert
            then(departmentRepository).should().deleteById(1L);
        }

        @Test
        void should_throw_when_deleting_nonexistent_department() {
            // Arrange
            given(departmentRepository.findById(99L)).willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> departmentService.deleteDepartment(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Department not found with ID: 99");
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {
        @Test
        void should_return_department_when_found() {
            // Arrange
            Department department = setId(Department.builder().name("Engineering").location("HQ").phone("123456789").active(true).build(), 1L);
            given(departmentRepository.findById(1L)).willReturn(Optional.of(department));

            // Act
            Optional<Department> result = departmentService.findById(1L);

            // Assert
            assertThat(result).isPresent();
            assertThat(result.get().getName()).isEqualTo("Engineering");
        }

        @Test
        void should_return_empty_when_not_found() {
            // Arrange
            given(departmentRepository.findById(99L)).willReturn(Optional.empty());

            // Act
            Optional<Department> result = departmentService.findById(99L);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findAll")
    class FindAll {
        @Test
        void should_return_page_of_departments() {
            // Arrange
            Department dep1 = setId(Department.builder().name("Engineering").location("HQ").phone("123456789").active(true).build(), 1L);
            Department dep2 = setId(Department.builder().name("HR").location("HQ").phone("987654321").active(true).build(), 2L);
            List<Department> departments = List.of(dep1, dep2);
            Page<Department> page = new PageImpl<>(departments);
            Pageable pageable = PageRequest.of(0, 10);
            given(departmentRepository.findAll(pageable)).willReturn(page);

            // Act
            Page<Department> result = departmentService.findAll(pageable);

            // Assert
            assertThat(result.getContent()).containsExactly(dep1, dep2);
            assertThat(result.getTotalElements()).isEqualTo(2);
        }
    }
}
