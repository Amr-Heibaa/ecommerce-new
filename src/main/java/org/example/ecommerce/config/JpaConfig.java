package org.example.ecommerce.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing
public class JpaConfig {
    // This class exists only to enable JPA auditing
    // Keeping it separate avoids conflicts with Spring Security
}