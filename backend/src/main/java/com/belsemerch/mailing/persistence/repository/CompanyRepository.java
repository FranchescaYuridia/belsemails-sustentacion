package com.belsemerch.mailing.persistence.repository;

import com.belsemerch.mailing.persistence.entity.Company;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Integer> {

    @Override
    @EntityGraph(attributePaths = "tags")
    List<Company> findAll();

    @Override
    @EntityGraph(attributePaths = "tags")
    Optional<Company> findById(Integer id);

    boolean existsByRuc(String ruc);

    boolean existsByRucAndCompanyIdNot(String ruc, Integer companyId);

    boolean existsByCompanyNameIgnoreCase(String companyName);

    boolean existsByCompanyNameIgnoreCaseAndCompanyIdNot(String companyName, Integer companyId);

    long countByTags_TagId(Integer tagId);

    // Cuantas empresas tiene cada etiqueta (una sola consulta para toda la lista).
    @Query("""
            select new com.belsemerch.mailing.persistence.repository.TagUsage(t.tagId, count(c))
            from Company c join c.tags t
            group by t.tagId
            """)
    List<TagUsage> countCompaniesPerTag();

    // Empresas que tienen AL MENOS UNA de las etiquetas indicadas.
    @Query("""
            select distinct c.companyId
            from Company c join c.tags t
            where t.tagId in :tagIds
            """)
    Set<Integer> findIdsWithAnyTag(@Param("tagIds") Collection<Integer> tagIds);

    // Empresas que tienen TODAS las etiquetas indicadas.
    @Query("""
            select c.companyId
            from Company c join c.tags t
            where t.tagId in :tagIds
            group by c.companyId
            having count(distinct t.tagId) = :tagCount
            """)
    Set<Integer> findIdsWithAllTags(@Param("tagIds") Collection<Integer> tagIds,
                                    @Param("tagCount") long tagCount);
}
