package com.belsemerch.mailing.persistence.repository;

import com.belsemerch.mailing.persistence.entity.Template;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TemplateRepository extends JpaRepository<Template,Integer> {
    @Override
    @EntityGraph(attributePaths = "variables")
    List<Template> findAll();


    @Override
    @EntityGraph(attributePaths = "variables")
    Optional<Template> findById(Integer id);
}
