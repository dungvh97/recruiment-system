package com.recruit.user.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.recruit.user.dto.AuthResponse;
import com.recruit.user.dto.LoginRequest;
import com.recruit.user.dto.UserDTO;
import com.recruit.user.service.AuthService;
import com.recruit.user.service.UserService;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final AuthService authService;

    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(@Valid @RequestBody UserDTO dto) {
        UserDTO created = userService.create(dto);
        // Don't return password
        created.setPassword(null);
        return ResponseEntity.ok(created);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getById(@PathVariable UUID id) {
        UserDTO dto = userService.getById(id);
        if (dto == null) return ResponseEntity.notFound().build();
        dto.setPassword(null); // Don't return password
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> update(@PathVariable UUID id, @Valid @RequestBody UserDTO dto) {
        UserDTO updated = userService.update(id, dto);
        updated.setPassword(null); // Don't return password
        return ResponseEntity.ok(updated);
    }
}

