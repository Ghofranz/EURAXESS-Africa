package com.euraxessafrica.importation.internal;

import com.euraxessafrica.importation.ImportFileType;
import com.euraxessafrica.importation.ImportMode;
import com.euraxessafrica.importation.ImportStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "contact_import_job")
class ContactImportJob {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Enumerated(EnumType.STRING)
    @Column(name = "file_type", nullable = false, length = 10)
    private ImportFileType fileType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ImportMode mode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ImportStatus status;

    @Column(name = "dry_run", nullable = false)
    private boolean dryRun;

    @Column(name = "total_rows", nullable = false)
    private int totalRows;

    @Column(name = "successful_rows", nullable = false)
    private int successfulRows;

    @Column(name = "created_rows", nullable = false)
    private int createdRows;

    @Column(name = "updated_rows", nullable = false)
    private int updatedRows;

    @Column(name = "skipped_rows", nullable = false)
    private int skippedRows;

    @Column(name = "failed_rows", nullable = false)
    private int failedRows;

    @Column(name = "imported_by", nullable = false)
    private UUID importedBy;

    @Column(name = "started_at", nullable = false, updatable = false)
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected ContactImportJob() {
    }

    ContactImportJob(
            String fileName,
            ImportFileType fileType,
            ImportMode mode,
            boolean dryRun,
            UUID importedBy
    ) {
        this.id = UUID.randomUUID();
        this.fileName = fileName;
        this.fileType = fileType;
        this.mode = mode;
        this.status = ImportStatus.PROCESSING;
        this.dryRun = dryRun;
        this.importedBy = importedBy;
        this.startedAt = Instant.now();
    }

    void complete(
            ImportStatus status,
            int totalRows,
            int createdRows,
            int updatedRows,
            int skippedRows,
            int failedRows
    ) {
        this.status = status;
        this.totalRows = totalRows;
        this.createdRows = createdRows;
        this.updatedRows = updatedRows;
        this.skippedRows = skippedRows;
        this.failedRows = failedRows;
        this.successfulRows = createdRows + updatedRows + skippedRows;
        this.completedAt = Instant.now();
    }

    void fail(int totalRows, int failedRows) {
        this.status = ImportStatus.FAILED;
        this.totalRows = totalRows;
        this.failedRows = failedRows;
        this.successfulRows = 0;
        this.completedAt = Instant.now();
    }

    UUID getId() { return id; }
    String getFileName() { return fileName; }
    ImportFileType getFileType() { return fileType; }
    ImportMode getMode() { return mode; }
    ImportStatus getStatus() { return status; }
    boolean isDryRun() { return dryRun; }
    int getTotalRows() { return totalRows; }
    int getSuccessfulRows() { return successfulRows; }
    int getCreatedRows() { return createdRows; }
    int getUpdatedRows() { return updatedRows; }
    int getSkippedRows() { return skippedRows; }
    int getFailedRows() { return failedRows; }
    UUID getImportedBy() { return importedBy; }
    Instant getStartedAt() { return startedAt; }
    Instant getCompletedAt() { return completedAt; }
}
