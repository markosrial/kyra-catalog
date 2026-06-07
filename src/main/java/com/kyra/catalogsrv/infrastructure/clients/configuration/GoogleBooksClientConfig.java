package com.kyra.catalogsrv.infrastructure.clients.configuration;

import com.kyra.catalogsrv.infrastructure.clients.common.ClientConstants;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class GoogleBooksClientConfig {

  @Bean(ClientConstants.GOOGLE_BOOKS_REST_CLIENT)
  public RestClient restClient(@Qualifier("googleBooksClientProperties") RestClientProperties clientProperties) {
    return RestClient.builder()
        .baseUrl(clientProperties.getBaseUrl())
        .build();
  }

}
