package com.gold.service;

import com.gold.dto.HistoryEntry;
import com.gold.dto.LeaderboardEntry;
import com.gold.dto.MeResponse;
import com.gold.model.User;
import com.gold.repository.GameLogRepository;
import com.gold.repository.UserRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Profile, history and leaderboard: the read-only pages. */
@Service
public class PlayerService {

    private final UserService userService;
    private final InventoryService inventoryService;
    private final DiceService diceService;
    private final UserRepository users;
    private final GameLogRepository logs;

    public PlayerService(UserService userService, InventoryService inventoryService, DiceService diceService,
                         UserRepository users, GameLogRepository logs) {
        this.userService = userService;
        this.inventoryService = inventoryService;
        this.diceService = diceService;
        this.users = users;
        this.logs = logs;
    }

    @Transactional
    public MeResponse me(OAuth2User principal) {
        User u = userService.current(principal);
        return new MeResponse(u.getId(), u.getName(), u.getEmail(), u.getPictureUrl(), u.getRole(), u.getPoints(),
                inventoryService.counts(u), diceService.status(u));
    }

    @Transactional
    public List<HistoryEntry> history(OAuth2User principal) {
        User u = userService.current(principal);
        return logs.findTop10ByUserOrderByCreatedAtDesc(u).stream()
                .map(l -> new HistoryEntry(l.getGame(), l.getRarity(), l.getPointsWon(), l.getDetail(), l.getCreatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntry> leaderboard() {
        List<LeaderboardEntry> result = new ArrayList<>();
        int rank = 1;
        for (User u : users.findTop20ByOrderByPointsDesc()) {
            result.add(new LeaderboardEntry(rank++, u.getId(), u.getName(), u.getPictureUrl(), u.getPoints()));
        }
        return result;
    }
}
