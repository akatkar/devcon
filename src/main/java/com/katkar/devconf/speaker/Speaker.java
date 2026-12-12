package com.katkar.devconf.speaker;

import org.springframework.data.annotation.Id;

public record Speaker(
        @Id Long id,
        String name,
        String email,
        String jobTitle,
        String company,
        String bio,
        String githubUsername,
        String avatarUrl) {

    /** "Staff Engineer, Northwind", or just the part we have. */
    public String headline() {
        if (company == null || company.isBlank()) {
            return jobTitle == null ? "" : jobTitle;
        }
        return jobTitle == null ? company : jobTitle + ", " + company;
    }

    /** First letters of the first and last name: "Jonas de Vries" is "JV". */
    public String initials() {
        String[] parts = name.strip().split("\\s+");
        String first = parts[0].substring(0, 1);
        return parts.length == 1 ? first : first + parts[parts.length - 1].charAt(0);
    }
}
