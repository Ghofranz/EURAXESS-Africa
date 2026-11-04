package com.euraxessafrica.export.internal;

import com.euraxessafrica.export.ExportFormat;
import com.euraxessafrica.export.ExportStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "contact_export_job")
class ContactExportJob {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ExportFormat format;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExportStatus status;

    @Column(name = "row_count", nullable = false)
    private int rowCount;

    @Column(name = "exported_by", nullable = false)
    private UUID exportedBy;

    @Column(name = "criteria_json", columnDefinition = "TEXT")
    private String criteriaJson;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "started_at", nullable = false, updatable = false)
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected ContactExportJob() {
    }

    ContactExportJob(
            String fileName,
            ExportFormat format,
            UUID exportedBy,
            String criteriaJson
    ) {
        this.id = UUID.randomUUID();
        this.fileName = fileName;
        this.format = format;
        this.status = ExportStatus.PROCESSING;
        this.exportedBy = exportedBy;
        this.criteriaJson = criteriaJson;
        this.startedAt = Instant.now();
    }

    void complete(int rowCount) {
        this.status = ExportStatus.COMPLETED;
        this.rowCount = rowCount;
        this.completedAt = Instant.now();
    }

    void fail(String errorMessage) {
        this.status = ExportStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = Instant.now();
    }

    UUID getId() { return id; }
    String getFileName() { return fileName; }
    ExportFormat getFormat() { return format; }
    ExportStatus getStatus() { return status; }
    int getRowCount() { return rowCount; }
    UUID getExportedBy() { return exportedBy; }
    String getCriteriaJson() { return criteriaJson; }
    String getErrorMessage() { return errorMessage; }
    Instant getStartedAt() { return startedAt; }
    Instant getCompletedAt() { return completedAt; }
}
