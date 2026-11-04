package com.euraxessafrica.auth.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.bootstrap-admin")
record BootstrapAdminProperties(
        boolean enabled,
        String email,
        String password,
        String firstName,
        String lastName
) {
}
