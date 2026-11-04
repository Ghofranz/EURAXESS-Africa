package com.euraxessafrica.importation.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

@ConfigurationProperties(prefix = "app.importation")
record ImportationProperties(
        DataSize maxFileSize,
        Integer maxRows
) {
    ImportationProperties {
        if (maxFileSize == null) {
            maxFileSize = DataSize.ofMegabytes(10);
        }
        if (maxRows == null) {
            maxRows = 20000;
        }
    }
}
