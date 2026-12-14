package com.katkar.devconf.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Secure by default: every request needs a login, except what's opened up here.
 * <p>
 * Three kinds of users:
 * <ul>
 * <li>{@code SPEAKER}: submits talks to the call for papers</li>
 * <li>{@code ATTENDEE}: needs an account to get a ticket</li>
 * <li>{@code ORGANIZER}: runs the conference</li>
 * </ul>
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http.authorizeHttpRequests(requests -> requests
                        // The public site: anyone can read it
                        .requestMatchers("/css/**", "/js/**","/images/**", "/favicon.svg", "/error", "/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/", "/schedule", "/speakers", "/speakers/*", "/talks/*").permitAll()
                        // The schedule API, for the mobile app
                        .requestMatchers(HttpMethod.GET, "/api/schedule", "/api/*/schedule", "/api/versions").permitAll()
                        // Ask VegaCon, the chat on every page. Anyone can ask, with a CSRF token.
                        .requestMatchers(HttpMethod.POST, "/ask").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/ask").permitAll()
                        // Stands in for api.github.com, which anyone can call
                        .requestMatchers(HttpMethod.GET, "/fake-github/**").permitAll()
                        // Everything else needs the right role
                        .requestMatchers("/cfp", "/cfp/**", "/my/**").hasRole("SPEAKER")
                        .requestMatchers("/organizer/**").hasRole("ORGANIZER")
                        .requestMatchers("/tickets/**").hasRole("ATTENDEE")
                        .anyRequest().authenticated())
                // Our own login page, in the VegaCon theme, instead of Spring's default one
                .formLogin(form -> form.loginPage("/login").successHandler(new OrganizerLandsOnDashboard()).permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/"));
        return http.build();
    }

    /**
     * An organizer can do everything a speaker and an attendee can. With this bean in
     * place, {@code hasRole("ATTENDEE")} also lets an ORGANIZER through.
     */
    @Bean
    RoleHierarchy roleHierarchy() {
        return RoleHierarchyImpl.withDefaultRolePrefix().role("ORGANIZER").implies("SPEAKER", "ATTENDEE").build();
    }

    /**
     * Demo users, one per role, kept in memory. It's a demo, so there are no real accounts.
     */
    @Bean
    UserDetailsService users() {
        PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        return new InMemoryUserDetailsManager(
                User.withUsername("dvega").password(encoder.encode("dvega")).roles("ORGANIZER").build(),
                // A speaker logs in with their GitHub username, which links them to their speaker profile
                User.withUsername("lenak").password(encoder.encode("lenak")).roles("SPEAKER").build(),
                User.withUsername("jordan").password(encoder.encode("jordan")).roles("ATTENDEE").build());
    }
}
