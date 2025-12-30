package com.recruit.user.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.recruit.user.dto.UserDTO;
import com.recruit.user.entity.User;
import com.recruit.user.mapper.UserMapper;
import com.recruit.user.repository.UserRepository;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository repo;
    private final UserMapper mapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repo, UserMapper mapper, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserDTO create(UserDTO dto) {
        if (repo.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (repo.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        User entity = mapper.toEntity(dto);
        entity.setId(UUID.randomUUID());
        entity.setUsername(dto.getUsername());
        entity.setEmail(dto.getEmail());
        entity.setPassword(passwordEncoder.encode(dto.getPassword()));
        entity.setActive(true);
        entity.setCreatedAt(OffsetDateTime.now());
        if (entity.getRole() == null) {
            entity.setRole(User.Role.JOB_SEEKER);
        }
        User saved = repo.save(entity);
        return mapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public UserDTO getById(UUID id) {
        return repo.findById(id).map(mapper::toDto).orElse(null);
    }

    @Transactional(readOnly = true)
    public UserDTO getByUsername(String username) {
        return repo.findByUsername(username).map(mapper::toDto).orElse(null);
    }

    @Transactional(readOnly = true)
    public UserDTO getByEmail(String email) {
        return repo.findByEmail(email).map(mapper::toDto).orElse(null);
    }

    @Transactional
    public UserDTO update(UUID id, UserDTO dto) {
        User entity = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (dto.getEmail() != null && !dto.getEmail().equals(entity.getEmail())) {
            if (repo.existsByEmail(dto.getEmail())) {
                throw new IllegalArgumentException("Email already exists");
            }
            entity.setEmail(dto.getEmail());
        }
        if (dto.getUsername() != null) {
            entity.setUsername(dto.getUsername());
        }
        if (dto.getRole() != null) {
            entity.setRole(dto.getRole());
        }
        if (dto.getActive() != null) {
            entity.setActive(dto.getActive());
        }
        User saved = repo.save(entity);
        return mapper.toDto(saved);
    }
}

