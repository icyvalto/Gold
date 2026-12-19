package com.gold.config;

import com.gold.model.User;
import com.gold.service.UserService;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * Runs right after Google says "this person signed in".
 * 1. Checks that Google sent the fields Gold needs (id and a verified email).
 * 2. Creates or loads the user in MySQL (UserService.loginOrRegister).
 * 3. Gives the login session the user's role (ROLE_PLAYER or ROLE_ADMIN),
 *    which SecurityConfig uses to protect the admin endpoints.
 */
@Component
public class GoldOidcUserService extends OidcUserService {

    private final UserService userService;

    public GoldOidcUserService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {
        OidcUser google = super.loadUser(request);

        String googleId = google.getSubject();
        String email = google.getEmail();
        Boolean emailVerified = google.getEmailVerified();

        // Validate the required registration fields.
        if (googleId == null || googleId.isBlank() || email == null || email.isBlank()) {
            throw fail("missing_profile", "Google did not send an account id or email.");
        }
        if (!Boolean.TRUE.equals(emailVerified)) {
            throw fail("email_not_verified", "This Google account's email is not verified.");
        }

        User user;
        try {
            user = userService.loginOrRegister(googleId, email, google.getFullName(), google.getPicture());
        } catch (RuntimeException e) {
            throw fail("server_error", "Could not save the account: " + e.getMessage());
        }

        Set<GrantedAuthority> authorities = new HashSet<>(google.getAuthorities());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        return new DefaultOidcUser(authorities, google.getIdToken(), google.getUserInfo(), "sub");
    }

    private static OAuth2AuthenticationException fail(String code, String description) {
        return new OAuth2AuthenticationException(new OAuth2Error(code, description, null), description);
    }
}
