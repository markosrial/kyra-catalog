package com.kyra.catalogsrv.configuration.repositories;

import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.ZoneOffset;
import java.util.TimeZone;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.config.EnableElasticsearchAuditing;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

@Configuration
@EnableElasticsearchRepositories(basePackages = "com.kyra.catalogsrv.infrastructure.repositories.elasticsearch")
@EnableElasticsearchAuditing(dateTimeProviderRef = "offsetDateTimeProvider")
public class ElasticSearchConfiguration {

  @Bean
  public JacksonJsonpMapper elasticsearchJacksonJsonpMapper(
      ObjectMapper elasticsearchObjectMapper) {

    elasticsearchObjectMapper.registerModule(new JavaTimeModule());
    elasticsearchObjectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    elasticsearchObjectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    elasticsearchObjectMapper.setTimeZone(TimeZone.getTimeZone(ZoneOffset.UTC));

    return new JacksonJsonpMapper(elasticsearchObjectMapper);

  }

}
