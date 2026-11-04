package com.euraxessafrica.dashboard.internal;

import com.euraxessafrica.dashboard.dto.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
class UserDashboardQueryRepository {

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate namedJdbc;

    UserDashboardQueryRepository(
            JdbcTemplate jdbc,
            NamedParameterJdbcTemplate namedJdbc
    ) {
        this.jdbc = jdbc;
        this.namedJdbc = namedJdbc;
    }

    UserDashboardOverviewResponse overview(UUID userId) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId);

        return namedJdbc.queryForObject(
                """
                SELECT
                    (SELECT COUNT(*) FROM contact) AS total_contacts,
                    (
                        SELECT COUNT(
                            DISTINCT NULLIF(BTRIM(country_of_origin), '')
                        )
                        FROM contact
                    ) AS total_countries,
                    (SELECT COUNT(*) FROM tag) AS total_tags,
                    (
                        SELECT COUNT(*)
                        FROM contact_export_job
                        WHERE exported_by = :userId
                          AND status = 'COMPLETED'
                    ) AS my_completed_exports,
                    (
                        SELECT COALESCE(SUM(row_count), 0)
                        FROM contact_export_job
                        WHERE exported_by = :userId
                          AND status = 'COMPLETED'
                    ) AS my_exported_rows
                """,
                params,
                (rs, rowNum) -> new UserDashboardOverviewResponse(
                        rs.getLong("total_contacts"),
                        rs.getLong("total_countries"),
                        rs.getLong("total_tags"),
                        rs.getLong("my_completed_exports"),
                        rs.getLong("my_exported_rows")
                )
        );
    }

    List<LabelCountResponse> countryDistribution(int limit) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("limit", limit);

        return namedJdbc.query(
                """
                SELECT
                    BTRIM(country_of_origin) AS label,
                    COUNT(*) AS count
                FROM contact
                WHERE country_of_origin IS NOT NULL
                  AND BTRIM(country_of_origin) <> ''
                GROUP BY BTRIM(country_of_origin)
                ORDER BY count DESC, LOWER(BTRIM(country_of_origin))
                LIMIT :limit
                """,
                params,
                (rs, rowNum) -> new LabelCountResponse(
                        rs.getString("label"),
                        rs.getLong("count")
                )
        );
    }

    List<LabelCountResponse> topTags(int limit) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("limit", limit);

        return namedJdbc.query(
                """
                SELECT
                    t.name AS label,
                    COUNT(DISTINCT ct.contact_id) AS count
                FROM tag t
                JOIN contact_tag ct ON ct.tag_id = t.id
                GROUP BY t.id, t.name
                ORDER BY count DESC, LOWER(t.name)
                LIMIT :limit
                """,
                params,
                (rs, rowNum) -> new LabelCountResponse(
                        rs.getString("label"),
                        rs.getLong("count")
                )
        );
    }

    List<LabelCountResponse> researchCareerStages() {
        return jdbc.query(
                """
                SELECT
                    BTRIM(research_career_stage) AS label,
                    COUNT(*) AS count
                FROM contact
                WHERE research_career_stage IS NOT NULL
                  AND BTRIM(research_career_stage) <> ''
                GROUP BY BTRIM(research_career_stage)
                ORDER BY count DESC, LOWER(BTRIM(research_career_stage))
                """,
                (rs, rowNum) -> new LabelCountResponse(
                        rs.getString("label"),
                        rs.getLong("count")
                )
        );
    }

    List<RecentContactResponse> recentContacts(int limit) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("limit", limit);

        return namedJdbc.query(
                """
                SELECT
                    id,
                    first_name,
                    last_name,
                    email_address,
                    country_of_origin,
                    city,
                    affiliation,
                    research_career_stage,
                    created_at
                FROM contact
                ORDER BY created_at DESC, id DESC
                LIMIT :limit
                """,
                params,
                (rs, rowNum) -> {
                    OffsetDateTime createdAt =
                            rs.getObject("created_at", OffsetDateTime.class);

                    return new RecentContactResponse(
                            rs.getObject("id", UUID.class),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("email_address"),
                            rs.getString("country_of_origin"),
                            rs.getString("city"),
                            rs.getString("affiliation"),
                            rs.getString("research_career_stage"),
                            createdAt == null ? null : createdAt.toInstant()
                    );
                }
        );
    }

    List<UserRecentExportResponse> recentExports(
            UUID userId,
            int limit
    ) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("limit", limit);

        return namedJdbc.query(
                """
                SELECT
                    id,
                    file_name,
                    format,
                    status,
                    row_count,
                    started_at,
                    completed_at
                FROM contact_export_job
                WHERE exported_by = :userId
                ORDER BY started_at DESC, id DESC
                LIMIT :limit
                """,
                params,
                (rs, rowNum) -> {
                    OffsetDateTime startedAt =
                            rs.getObject("started_at", OffsetDateTime.class);

                    OffsetDateTime completedAt =
                            rs.getObject("completed_at", OffsetDateTime.class);

                    return new UserRecentExportResponse(
                            rs.getObject("id", UUID.class),
                            rs.getString("file_name"),
                            rs.getString("format"),
                            rs.getString("status"),
                            rs.getInt("row_count"),
                            startedAt == null ? null : startedAt.toInstant(),
                            completedAt == null ? null : completedAt.toInstant()
                    );
                }
        );
    }
}
