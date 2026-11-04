package com.euraxessafrica.auth.internal;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
class BootstrapAdminInitializer implements ApplicationRunner {

    private final BootstrapAdminProperties properties;
    private final UserManagementApplicationService userManagementService;

    BootstrapAdminInitializer(
            BootstrapAdminProperties properties,
            UserManagementApplicationService userManagementService
    ) {
        this.properties = properties;
        this.userManagementService = userManagementService;
    }

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("BOOTSTRAP ADMIN CONFIG:");
        System.out.println("email present = " + !isBlank(properties.email()));
        System.out.println("password present = " + !isBlank(properties.password()));
        System.out.println("firstName present = " + !isBlank(properties.firstName()));
        System.out.println("lastName present = " + !isBlank(properties.lastName()));
        if (!properties.enabled() || userManagementService.countUsers() > 0) {
            return;
        }
        System.out.println("BOOTSTRAP ADMIN CONFIG:");
        System.out.println("email present = " + !isBlank(properties.email()));
        System.out.println("password present = " + !isBlank(properties.password()));
        System.out.println("firstName present = " + !isBlank(properties.firstName()));
        System.out.println("lastName present = " + !isBlank(properties.lastName()));
        if (isBlank(properties.email())
                || isBlank(properties.password())
                || isBlank(properties.firstName())
                || isBlank(properties.lastName())) {
            throw new IllegalStateException(
                    "Bootstrap admin is enabled but email/password/first-name/last-name are incomplete"
            );
        }

        userManagementService.createBootstrapAdmin(
                properties.email(),
                properties.password(),
                properties.firstName(),
                properties.lastName()
        );
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
