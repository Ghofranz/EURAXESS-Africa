package com.euraxessafrica.search.dto;

import java.util.List;

public record SearchOptionsResponse(
        List<String> countries,
        List<String> cities,
        List<String> affiliations,
        List<String> functions,
        List<String> experiences,
        List<String> facultyDepartments,
        List<String> researchCareerStages,
        List<TagOption> tags
) {
}
