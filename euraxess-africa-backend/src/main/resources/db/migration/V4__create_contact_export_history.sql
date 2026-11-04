CREATE TABLE contact_export_job (
    id UUID PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    format VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL,
    row_count INTEGER NOT NULL DEFAULT 0,

    exported_by UUID NOT NULL,
    criteria_json TEXT,
    error_message VARCHAR(1000),

    started_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ,

    CONSTRAINT fk_contact_export_job_user
        FOREIGN KEY (exported_by)
        REFERENCES app_user(id),

    CONSTRAINT chk_contact_export_format
        CHECK (format IN ('CSV', 'XLSX')),

    CONSTRAINT chk_contact_export_status
        CHECK (status IN ('PROCESSING', 'COMPLETED', 'FAILED'))
);

CREATE INDEX idx_contact_export_job_started_at
    ON contact_export_job (started_at DESC);

CREATE INDEX idx_contact_export_job_exported_by
    ON contact_export_job (exported_by);
