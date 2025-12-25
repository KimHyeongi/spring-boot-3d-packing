package com.tistory.eclipse4j.pack.config.db;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;


@Configuration
@EnableTransactionManagement
@EntityScan(
        basePackages = {"com.tistory.eclipse4j.pack.core.recommend.persist"}
)
@EnableJpaRepositories(
        basePackages = {"com.tistory.eclipse4j.pack.core.recommend.persist"},
        entityManagerFactoryRef = "recommendEntityManagerFactory",
        transactionManagerRef = "recommendTransactionManager"
)
public class PgsqlRecommendConfig {

    @Value("${spring.jpa.hibernate.ddl-auto}")
    private String ddlAuto;

    @Primary
    @Bean(name = "recommendQueryFactory")
    public JPAQueryFactory recommendQueryFactory(
        @Qualifier("recommendEntityManagerFactory") EntityManagerFactory recommendEntityManagerFactory
    ) {
        return new JPAQueryFactory(recommendEntityManagerFactory.createEntityManager());
    }


    @Primary
    @Bean(name = "recommendEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean recommendEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("recommendDataSource") DataSource recommendDataSource
    ) {
        Map<String, String> recommendProperties = new HashMap<String, String>();
        recommendProperties.put("hibernate.hbm2ddl.auto", ddlAuto);
        recommendProperties.put("hibernate.physical_naming_strategy","org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy");
        return builder
                .dataSource(recommendDataSource)
                .packages("com.tistory.eclipse4j.pack.core.recommend.persist")
                .persistenceUnit("recommend-db")
                .properties(recommendProperties)
                .build();
    }

    @Primary
    @Bean(name = "recommendTransactionManager")
    public PlatformTransactionManager recommendTransactionManager(
            @Qualifier("recommendEntityManagerFactory") EntityManagerFactory recommendEntityManagerFactory
    ) {
        return new JpaTransactionManager(recommendEntityManagerFactory);
    }
}
