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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.manager.people.hrms.domain.model.Project;
import com.manager.people.hrms.domain.model.ProjectStatus;
import com.manager.people.hrms.domain.repository.ProjectRepository;
import com.manager.people.hrms.shared.exception.BusinessRuleViolationException;
import com.manager.people.hrms.shared.exception.ErrorCode;
import com.manager.people.hrms.shared.exception.UniqueConstraintViolationException;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {
    @Mock ProjectRepository projectRepository;
    @InjectMocks ProjectService projectService;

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

    @Nested
    @DisplayName("createProject")
    class CreateProject {
        @Test
        void should_create_project_when_name_is_unique_and_dates_valid() {
            given(projectRepository.existsByName("HRMS")).willReturn(false);
            Project toSave = Project.builder().name("HRMS").client("ACME").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(10)).status(ProjectStatus.PLANNED).deleted(false).build();
            Project saved = setId(Project.builder().name("HRMS").client("ACME").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(10)).status(ProjectStatus.PLANNED).deleted(false).build(), 1L);
            given(projectRepository.save(any(Project.class))).willReturn(saved);
            Project result = projectService.createProject("HRMS", "ACME", LocalDate.now(), LocalDate.now().plusDays(10), ProjectStatus.PLANNED);
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("HRMS");
        }
        @Test
        void should_throw_when_name_exists() {
            given(projectRepository.existsByName("HRMS")).willReturn(true);
            assertThatThrownBy(() -> projectService.createProject("HRMS", "ACME", LocalDate.now(), LocalDate.now().plusDays(10), ProjectStatus.PLANNED))
                .isInstanceOf(UniqueConstraintViolationException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.NAME_ALREADY_EXISTS);
        }
        @Test
        void should_throw_when_endDate_before_startDate() {
            given(projectRepository.existsByName("HRMS")).willReturn(false);
            LocalDate start = LocalDate.now();
            LocalDate end = start.minusDays(1);
            assertThatThrownBy(() -> projectService.createProject("HRMS", "ACME", start, end, ProjectStatus.PLANNED))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_DATE_RANGE)
                .hasMessageContaining("End date cannot be before start date");
        }
    }

    @Nested
    @DisplayName("updateProject")
    class UpdateProject {
        @Test
        void should_update_project_when_valid() {
            Project existing = setId(Project.builder().name("HRMS").client("ACME").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(10)).status(ProjectStatus.PLANNED).deleted(false).build(), 1L);
            given(projectRepository.findById(1L)).willReturn(Optional.of(existing));
            given(projectRepository.existsByNameAndIdNot("HRMS2", 1L)).willReturn(false);
            Project updated = setId(Project.builder().name("HRMS2").client("ACME2").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(20)).status(ProjectStatus.IN_PROGRESS).deleted(false).build(), 1L);
            given(projectRepository.save(any(Project.class))).willReturn(updated);
            Project result = projectService.updateProject(1L, "HRMS2", "ACME2", LocalDate.now(), LocalDate.now().plusDays(20), ProjectStatus.IN_PROGRESS);
            assertThat(result.getName()).isEqualTo("HRMS2");
            assertThat(result.getStatus()).isEqualTo(ProjectStatus.IN_PROGRESS);
        }
        @Test
        void should_throw_when_name_duplicate() {
            Project existing = setId(Project.builder().name("HRMS").client("ACME").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(10)).status(ProjectStatus.PLANNED).deleted(false).build(), 1L);
            given(projectRepository.findById(1L)).willReturn(Optional.of(existing));
            given(projectRepository.existsByNameAndIdNot("HRMS2", 1L)).willReturn(true);
            assertThatThrownBy(() -> projectService.updateProject(1L, "HRMS2", "ACME2", LocalDate.now(), LocalDate.now().plusDays(20), ProjectStatus.IN_PROGRESS))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Project with name 'HRMS2' already exists");
        }
        @Test
        void should_throw_when_project_not_found() {
            given(projectRepository.findById(99L)).willReturn(Optional.empty());
            assertThatThrownBy(() -> projectService.updateProject(99L, "HRMS2", "ACME2", LocalDate.now(), LocalDate.now().plusDays(20), ProjectStatus.IN_PROGRESS))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Project not found with ID: 99");
        }
        @Test
        void should_throw_when_project_is_soft_deleted() {
            Project existing = setId(Project.builder().name("HRMS").client("ACME").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(10)).status(ProjectStatus.PLANNED).deleted(true).build(), 1L);
            given(projectRepository.findById(1L)).willReturn(Optional.of(existing));
            assertThatThrownBy(() -> projectService.updateProject(1L, "HRMS2", "ACME2", LocalDate.now(), LocalDate.now().plusDays(20), ProjectStatus.IN_PROGRESS))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.DELETED_ENTITY_OPERATION)
                .hasMessageContaining("has been deleted");
        }
        @Test
        void should_throw_when_endDate_before_startDate_on_update() {
            Project existing = setId(Project.builder().name("HRMS").client("ACME").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(10)).status(ProjectStatus.PLANNED).deleted(false).build(), 1L);
            given(projectRepository.findById(1L)).willReturn(Optional.of(existing));
            given(projectRepository.existsByNameAndIdNot("HRMS2", 1L)).willReturn(false);
            LocalDate start = LocalDate.now();
            LocalDate end = start.minusDays(1);
            assertThatThrownBy(() -> projectService.updateProject(1L, "HRMS2", "ACME2", start, end, ProjectStatus.IN_PROGRESS))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("End date cannot be before start date");
        }
    }

    @Nested
    @DisplayName("deleteProject")
    class DeleteProject {
        @Test
        void should_soft_delete_project_when_exists_and_not_deleted() {
            Project existing = setId(Project.builder().name("HRMS").client("ACME").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(10)).status(ProjectStatus.PLANNED).deleted(false).build(), 1L);
            given(projectRepository.findById(1L)).willReturn(Optional.of(existing));
            given(projectRepository.save(any(Project.class))).willReturn(existing);
            projectService.deleteProject(1L);
            assertThat(existing.getDeleted()).isTrue();
        }
        @Test
        void should_throw_when_project_is_already_deleted() {
            Project existing = setId(Project.builder().name("HRMS").client("ACME").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(10)).status(ProjectStatus.PLANNED).deleted(true).build(), 1L);
            given(projectRepository.findById(1L)).willReturn(Optional.of(existing));
            assertThatThrownBy(() -> projectService.deleteProject(1L))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.DELETED_ENTITY_OPERATION)
                .hasMessageContaining("has been deleted");
        }
        @Test
        void should_throw_when_project_not_found_on_delete() {
            given(projectRepository.findById(99L)).willReturn(Optional.empty());
            assertThatThrownBy(() -> projectService.deleteProject(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Project not found with ID: 99");
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {
        @Test
        void should_return_project_when_found() {
            Project project = setId(Project.builder().name("HRMS").client("ACME").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(10)).status(ProjectStatus.PLANNED).deleted(false).build(), 1L);
            given(projectRepository.findById(1L)).willReturn(Optional.of(project));
            Optional<Project> result = projectService.findById(1L);
            assertThat(result).isPresent();
            assertThat(result.get().getName()).isEqualTo("HRMS");
        }
        @Test
        void should_return_empty_when_not_found() {
            given(projectRepository.findById(99L)).willReturn(Optional.empty());
            Optional<Project> result = projectService.findById(99L);
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findActiveProjects")
    class FindActiveProjects {
        @Test
        void should_return_page_of_active_projects() {
            Project p1 = setId(Project.builder().name("HRMS").client("ACME").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(10)).status(ProjectStatus.PLANNED).deleted(false).build(), 1L);
            Project p2 = setId(Project.builder().name("ERP").client("ACME2").startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(20)).status(ProjectStatus.IN_PROGRESS).deleted(false).build(), 2L);
            List<Project> projects = List.of(p1, p2);
            Page<Project> page = new PageImpl<>(projects);
            Pageable pageable = PageRequest.of(0, 10);
            given(projectRepository.findByDeletedFalse(pageable)).willReturn(page);
            Page<Project> result = projectService.findActiveProjects(pageable);
            assertThat(result.getContent()).containsExactly(p1, p2);
            assertThat(result.getTotalElements()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("findByFilters")
    class FindByFilters {
        @Test
        void should_delegate_to_repository_findAll_with_specification() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<Project> page = new PageImpl<>(List.of());
            given(projectRepository.findAll(any(), eq(pageable))).willReturn(page);
            Page<Project> result = projectService.findByFilters("ACME", ProjectStatus.PLANNED, LocalDate.now(), LocalDate.now().plusDays(10), pageable);
            assertThat(result).isNotNull();
        }
    }
}
