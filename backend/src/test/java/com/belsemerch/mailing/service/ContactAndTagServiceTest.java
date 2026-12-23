package com.belsemerch.mailing.service;

import com.belsemerch.mailing.exception.conflict.ConflictException;
import com.belsemerch.mailing.persistence.entity.Tag;
import com.belsemerch.mailing.persistence.repository.CompanyRepository;
import com.belsemerch.mailing.persistence.repository.ContactRepository;
import com.belsemerch.mailing.persistence.repository.TagRepository;
import com.belsemerch.mailing.persistence.enums.ClientKind;
import com.belsemerch.mailing.service.dto.ContactRequest;
import com.belsemerch.mailing.persistence.enums.ContactType;
import com.belsemerch.mailing.service.dto.TagRequest;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContactAndTagServiceTest {

    @Mock
    private TagRepository tagRepository;
    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private ContactRepository contactRepository;
    @Mock
    private CompanyService companyService;
    @Mock
    private SalesAdvisorService salesAdvisorService;

    @Test
    void duplicateTagNameIgnoringCaseIsRejected() {
        TagService tagService = new TagService(tagRepository, companyRepository, contactRepository);
        when(tagRepository.existsByTagNameIgnoreCase("Clientes VIP")).thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> tagService.create(new TagRequest("  Clientes   VIP "))
        );
        verify(tagRepository, never()).save(any());
    }

    @Test
    void tagAssignedToCompaniesCannotBeDeleted() {
        TagService tagService = new TagService(tagRepository, companyRepository, contactRepository);
        when(tagRepository.findById(1)).thenReturn(Optional.of(new Tag()));
        when(companyRepository.countByTags_TagId(1)).thenReturn(3L);

        assertThrows(ConflictException.class, () -> tagService.delete(1));
        verify(tagRepository, never()).delete(any());
    }

    @Test
    void duplicateContactEmailIsRejectedAfterNormalizing() {
        ContactService contactService =
                new ContactService(contactRepository, companyService, salesAdvisorService, mock(TagService.class));
        when(contactRepository.existsByContactEmailIgnoreCase("ana@empresa.com")).thenReturn(true);

        ContactRequest request = new ContactRequest(
                "Ana", "  Ana@Empresa.com ", ContactType.COMMERCIAL, true,
                ClientKind.INDIVIDUAL, 1, 1, Set.of()
        );

        assertThrows(ConflictException.class, () -> contactService.create(request));
        verify(contactRepository, never()).save(any());
    }
}
