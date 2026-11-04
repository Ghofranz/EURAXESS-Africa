package com.euraxessafrica.export.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.export")
record ExportProperties(
        Integer maxRows
) {
    ExportProperties {
        if (maxRows == null) {
            maxRows = 50000;
        }
    }
}
