package com.belsemerch.mailing.service;

import com.belsemerch.mailing.exception.conflict.ConflictException;
import com.belsemerch.mailing.exception.notFound.CompanyNotFoundException;
import com.belsemerch.mailing.persistence.entity.Company;
import com.belsemerch.mailing.persistence.entity.Tag;
import com.belsemerch.mailing.persistence.repository.CompanyRepository;
import com.belsemerch.mailing.persistence.repository.ContactRepository;
import com.belsemerch.mailing.service.dto.CompanyRequest;
import com.belsemerch.mailing.service.dto.CompanyResponse;
import com.belsemerch.mailing.service.dto.TagSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {
    private final CompanyRepository companyRepository;
    private final ContactRepository contactRepository;
    private final TagService tagService;

    @Transactional(readOnly = true)
    public List<CompanyResponse> getAll() {
        return companyRepository.findAll().stream()
                .sorted(Comparator.comparing(Company::getCompanyName, String.CASE_INSENSITIVE_ORDER))
                .map(CompanyService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CompanyResponse getById(Integer id) {
        return toResponse(findById(id));
    }

    @Transactional
    public CompanyResponse create(CompanyRequest request) {
        String ruc = request.ruc().trim();
        String name = request.companyName().trim();

        if (companyRepository.existsByRuc(ruc)) {
            throw new ConflictException("A company with that RUC already exists");
        }
        if (companyRepository.existsByCompanyNameIgnoreCase(name)) {
            throw new ConflictException("A company with that name already exists");
        }

        Company company = new Company();
        company.setRuc(ruc);
        company.setCompanyName(name);
        company.setTags(tagService.findAllByIds(request.tagIds()));

        return toResponse(companyRepository.save(company));
    }

    @Transactional
    public CompanyResponse update(Integer id, CompanyRequest request) {
        Company company = findById(id);
        String ruc = request.ruc().trim();
        String name = request.companyName().trim();

        if (companyRepository.existsByRucAndCompanyIdNot(ruc, id)) {
            throw new ConflictException("A company with that RUC already exists");
        }
        if (companyRepository.existsByCompanyNameIgnoreCaseAndCompanyIdNot(name, id)) {
            throw new ConflictException("A company with that name already exists");
        }

        company.setRuc(ruc);
        company.setCompanyName(name);
        company.setTags(tagService.findAllByIds(request.tagIds()));

        return toResponse(companyRepository.save(company));
    }

    @Transactional
    public void delete(Integer id) {
        Company company = findById(id);

        long contacts = contactRepository.countByCompany_CompanyId(id);
        if (contacts > 0) {
            throw new ConflictException(
                    "The company has " + contacts + " contact(s). Delete or move them first"
            );
        }

        companyRepository.delete(company);
    }

    @Transactional(readOnly = true)
    public Company findById(Integer id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new CompanyNotFoundException("Company doesn't exist, id: " + id));
    }

    static CompanyResponse toResponse(Company company) {
        return new CompanyResponse(
                company.getCompanyId(),
                company.getRuc(),
                company.getCompanyName(),
                toTagSummaries(company)
        );
    }

    static List<TagSummary> toTagSummaries(Company company) {
        return toTagSummaries(company == null ? null : company.getTags());
    }

    static List<TagSummary> toTagSummaries(Collection<Tag> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }
        return tags.stream()
                .sorted(Comparator.comparing(Tag::getTagName, String.CASE_INSENSITIVE_ORDER))
                .map(tag -> new TagSummary(tag.getTagId(), tag.getTagName()))
                .toList();
    }
}
