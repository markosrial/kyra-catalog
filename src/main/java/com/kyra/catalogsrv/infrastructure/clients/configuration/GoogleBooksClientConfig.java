package com.kyra.catalogsrv.infrastructure.clients.configuration;

import com.kyra.catalogsrv.infrastructure.clients.common.ClientConstants;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class GoogleBooksClientConfig {

  private final RestClientProperties clientProperties;

  public GoogleBooksClientConfig(
      @Qualifier("googleBooksClientProperties") RestClientProperties clientProperties) {
    this.clientProperties = clientProperties;
  }

  @Bean(ClientConstants.GOOGLE_BOOKS_REST_CLIENT)
  public RestClient restClient() {
    return RestClient.builder()
        .baseUrl(clientProperties.getBaseUrl())
        .build();
  }

}
