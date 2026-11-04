package com.euraxessafrica.dashboard.internal;

import com.euraxessafrica.dashboard.dto.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.util.*;

@Repository
class DashboardQueryRepository {

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate namedJdbc;

    DashboardQueryRepository(
            JdbcTemplate jdbc,
            NamedParameterJdbcTemplate namedJdbc
    ) {
        this.jdbc = jdbc;
        this.namedJdbc = namedJdbc;
    }

    DashboardOverviewResponse overview() {
        return jdbc.queryForObject(
                """
                SELECT
                    COUNT(*) AS total_contacts,
                    COUNT(DISTINCT NULLIF(BTRIM(country_of_origin), '')) AS total_countries,
                    COUNT(DISTINCT NULLIF(BTRIM(city), '')) AS total_cities,
                    COUNT(DISTINCT NULLIF(BTRIM(affiliation), '')) AS total_affiliations,
                    (SELECT COUNT(*) FROM tag) AS total_tags
                FROM contact
                """,
                (rs, rowNum) -> new DashboardOverviewResponse(
                        rs.getLong("total_contacts"),
                        rs.getLong("total_countries"),
                        rs.getLong("total_cities"),
                        rs.getLong("total_affiliations"),
                        rs.getLong("total_tags")
                )
        );
    }

    List<MonthlyContactResponse> contactEvolution(int months) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("months", months);

        List<MonthlyContactResponse> actual = namedJdbc.query(
                """
                SELECT
                    TO_CHAR(DATE_TRUNC('month', created_at), 'YYYY-MM') AS month,
                    COUNT(*) AS count
                FROM contact
                WHERE created_at >=
                    DATE_TRUNC('month', CURRENT_DATE)
                    - (CAST(:months AS INTEGER) - 1) * INTERVAL '1 month'
                GROUP BY DATE_TRUNC('month', created_at)
                ORDER BY DATE_TRUNC('month', created_at)
                """,
                params,
                (rs, rowNum) -> new MonthlyContactResponse(
                        rs.getString("month"),
                        rs.getLong("count")
                )
        );

        Map<String, Long> counts = new HashMap<>();
        for (MonthlyContactResponse item : actual) {
            counts.put(item.month(), item.count());
        }

        YearMonth current = YearMonth.now();
        List<MonthlyContactResponse> result = new ArrayList<>();

        for (int offset = months - 1; offset >= 0; offset--) {
            String month = current.minusMonths(offset).toString();
            result.add(
                    new MonthlyContactResponse(
                            month,
                            counts.getOrDefault(month, 0L)
                    )
            );
        }

        return result;
    }

    List<LabelCountResponse> countryDistribution() {
        return jdbc.query(
                """
                SELECT
                    BTRIM(country_of_origin) AS label,
                    COUNT(*) AS count
                FROM contact
                WHERE country_of_origin IS NOT NULL
                  AND BTRIM(country_of_origin) <> ''
                GROUP BY BTRIM(country_of_origin)
                ORDER BY count DESC, LOWER(BTRIM(country_of_origin))
                """,
                (rs, rowNum) -> new LabelCountResponse(
                        rs.getString("label"),
                        rs.getLong("count")
                )
        );
    }

    List<LabelCountResponse> topTags(int limit) {
        return topGrouped(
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
                limit
        );
    }

    List<LabelCountResponse> topAffiliations(int limit) {
        return topGrouped(
                """
                SELECT
                    BTRIM(affiliation) AS label,
                    COUNT(*) AS count
                FROM contact
                WHERE affiliation IS NOT NULL
                  AND BTRIM(affiliation) <> ''
                GROUP BY BTRIM(affiliation)
                ORDER BY count DESC, LOWER(BTRIM(affiliation))
                LIMIT :limit
                """,
                limit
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

    private List<LabelCountResponse> topGrouped(
            String sql,
            int limit
    ) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("limit", limit);

        return namedJdbc.query(
                sql,
                params,
                (rs, rowNum) -> new LabelCountResponse(
                        rs.getString("label"),
                        rs.getLong("count")
                )
        );
    }
}
