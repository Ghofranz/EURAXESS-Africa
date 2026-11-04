package com.euraxessafrica.importation.internal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
class ContactIdentityLookupRepository {

    private final JdbcTemplate jdbc;

    ContactIdentityLookupRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    List<UUID> findIdsByEmail(String email) {
        return jdbc.query(
                """
                SELECT id
                FROM contact
                WHERE LOWER(email_address) = LOWER(?)
                ORDER BY id
                """,
                (rs, rowNum) -> rs.getObject("id", UUID.class),
                email
        );
    }
}
