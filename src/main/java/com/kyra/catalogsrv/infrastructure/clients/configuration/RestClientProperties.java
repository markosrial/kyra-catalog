package com.kyra.catalogsrv.infrastructure.clients.configuration;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RestClientProperties {

  private String baseUrl;

  private String apiKey;

}
