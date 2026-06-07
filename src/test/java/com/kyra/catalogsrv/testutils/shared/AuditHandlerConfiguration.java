package com.kyra.catalogsrv.testutils.shared;

import com.kyra.catalogsrv.configuration.OffsetDateTimeProvider;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration
public class AuditHandlerConfiguration {

  @Bean
  OffsetDateTimeProvider offsetDateTimeProvider() {
    return new OffsetDateTimeProvider();
  }

}