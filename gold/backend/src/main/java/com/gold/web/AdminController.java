package com.gold.web;

import com.gold.dto.*;
import com.gold.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin Dashboard endpoints. Only users with the ADMIN role can call these (see SecurityConfig). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/stats")
    public AdminStats stats(@AuthenticationPrincipal OAuth2User user) {
        return adminService.stats(user);
    }

    @GetMapping("/users")
    public List<AdminUserView> users(@AuthenticationPrincipal OAuth2User user) {
        return adminService.listUsers(user);
    }

    @PutMapping("/users/{id}/role")
    public AdminUserView changeRole(@AuthenticationPrincipal OAuth2User user, @PathVariable Long id,
                                    @Valid @RequestBody RoleUpdateRequest req) {
        return adminService.changeRole(user, id, req.role());
    }

    @PutMapping("/users/{id}/points")
    public AdminUserView changePoints(@AuthenticationPrincipal OAuth2User user, @PathVariable Long id,
                                      @Valid @RequestBody PointsUpdateRequest req) {
        return adminService.changePoints(user, id, req.points());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal OAuth2User user, @PathVariable Long id) {
        adminService.deleteUser(user, id);
        return ResponseEntity.noContent().build();
    }
}
