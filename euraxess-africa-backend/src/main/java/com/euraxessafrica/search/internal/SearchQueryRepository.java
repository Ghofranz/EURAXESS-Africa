package com.euraxessafrica.search.internal;

import com.euraxessafrica.search.SortDirection;
import com.euraxessafrica.search.TagMatchMode;
import com.euraxessafrica.search.dto.*;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Repository
class SearchQueryRepository {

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

    SearchQueryRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    SearchPageResponse<ContactSearchResult> search(ContactSearchRequest request) {
        QueryParts parts = buildWhere(request);

        Long total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM contact c " + parts.whereClause(),
                parts.parameters(),
                Long.class
        );
        long totalElements = total == null ? 0L : total;

        int page = request.resolvedPage();
        int size = request.resolvedSize();

        if (totalElements == 0 || (long) page * size >= totalElements) {
            return SearchPageResponse.of(List.of(), page, size, totalElements);
        }

        String sortColumn = SORT_COLUMNS.get(request.resolvedSortBy());
        if (sortColumn == null) {
            throw new InvalidSearchSortException(request.resolvedSortBy());
        }

        String direction = request.resolvedSortDirection() == SortDirection.DESC
                ? "DESC"
                : "ASC";

        MapSqlParameterSource params = copy(parts.parameters())
                .addValue("limit", size)
                .addValue("offset", page * size);

        String sql = """
                SELECT
                    c.id,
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
                    c.created_at,
                    c.updated_at
                FROM contact c
                """ + parts.whereClause()
                + " ORDER BY " + sortColumn + " " + direction
                + " NULLS LAST, c.id ASC LIMIT :limit OFFSET :offset";

        List<ContactSearchResult> baseRows = jdbc.query(
                sql,
                params,
                (rs, rowNum) -> mapContact(rs, Set.of())
        );

        Map<UUID, Set<String>> tagsByContact = loadTags(
                baseRows.stream().map(ContactSearchResult::id).toList()
        );

        List<ContactSearchResult> content = baseRows.stream()
                .map(row -> withTags(
                        row,
                        tagsByContact.getOrDefault(row.id(), Set.of())
                ))
                .toList();

        return SearchPageResponse.of(content, page, size, totalElements);
    }

    SearchOptionsResponse options() {
        return new SearchOptionsResponse(
                distinctValues("country_of_origin"),
                distinctValues("city"),
                distinctValues("affiliation"),
                distinctValues("job_function"),
                distinctValues("experience"),
                distinctValues("faculty_department"),
                distinctValues("research_career_stage"),
                jdbc.query(
                        "SELECT id, name FROM tag ORDER BY LOWER(name), name",
                        (rs, rowNum) -> new TagOption(
                                rs.getObject("id", UUID.class),
                                rs.getString("name")
                        )
                )
        );
    }

    private QueryParts buildWhere(ContactSearchRequest request) {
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

    private Map<UUID, Set<String>> loadTags(List<UUID> contactIds) {
        if (contactIds.isEmpty()) {
            return Map.of();
        }

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("ids", contactIds);

        List<ContactTagRow> rows = jdbc.query(
                """
                SELECT
                    ct.contact_id,
                    t.name
                FROM contact_tag ct
                JOIN tag t ON t.id = ct.tag_id
                WHERE ct.contact_id IN (:ids)
                ORDER BY ct.contact_id, LOWER(t.name), t.name
                """,
                params,
                (rs, rowNum) -> new ContactTagRow(
                        rs.getObject("contact_id", UUID.class),
                        rs.getString("name")
                )
        );

        return rows.stream().collect(
                Collectors.groupingBy(
                        ContactTagRow::contactId,
                        LinkedHashMap::new,
                        Collectors.mapping(
                                ContactTagRow::tagName,
                                Collectors.toCollection(LinkedHashSet::new)
                        )
                )
        );
    }

    private List<String> distinctValues(String column) {
        String allowedColumn = switch (column) {
            case "country_of_origin" -> "country_of_origin";
            case "city" -> "city";
            case "affiliation" -> "affiliation";
            case "job_function" -> "job_function";
            case "experience" -> "experience";
            case "faculty_department" -> "faculty_department";
            case "research_career_stage" -> "research_career_stage";
            default -> throw new IllegalArgumentException("Unsupported option column");
        };

        String sql = """
                SELECT DISTINCT %s AS value
                FROM contact
                WHERE %s IS NOT NULL
                  AND BTRIM(%s) <> ''
                ORDER BY value
                """.formatted(allowedColumn, allowedColumn, allowedColumn);

        return jdbc.query(
                sql,
                (rs, rowNum) -> rs.getString("value")
        );
    }

    private static ContactSearchResult mapContact(
            ResultSet rs,
            Set<String> tags
    ) throws SQLException {
        return new ContactSearchResult(
                rs.getObject("id", UUID.class),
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
                tags,
                rs.getObject("created_at", java.time.OffsetDateTime.class).toInstant(),
                rs.getObject("updated_at", java.time.OffsetDateTime.class).toInstant()
        );
    }

    private static ContactSearchResult withTags(
            ContactSearchResult row,
            Set<String> tags
    ) {
        return new ContactSearchResult(
                row.id(),
                row.emailAddress(),
                row.firstName(),
                row.lastName(),
                row.countryOfOrigin(),
                row.city(),
                row.phoneNumber(),
                row.affiliation(),
                row.function(),
                row.experience(),
                row.facultyDepartment(),
                row.researchCareerStage(),
                Collections.unmodifiableSet(new LinkedHashSet<>(tags)),
                row.createdAt(),
                row.updatedAt()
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

    private static MapSqlParameterSource copy(MapSqlParameterSource source) {
        MapSqlParameterSource result = new MapSqlParameterSource();
        for (String parameterName : source.getParameterNames()) {
            result.addValue(parameterName, source.getValue(parameterName));
        }
        return result;
    }

    private record QueryParts(
            String whereClause,
            MapSqlParameterSource parameters
    ) {
    }

    private record ContactTagRow(
            UUID contactId,
            String tagName
    ) {
    }
}
