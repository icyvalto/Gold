package com.gold.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

/**
 * Login, logout and who may call what.
 *
 * Login (external system #1: Google OAuth):
 *   1. React sends the browser to  http://localhost:8080/oauth2/authorization/google
 *   2. Google asks the user to sign in, then sends them back to /login/oauth2/code/google
 *   3. GoldOidcUserService creates/loads the user in MySQL and attaches their role
 *   4. Success: admins go to the Admin Dashboard (/admin), players to the Home page (/)
 *      Failure: back to the login page with ?loginError=CODE, which React turns into a message
 *
 * Access rules:
 *   /api/leaderboard  anyone
 *   /api/admin/**     ADMIN only (403 for players)
 *   /api/**           any logged-in user (401 when logged out)
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   GoldOidcUserService oidcUserService,
                                                   @Value("${app.frontend-url}") String frontendUrl) throws Exception {
        String home = frontendUrl.endsWith("/") ? frontendUrl : frontendUrl + "/";

        http
                // Kept off to keep the class project simple. A production app should enable CSRF protection.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/leaderboard").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .exceptionHandling(e -> e
                        // Logged out + /api call: answer 401 instead of redirecting to Google, so React shows the login page.
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                request -> request.getRequestURI().startsWith("/api/"))
                        // Logged in but wrong role (a player calling /api/admin/...): 403 with a readable message.
                        .accessDeniedHandler((req, res, ex) -> {
                            res.setStatus(HttpStatus.FORBIDDEN.value());
                            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            res.getWriter().write("{\"error\":\"You don't have permission to do that. Admins only.\"}");
                        }))
                .oauth2Login(oauth -> oauth
                        .userInfoEndpoint(u -> u.oidcUserService(oidcUserService))
                        // Send each role to its own dashboard.
                        .successHandler((req, res, auth) -> {
                            boolean admin = auth.getAuthorities().stream()
                                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
                            res.sendRedirect(home + (admin ? "admin" : ""));
                        })
                        // Login failed: go back to the login page with a short error code.
                        .failureHandler((req, res, ex) -> res.sendRedirect(home + "?loginError=" + errorCode(ex))))
                .logout(logout -> logout
                        .logoutUrl("/api/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((req, res, auth) -> res.setStatus(200)));
        return http.build();
    }

    /** Turns Spring/Google error codes into the few codes the React login page understands. */
    private static String errorCode(AuthenticationException ex) {
        if (ex instanceof OAuth2AuthenticationException oauth) {
            String code = oauth.getError().getErrorCode();
            return switch (code) {
                case "access_denied" -> "cancelled";                    // user pressed Cancel on Google
                case "email_not_verified", "missing_profile" -> code;   // our own checks in GoldOidcUserService
                case "invalid_client", "invalid_grant", "unauthorized_client" -> "config";
                case "server_error" -> "server";
                default -> "failed";
            };
        }
        return "failed";
    }
}
