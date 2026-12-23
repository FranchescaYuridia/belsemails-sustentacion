package com.belsemerch.mailing.persistence.entity;

import com.belsemerch.mailing.persistence.enums.PermissionName;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "system_permission")
public class SystemPermission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "permission_id")
    private Integer permissionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "permission_name", length = 100)
    private PermissionName permissionName;
}
