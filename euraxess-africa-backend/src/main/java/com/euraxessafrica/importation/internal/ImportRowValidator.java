package com.euraxessafrica.importation.internal;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
class ImportRowValidator {

    private static final Pattern BASIC_EMAIL = Pattern.compile(
            "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
    );

    ValidationError validate(ParsedContactRow row) {
        if (row.emailAddress() == null || row.emailAddress().isBlank()) {
            return new ValidationError(
                    "Email Address",
                    "Email Address is required for import"
            );
        }

        if (row.emailAddress().length() > 320
                || !BASIC_EMAIL.matcher(row.emailAddress()).matches()) {
            return new ValidationError(
                    "Email Address",
                    "Invalid email address"
            );
        }

        if (tooLong(row.firstName(), 100)) return tooLongError("First Name", 100);
        if (tooLong(row.lastName(), 100)) return tooLongError("Last Name", 100);
        if (tooLong(row.countryOfOrigin(), 120)) return tooLongError("Country of origin", 120);
        if (tooLong(row.city(), 150)) return tooLongError("City / location where you live", 150);
        if (tooLong(row.phoneNumber(), 50)) return tooLongError("Phone Number", 50);
        if (tooLong(row.affiliation(), 255)) return tooLongError("Affiliation", 255);
        if (tooLong(row.function(), 150)) return tooLongError("Function", 150);
        if (tooLong(row.experience(), 255)) return tooLongError("Experience", 255);
        if (tooLong(row.facultyDepartment(), 255)) return tooLongError("Faculty / Department", 255);
        if (tooLong(row.researchCareerStage(), 150)) return tooLongError("Research career stage", 150);

        boolean invalidTag = row.tags().stream().anyMatch(tag -> tag.length() > 100);
        if (invalidTag) {
            return new ValidationError("Tags", "Each tag must contain at most 100 characters");
        }

        return null;
    }

    private boolean tooLong(String value, int max) {
        return value != null && value.length() > max;
    }

    private ValidationError tooLongError(String field, int max) {
        return new ValidationError(
                field,
                field + " must contain at most " + max + " characters"
        );
    }

    record ValidationError(String fieldName, String message) {
    }
}
