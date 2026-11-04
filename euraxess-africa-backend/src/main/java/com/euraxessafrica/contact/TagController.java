package com.euraxessafrica.contact;

import com.euraxessafrica.contact.dto.TagResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tags")
@PreAuthorize("isAuthenticated()")
public class TagController {
    private final ContactService contactService;

    public TagController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    public List<TagResponse> list() {
        return contactService.listTags();
    }
}
