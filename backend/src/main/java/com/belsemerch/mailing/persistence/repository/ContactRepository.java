package com.belsemerch.mailing.persistence.repository;

import com.belsemerch.mailing.persistence.entity.Contact;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Integer> {

    // Se cargan empresa y asesor junto con el contacto (evita consultas extra por cada fila).
    @Override
    @EntityGraph(attributePaths = {"company", "company.tags", "salesAdvisor", "salesAdvisor.user"})
    List<Contact> findAll();

    @Override
    @EntityGraph(attributePaths = {"company", "company.tags", "salesAdvisor", "salesAdvisor.user"})
    Optional<Contact> findById(Integer id);

    @EntityGraph(attributePaths = {"company", "company.tags", "salesAdvisor", "salesAdvisor.user"})
    List<Contact> findByCompany_CompanyIdIn(Collection<Integer> companyIds);

    @EntityGraph(attributePaths = {"company", "company.tags", "salesAdvisor", "salesAdvisor.user"})
    List<Contact> findBySalesAdvisor_User_EmailOrderByContactName(String advisorEmail);

    boolean existsByContactEmailIgnoreCase(String contactEmail);

    boolean existsByContactEmailIgnoreCaseAndContactIdNot(String contactEmail, Integer contactId);

    long countByCompany_CompanyId(Integer companyId);

    long countBySalesAdvisor_SalesAdvisorId(Integer salesAdvisorId);

    long countByTags_TagId(Integer tagId);

    @Query("""
            select new com.belsemerch.mailing.persistence.repository.TagUsage(t.tagId, count(c))
            from Contact c join c.tags t
            group by t.tagId
            """)
    List<TagUsage> countContactsPerTag();
}
