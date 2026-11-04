package com.euraxessafrica.search;

import com.euraxessafrica.search.dto.ContactSearchRequest;
import com.euraxessafrica.search.dto.ContactSearchResult;
import com.euraxessafrica.search.dto.SearchOptionsResponse;
import com.euraxessafrica.search.dto.SearchPageResponse;
import com.euraxessafrica.search.internal.SearchApplicationService;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

    private final SearchApplicationService delegate;

    public SearchService(SearchApplicationService delegate) {
        this.delegate = delegate;
    }

    public SearchPageResponse<ContactSearchResult> search(
            ContactSearchRequest request
    ) {
        return delegate.search(request);
    }

    public SearchOptionsResponse options() {
        return delegate.options();
    }
}
