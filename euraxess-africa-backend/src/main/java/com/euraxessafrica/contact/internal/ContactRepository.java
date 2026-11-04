package com.euraxessafrica.contact.internal;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

interface ContactRepository extends JpaRepository<Contact, UUID> {
    @Override
    @EntityGraph(attributePaths = "tags")
    Optional<Contact> findById(UUID id);
}
