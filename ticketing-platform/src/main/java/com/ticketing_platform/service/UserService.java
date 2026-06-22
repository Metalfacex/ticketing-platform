package com.ticketing_platform.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.ticketing_platform.dto.UserResponseDTO;
import com.ticketing_platform.entity.User;
import com.ticketing_platform.enums.UserRole;
import com.ticketing_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import at.favre.lib.crypto.bcrypt.BCrypt;


import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;

    private UserResponseDTO toDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }

    public List<UserResponseDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public UserResponseDTO getById(Long id) {
        return toDTO(repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id)));
    }

    public UserResponseDTO register(User user) {
        if (repository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered: " + user.getEmail());
        }
        user.setRole(UserRole.USER);
        String hashedPassword = BCrypt.withDefaults()
                .hashToString(12, user.getPassword().toCharArray());
        user.setPassword(hashedPassword);
        return toDTO(repository.save(user));
    }

    public UserResponseDTO update(Long id, User updated) {
        User existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        return toDTO(repository.save(existing));
    }

    public void changePassword(Long id, String currentPassword, String newPassword) {
        User user = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify current password
        BCrypt.Result result = BCrypt.verifyer()
                .verify(currentPassword.toCharArray(), user.getPassword());

        if (!result.verified) {
            throw new RuntimeException("Current password is incorrect");
        }

        // Hash and save new password
        String hashed = BCrypt.withDefaults()
                .hashToString(12, newPassword.toCharArray());
        user.setPassword(hashed);
        repository.save(user);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}