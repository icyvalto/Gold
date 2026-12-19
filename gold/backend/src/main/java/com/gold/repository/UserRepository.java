package com.gold.repository;

import com.gold.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByGoogleId(String googleId);

    /** Leaderboard: top 20 players by points. Spring writes the SQL from the method name. */
    List<User> findTop20ByOrderByPointsDesc();
}
