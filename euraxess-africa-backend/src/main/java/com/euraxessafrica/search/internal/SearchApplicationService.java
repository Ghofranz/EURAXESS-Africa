package com.euraxessafrica.search.internal;

import com.euraxessafrica.search.dto.ContactSearchRequest;
import com.euraxessafrica.search.dto.ContactSearchResult;
import com.euraxessafrica.search.dto.SearchOptionsResponse;
import com.euraxessafrica.search.dto.SearchPageResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchApplicationService {

    private final SearchQueryRepository repository;

    SearchApplicationService(SearchQueryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public SearchPageResponse<ContactSearchResult> search(
            ContactSearchRequest request
    ) {
        return repository.search(request);
    }

    @Transactional(readOnly = true)
    public SearchOptionsResponse options() {
        return repository.options();
    }
}
