package com.euraxessafrica.auth;

import com.euraxessafrica.auth.dto.AuthResponse;
import com.euraxessafrica.auth.dto.LoginRequest;
import com.euraxessafrica.auth.internal.AuthApplicationService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final AuthApplicationService delegate;

    public AuthService(AuthApplicationService delegate) {
        this.delegate = delegate;
    }

    public AuthResponse login(LoginRequest request) {
        return delegate.login(request);
    }

    public void changePassword(
            UUID userId,
            String currentPassword,
            String newPassword
    ) {
        delegate.changePassword(userId, currentPassword, newPassword);
    }
}
