package com.belsemerch.mailing.service;

import com.belsemerch.mailing.persistence.entity.Company;
import com.belsemerch.mailing.persistence.entity.Contact;
import com.belsemerch.mailing.persistence.entity.Tag;
import com.belsemerch.mailing.persistence.enums.ClientKind;
import com.belsemerch.mailing.persistence.enums.ContactType;
import com.belsemerch.mailing.persistence.repository.ContactRepository;
import com.belsemerch.mailing.service.dto.ContactResponse;
import com.belsemerch.mailing.service.dto.RecipientSelectionResponse;
import com.belsemerch.mailing.service.dto.TagMatchMode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Convierte etiquetas y tipo de cliente en personas.
 * Sin filtro, entran todos los que aceptan correos.
 * Una etiqueta cuenta si la tiene el contacto o su empresa.
 */
@Service
@RequiredArgsConstructor
public class RecipientService {
    private final ContactRepository contactRepository;
    private final TagService tagService;

    @Transactional(readOnly = true)
    public RecipientSelectionResponse preview(Set<Integer> tagIds,
                                              TagMatchMode mode,
                                              ContactType contactType,
                                              ClientKind clientKind) {
        return preview(tagIds, mode, contactType, clientKind, null);
    }

    @Transactional(readOnly = true)
    public RecipientSelectionResponse preview(Set<Integer> tagIds,
                                              TagMatchMode mode,
                                              ContactType contactType,
                                              ClientKind clientKind,
                                              String advisorEmail) {
        Selection selection = select(tagIds, mode, contactType, clientKind, advisorEmail);
        List<Contact> contacts = selection.contacts();
        List<ContactResponse> recipients = contacts.stream()
                .filter(Contact::isAcceptsEmails)
                .sorted(Comparator.comparing(Contact::getContactName, String.CASE_INSENSITIVE_ORDER))
                .map(ContactService::toResponse)
                .toList();

        return new RecipientSelectionResponse(
                selection.companies(),
                contacts.size(),
                contacts.size() - recipients.size(),
                recipients
        );
    }

    @Transactional(readOnly = true)
    public List<Contact> eligibleContacts(Set<Integer> tagIds,
                                          TagMatchMode mode,
                                          ContactType contactType,
                                          ClientKind clientKind,
                                          String advisorEmail) {
        return select(tagIds, mode, contactType, clientKind, advisorEmail).contacts().stream()
                .filter(Contact::isAcceptsEmails)
                .toList();
    }

    private Selection select(Set<Integer> tagIds,
                             TagMatchMode mode,
                             ContactType contactType,
                             ClientKind clientKind,
                             String advisorEmail) {
        Set<Integer> ids = tagIds == null ? Set.of() : tagIds;
        if (!ids.isEmpty()) {
            tagService.findAllByIds(ids);
        }

        List<Contact> contacts = contactRepository.findAll().stream()
                .filter(contact -> clientKind == null || contact.getClientKind() == clientKind)
                .filter(contact -> contactType == null || contact.getContactType() == contactType)
                .filter(contact -> ids.isEmpty() || matchesTags(contact, ids, mode))
                .filter(contact -> advisorEmail == null || belongsToAdvisor(contact, advisorEmail))
                .toList();

        int companies = (int) contacts.stream()
                .map(Contact::getCompany)
                .filter(Objects::nonNull)
                .map(Company::getCompanyId)
                .distinct()
                .count();

        return new Selection(companies, contacts);
    }

    private boolean belongsToAdvisor(Contact contact, String advisorEmail) {
        if (contact.getSalesAdvisor() == null || contact.getSalesAdvisor().getUser() == null) {
            return false;
        }
        String owner = contact.getSalesAdvisor().getUser().getEmail();
        return owner != null && owner.equalsIgnoreCase(advisorEmail);
    }

    private boolean matchesTags(Contact contact, Set<Integer> tagIds, TagMatchMode mode) {
        Set<Integer> owned = new HashSet<>();
        addTagIds(owned, contact.getTags());
        if (contact.getCompany() != null) {
            addTagIds(owned, contact.getCompany().getTags());
        }
        if (mode == TagMatchMode.ALL) {
            return owned.containsAll(tagIds);
        }
        return tagIds.stream().anyMatch(owned::contains);
    }

    private void addTagIds(Set<Integer> owned, Set<Tag> tags) {
        if (tags == null) {
            return;
        }
        for (Tag tag : tags) {
            owned.add(tag.getTagId());
        }
    }

    private record Selection(int companies, List<Contact> contacts) {
    }
}
