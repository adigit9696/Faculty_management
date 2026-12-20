package com.faculty.workload.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Root Spring application configuration scanning service, DAO, and config components.
 */
@Configuration
@PropertySource({ "classpath:db.properties", "classpath:app.properties" })
@ComponentScan(basePackages = {
        "com.faculty.workload.service",
        "com.faculty.workload.dao",
        "com.faculty.workload.util"
})
public class AppConfig {

    /**
     * Resolves {@code ${...}} property placeholders for {@code @Value} injection.
     *
     * @return configured placeholder configurer
     */
    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    /**
     * BCrypt password encoder used by {@link com.faculty.workload.service.AuthService}.
     *
     * @return configured {@link BCryptPasswordEncoder}
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
