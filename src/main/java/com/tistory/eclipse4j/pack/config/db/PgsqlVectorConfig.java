package com.tistory.eclipse4j.pack.config.db;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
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
        basePackages = {"com.tistory.eclipse4j.pack.core.vector.persist"}
)
@EnableJpaRepositories(
        basePackages = {"com.tistory.eclipse4j.pack.core.vector.persist"},
        entityManagerFactoryRef = "vectorEntityManagerFactory",
        transactionManagerRef = "vectorTransactionManager"
)
public class PgsqlVectorConfig {

    @Value("${spring.jpa.hibernate.ddl-auto}")
    private String ddlAuto;

    @Value("${spring.ai.openai.base-url}")
    private String openAiBaseUrl;

    @Value("${spring.ai.openai.api-key}")
    private String openAiApiKey;

    @Value("${spring.ai.openai.embedding.options.model}")
    private String embeddingModel;

    @Bean
    public OpenAiApi openAiApi() {
        return OpenAiApi.builder()
                .baseUrl(openAiBaseUrl)
                .apiKey(openAiApiKey)
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel(OpenAiApi openAiApi) {
        return new OpenAiEmbeddingModel(
                openAiApi,
                org.springframework.ai.document.MetadataMode.EMBED,
                org.springframework.ai.openai.OpenAiEmbeddingOptions.builder()
                        .model(embeddingModel)
                        .build()
        );
    }

    @Bean(name = "vectorJdbcTemplate")
    public JdbcTemplate vectorJdbcTemplate(
            @Qualifier("vectorDataSource") DataSource vectorDataSource
    ) {
        return new JdbcTemplate(vectorDataSource);
    }

    @Bean
    public PgVectorStore vectorStore(
            @Qualifier("vectorJdbcTemplate") JdbcTemplate jdbcTemplate,
            EmbeddingModel embeddingModel
    ) {
        return PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .dimensions(1024)  // bge-m3 사용 시 1024
                .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
                .indexType(PgVectorStore.PgIndexType.HNSW)
                .initializeSchema(true)
                .build();
    }

    @Bean(name = "vectorQueryFactory")
    public JPAQueryFactory vectorQueryFactory(
        @Qualifier("vectorEntityManagerFactory") EntityManagerFactory vectorEntityManagerFactory
    ) {
        return new JPAQueryFactory(vectorEntityManagerFactory.createEntityManager());
    }


    @Bean(name = "vectorEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean vectorEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("vectorDataSource") DataSource vectorDataSource
    ) {
        Map<String, String> vectorProperties = new HashMap<String, String>();
        vectorProperties.put("hibernate.hbm2ddl.auto", ddlAuto);
        vectorProperties.put("hibernate.physical_naming_strategy","org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy");
        return builder
                .dataSource(vectorDataSource)
                .packages("com.tistory.eclipse4j.pack.core.vector.persist")
                .persistenceUnit("vector-db")
                .properties(vectorProperties)
                .build();
    }

    @Bean(name = "vectorTransactionManager")
    public PlatformTransactionManager vectorTransactionManager(
            @Qualifier("vectorEntityManagerFactory") EntityManagerFactory vectorEntityManagerFactory
    ) {
        return new JpaTransactionManager(vectorEntityManagerFactory);
    }


}
