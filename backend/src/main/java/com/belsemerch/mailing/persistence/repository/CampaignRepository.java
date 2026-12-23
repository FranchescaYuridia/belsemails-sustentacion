package com.belsemerch.mailing.persistence.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.belsemerch.mailing.persistence.entity.Campaign;

import java.util.List;
import java.util.Optional;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Integer> {

    // Se carga la plantilla junto con la campaña para no depender de la sesion abierta.
    @Override
    @EntityGraph(attributePaths = "template")
    List<Campaign> findAll();

    @Override
    @EntityGraph(attributePaths = "template")
    Optional<Campaign> findById(Integer id);

    boolean existsByTemplate_TemplateId(Integer templateId);
}
