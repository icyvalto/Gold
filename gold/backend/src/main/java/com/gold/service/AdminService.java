package com.gold.service;

import com.gold.dto.AdminStats;
import com.gold.dto.AdminUserView;
import com.gold.model.Role;
import com.gold.model.User;
import com.gold.repository.GameLogRepository;
import com.gold.repository.InventoryItemRepository;
import com.gold.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Everything the Admin Dashboard can do: view, edit and delete users.
 * SecurityConfig already blocks non-admins from /api/admin/**. As a second check, every method
 * also looks up the caller's role in the database, so a demoted admin loses access straight away.
 */
@Service
public class AdminService {

    private final UserService userService;
    private final UserRepository users;
    private final GameLogRepository logs;
    private final InventoryItemRepository inventory;

    public AdminService(UserService userService, UserRepository users,
                        GameLogRepository logs, InventoryItemRepository inventory) {
        this.userService = userService;
        this.users = users;
        this.logs = logs;
        this.inventory = inventory;
    }

    @Transactional(readOnly = true)
    public AdminStats stats(OAuth2User principal) {
        requireAdmin(principal);
        long totalPoints = users.findAll().stream().mapToLong(User::getPoints).sum();
        return new AdminStats(users.count(), users.countByRole(Role.PLAYER), users.countByRole(Role.ADMIN),
                logs.count(), totalPoints);
    }

    @Transactional(readOnly = true)
    public List<AdminUserView> listUsers(OAuth2User principal) {
        requireAdmin(principal);
        return users.findAllByOrderByCreatedAtDesc().stream().map(this::view).toList();
    }

    @Transactional
    public AdminUserView changeRole(OAuth2User principal, Long userId, Role role) {
        User me = requireAdmin(principal);
        User target = find(userId);
        if (target.getId().equals(me.getId()) && role != Role.ADMIN) {
            throw new GameException("You can't remove your own admin role.");
        }
        target.setRole(role);
        return view(target);
    }

    @Transactional
    public AdminUserView changePoints(OAuth2User principal, Long userId, long points) {
        requireAdmin(principal);
        User target = find(userId);
        target.setPoints(points);
        return view(target);
    }

    @Transactional
    public void deleteUser(OAuth2User principal, Long userId) {
        User me = requireAdmin(principal);
        User target = find(userId);
        if (target.getId().equals(me.getId())) {
            throw new GameException("You can't delete your own account.");
        }
        // Delete the rows that point to this user first, then the user.
        logs.deleteByUser(target);
        inventory.deleteByUser(target);
        users.delete(target);
    }

    private User requireAdmin(OAuth2User principal) {
        User me = userService.current(principal);
        if (!me.isAdmin()) {
            throw new AccessDeniedException("Admins only");
        }
        return me;
    }

    private User find(Long id) {
        return users.findById(id).orElseThrow(() -> new GameException("User #" + id + " was not found."));
    }

    private AdminUserView view(User u) {
        return new AdminUserView(u.getId(), u.getName(), u.getEmail(), u.getPictureUrl(), u.getRole(),
                u.getPoints(), logs.countByUser(u), u.getCreatedAt());
    }
}
