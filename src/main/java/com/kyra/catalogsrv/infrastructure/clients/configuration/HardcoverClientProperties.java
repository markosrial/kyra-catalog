package com.kyra.catalogsrv.infrastructure.clients.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("spring.clients.hardcover-api")
public class HardcoverClientProperties extends RestClientProperties {

}
