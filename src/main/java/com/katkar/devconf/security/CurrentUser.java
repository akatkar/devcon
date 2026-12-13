package com.katkar.devconf.security;

import org.jspecify.annotations.Nullable;

/**
 * Who's logged in, as the nav shows them on every page. Speakers (and Dan, the organizer)
 * appear with their speaker photo and GitHub username. Everyone else gets their initials.
 */
public record CurrentUser(String name, @Nullable String avatarUrl, String initials, boolean speaker) {

}
