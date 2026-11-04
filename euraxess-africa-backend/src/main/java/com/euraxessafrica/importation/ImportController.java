package com.euraxessafrica.importation;

import com.euraxessafrica.importation.dto.ImportDetailsResponse;
import com.euraxessafrica.importation.dto.ImportSummaryResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/imports")
@PreAuthorize("hasRole('ADMIN')")
public class ImportController {

    private final ImportService importService;

    public ImportController(ImportService importService) {
        this.importService = importService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ImportDetailsResponse importContacts(
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "UPSERT") ImportMode mode,
            @RequestParam(defaultValue = "false") boolean dryRun,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return importService.importContacts(
                file,
                mode,
                dryRun,
                UUID.fromString(jwt.getSubject())
        );
    }

    @GetMapping
    public List<ImportSummaryResponse> history() {
        return importService.history();
    }

    @GetMapping("/{id}")
    public ImportDetailsResponse get(@PathVariable UUID id) {
        return importService.get(id);
    }
}
