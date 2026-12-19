package com.gold.service;

import com.gold.config.GameRules;
import com.gold.model.User;
import com.gold.repository.UserRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    /**
     * Turns the logged-in Google account into our own User row.
     * The first time someone logs in, their account is created with the starting points.
     */
    @Transactional
    public User current(OAuth2User google) {
        if (google == null) {
            throw new GameException("Not logged in");
        }
        String googleId = google.getAttribute("sub");
        return users.findByGoogleId(googleId).orElseGet(() -> {
            User u = new User();
            u.setGoogleId(googleId);
            u.setEmail(google.getAttribute("email"));
            u.setName(google.getAttribute("name"));
            u.setPictureUrl(google.getAttribute("picture"));
            u.setPoints(GameRules.STARTING_POINTS);
            return users.save(u);
        });
    }
}
