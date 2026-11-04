package com.euraxessafrica.auth;

import com.euraxessafrica.auth.dto.CreateUserRequest;
import com.euraxessafrica.auth.dto.UserResponse;
import com.euraxessafrica.auth.internal.UserManagementApplicationService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserManagementService {

    private final UserManagementApplicationService delegate;

    public UserManagementService(UserManagementApplicationService delegate) {
        this.delegate = delegate;
    }

    public UserResponse create(CreateUserRequest request) {
        return delegate.create(request);
    }

    public List<UserResponse> list() {
        return delegate.list();
    }

    public UserResponse setEnabled(UUID id, boolean enabled) {
        return delegate.setEnabled(id, enabled);
    }

    public void resetPassword(UUID id, String newPassword) {
        delegate.resetPassword(id, newPassword);
    }
}
