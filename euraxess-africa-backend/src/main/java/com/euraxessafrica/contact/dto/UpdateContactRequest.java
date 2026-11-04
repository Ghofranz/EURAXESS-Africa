package com.euraxessafrica.contact.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record UpdateContactRequest(
    @Email @Size(max = 320) String emailAddress,
    @Size(max = 100) String firstName,
    @Size(max = 100) String lastName,
    @Size(max = 120) String countryOfOrigin,
    @Size(max = 150) String city,
    @Size(max = 50) String phoneNumber,
    @Size(max = 255) String affiliation,
    @Size(max = 150) String function,
    @Size(max = 255) String experience,
    @Size(max = 255) String facultyDepartment,
    @Size(max = 150) String researchCareerStage,
    Set<@Size(max = 100) String> tags
) {}
