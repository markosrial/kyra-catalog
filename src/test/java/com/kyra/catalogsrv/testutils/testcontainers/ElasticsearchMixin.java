package com.kyra.catalogsrv.testutils.testcontainers;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.elasticsearch.ElasticsearchContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
public interface ElasticsearchMixin {

  String ELASTIC_IMAGE = "docker.elastic.co/elasticsearch/elasticsearch:8.6.0";

  @Container
  ElasticsearchContainer ELASTICSEARCH = new ElasticsearchContainer(ELASTIC_IMAGE)
      .withEnv("xpack.security.enabled", "false")
      .withEnv("discovery.type", "single-node");

  @DynamicPropertySource
  static void elasticsearchProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.elasticsearch.uris", ELASTICSEARCH::getHttpHostAddress);
  }

}