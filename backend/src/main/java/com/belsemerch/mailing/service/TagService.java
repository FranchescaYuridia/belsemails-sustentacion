package com.belsemerch.mailing.service;

import com.belsemerch.mailing.exception.badRequest.InvalidClientDataException;
import com.belsemerch.mailing.exception.conflict.ConflictException;
import com.belsemerch.mailing.exception.notFound.TagNotFoundException;
import com.belsemerch.mailing.persistence.entity.Tag;
import com.belsemerch.mailing.persistence.repository.CompanyRepository;
import com.belsemerch.mailing.persistence.repository.ContactRepository;
import com.belsemerch.mailing.persistence.repository.TagRepository;
import com.belsemerch.mailing.persistence.repository.TagUsage;
import com.belsemerch.mailing.service.dto.TagRequest;
import com.belsemerch.mailing.service.dto.TagResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagService {
    private final TagRepository tagRepository;
    private final CompanyRepository companyRepository;
    private final ContactRepository contactRepository;

    @Transactional(readOnly = true)
    public List<TagResponse> getAll() {
        Map<Integer, Long> companies = companyRepository.countCompaniesPerTag().stream()
                .collect(Collectors.toMap(TagUsage::tagId, TagUsage::companyCount));
        Map<Integer, Long> contacts = contactRepository.countContactsPerTag().stream()
                .collect(Collectors.toMap(TagUsage::tagId, TagUsage::companyCount));

        return tagRepository.findAllByOrderByTagNameAsc().stream()
                .map(tag -> toResponse(
                        tag,
                        companies.getOrDefault(tag.getTagId(), 0L),
                        contacts.getOrDefault(tag.getTagId(), 0L)))
                .toList();
    }

    @Transactional
    public TagResponse create(TagRequest request) {
        String name = normalize(request.tagName());

        if (tagRepository.existsByTagNameIgnoreCase(name)) {
            throw new ConflictException("A tag with that name already exists");
        }

        Tag tag = new Tag();
        tag.setTagName(name);

        return toResponse(tagRepository.save(tag), 0L, 0L);
    }

    @Transactional
    public TagResponse update(Integer id, TagRequest request) {
        Tag tag = findById(id);
        String name = normalize(request.tagName());

        if (tagRepository.existsByTagNameIgnoreCaseAndTagIdNot(name, id)) {
            throw new ConflictException("A tag with that name already exists");
        }

        tag.setTagName(name);

        return toResponse(
                tagRepository.save(tag),
                companyRepository.countByTags_TagId(id),
                contactRepository.countByTags_TagId(id)
        );
    }

    @Transactional
    public void delete(Integer id) {
        Tag tag = findById(id);

        long companies = companyRepository.countByTags_TagId(id);
        long contacts = contactRepository.countByTags_TagId(id);
        if (companies > 0 || contacts > 0) {
            throw new ConflictException(
                    "The tag is assigned to " + companies + " company(ies) and "
                            + contacts + " contact(s). Remove it before deleting it"
            );
        }

        tagRepository.delete(tag);
    }

    @Transactional(readOnly = true)
    public Tag findById(Integer id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new TagNotFoundException("Tag doesn't exist, id: " + id));
    }

    /** Busca varias etiquetas a la vez y avisa si alguna no existe. */
    @Transactional(readOnly = true)
    public Set<Tag> findAllByIds(Set<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }

        List<Tag> tags = tagRepository.findAllById(ids);

        if (tags.size() != ids.size()) {
            Set<Integer> found = tags.stream()
                    .map(Tag::getTagId)
                    .collect(Collectors.toSet());
            Set<Integer> missing = new HashSet<>(ids);
            missing.removeAll(found);

            throw new InvalidClientDataException("These tags do not exist: " + missing);
        }

        return tags.stream().collect(Collectors.toCollection(HashSet::new));
    }

    private String normalize(String name) {
        // Se colapsan espacios repetidos: "Clientes   VIP" y "Clientes VIP" son la misma etiqueta.
        return name.trim().replaceAll("\\s+", " ");
    }

    private TagResponse toResponse(Tag tag, long companyCount, long contactCount) {
        return new TagResponse(tag.getTagId(), tag.getTagName(), companyCount, contactCount);
    }
}
