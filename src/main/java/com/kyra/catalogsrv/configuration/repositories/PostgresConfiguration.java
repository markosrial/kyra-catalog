package com.kyra.catalogsrv.configuration.repositories;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.config.EnableElasticsearchAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.kyra.catalogsrv.infrastructure.repositories.jpa")
@EnableJpaAuditing(dateTimeProviderRef = "offsetDateTimeProvider")
public class PostgresConfiguration {

}
