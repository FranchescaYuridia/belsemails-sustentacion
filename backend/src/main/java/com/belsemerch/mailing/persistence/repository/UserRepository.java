package com.belsemerch.mailing.persistence.repository;

import com.belsemerch.mailing.persistence.entity.BelseUser;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<BelseUser,Integer> {
    @EntityGraph(attributePaths = {"role", "role.permissions"})
    Optional<BelseUser> findByEmail(String email);

    @EntityGraph(attributePaths = {"role", "role.permissions"})
    Optional<BelseUser> findByEmailIgnoreCase(String email);

    long countByActiveTrueAndRole_RoleName(String roleName);

    @Override
    @EntityGraph(attributePaths = {"role", "role.permissions"})
    List<BelseUser> findAll();
}
