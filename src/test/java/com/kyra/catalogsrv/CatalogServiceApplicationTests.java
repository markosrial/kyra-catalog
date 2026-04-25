package com.kyra.catalogsrv;

import com.kyra.catalogsrv.testutils.testcontainers.ElasticsearchMixin;
import com.kyra.catalogsrv.testutils.testcontainers.PostgresSQLMixin;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles({"test", "test-postgres"})
class CatalogServiceApplicationTests implements ElasticsearchMixin, PostgresSQLMixin {

  @Test
  void contextLoads() {
  }

}
