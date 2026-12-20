package com.faculty.workload.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.core.env.Environment;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

/**
 * Database connectivity and declarative transaction configuration backed by HikariCP and MySQL 8.
 */
@Configuration
@EnableTransactionManagement
public class DataSourceConfig {

    private final Environment env;

    public DataSourceConfig(Environment env) {
        this.env = env;
    }

    /**
     * Creates and configures the HikariCP connection pool from {@code db.properties}.
     *
     * @return pooled {@link DataSource}
     */
    @Bean(destroyMethod = "close")
    public DataSource dataSource() {
        HikariConfig config = new HikariConfig();
        config.setDriverClassName(env.getRequiredProperty("db.driver"));
        config.setJdbcUrl(env.getRequiredProperty("db.url"));
        config.setUsername(env.getRequiredProperty("db.username"));
        config.setPassword(env.getProperty("db.password", ""));

        config.setPoolName(env.getProperty("hikari.poolName", "FwmsHikariPool"));
        config.setMaximumPoolSize(env.getProperty("hikari.maximumPoolSize", Integer.class, 10));
        config.setMinimumIdle(env.getProperty("hikari.minimumIdle", Integer.class, 2));
        config.setIdleTimeout(env.getProperty("hikari.idleTimeout", Long.class, 300000L));
        config.setConnectionTimeout(env.getProperty("hikari.connectionTimeout", Long.class, 20000L));
        config.setMaxLifetime(env.getProperty("hikari.maxLifetime", Long.class, 1800000L));
        config.setConnectionTestQuery("SELECT 1");
        return new HikariDataSource(config);
    }

    /**
     * Provides {@link JdbcTemplate} for DAO implementations.
     *
     * @param dataSource pooled MySQL data source
     * @return configured {@link JdbcTemplate}
     */
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    /**
     * Provides {@link NamedParameterJdbcTemplate} for complex filtered DAO queries.
     *
     * @param dataSource pooled MySQL data source
     * @return configured {@link NamedParameterJdbcTemplate}
     */
    @Bean
    public NamedParameterJdbcTemplate namedParameterJdbcTemplate(DataSource dataSource) {
        return new NamedParameterJdbcTemplate(dataSource);
    }

    /**
     * Provides JDBC transaction manager enabling {@code @Transactional} on service methods.
     *
     * @param dataSource pooled MySQL data source
     * @return configured {@link PlatformTransactionManager}
     */
    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
