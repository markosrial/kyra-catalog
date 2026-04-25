package com.kyra.catalogsrv.configuration.executors;

import com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalConfigProperties;
import java.util.concurrent.Executor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class RetrievalExecutorConfig {

  @Bean(name = "bookRetrievalExecutor")
  public Executor retrievalExecutor(BookRetrievalConfigProperties properties) {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    // Max between 1 and 50% of the configured pool size
    executor.setCorePoolSize(Math.max(1, (int) (properties.getExecutorPoolSize() * 0.5)));
    executor.setMaxPoolSize(properties.getExecutorPoolSize());
    executor.setQueueCapacity(properties.getExecutorQueueSize());
    executor.setThreadNamePrefix("book-retrieval-task-");
    executor.initialize();
    return executor;
  }

}
