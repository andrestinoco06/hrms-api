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

import com.manager.people.hrms.domain.model.Skill;
import com.manager.people.hrms.domain.model.SkillCategory;
import com.manager.people.hrms.domain.repository.SkillRepository;
import com.manager.people.hrms.shared.exception.ErrorCode;
import com.manager.people.hrms.shared.exception.UniqueConstraintViolationException;

@ExtendWith(MockitoExtension.class)
class SkillServiceTest {

    @Mock
    SkillRepository skillRepository;

    @InjectMocks
    SkillService skillService;

    // Utility to set id via reflection for test entities (searches superclasses)
    private static Skill setId(Skill skill, Long id) {
        try {
            Class<?> clazz = skill.getClass();
            while (clazz != null) {
                try {
                    Field idField = clazz.getDeclaredField("id");
                    idField.setAccessible(true);
                    idField.set(skill, id);
                    return skill;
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
    @DisplayName("createSkill")
    class CreateSkill {
        @Test
        void should_create_skill_when_name_is_unique() {
            // Arrange
            given(skillRepository.existsByName("Java")).willReturn(false);
            Skill saved = setId(Skill.builder().name("Java").category(SkillCategory.BACKEND).build(), 1L);
            given(skillRepository.save(any(Skill.class))).willReturn(saved);

            // Act
            Skill result = skillService.createSkill("Java", SkillCategory.BACKEND);

            // Assert
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("Java");
            assertThat(result.getCategory()).isEqualTo(SkillCategory.BACKEND);
        }

        @Test
        void should_throw_UniqueConstraintViolationException_when_name_exists() {
            // Arrange
            given(skillRepository.existsByName("Java")).willReturn(true);

            // Act + Assert
            assertThatThrownBy(() -> skillService.createSkill("Java", SkillCategory.BACKEND))
                .isInstanceOf(UniqueConstraintViolationException.class)
                .hasMessageContaining("Skill with name 'Java' already exists")
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.NAME_ALREADY_EXISTS);
        }
    }

    @Nested
    @DisplayName("updateSkill")
    class UpdateSkill {
        @Test
        void should_update_skill_when_name_is_unique() {
            // Arrange
            Skill existing = setId(Skill.builder().name("Java").category(SkillCategory.BACKEND).build(), 1L);
            given(skillRepository.findById(1L)).willReturn(Optional.of(existing));
            given(skillRepository.existsByNameAndIdNot("Spring", 1L)).willReturn(false);
            Skill updated = setId(Skill.builder().name("Spring").category(SkillCategory.BACKEND).build(), 1L);
            given(skillRepository.save(any(Skill.class))).willReturn(updated);

            // Act
            Skill result = skillService.updateSkill(1L, "Spring", SkillCategory.BACKEND);

            // Assert
            assertThat(result.getName()).isEqualTo("Spring");
            assertThat(result.getCategory()).isEqualTo(SkillCategory.BACKEND);
        }

        @Test
        void should_throw_when_updating_to_duplicate_name() {
            // Arrange
            Skill existing = Skill.builder().name("Java").category(SkillCategory.BACKEND).build();
            given(skillRepository.findById(1L)).willReturn(Optional.of(existing));
            given(skillRepository.existsByNameAndIdNot("Spring", 1L)).willReturn(true);

            // Act + Assert
            assertThatThrownBy(() -> skillService.updateSkill(1L, "Spring", SkillCategory.BACKEND))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Skill with name 'Spring' already exists");
        }

        @Test
        void should_throw_when_skill_not_found() {
            // Arrange
            given(skillRepository.findById(99L)).willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> skillService.updateSkill(99L, "Spring", SkillCategory.BACKEND))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Skill not found with ID: 99");
        }
    }

    @Nested
    @DisplayName("deleteSkill")
    class DeleteSkill {
        @Test
        void should_delete_skill_when_exists() {
            // Arrange
            Skill existing = setId(Skill.builder().name("Java").category(SkillCategory.BACKEND).build(), 1L);
            given(skillRepository.findById(1L)).willReturn(Optional.of(existing));
            willDoNothing().given(skillRepository).deleteById(1L);

            // Act
            skillService.deleteSkill(1L);

            // Assert
            then(skillRepository).should().deleteById(1L);
        }

        @Test
        void should_throw_when_deleting_nonexistent_skill() {
            // Arrange
            given(skillRepository.findById(99L)).willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> skillService.deleteSkill(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Skill not found with ID: 99");
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {
        @Test
        void should_return_skill_when_found() {
            // Arrange
            Skill skill = setId(Skill.builder().name("Java").category(SkillCategory.BACKEND).build(), 1L);
            given(skillRepository.findById(1L)).willReturn(Optional.of(skill));

            // Act
            Optional<Skill> result = skillService.findById(1L);

            // Assert
            assertThat(result).isPresent();
            assertThat(result.get().getName()).isEqualTo("Java");
        }

        @Test
        void should_return_empty_when_not_found() {
            // Arrange
            given(skillRepository.findById(99L)).willReturn(Optional.empty());

            // Act
            Optional<Skill> result = skillService.findById(99L);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findAll")
    class FindAll {
        @Test
        void should_return_page_of_skills() {
            // Arrange
            Skill skill1 = setId(Skill.builder().name("Java").category(SkillCategory.BACKEND).build(), 1L);
            Skill skill2 = setId(Skill.builder().name("React").category(SkillCategory.FRONTEND).build(), 2L);
            List<Skill> skills = List.of(skill1, skill2);
            Page<Skill> page = new PageImpl<>(skills);
            Pageable pageable = PageRequest.of(0, 10);
            given(skillRepository.findAll(pageable)).willReturn(page);

            // Act
            Page<Skill> result = skillService.findAll(pageable);

            // Assert
            assertThat(result.getContent()).containsExactly(skill1, skill2);
            assertThat(result.getTotalElements()).isEqualTo(2);
        }
    }
}
