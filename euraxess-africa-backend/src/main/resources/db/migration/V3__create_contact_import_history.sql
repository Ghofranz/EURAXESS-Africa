CREATE TABLE contact_import_job (
    id UUID PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(10) NOT NULL,
    mode VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    dry_run BOOLEAN NOT NULL DEFAULT FALSE,

    total_rows INTEGER NOT NULL DEFAULT 0,
    successful_rows INTEGER NOT NULL DEFAULT 0,
    created_rows INTEGER NOT NULL DEFAULT 0,
    updated_rows INTEGER NOT NULL DEFAULT 0,
    skipped_rows INTEGER NOT NULL DEFAULT 0,
    failed_rows INTEGER NOT NULL DEFAULT 0,

    imported_by UUID NOT NULL,
    started_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ,

    CONSTRAINT fk_contact_import_job_user
        FOREIGN KEY (imported_by)
        REFERENCES app_user(id),

    CONSTRAINT chk_contact_import_file_type
        CHECK (file_type IN ('CSV', 'XLSX')),

    CONSTRAINT chk_contact_import_mode
        CHECK (mode IN ('CREATE_ONLY', 'UPSERT')),

    CONSTRAINT chk_contact_import_status
        CHECK (
            status IN (
                'PROCESSING',
                'COMPLETED',
                'COMPLETED_WITH_ERRORS',
                'FAILED',
                'DRY_RUN'
            )
        )
);

CREATE INDEX idx_contact_import_job_started_at
    ON contact_import_job (started_at DESC);

CREATE INDEX idx_contact_import_job_imported_by
    ON contact_import_job (imported_by);

CREATE TABLE contact_import_error (
    id BIGSERIAL PRIMARY KEY,
    import_id UUID NOT NULL,
    row_number INTEGER NOT NULL,
    field_name VARCHAR(100),
    message VARCHAR(1000) NOT NULL,
    raw_data VARCHAR(4000),

    CONSTRAINT fk_contact_import_error_job
        FOREIGN KEY (import_id)
        REFERENCES contact_import_job(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_contact_import_error_import_id
    ON contact_import_error (import_id);

CREATE INDEX idx_contact_import_error_row_number
    ON contact_import_error (import_id, row_number);
