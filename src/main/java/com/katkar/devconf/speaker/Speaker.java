package com.katkar.devconf.speaker;

import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;

import java.util.Objects;

public record Speaker(
        @Id @Nullable Long id,
        String name,
        String email,
        @Nullable String jobTitle,
        @Nullable String company,
        @Nullable String bio,
        @Nullable String githubUsername,
        @Nullable String avatarUrl) {

    /** The id of a saved row. It's only null before the first save. */
    public Long requireId() {
        return Objects.requireNonNull(id, "Speaker isn't saved yet, so it has no id");
    }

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
