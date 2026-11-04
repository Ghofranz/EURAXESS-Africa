package com.euraxessafrica.auth;

import com.euraxessafrica.auth.dto.CreateUserRequest;
import com.euraxessafrica.auth.dto.EnabledRequest;
import com.euraxessafrica.auth.dto.ResetPasswordRequest;
import com.euraxessafrica.auth.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth/admin/users")
public class AdminUserController {

    private final UserManagementService userManagementService;

    public AdminUserController(UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return userManagementService.create(request);
    }

    @GetMapping
    public List<UserResponse> list() {
        return userManagementService.list();
    }

    @PatchMapping("/{id}/enabled")
    public UserResponse setEnabled(
            @PathVariable UUID id,
            @Valid @RequestBody EnabledRequest request
    ) {
        return userManagementService.setEnabled(id, request.enabled());
    }

    @PatchMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(
            @PathVariable UUID id,
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        userManagementService.resetPassword(id, request.newPassword());
    }
}
