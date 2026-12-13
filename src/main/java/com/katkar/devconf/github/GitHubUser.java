package com.katkar.devconf.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.jspecify.annotations.Nullable;

/** The fields VegaCon reads from a GitHub user. GitHub sends many more, and we ignore them. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GitHubUser(String login, @Nullable String name, @Nullable String company, @Nullable String bio,
                         @JsonProperty("avatar_url") @Nullable String avatarUrl) {

}
