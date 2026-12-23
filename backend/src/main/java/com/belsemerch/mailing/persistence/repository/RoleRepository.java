package com.belsemerch.mailing.persistence.repository;

import com.belsemerch.mailing.persistence.entity.BelseRole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<BelseRole, Integer> {

    @EntityGraph(attributePaths = "permissions")
    Optional<BelseRole> findByRoleName(String roleName);

    @Override
    @EntityGraph(attributePaths = "permissions")
    List<BelseRole> findAll();
}
