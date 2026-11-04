package com.euraxessafrica.export.internal;

record ExportContactRow(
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
        String tags
) {
}
