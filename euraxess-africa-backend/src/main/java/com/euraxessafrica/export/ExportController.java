package com.euraxessafrica.export;

import com.euraxessafrica.export.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/exports")
@PreAuthorize("hasAnyRole('ADMIN', 'USER')")
public class ExportController {

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    @PostMapping("/contacts")
    public ResponseEntity<byte[]> exportContacts(
            @Valid @RequestBody ExportContactsRequest request,
            @RequestParam(defaultValue = "CSV") ExportFormat format,
            @AuthenticationPrincipal Jwt jwt
    ) {
        GeneratedExport export = exportService.exportContacts(
                request,
                format,
                UUID.fromString(jwt.getSubject())
        );

        ContentDisposition disposition = ContentDisposition
                .attachment()
                .filename(export.fileName(), StandardCharsets.UTF_8)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(export.contentType()));
        headers.setContentDisposition(disposition);
        headers.setContentLength(export.bytes().length);
        headers.add("X-Export-Id", export.exportId().toString());

        return new ResponseEntity<>(
                export.bytes(),
                headers,
                HttpStatus.OK
        );
    }

    @GetMapping
    public List<ExportHistoryResponse> history() {
        return exportService.history();
    }

    @GetMapping("/{id}")
    public ExportHistoryResponse get(@PathVariable UUID id) {
        return exportService.get(id);
    }
}
