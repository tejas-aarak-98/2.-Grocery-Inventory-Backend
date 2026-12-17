package com.grocery.inventory.controller;

import com.grocery.inventory.dto.RoleUpdateRequest;
import com.grocery.inventory.dto.UserResponse;
import com.grocery.inventory.model.User;
import com.grocery.inventory.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Every endpoint here is ADMIN only (enforced in SecurityConfig). */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> list() {
        return userService.list();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal User actor) {
        userService.delete(id, actor);
        return ResponseEntity.noContent().build();
    }

    /** Extra endpoint: promote a MEMBER to ADMIN (or demote). Body: { "role": "ADMIN" } */
    @PutMapping("/{id}/role")
    public UserResponse updateRole(@PathVariable Long id,
                                   @Valid @RequestBody RoleUpdateRequest request,
                                   @AuthenticationPrincipal User actor) {
        return userService.updateRole(id, request.role(), actor);
    }
}
