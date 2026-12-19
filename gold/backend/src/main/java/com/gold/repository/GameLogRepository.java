package com.gold.repository;

import com.gold.model.GameLog;
import com.gold.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameLogRepository extends JpaRepository<GameLog, Long> {
    List<GameLog> findTop10ByUserOrderByCreatedAtDesc(User user);

    long countByUser(User user);

    void deleteByUser(User user);
}
