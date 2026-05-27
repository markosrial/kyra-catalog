package com.kyra.catalogsrv.configuration.repositories;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.kyra.catalogsrv.infrastructure.repositories.jpa")
public class PostgresConfiguration {

}
