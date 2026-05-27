package com.kyra.catalogsrv.infrastructure.clients.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("spring.clients.google-books-api")
public class GoogleBooksClientProperties extends RestClientProperties {

}
