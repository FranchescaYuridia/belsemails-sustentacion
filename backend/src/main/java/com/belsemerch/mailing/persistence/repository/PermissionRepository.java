package com.belsemerch.mailing.persistence.repository;

import com.belsemerch.mailing.persistence.entity.SystemPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PermissionRepository extends JpaRepository<SystemPermission, Integer> {
}
