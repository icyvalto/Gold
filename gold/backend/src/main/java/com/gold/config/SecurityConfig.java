package com.gold.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

/**
 * External system #1: Google OAuth.
 * Spring Security does the whole Google login flow for us:
 *   1. React sends the browser to  http://localhost:8080/oauth2/authorization/google
 *   2. Google asks the player to sign in, then sends them back to /login/oauth2/code/google
 *   3. Spring creates a session (JSESSIONID cookie) and redirects to the React app
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   @Value("${app.frontend-url}") String frontendUrl) throws Exception {
        http
                // Kept off to keep the class project simple. A production app should enable CSRF protection.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/leaderboard").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                // For /api calls, answer 401 instead of redirecting to Google, so React can show the login page.
                .exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        request -> request.getRequestURI().startsWith("/api/")))
                .oauth2Login(oauth -> oauth.defaultSuccessUrl(frontendUrl, true))
                .logout(logout -> logout
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler((req, res, auth) -> res.setStatus(200)));
        return http.build();
    }
}
