package com.katkar.devconf.security;

/**
 * Who's logged in, as the nav shows them on every page. Speakers (and Dan, the organizer)
 * appear with their speaker photo and GitHub username. Everyone else gets their initials.
 */
public record CurrentUser(String name, String avatarUrl, String initials, boolean speaker) {

}
