package com.hospital.hms.module.admin.entity;

import com.hospital.hms.common.entity.BaseEntity;
import com.hospital.hms.module.auth.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_departments", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "department_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDepartment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Builder.Default
    @Column(name = "can_create")
    private Boolean canCreate = true;

    @Builder.Default
    @Column(name = "can_update")
    private Boolean canUpdate = true;

    @Builder.Default
    @Column(name = "can_delete")
    private Boolean canDelete = false;  // Only Super Admin

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by")
    private User assignedBy;

    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;
}
