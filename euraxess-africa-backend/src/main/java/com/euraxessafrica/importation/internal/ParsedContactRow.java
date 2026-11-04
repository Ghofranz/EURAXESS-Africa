package com.euraxessafrica.importation.internal;

import java.util.Set;

record ParsedContactRow(
        int rowNumber,
        String emailAddress,
        String firstName,
        String lastName,
        String countryOfOrigin,
        String city,
        String phoneNumber,
        String affiliation,
        String function,
        String experience,
        String facultyDepartment,
        String researchCareerStage,
        Set<String> tags,
        String rawData
) {
}
