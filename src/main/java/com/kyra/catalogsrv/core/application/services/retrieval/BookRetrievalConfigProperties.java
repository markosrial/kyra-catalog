package com.kyra.catalogsrv.core.application.services.retrieval;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "kyra.config.book-retrieval")
public class BookRetrievalConfigProperties {

  private int maxSingleTaskErrors = 10;

  private int maxSingleTaskBatchSize = 1_000;

  private int googlePageSize = 40;

  private int hardcoverPageSize = 200;

  private int executorPoolSize = 20;

  private int executorQueueSize = 100;

  private int maxBookDraftsBatchSize = 1_000;

}
