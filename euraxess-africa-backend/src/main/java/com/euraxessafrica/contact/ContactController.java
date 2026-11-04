package com.euraxessafrica.contact;

import com.euraxessafrica.contact.dto.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/contacts")
@PreAuthorize("isAuthenticated()")
public class ContactController {
    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    public Page<ContactResponse> list(
        @PageableDefault(size = 20, sort = "lastName") Pageable pageable
    ) {
        return contactService.list(pageable);
    }

    @GetMapping("/{id}")
    public ContactResponse get(@PathVariable UUID id) {
        return contactService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ContactResponse create(@Valid @RequestBody CreateContactRequest request) {
        return contactService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ContactResponse update(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateContactRequest request
    ) {
        return contactService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        contactService.delete(id);
    }
}
