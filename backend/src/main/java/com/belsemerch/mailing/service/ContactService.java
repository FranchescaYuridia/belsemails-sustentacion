package com.belsemerch.mailing.service;

import com.belsemerch.mailing.exception.badRequest.InvalidClientDataException;
import com.belsemerch.mailing.exception.conflict.ConflictException;
import com.belsemerch.mailing.exception.notFound.ContactNotFoundException;
import com.belsemerch.mailing.persistence.entity.Company;
import com.belsemerch.mailing.persistence.entity.Contact;
import com.belsemerch.mailing.persistence.entity.SalesAdvisor;
import com.belsemerch.mailing.persistence.enums.ClientKind;
import com.belsemerch.mailing.persistence.repository.ContactRepository;
import com.belsemerch.mailing.security.CurrentAccess;
import com.belsemerch.mailing.service.dto.ContactRequest;
import com.belsemerch.mailing.service.dto.ContactResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ContactService {
    private final ContactRepository contactRepository;
    private final CompanyService companyService;
    private final SalesAdvisorService salesAdvisorService;
    private final TagService tagService;

    /**
     * Lista contactos. Todos los filtros son opcionales:
     * - companyId: solo contactos de esa empresa
     * - tagId: sector o interés del contacto, o de su empresa
     * - acceptsEmails: true/false segun acepten correos
     * - search: texto que debe aparecer en el nombre, correo o empresa
     */
    @Transactional(readOnly = true)
    public List<ContactResponse> getAll(Integer companyId,
                                        Integer tagId,
                                        Boolean acceptsEmails,
                                        String search) {
        String text = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);

        return contactRepository.findAll().stream()
                .filter(contact -> companyId == null
                        || (contact.getCompany() != null
                        && contact.getCompany().getCompanyId().equals(companyId)))
                .filter(contact -> tagId == null || hasTag(contact, tagId))
                .filter(contact -> acceptsEmails == null
                        || contact.isAcceptsEmails() == acceptsEmails)
                .filter(contact -> text.isEmpty() || matches(contact, text))
                .sorted(Comparator.comparing(Contact::getContactName, String.CASE_INSENSITIVE_ORDER))
                .map(ContactService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ContactResponse> getPortfolio(String advisorEmail) {
        return contactRepository.findBySalesAdvisor_User_EmailOrderByContactName(advisorEmail)
                .stream().map(ContactService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ContactResponse getById(Integer id) {
        return toResponse(findById(id));
    }

    @Transactional
    public ContactResponse create(ContactRequest request) {
        String email = normalizeEmail(request.contactEmail());

        if (contactRepository.existsByContactEmailIgnoreCase(email)) {
            throw new ConflictException("A contact with that email already exists");
        }

        Contact contact = new Contact();
        apply(contact, request, email);

        return toResponse(contactRepository.save(contact));
    }

    @Transactional
    public ContactResponse update(Integer id, ContactRequest request) {
        Contact contact = findById(id);
        assertOwnContact(contact);
        String email = normalizeEmail(request.contactEmail());

        if (contactRepository.existsByContactEmailIgnoreCaseAndContactIdNot(email, id)) {
            throw new ConflictException("A contact with that email already exists");
        }

        apply(contact, request, email);

        return toResponse(contactRepository.save(contact));
    }

    @Transactional
    public void delete(Integer id) {
        Contact contact = findById(id);
        assertOwnContact(contact);
        contactRepository.delete(contact);
    }

    /** Cambia solo la aceptación de correos. No modifica el resto del cliente. */
    @Transactional
    public ContactResponse setEmailConsent(Integer id, boolean acceptsEmails) {
        Contact contact = findById(id);
        contact.setAcceptsEmails(acceptsEmails);
        return toResponse(contactRepository.save(contact));
    }

    @Transactional(readOnly = true)
    public Contact findById(Integer id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> new ContactNotFoundException("Contact doesn't exist, id: " + id));
    }

    private void apply(Contact contact, ContactRequest request, String email) {
        if (request.clientKind() == null) {
            throw new InvalidClientDataException("El tipo de cliente es obligatorio.");
        }
        if (request.clientKind() == ClientKind.COMPANY && request.companyId() == null) {
            throw new InvalidClientDataException("Una empresa cliente debe tener empresa asociada.");
        }

        Company company = request.companyId() == null ? null : companyService.findById(request.companyId());
        SalesAdvisor advisor = advisorFor(request.salesAdvisorId());
        Set<Integer> tagIds = request.tagIds() == null ? Set.of() : request.tagIds();

        contact.setContactName(request.contactName().trim());
        contact.setContactEmail(email);
        contact.setContactType(request.contactType());
        contact.setClientKind(request.clientKind());
        if (request.acceptsEmails() != null) {
            contact.setAcceptsEmails(request.acceptsEmails());
        }
        contact.setCompany(company);
        contact.setSalesAdvisor(advisor);
        contact.getTags().clear();
        contact.getTags().addAll(tagService.findAllByIds(tagIds));
    }

    // Los correos no distinguen mayusculas: "Ana@x.com" y "ana@x.com" son la misma persona.
    private SalesAdvisor advisorFor(Integer requestedId) {
        if (CurrentAccess.managesAllClients()) {
            return salesAdvisorService.findById(requestedId);
        }
        return salesAdvisorService.findByUserEmail(CurrentAccess.email());
    }

    private void assertOwnContact(Contact contact) {
        if (CurrentAccess.managesAllClients()) {
            return;
        }
        String owner = contact.getSalesAdvisor().getUser().getEmail();
        if (owner == null || !owner.equalsIgnoreCase(CurrentAccess.email())) {
            throw new AccessDeniedException("Solo puedes modificar contactos de tu cartera.");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean matches(Contact contact, String text) {
        return contact.getContactName().toLowerCase(Locale.ROOT).contains(text)
                || contact.getContactEmail().toLowerCase(Locale.ROOT).contains(text)
                || (contact.getCompany() != null
                && contact.getCompany().getCompanyName().toLowerCase(Locale.ROOT).contains(text));
    }

    private boolean hasTag(Contact contact, Integer tagId) {
        if (contact.getTags() != null && contact.getTags().stream().anyMatch(tag -> tagId.equals(tag.getTagId()))) {
            return true;
        }
        return contact.getCompany() != null
                && contact.getCompany().getTags() != null
                && contact.getCompany().getTags().stream().anyMatch(tag -> tagId.equals(tag.getTagId()));
    }

    static ContactResponse toResponse(Contact contact) {
        Company company = contact.getCompany();
        SalesAdvisor advisor = contact.getSalesAdvisor();

        return new ContactResponse(
                contact.getContactId(),
                contact.getContactName(),
                contact.getContactEmail(),
                contact.getContactType(),
                contact.getClientKind(),
                contact.isAcceptsEmails(),
                company == null ? null : company.getCompanyId(),
                company == null ? null : company.getCompanyName(),
                CompanyService.toTagSummaries(contact.getTags()),
                CompanyService.toTagSummaries(company),
                advisor.getSalesAdvisorId(),
                advisor.getUser().getUserName()
        );
    }
}
