package com.euraxessafrica.contact.internal;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "contact")
class Contact {
    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "email_address", length = 320)
    private String emailAddress;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "country_of_origin", length = 120)
    private String countryOfOrigin;

    @Column(length = 150)
    private String city;

    @Column(name = "phone_number", length = 50)
    private String phoneNumber;

    @Column(length = 255)
    private String affiliation;

    @Column(name = "job_function", length = 150)
    private String function;

    @Column(length = 255)
    private String experience;

    @Column(name = "faculty_department", length = 255)
    private String facultyDepartment;

    @Column(name = "research_career_stage", length = 150)
    private String researchCareerStage;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "contact_tag",
        joinColumns = @JoinColumn(name = "contact_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new LinkedHashSet<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Contact() {}

    Contact(String emailAddress, String firstName, String lastName,
            String countryOfOrigin, String city, String phoneNumber,
            String affiliation, String function, String experience,
            String facultyDepartment, String researchCareerStage) {
        this.id = UUID.randomUUID();
        update(emailAddress, firstName, lastName, countryOfOrigin, city,
               phoneNumber, affiliation, function, experience,
               facultyDepartment, researchCareerStage);
    }

    void update(String emailAddress, String firstName, String lastName,
                String countryOfOrigin, String city, String phoneNumber,
                String affiliation, String function, String experience,
                String facultyDepartment, String researchCareerStage) {
        this.emailAddress = clean(emailAddress);
        this.firstName = clean(firstName);
        this.lastName = clean(lastName);
        this.countryOfOrigin = clean(countryOfOrigin);
        this.city = clean(city);
        this.phoneNumber = clean(phoneNumber);
        this.affiliation = clean(affiliation);
        this.function = clean(function);
        this.experience = clean(experience);
        this.facultyDepartment = clean(facultyDepartment);
        this.researchCareerStage = clean(researchCareerStage);
    }

    void replaceTags(Set<Tag> newTags) {
        tags.clear();
        tags.addAll(newTags);
    }

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    private static String clean(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    UUID getId() { return id; }
    String getEmailAddress() { return emailAddress; }
    String getFirstName() { return firstName; }
    String getLastName() { return lastName; }
    String getCountryOfOrigin() { return countryOfOrigin; }
    String getCity() { return city; }
    String getPhoneNumber() { return phoneNumber; }
    String getAffiliation() { return affiliation; }
    String getFunction() { return function; }
    String getExperience() { return experience; }
    String getFacultyDepartment() { return facultyDepartment; }
    String getResearchCareerStage() { return researchCareerStage; }
    Set<Tag> getTags() { return tags; }
    Instant getCreatedAt() { return createdAt; }
    Instant getUpdatedAt() { return updatedAt; }
}
