package com.euraxessafrica.importation.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface ContactImportErrorRepository extends JpaRepository<ContactImportError, Long> {
    List<ContactImportError> findByImportIdOrderByRowNumberAscIdAsc(UUID importId);
}
