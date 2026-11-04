package com.euraxessafrica.contact.internal;

import com.euraxessafrica.contact.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ContactApplicationService {
    private final ContactRepository contactRepository;
    private final TagRepository tagRepository;

    ContactApplicationService(ContactRepository contactRepository, TagRepository tagRepository) {
        this.contactRepository = contactRepository;
        this.tagRepository = tagRepository;
    }

    @Transactional
    public ContactResponse create(CreateContactRequest r) {
        Contact c = new Contact(
            r.emailAddress(), r.firstName(), r.lastName(), r.countryOfOrigin(),
            r.city(), r.phoneNumber(), r.affiliation(), r.function(),
            r.experience(), r.facultyDepartment(), r.researchCareerStage()
        );
        c.replaceTags(resolveTags(r.tags()));
        return toResponse(contactRepository.save(c));
    }

    @Transactional(readOnly = true)
    public ContactResponse get(UUID id) {
        return toResponse(getRequired(id));
    }

    @Transactional(readOnly = true)
    public Page<ContactResponse> list(Pageable pageable) {
        return contactRepository.findAll(pageable).map(ContactApplicationService::toResponse);
    }

    @Transactional
    public ContactResponse update(UUID id, UpdateContactRequest r) {
        Contact c = getRequired(id);
        c.update(
            r.emailAddress(), r.firstName(), r.lastName(), r.countryOfOrigin(),
            r.city(), r.phoneNumber(), r.affiliation(), r.function(),
            r.experience(), r.facultyDepartment(), r.researchCareerStage()
        );
        c.replaceTags(resolveTags(r.tags()));
        return toResponse(c);
    }

    @Transactional
    public void delete(UUID id) {
        contactRepository.delete(getRequired(id));
    }

    @Transactional(readOnly = true)
    public List<TagResponse> listTags() {
        return tagRepository.findAllByOrderByNameAsc().stream()
            .map(t -> new TagResponse(t.getId(), t.getName()))
            .toList();
    }

    private Contact getRequired(UUID id) {
        return contactRepository.findById(id)
            .orElseThrow(() -> new ContactNotFoundException(id));
    }

    private Set<Tag> resolveTags(Set<String> names) {
        if (names == null || names.isEmpty()) return new LinkedHashSet<>();

        Map<String, String> normalized = new LinkedHashMap<>();
        for (String raw : names) {
            if (raw == null) continue;
            String cleaned = raw.trim();
            if (!cleaned.isEmpty()) {
                normalized.putIfAbsent(cleaned.toLowerCase(Locale.ROOT), cleaned);
            }
        }

        Set<Tag> result = new LinkedHashSet<>();
        for (String name : normalized.values()) {
            Tag tag = tagRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> tagRepository.save(new Tag(name)));
            result.add(tag);
        }
        return result;
    }

    static ContactResponse toResponse(Contact c) {
        Set<String> tagNames = c.getTags().stream()
            .map(Tag::getName)
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .collect(Collectors.toCollection(LinkedHashSet::new));

        return new ContactResponse(
            c.getId(), c.getEmailAddress(), c.getFirstName(), c.getLastName(),
            c.getCountryOfOrigin(), c.getCity(), c.getPhoneNumber(),
            c.getAffiliation(), c.getFunction(), c.getExperience(),
            c.getFacultyDepartment(), c.getResearchCareerStage(),
            tagNames, c.getCreatedAt(), c.getUpdatedAt()
        );
    }
}
