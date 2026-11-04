package com.euraxessafrica.search;

import com.euraxessafrica.search.dto.ContactSearchRequest;
import com.euraxessafrica.search.dto.ContactSearchResult;
import com.euraxessafrica.search.dto.SearchOptionsResponse;
import com.euraxessafrica.search.dto.SearchPageResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
@PreAuthorize("hasAnyRole('ADMIN', 'USER')")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping("/contacts")
    public SearchPageResponse<ContactSearchResult> searchContacts(
            @Valid @RequestBody ContactSearchRequest request
    ) {
        return searchService.search(request);
    }

    @GetMapping("/options")
    public SearchOptionsResponse options() {
        return searchService.options();
    }
}
