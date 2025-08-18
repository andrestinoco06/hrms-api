package com.manager.people.hrms.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.manager.people.hrms.shared.exception.ErrorMessages;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Project entity.
 * Represents a project within the organization.
 */
@Entity
@Table(name = "projects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project extends BaseEntity {
    
    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;
    
    @NotBlank
    @Size(max = 100)
    @Column(name = "client", nullable = false, length = 100)
    private String client;
    
    @NotNull
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "end_date")
    private LocalDate endDate;
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ProjectStatus status = ProjectStatus.PLANNED;
    
    @Builder.Default
    @Column(name = "deleted", nullable = false)
    private Boolean deleted = false;
    
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<EmployeeProject> employeeAssignments = new ArrayList<>();
    
    public void softDelete() {
        this.deleted = true;
        this.status = ProjectStatus.CLOSED;
    }
    
    public boolean isActive() {
        return !deleted && !ProjectStatus.CLOSED.equals(status);
    }
    
    public void validateDateRange() {
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(ErrorMessages.INVALID_DATE_RANGE);
        }
    }
}
