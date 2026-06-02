package com.kyra.catalogsrv.infrastructure.clients.googlebooks;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIClientMixin.EMPTY_SEARCH;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIClientMixin.MISSING_ITEMS;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIClientMixin.SAMPLE_SEARCH;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.PAGINATION_SIZE;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.PAGINATION_START;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.PRINT_TYPE_PARAM;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.QUERY_PARAM;
import static com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIConstants.VOLUMES_PATH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.kyra.catalogsrv.infrastructure.clients.configuration.GoogleBooksClientConfig;
import com.kyra.catalogsrv.infrastructure.clients.configuration.GoogleBooksClientProperties;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.GoogleVolumeDto;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.VolumeInfo;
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
        GoogleBooksAPIClient.class,
        GoogleBooksClientConfig.class,
        GoogleBooksClientProperties.class,
    }
)
@EnableConfigurationProperties(GoogleBooksClientProperties.class)
class GoogleBooksAPIClientTest {

  @Autowired
  GoogleBooksAPIClient googleBooksAPIClient;

  @RegisterExtension
  static WireMockExtension googleApi = WireMockExtension.newInstance()
      .options(wireMockConfig().dynamicPort())
      .build();

  @DynamicPropertySource
  static void configure(DynamicPropertyRegistry registry) {
    registry.add(
        "spring.clients.google-books-api.base-url",
        googleApi::baseUrl
    );
  }

  @BeforeEach
  void setUp() {
    googleApi.resetAll();
  }


  @Test
  void searchVolumes_Ok() {

    // 1. Validate isbn query
    googleApi.stubFor(get(urlPathEqualTo(VOLUMES_PATH))
        .withQueryParam(QUERY_PARAM, equalTo("isbn:9781408855652"))
        .withQueryParam(PRINT_TYPE_PARAM, equalTo("books"))
        .withQueryParam(PAGINATION_START, equalTo("0"))
        .withQueryParam(PAGINATION_SIZE, equalTo("10"))
        .willReturn(okJson(SAMPLE_SEARCH)));

    List<GoogleVolumeDto> results = googleBooksAPIClient.searchVolumes(
        GoogleBookSearch.builder()
            .isbn("9781408855652")
            .startIndex(0)
            .maxResults(10)
            .build()
    );

    // Simple validations
    assertEquals(1, results.size());

    // Mapping validations
    VolumeInfo content = results.get(0).getVolumeInfo();
    assertEquals("Harry Potter and the Philosopher's Stone", content.getTitle());
    assertIterableEquals(List.of("J.K. Rowling"), content.getAuthors());
    assertEquals("978-1408855652", content.getISBN13());
    assertEquals("2023-01-10", content.getPublishedDate());
    assertEquals(
        "Harry Potter has never even heard of Hogwarts when the letters start dropping on the doormat at number four, Privet Drive.",
        content.getDescription());
    assertNull(content.getMainCategory());
    assertIterableEquals(List.of("Fantasy"), content.getCategories());
    assertEquals(352, content.getPageCount());
    assertEquals(
        "http://books.google.com/books/content?id=AAa5bbCCCDDE&printsec=frontcover&img=1&zoom=1&source=gbs_api",
        content.getImageLinks().getThumbnail());
    assertEquals("en", content.getLanguage());

    // 2. Validate empty query
    googleApi.stubFor(get(urlPathEqualTo(VOLUMES_PATH))
        .withQueryParam(QUERY_PARAM, equalTo(""))
        .withQueryParam(PAGINATION_START, equalTo("0"))
        .withQueryParam(PAGINATION_SIZE, equalTo("10"))
        .willReturn(okJson(SAMPLE_SEARCH)));

    results = googleBooksAPIClient.searchVolumes(
        GoogleBookSearch.builder()
            .startIndex(0)
            .maxResults(10)
            .build()
    );
    assertEquals(1, results.size());

    // 3. Validate full detailed query
    googleApi.stubFor(get(urlPathEqualTo(VOLUMES_PATH))
        .withQueryParam(QUERY_PARAM,
            equalTo("intitle:Harry Potter inauthor:J.K. Rowling subject:\"Fantasy\" \"Adventure\""))
        .withQueryParam(PAGINATION_START, equalTo("0"))
        .withQueryParam(PAGINATION_SIZE, equalTo("10"))
        .willReturn(okJson(SAMPLE_SEARCH)));

    results = googleBooksAPIClient.searchVolumes(
        GoogleBookSearch.builder()
            .title("Harry Potter")
            .author("J.K. Rowling")
            .subjects(List.of("Fantasy", "Adventure"))
            .language("en")
            .startIndex(0)
            .maxResults(10)
            .build()
    );
    assertEquals(1, results.size());

  }

  @Test
  void searchVolumes_Empty() {

    // 1. Validate empty query & default size
    googleApi.stubFor(get(urlPathEqualTo(VOLUMES_PATH))
        .withQueryParam(QUERY_PARAM, equalTo("isbn:0001"))
        .withQueryParam(PAGINATION_SIZE, equalTo("20"))
        .willReturn(okJson(EMPTY_SEARCH)));

    List<GoogleVolumeDto> results = googleBooksAPIClient.searchVolumes(
        GoogleBookSearch.builder()
            .isbn("0001")
            .build()
    );
    assertEquals(0, results.size());

    // 2. Validate missing details
    googleApi.stubFor(get(urlPathEqualTo(VOLUMES_PATH))
        .withQueryParam(QUERY_PARAM, equalTo("isbn:0002"))
        .willReturn(okJson(MISSING_ITEMS)));

    results = googleBooksAPIClient.searchVolumes(
        GoogleBookSearch.builder()
            .isbn("0002")
            .build()
    );
    assertEquals(0, results.size());

  }

}
