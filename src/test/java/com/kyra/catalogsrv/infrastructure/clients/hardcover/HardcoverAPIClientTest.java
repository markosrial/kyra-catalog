package com.kyra.catalogsrv.infrastructure.clients.hardcover;

import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static com.kyra.catalogsrv.infrastructure.clients.hardcover.HardcoverAPIClientMixin.EMPTY_SEARCH;
import static com.kyra.catalogsrv.infrastructure.clients.hardcover.HardcoverAPIClientMixin.SAMPLE_SEARCH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.kyra.catalogsrv.infrastructure.clients.configuration.HardcoverClientConfig;
import com.kyra.catalogsrv.infrastructure.clients.configuration.HardcoverClientProperties;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos.HardcoverBookDto;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(
    classes = {
        HardcoverAPIClient.class,
        HardcoverClientConfig.class,
        HardcoverClientProperties.class,
    }
)
@EnableConfigurationProperties(HardcoverClientProperties.class)
class HardcoverAPIClientTest {

  @Autowired
  HardcoverAPIClient hardcoverAPIClient;

  @RegisterExtension
  static WireMockExtension hardcoverApi = WireMockExtension.newInstance()
      .options(wireMockConfig().dynamicPort())
      .build();

  @DynamicPropertySource
  static void configure(DynamicPropertyRegistry registry) {
    registry.add(
        "spring.clients.hardcover-api.base-url",
        () -> hardcoverApi.baseUrl() + "/graphql"
    );
  }

  @BeforeEach
  void setUp() {
    hardcoverApi.resetAll();
  }


  @Test
  void searchVolumes_Ok() {

    // 1. Validate simple query

    hardcoverApi.stubFor(post("/graphql")
        .withRequestBody(containing("\"query\":\"Harry Potter\""))
        .withRequestBody(containing("\"query_type\":\"Book\""))
        .withRequestBody(containing("\"page\":1"))
        .withRequestBody(containing("\"per_page\":100"))
        .willReturn(okJson(SAMPLE_SEARCH)));

    List<HardcoverBookDto> results = hardcoverAPIClient.searchBooks(
        HardcoverBookSearch.builder()
            .query("Harry Potter")
            .page(0)
            .perPage(100)
            .build()
    );

    // Simple validations
    assertEquals(1, results.size());

    // Mapping validations
    HardcoverBookDto content = results.get(0);
    assertEquals("Harry Potter and the Philosopher's Stone", content.getTitle());
    assertIterableEquals(List.of("J.K. Rowling"), content.getAuthorNames());
    assertEquals("9789123513680", content.getISBN13());
    assertEquals("2000-01-01", content.getReleaseDate());
    assertEquals("2000", content.getReleaseYear());
    assertEquals(
        "Harry proves his worth while attending Hogwarts School for Witchcraft and Wizardry.",
        content.getDescription());
    assertIterableEquals(List.of("Fantasy", "Adventures"), content.getGenres());
    assertEquals(640, content.getPages());
    assertEquals("https://assets.hardcover.app/external_data/12345678/sample-hp.jpeg",
        content.getImage().getUrl());

    // 2. Validate empty query
    hardcoverApi.stubFor(post("/graphql")
        .withRequestBody(containing("\"query\":null"))
        .withRequestBody(containing("\"query_type\":\"Book\""))
        .willReturn(okJson(SAMPLE_SEARCH)));

    results = hardcoverAPIClient.searchBooks(
        HardcoverBookSearch.builder()
            .build()
    );
    assertEquals(1, results.size());

    // Empty field list
    results = hardcoverAPIClient.searchBooks(
        HardcoverBookSearch.builder()
            .fields(List.of())
            .build()
    );
    assertEquals(1, results.size());

    // 3. Validate full detailed query
    hardcoverApi.stubFor(post("/graphql")
        .withRequestBody(containing("\"query\":\"Harry Potter Adventures\""))
        .withRequestBody(containing("\"query_type\":\"Book\""))
        .withRequestBody(containing("\"fields\":\"alternative_titles,author_names,genres,series_names,title\""))
        .withRequestBody(containing("\"weights\":\"2,3,3,2,5\""))
        .withRequestBody(containing("typos: \\\"2\\\""))
        .willReturn(okJson(SAMPLE_SEARCH)));

    results = hardcoverAPIClient.searchBooks(
        HardcoverBookSearch.builder()
            .query("Harry Potter Adventures")
            .fields(
                List.of(HardcoverAPIConstants.BOOK_TITLE,
                    HardcoverAPIConstants.BOOK_AUTHOR_NAMES,
                    HardcoverAPIConstants.BOOK_SERIES_NAMES,
                    HardcoverAPIConstants.BOOK_ALTERNATIVE_TITLES,
                    HardcoverAPIConstants.BOOK_GENRES))
            .build()
    );
    assertEquals(1, results.size());

  }

  @Test
  void searchVolumes_Empty() {

    // Validate empty results
    hardcoverApi.stubFor(post("/graphql")
        .willReturn(okJson(EMPTY_SEARCH)));

    List<HardcoverBookDto> results = hardcoverAPIClient.searchBooks(
        HardcoverBookSearch.builder()
            .query("Nothing")
            .build()
    );
    assertEquals(0, results.size());

  }

}