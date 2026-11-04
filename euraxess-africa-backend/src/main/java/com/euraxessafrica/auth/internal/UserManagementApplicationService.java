package com.euraxessafrica.auth.internal;

import com.euraxessafrica.auth.Role;
import com.euraxessafrica.auth.dto.CreateUserRequest;
import com.euraxessafrica.auth.dto.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class UserManagementApplicationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    UserManagementApplicationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new UserAlreadyExistsException("A user with this email already exists");
        }

        AppUser user = new AppUser(
                UUID.randomUUID(),
                email,
                passwordEncoder.encode(request.password()),
                request.firstName().trim(),
                request.lastName().trim(),
                request.role(),
                true
        );

        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        return userRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(UserManagementApplicationService::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse setEnabled(UUID id, boolean enabled) {
        AppUser user = getRequired(id);
        user.setEnabled(enabled);
        return toResponse(user);
    }

    @Transactional
    public void resetPassword(UUID id, String newPassword) {
        AppUser user = getRequired(id);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
    }

    @Transactional
    public UserResponse createBootstrapAdmin(
            String email,
            String password,
            String firstName,
            String lastName
    ) {
        return create(new CreateUserRequest(
                email,
                password,
                firstName,
                lastName,
                Role.ADMIN
        ));
    }

    @Transactional(readOnly = true)
    public long countUsers() {
        return userRepository.count();
    }

    private AppUser getRequired(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private static UserResponse toResponse(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
