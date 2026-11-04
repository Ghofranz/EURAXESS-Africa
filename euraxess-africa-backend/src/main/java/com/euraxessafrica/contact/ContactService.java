package com.euraxessafrica.contact;

import com.euraxessafrica.contact.dto.*;
import com.euraxessafrica.contact.internal.ContactApplicationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class ContactService {
    private final ContactApplicationService delegate;

    public ContactService(ContactApplicationService delegate) {
        this.delegate = delegate;
    }

    public ContactResponse create(CreateContactRequest r) { return delegate.create(r); }
    public ContactResponse get(UUID id) { return delegate.get(id); }
    public Page<ContactResponse> list(Pageable p) { return delegate.list(p); }
    public ContactResponse update(UUID id, UpdateContactRequest r) { return delegate.update(id, r); }
    public void delete(UUID id) { delegate.delete(id); }
    public List<TagResponse> listTags() { return delegate.listTags(); }
}
