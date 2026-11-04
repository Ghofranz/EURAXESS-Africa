package com.euraxessafrica.importation.internal;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ImportationProperties.class)
class ImportationConfig {
}
