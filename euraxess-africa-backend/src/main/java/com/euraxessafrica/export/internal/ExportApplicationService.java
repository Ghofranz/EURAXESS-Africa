package com.euraxessafrica.export.internal;

import com.euraxessafrica.export.ExportFormat;
import com.euraxessafrica.export.dto.*;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class ExportApplicationService {

    private static final DateTimeFormatter FILE_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final ContactExportJobRepository jobRepository;
    private final ExportQueryRepository queryRepository;
    private final ContactExportWriter writer;
    private final ObjectMapper objectMapper;
    private final ExportProperties properties;

    ExportApplicationService(
            ContactExportJobRepository jobRepository,
            ExportQueryRepository queryRepository,
            ContactExportWriter writer,
            ObjectMapper objectMapper,
            ExportProperties properties
    ) {
        this.jobRepository = jobRepository;
        this.queryRepository = queryRepository;
        this.writer = writer;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    public GeneratedExport exportContacts(
            ExportContactsRequest request,
            ExportFormat format,
            UUID exportedBy
    ) {
        String fileName = buildFileName(format);
        String criteriaJson = serializeCriteria(request);

        ContactExportJob job = jobRepository.save(
                new ContactExportJob(
                        fileName,
                        format,
                        exportedBy,
                        criteriaJson
                )
        );

        try {
            List<ExportContactRow> rows =
                    queryRepository.findForExport(
                            request,
                            properties.maxRows()
                    );

            byte[] bytes = writer.write(format, rows);

            job.complete(rows.size());
            jobRepository.save(job);

            return new GeneratedExport(
                    job.getId(),
                    fileName,
                    format,
                    contentType(format),
                    bytes
            );

        } catch (RuntimeException ex) {
            job.fail(clip(messageOf(ex), 1000));
            jobRepository.save(job);
            throw ex;
        }
    }

    public List<ExportHistoryResponse> history() {
        return jobRepository.findTop50ByOrderByStartedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ExportHistoryResponse get(UUID id) {
        ContactExportJob job = jobRepository.findById(id)
                .orElseThrow(() -> new ExportNotFoundException(id));

        return toResponse(job);
    }

    private ExportHistoryResponse toResponse(ContactExportJob job) {
        return new ExportHistoryResponse(
                job.getId(),
                job.getFileName(),
                job.getFormat(),
                job.getStatus(),
                job.getRowCount(),
                job.getExportedBy(),
                job.getCriteriaJson(),
                job.getErrorMessage(),
                job.getStartedAt(),
                job.getCompletedAt()
        );
    }

    private String serializeCriteria(ExportContactsRequest request) {
        try {
            return objectMapper.writeValueAsString(request);
        } catch (JacksonException ex) {
            throw new ExportGenerationException(
                    "Unable to serialize export criteria",
                    ex
            );
        }
    }
    private String buildFileName(ExportFormat format) {
        String timestamp = LocalDateTime.now().format(FILE_TIMESTAMP);

        return switch (format) {
            case CSV -> "euraxess-contacts-" + timestamp + ".csv";
            case XLSX -> "euraxess-contacts-" + timestamp + ".xlsx";
        };
    }

    private String contentType(ExportFormat format) {
        return switch (format) {
            case CSV -> "text/csv;charset=UTF-8";
            case XLSX ->
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        };
    }

    private static String messageOf(Throwable throwable) {
        return throwable.getMessage() == null
                ? throwable.getClass().getSimpleName()
                : throwable.getMessage();
    }

    private static String clip(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }
}
