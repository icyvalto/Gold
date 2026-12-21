package com.gold.service;

import com.gold.config.GameRules;
import com.gold.model.Role;
import com.gold.model.User;
import com.gold.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository users;

    /** Emails that always get the ADMIN role when they log in (app.admin-emails in secrets.properties). */
    private final Set<String> adminEmails;

    public UserService(UserRepository users, @Value("${app.admin-emails:}") String adminEmails) {
        this.users = users;
        this.adminEmails = Arrays.stream(adminEmails.split(","))
                .map(e -> e.trim().toLowerCase(Locale.ROOT))
                .filter(e -> !e.isEmpty())
                .collect(Collectors.toSet());
    }

    /**
     * Account creation + login, called once every time someone signs in with Google.
     * - New Google account: a User row is created as a PLAYER with the starting points.
     * - Existing account: found by its Google id, so the same person never gets a second account.
     * - Emails listed in app.admin-emails are given the ADMIN role.
     */
    @Transactional
    public User loginOrRegister(String googleId, String email, String name, String pictureUrl) {
        User u = users.findByGoogleId(googleId).orElseGet(() -> {
            User created = new User();
            created.setGoogleId(googleId);
            created.setPoints(GameRules.STARTING_POINTS);
            created.setRole(Role.PLAYER);
            return created;
        });
        // Keep the profile up to date with Google (name or picture may have changed).
        u.setEmail(email);
        u.setName(name == null || name.isBlank() ? email : name);
        u.setPictureUrl(pictureUrl);
        if (email != null && adminEmails.contains(email.toLowerCase(Locale.ROOT))) {
            u.setRole(Role.ADMIN);
        }
        return users.save(u);
    }

    /** The User row for whoever is logged in. Every /api call goes through this. */
    @Transactional
    public User current(OAuth2User google) {
        if (google == null) {
            throw new GameException("Not logged in");
        }
        String googleId = google.getAttribute("sub");
        return users.findByGoogleId(googleId)
                .orElseThrow(() -> new GameException("Your account was not found. Please log in again."));
    }
}
