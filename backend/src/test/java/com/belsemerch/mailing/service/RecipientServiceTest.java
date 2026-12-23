package com.belsemerch.mailing.service;

import com.belsemerch.mailing.persistence.entity.BelseUser;
import com.belsemerch.mailing.persistence.entity.Company;
import com.belsemerch.mailing.persistence.entity.Contact;
import com.belsemerch.mailing.persistence.entity.SalesAdvisor;
import com.belsemerch.mailing.persistence.entity.Tag;
import com.belsemerch.mailing.persistence.enums.ClientKind;
import com.belsemerch.mailing.persistence.enums.ContactType;
import com.belsemerch.mailing.persistence.repository.ContactRepository;
import com.belsemerch.mailing.service.dto.RecipientSelectionResponse;
import com.belsemerch.mailing.service.dto.TagMatchMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecipientServiceTest {

    @Mock
    private ContactRepository contactRepository;
    @Mock
    private TagService tagService;

    @InjectMocks
    private RecipientService recipientService;

    @Test
    void emptyFilterListsContactsWhoAcceptMail() {
        Contact ana = contact(1, "Ana", ContactType.COMMERCIAL, ClientKind.INDIVIDUAL, true,
                company(10, "Clínica Sur", tag(1, "Salud")));
        Contact daniela = contact(2, "Daniela", ContactType.COMMERCIAL, ClientKind.INDIVIDUAL, false,
                company(11, "Belse Beauty", tag(4, "Belleza")));
        when(contactRepository.findAll()).thenReturn(List.of(ana, daniela));

        RecipientSelectionResponse result =
                recipientService.preview(Set.of(), TagMatchMode.ANY, null, null);

        assertEquals(1, result.recipients().size());
        assertEquals("Ana", result.recipients().get(0).contactName());
        assertEquals(1, result.excludedOptOut());
    }

    @Test
    void anyModeMatchesTheContactOrItsCompany() {
        Contact own = contact(1, "Rosa", ContactType.COMMERCIAL, ClientKind.INDIVIDUAL, true, null);
        own.getTags().add(tag(5, "Tecnología"));
        Company tech = company(10, "Andina Tech", tag(5, "Tecnología"));
        Contact fromCompany = contact(2, "Pedro", ContactType.COMMERCIAL, ClientKind.INDIVIDUAL, true, tech);
        Contact other = contact(3, "Lucía", ContactType.COMMERCIAL, ClientKind.INDIVIDUAL, true,
                company(11, "Colegio Norte", tag(6, "Escolar")));
        when(contactRepository.findAll()).thenReturn(List.of(own, fromCompany, other));

        RecipientSelectionResponse result =
                recipientService.preview(Set.of(5), TagMatchMode.ANY, null, null);

        assertEquals(1, result.companiesMatched());
        assertEquals(2, result.recipients().size());
        assertEquals("Pedro", result.recipients().get(0).contactName());
        assertEquals("Rosa", result.recipients().get(1).contactName());
        assertNull(result.recipients().get(1).companyName());
    }

    @Test
    void allModeRequiresEveryTagAcrossContactAndCompany() {
        Company tech = company(10, "Andina Tech", tag(5, "Tecnología"));
        Contact both = contact(1, "Pedro", ContactType.COMMERCIAL, ClientKind.INDIVIDUAL, true, tech);
        both.getTags().add(tag(7, "Kit de tecnología"));
        Contact onlyCompany = contact(2, "Andina Tech", ContactType.COMMERCIAL, ClientKind.COMPANY, true, tech);
        when(contactRepository.findAll()).thenReturn(List.of(both, onlyCompany));

        RecipientSelectionResponse result =
                recipientService.preview(Set.of(5, 7), TagMatchMode.ALL, null, null);

        assertEquals(1, result.recipients().size());
        assertEquals("Pedro", result.recipients().get(0).contactName());
    }

    @Test
    void contactsWhoOptedOutAreExcludedAndCounted() {
        Contact ana = contact(1, "Ana", ContactType.COMMERCIAL, ClientKind.INDIVIDUAL, true,
                company(10, "Clínica Sur", tag(1, "Salud")));
        Contact daniela = contact(2, "Daniela", ContactType.COMMERCIAL, ClientKind.INDIVIDUAL, false,
                company(11, "Belse Beauty", tag(1, "Salud")));
        when(contactRepository.findAll()).thenReturn(List.of(ana, daniela));

        RecipientSelectionResponse result =
                recipientService.preview(Set.of(1), TagMatchMode.ANY, null, null);

        assertEquals(2, result.totalContacts());
        assertEquals(1, result.excludedOptOut());
        assertEquals(1, result.recipients().size());
        assertEquals("Ana", result.recipients().get(0).contactName());
    }

    @Test
    void clientKindKeepsOnlyCompanies() {
        Company tech = company(10, "Andina Tech", tag(5, "Tecnología"));
        Contact companyContact = contact(1, "Andina Tech", ContactType.COMMERCIAL, ClientKind.COMPANY, true, tech);
        Contact person = contact(2, "Rosa", ContactType.COMMERCIAL, ClientKind.INDIVIDUAL, true, null);
        person.getTags().add(tag(5, "Tecnología"));
        when(contactRepository.findAll()).thenReturn(List.of(companyContact, person));

        RecipientSelectionResponse result =
                recipientService.preview(Set.of(), TagMatchMode.ANY, null, ClientKind.COMPANY);

        assertEquals(1, result.recipients().size());
        assertEquals("Andina Tech", result.recipients().get(0).contactName());
    }

    @Test
    void contactTypeFilterKeepsOnlyThatType() {
        Company company = company(10, "Empresa SAC", tag(1, "Empresarial"));
        when(contactRepository.findAll()).thenReturn(List.of(
                contact(1, "Ana", ContactType.COMMERCIAL, ClientKind.INDIVIDUAL, true, company),
                contact(2, "Caja", ContactType.BILLING, ClientKind.INDIVIDUAL, true, company)
        ));

        RecipientSelectionResponse result =
                recipientService.preview(Set.of(1), TagMatchMode.ANY, ContactType.BILLING, null);

        assertEquals(1, result.recipients().size());
        assertEquals("Caja", result.recipients().get(0).contactName());
    }

    @Test
    void advisorLimitKeepsOnlyThatPortfolio() {
        Contact own = contact(1, "Ana", ContactType.COMMERCIAL, ClientKind.INDIVIDUAL, true,
                company(10, "Clínica Sur", tag(1, "Salud")));
        own.getSalesAdvisor().getUser().setEmail("andrea@belse.demo.test");
        Contact other = contact(2, "Pedro", ContactType.COMMERCIAL, ClientKind.INDIVIDUAL, true,
                company(11, "Andina Tech", tag(5, "Tecnología")));
        other.getSalesAdvisor().getUser().setEmail("mateo@belse.demo.test");
        when(contactRepository.findAll()).thenReturn(List.of(own, other));

        RecipientSelectionResponse result = recipientService.preview(
                Set.of(), TagMatchMode.ANY, null, null, "andrea@belse.demo.test");

        assertEquals(1, result.recipients().size());
        assertEquals("Ana", result.recipients().get(0).contactName());
    }

    private Tag tag(int id, String name) {
        Tag tag = new Tag();
        tag.setTagId(id);
        tag.setTagName(name);
        return tag;
    }

    private Company company(int id, String name, Tag tag) {
        Company company = new Company();
        company.setCompanyId(id);
        company.setCompanyName(name);
        company.getTags().add(tag);
        return company;
    }

    private Contact contact(int id, String name, ContactType type, ClientKind kind,
                            boolean acceptsEmails, Company company) {
        BelseUser user = new BelseUser();
        user.setUserName("Asesora");

        SalesAdvisor advisor = new SalesAdvisor();
        advisor.setSalesAdvisorId(1);
        advisor.setUser(user);

        Contact contact = new Contact();
        contact.setContactId(id);
        contact.setContactName(name);
        contact.setContactEmail(name.toLowerCase().replace(" ", "") + "@empresa.com");
        contact.setContactType(type);
        contact.setClientKind(kind);
        contact.setAcceptsEmails(acceptsEmails);
        contact.setCompany(company);
        contact.setSalesAdvisor(advisor);
        return contact;
    }
}
