package com.euraxessafrica.export;

import com.euraxessafrica.export.dto.*;
import com.euraxessafrica.export.internal.ExportApplicationService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ExportService {

    private final ExportApplicationService delegate;

    public ExportService(ExportApplicationService delegate) {
        this.delegate = delegate;
    }

    public GeneratedExport exportContacts(
            ExportContactsRequest request,
            ExportFormat format,
            UUID exportedBy
    ) {
        return delegate.exportContacts(request, format, exportedBy);
    }

    public List<ExportHistoryResponse> history() {
        return delegate.history();
    }

    public ExportHistoryResponse get(UUID id) {
        return delegate.get(id);
    }
}
