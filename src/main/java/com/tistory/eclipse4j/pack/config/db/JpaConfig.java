package com.tistory.eclipse4j.pack.config.db;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

@Configuration
public class JpaConfig {

    @Primary
    @Bean(name = "recommendDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.hikari.recommend-db")
    public DataSource recommendDataSource() {
        return new HikariDataSource();
    }

    @Bean(name = "vectorDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.hikari.vector-db")
    public DataSource vectorDataSource() {
        return new HikariDataSource();
    }
}
