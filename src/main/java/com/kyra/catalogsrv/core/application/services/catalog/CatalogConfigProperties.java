package com.kyra.catalogsrv.core.application.services.catalog;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "kyra.config.catalog")
public class CatalogConfigProperties {

  private int maxAddBooksBatchSize = 1_000;

}
