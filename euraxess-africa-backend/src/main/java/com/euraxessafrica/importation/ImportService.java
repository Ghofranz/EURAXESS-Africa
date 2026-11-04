package com.euraxessafrica.importation;

import com.euraxessafrica.importation.dto.ImportDetailsResponse;
import com.euraxessafrica.importation.dto.ImportSummaryResponse;
import com.euraxessafrica.importation.internal.ImportApplicationService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
public class ImportService {

    private final ImportApplicationService delegate;

    public ImportService(ImportApplicationService delegate) {
        this.delegate = delegate;
    }

    public ImportDetailsResponse importContacts(
            MultipartFile file,
            ImportMode mode,
            boolean dryRun,
            UUID importedBy
    ) {
        return delegate.importContacts(file, mode, dryRun, importedBy);
    }

    public List<ImportSummaryResponse> history() {
        return delegate.history();
    }

    public ImportDetailsResponse get(UUID id) {
        return delegate.get(id);
    }
}
