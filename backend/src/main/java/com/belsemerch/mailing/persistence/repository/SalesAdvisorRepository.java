package com.belsemerch.mailing.persistence.repository;

import com.belsemerch.mailing.persistence.entity.SalesAdvisor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SalesAdvisorRepository extends JpaRepository<SalesAdvisor, Integer> {

    @Override
    @EntityGraph(attributePaths = "user")
    List<SalesAdvisor> findAll();

    @EntityGraph(attributePaths = "user")
    Optional<SalesAdvisor> findByUser_EmailIgnoreCase(String email);

    Optional<SalesAdvisor> findByUser_UserId(Integer userId);
}
