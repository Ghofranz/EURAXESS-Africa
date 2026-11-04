package com.euraxessafrica.export.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface ContactExportJobRepository
        extends JpaRepository<ContactExportJob, UUID> {

    List<ContactExportJob> findTop50ByOrderByStartedAtDesc();
}
