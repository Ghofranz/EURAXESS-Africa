package com.euraxessafrica.importation.internal;

import com.euraxessafrica.contact.ContactService;
import com.euraxessafrica.contact.dto.CreateContactRequest;
import com.euraxessafrica.contact.dto.UpdateContactRequest;
import com.euraxessafrica.importation.*;
import com.euraxessafrica.importation.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class ImportApplicationService {

    private final ContactImportJobRepository jobRepository;
    private final ContactImportErrorRepository errorRepository;
    private final ContactImportFileParser parser;
    private final ContactIdentityLookupRepository identityLookup;
    private final ImportRowValidator validator;
    private final ContactService contactService;
    private final ImportationProperties properties;

    ImportApplicationService(
            ContactImportJobRepository jobRepository,
            ContactImportErrorRepository errorRepository,
            ContactImportFileParser parser,
            ContactIdentityLookupRepository identityLookup,
            ImportRowValidator validator,
            ContactService contactService,
            ImportationProperties properties
    ) {
        this.jobRepository = jobRepository;
        this.errorRepository = errorRepository;
        this.parser = parser;
        this.identityLookup = identityLookup;
        this.validator = validator;
        this.contactService = contactService;
        this.properties = properties;
    }

    public ImportDetailsResponse importContacts(
            MultipartFile file,
            ImportMode mode,
            boolean dryRun,
            UUID importedBy
    ) {
        validateFilePresenceAndSize(file);
        ImportFileType fileType = resolveFileType(file);

        ContactImportJob job = jobRepository.save(
                new ContactImportJob(
                        safeFileName(file.getOriginalFilename()),
                        fileType,
                        mode,
                        dryRun,
                        importedBy
                )
        );

        List<ParsedContactRow> rows;
        try {
            rows = parser.parse(file, fileType, properties.maxRows());
        } catch (RuntimeException ex) {
            ContactImportError error = new ContactImportError(
                    job.getId(),
                    0,
                    null,
                    clip(ex.getMessage(), 1000),
                    null
            );
            errorRepository.save(error);
            job.fail(0, 1);
            jobRepository.save(job);
            throw ex;
        }

        int created = 0;
        int updated = 0;
        int skipped = 0;
        int failed = 0;

        List<ContactImportError> errors = new ArrayList<>();

        for (ParsedContactRow row : rows) {
            ImportRowValidator.ValidationError validation = validator.validate(row);

            if (validation != null) {
                failed++;
                errors.add(new ContactImportError(
                        job.getId(),
                        row.rowNumber(),
                        validation.fieldName(),
                        validation.message(),
                        row.rawData()
                ));
                continue;
            }

            try {
                List<UUID> existingIds = identityLookup.findIdsByEmail(row.emailAddress());

                if (existingIds.size() > 1) {
                    failed++;
                    errors.add(new ContactImportError(
                            job.getId(),
                            row.rowNumber(),
                            "Email Address",
                            "Multiple contacts already use this email; update is ambiguous",
                            row.rawData()
                    ));
                    continue;
                }

                if (existingIds.size() == 1) {
                    if (mode == ImportMode.CREATE_ONLY) {
                        skipped++;
                        continue;
                    }

                    if (!dryRun) {
                        contactService.update(
                                existingIds.getFirst(),
                                toUpdateRequest(row)
                        );
                    }
                    updated++;
                } else {
                    if (!dryRun) {
                        contactService.create(toCreateRequest(row));
                    }
                    created++;
                }
            } catch (RuntimeException ex) {
                failed++;
                errors.add(new ContactImportError(
                        job.getId(),
                        row.rowNumber(),
                        null,
                        clip(
                                ex.getMessage() == null
                                        ? ex.getClass().getSimpleName()
                                        : ex.getMessage(),
                                1000
                        ),
                        row.rawData()
                ));
            }
        }

        if (!errors.isEmpty()) {
            errorRepository.saveAll(errors);
        }

        ImportStatus finalStatus;
        if (dryRun) {
            finalStatus = ImportStatus.DRY_RUN;
        } else if (failed > 0) {
            finalStatus = ImportStatus.COMPLETED_WITH_ERRORS;
        } else {
            finalStatus = ImportStatus.COMPLETED;
        }

        job.complete(
                finalStatus,
                rows.size(),
                created,
                updated,
                skipped,
                failed
        );
        jobRepository.save(job);

        return details(job);
    }

    public List<ImportSummaryResponse> history() {
        return jobRepository.findTop50ByOrderByStartedAtDesc()
                .stream()
                .map(this::summary)
                .toList();
    }

    public ImportDetailsResponse get(UUID id) {
        ContactImportJob job = jobRepository.findById(id)
                .orElseThrow(() -> new ImportNotFoundException(id));
        return details(job);
    }

    private ImportDetailsResponse details(ContactImportJob job) {
        List<ImportErrorResponse> errors = errorRepository
                .findByImportIdOrderByRowNumberAscIdAsc(job.getId())
                .stream()
                .map(error -> new ImportErrorResponse(
                        error.getId(),
                        error.getRowNumber(),
                        error.getFieldName(),
                        error.getMessage(),
                        error.getRawData()
                ))
                .toList();

        return new ImportDetailsResponse(summary(job), errors);
    }

    private ImportSummaryResponse summary(ContactImportJob job) {
        return new ImportSummaryResponse(
                job.getId(),
                job.getFileName(),
                job.getFileType(),
                job.getMode(),
                job.getStatus(),
                job.isDryRun(),
                job.getTotalRows(),
                job.getSuccessfulRows(),
                job.getCreatedRows(),
                job.getUpdatedRows(),
                job.getSkippedRows(),
                job.getFailedRows(),
                job.getImportedBy(),
                job.getStartedAt(),
                job.getCompletedAt()
        );
    }

    private CreateContactRequest toCreateRequest(ParsedContactRow row) {
        return new CreateContactRequest(
                row.emailAddress(),
                row.firstName(),
                row.lastName(),
                row.countryOfOrigin(),
                row.city(),
                row.phoneNumber(),
                row.affiliation(),
                row.function(),
                row.experience(),
                row.facultyDepartment(),
                row.researchCareerStage(),
                row.tags()
        );
    }

    private UpdateContactRequest toUpdateRequest(ParsedContactRow row) {
        return new UpdateContactRequest(
                row.emailAddress(),
                row.firstName(),
                row.lastName(),
                row.countryOfOrigin(),
                row.city(),
                row.phoneNumber(),
                row.affiliation(),
                row.function(),
                row.experience(),
                row.facultyDepartment(),
                row.researchCareerStage(),
                row.tags()
        );
    }

    private void validateFilePresenceAndSize(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidImportFileException("Import file is empty");
        }

        if (file.getSize() > properties.maxFileSize().toBytes()) {
            throw new InvalidImportFileException(
                    "File is too large; maximum size is "
                            + properties.maxFileSize()
            );
        }
    }

    private ImportFileType resolveFileType(MultipartFile file) {
        String name = safeFileName(file.getOriginalFilename())
                .toLowerCase(Locale.ROOT);

        if (name.endsWith(".csv")) {
            return ImportFileType.CSV;
        }
        if (name.endsWith(".xlsx")) {
            return ImportFileType.XLSX;
        }

        throw new InvalidImportFileException(
                "Unsupported file type. Allowed extensions: .csv, .xlsx"
        );
    }

    private String safeFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "import";
        }
        String normalized = fileName.replace('\\', '/');
        String base = normalized.substring(normalized.lastIndexOf('/') + 1);
        return clip(base, 255);
    }

    private static String clip(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }
}
