package com.kyra.catalogsrv.infrastructure.clients.configuration;

import com.kyra.catalogsrv.infrastructure.clients.common.ClientConstants;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

@Configuration
public class HardcoverClientConfig {

  @Bean(ClientConstants.HARDCOVER_GRAPH_QL_CLIENT)
  public HttpSyncGraphQlClient graphQlClient(
      @Qualifier("hardcoverClientProperties") RestClientProperties clientProperties) {
    RestClient restClient = RestClient.builder()
        .baseUrl(clientProperties.getBaseUrl())
        .defaultHeader(HttpHeaders.AUTHORIZATION, clientProperties.getApiKey())
        .build();

    return HttpSyncGraphQlClient.builder(restClient).build();
  }

}
