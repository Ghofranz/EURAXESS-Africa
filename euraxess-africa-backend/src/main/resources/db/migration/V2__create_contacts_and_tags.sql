CREATE TABLE contact (
    id UUID PRIMARY KEY,
    email_address VARCHAR(320),
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    country_of_origin VARCHAR(120),
    city VARCHAR(150),
    phone_number VARCHAR(50),
    affiliation VARCHAR(255),
    job_function VARCHAR(150),
    experience VARCHAR(255),
    faculty_department VARCHAR(255),
    research_career_stage VARCHAR(150),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE tag (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE UNIQUE INDEX uq_tag_name_lower ON tag (LOWER(name));

CREATE TABLE contact_tag (
    contact_id UUID NOT NULL,
    tag_id UUID NOT NULL,
    PRIMARY KEY (contact_id, tag_id),
    CONSTRAINT fk_contact_tag_contact
        FOREIGN KEY (contact_id) REFERENCES contact(id) ON DELETE CASCADE,
    CONSTRAINT fk_contact_tag_tag
        FOREIGN KEY (tag_id) REFERENCES tag(id) ON DELETE CASCADE
);

CREATE INDEX idx_contact_email_address ON contact (email_address);
CREATE INDEX idx_contact_last_name ON contact (last_name);
CREATE INDEX idx_contact_country_of_origin ON contact (country_of_origin);
CREATE INDEX idx_contact_city ON contact (city);
CREATE INDEX idx_contact_affiliation ON contact (affiliation);
CREATE INDEX idx_contact_research_career_stage ON contact (research_career_stage);
CREATE INDEX idx_contact_tag_tag_id ON contact_tag (tag_id);
