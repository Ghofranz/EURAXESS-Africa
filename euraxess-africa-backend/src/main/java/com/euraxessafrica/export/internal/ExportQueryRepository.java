package com.euraxessafrica.export.internal;

import com.euraxessafrica.export.SortDirection;
import com.euraxessafrica.export.TagMatchMode;
import com.euraxessafrica.export.dto.ExportContactsRequest;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
class ExportQueryRepository {

    private static final Map<String, String> SORT_COLUMNS = Map.ofEntries(
            Map.entry("emailAddress", "c.email_address"),
            Map.entry("firstName", "c.first_name"),
            Map.entry("lastName", "c.last_name"),
            Map.entry("countryOfOrigin", "c.country_of_origin"),
            Map.entry("city", "c.city"),
            Map.entry("phoneNumber", "c.phone_number"),
            Map.entry("affiliation", "c.affiliation"),
            Map.entry("function", "c.job_function"),
            Map.entry("experience", "c.experience"),
            Map.entry("facultyDepartment", "c.faculty_department"),
            Map.entry("researchCareerStage", "c.research_career_stage"),
            Map.entry("createdAt", "c.created_at"),
            Map.entry("updatedAt", "c.updated_at")
    );

    private final NamedParameterJdbcTemplate jdbc;

    ExportQueryRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    List<ExportContactRow> findForExport(
            ExportContactsRequest request,
            int maxRows
    ) {
        QueryParts parts = buildWhere(request);

        String sortColumn = SORT_COLUMNS.get(request.resolvedSortBy());
        if (sortColumn == null) {
            throw new InvalidExportSortException(request.resolvedSortBy());
        }

        String direction = request.resolvedSortDirection() == SortDirection.DESC
                ? "DESC"
                : "ASC";

        MapSqlParameterSource params = copy(parts.parameters())
                .addValue("limit", maxRows + 1);

        String sql = """
                SELECT
                    c.email_address,
                    c.first_name,
                    c.last_name,
                    c.country_of_origin,
                    c.city,
                    c.phone_number,
                    c.affiliation,
                    c.job_function,
                    c.experience,
                    c.faculty_department,
                    c.research_career_stage,
                    COALESCE(
                        (
                            SELECT STRING_AGG(
                                t_exp.name,
                                ';'
                                ORDER BY LOWER(t_exp.name), t_exp.name
                            )
                            FROM contact_tag ct_exp
                            JOIN tag t_exp ON t_exp.id = ct_exp.tag_id
                            WHERE ct_exp.contact_id = c.id
                        ),
                        ''
                    ) AS tags
                FROM contact c
                """
                + parts.whereClause()
                + " ORDER BY "
                + sortColumn
                + " "
                + direction
                + " NULLS LAST, c.id ASC"
                + " LIMIT :limit";

        List<ExportContactRow> rows = jdbc.query(
                sql,
                params,
                (rs, rowNum) -> new ExportContactRow(
                        rs.getString("email_address"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("country_of_origin"),
                        rs.getString("city"),
                        rs.getString("phone_number"),
                        rs.getString("affiliation"),
                        rs.getString("job_function"),
                        rs.getString("experience"),
                        rs.getString("faculty_department"),
                        rs.getString("research_career_stage"),
                        rs.getString("tags")
                )
        );

        if (rows.size() > maxRows) {
            throw new ExportLimitExceededException(maxRows);
        }

        return rows;
    }

    private QueryParts buildWhere(ExportContactsRequest request) {
        List<String> conditions = new ArrayList<>();
        MapSqlParameterSource params = new MapSqlParameterSource();

        addContains(conditions, params, "c.email_address", "emailAddress", request.emailAddress());
        addContains(conditions, params, "c.first_name", "firstName", request.firstName());
        addContains(conditions, params, "c.last_name", "lastName", request.lastName());
        addContains(conditions, params, "c.country_of_origin", "countryOfOrigin", request.countryOfOrigin());
        addContains(conditions, params, "c.city", "city", request.city());
        addContains(conditions, params, "c.phone_number", "phoneNumber", request.phoneNumber());
        addContains(conditions, params, "c.affiliation", "affiliation", request.affiliation());
        addContains(conditions, params, "c.job_function", "jobFunction", request.function());
        addContains(conditions, params, "c.experience", "experience", request.experience());
        addContains(conditions, params, "c.faculty_department", "facultyDepartment", request.facultyDepartment());
        addContains(conditions, params, "c.research_career_stage", "researchCareerStage", request.researchCareerStage());

        if (hasText(request.q())) {
            params.addValue("q", "%" + normalize(request.q()) + "%");

            conditions.add("""
                    (
                        LOWER(COALESCE(c.email_address, '')) LIKE :q
                        OR LOWER(COALESCE(c.first_name, '')) LIKE :q
                        OR LOWER(COALESCE(c.last_name, '')) LIKE :q
                        OR LOWER(COALESCE(c.country_of_origin, '')) LIKE :q
                        OR LOWER(COALESCE(c.city, '')) LIKE :q
                        OR LOWER(COALESCE(c.phone_number, '')) LIKE :q
                        OR LOWER(COALESCE(c.affiliation, '')) LIKE :q
                        OR LOWER(COALESCE(c.job_function, '')) LIKE :q
                        OR LOWER(COALESCE(c.experience, '')) LIKE :q
                        OR LOWER(COALESCE(c.faculty_department, '')) LIKE :q
                        OR LOWER(COALESCE(c.research_career_stage, '')) LIKE :q
                        OR EXISTS (
                            SELECT 1
                            FROM contact_tag ct_q
                            JOIN tag t_q ON t_q.id = ct_q.tag_id
                            WHERE ct_q.contact_id = c.id
                              AND LOWER(t_q.name) LIKE :q
                        )
                    )
                    """);
        }

        Set<String> normalizedTags = normalizeTags(request.tags());

        if (!normalizedTags.isEmpty()) {
            params.addValue("tagNames", normalizedTags);

            if (request.resolvedTagMatchMode() == TagMatchMode.ALL) {
                params.addValue("tagCount", normalizedTags.size());

                conditions.add("""
                        (
                            SELECT COUNT(DISTINCT LOWER(t_all.name))
                            FROM contact_tag ct_all
                            JOIN tag t_all ON t_all.id = ct_all.tag_id
                            WHERE ct_all.contact_id = c.id
                              AND LOWER(t_all.name) IN (:tagNames)
                        ) = :tagCount
                        """);
            } else {
                conditions.add("""
                        EXISTS (
                            SELECT 1
                            FROM contact_tag ct_any
                            JOIN tag t_any ON t_any.id = ct_any.tag_id
                            WHERE ct_any.contact_id = c.id
                              AND LOWER(t_any.name) IN (:tagNames)
                        )
                        """);
            }
        }

        String where = conditions.isEmpty()
                ? ""
                : " WHERE " + String.join(" AND ", conditions);

        return new QueryParts(where, params);
    }

    private void addContains(
            List<String> conditions,
            MapSqlParameterSource params,
            String column,
            String parameterName,
            String rawValue
    ) {
        if (!hasText(rawValue)) {
            return;
        }

        conditions.add(
                "LOWER(COALESCE(" + column + ", '')) LIKE :" + parameterName
        );

        params.addValue(
                parameterName,
                "%" + normalize(rawValue) + "%"
        );
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private static Set<String> normalizeTags(Set<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return Set.of();
        }

        return tags.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(value -> value.toLowerCase(Locale.ROOT))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static MapSqlParameterSource copy(
            MapSqlParameterSource source
    ) {
        MapSqlParameterSource result = new MapSqlParameterSource();

        for (String parameterName : source.getParameterNames()) {
            result.addValue(
                    parameterName,
                    source.getValue(parameterName)
            );
        }

        return result;
    }

    private record QueryParts(
            String whereClause,
            MapSqlParameterSource parameters
    ) {
    }
}
