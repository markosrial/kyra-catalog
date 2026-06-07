package com.kyra.catalogsrv.core.application.services.retrieval.plugins.google;

import static com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalMixin.createGoogleVolumeSample;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalConfigProperties;
import com.kyra.catalogsrv.core.application.services.retrieval.plugins.BookDraftMapperImpl;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.catalog.Genre;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.core.domain.retrieval.GoogleBooksSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.HardcoverSearchParams;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBookSearch;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.GoogleBooksAPIClient;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.GoogleVolumeDto;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.ImageLinks;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = {
    GoogleBooksRetrievalPlugin.class,
    BookDraftMapperImpl.class
},
    properties = "kyra.config.book-retrieval.google-page-size=10")
@EnableConfigurationProperties(BookRetrievalConfigProperties.class)
class GoogleBooksRetrievalPluginTest {

  @MockitoBean
  private GoogleBooksAPIClient googleBooksAPIClient;

  @Autowired
  private GoogleBooksRetrievalPlugin plugin;

  @Test
  void testPluginLoads() {
    assertNotNull(plugin);
  }

  @Test
  void getSource() {
    assertEquals(BookSourcePlugin.GOOGLE, plugin.getSource());
  }

  @Test
  void maxPageSize() {
    assertEquals(10, plugin.maxPageSize());
  }

  @Test
  void supportsSearchParams_Ok() {
    assertTrue(plugin.supportsSearchParams(new GoogleBooksSearchParams()));
  }

  @Test
  void supportsSearchParams_Ko() {
    assertFalse(plugin.supportsSearchParams(new HardcoverSearchParams()));
  }

  @Test
  void findBooks_Ok() {

    // 1st volume - Simple
    String isbn1 = "9781111111111";
    String title1 = "Sample Title 1";
    GoogleVolumeDto volume1 = createGoogleVolumeSample(isbn1, title1);

    // 2nd volume - No ISBNs
    String title2 = "Sample Title 2";
    GoogleVolumeDto volume2 = createGoogleVolumeSample("", title2);
    volume2.getVolumeInfo().setAuthors(null);
    volume2.getVolumeInfo().setCategories(null);
    volume2.getVolumeInfo().setIndustryIdentifiers(List.of());

    // 3rd volume - No description
    String isbn3 = "9781111111113";
    String title3 = "Sample Title 3";
    GoogleVolumeDto volume3 = createGoogleVolumeSample(isbn3, title3);
    volume3.getVolumeInfo().setDescription(null);

    // 4th volume - Partial month date
    String isbn4 = "9781111111114";
    String title4 = "Sample Title 4";
    GoogleVolumeDto volume4 = createGoogleVolumeSample(isbn4, title4);
    volume4.getVolumeInfo().setPublishedDate("2020-10");

    // 5th volume - Partial year date
    String isbn5 = "9781111111115";
    String title5 = "Sample Title 5";
    GoogleVolumeDto volume5 = createGoogleVolumeSample(isbn5, title5);
    volume5.getVolumeInfo().setPublishedDate("2020");

    // 6th volume - Bad format date
    String isbn6 = "9781111111116";
    String title6 = "Sample Title 6";
    GoogleVolumeDto volume6 = createGoogleVolumeSample(isbn6, title6);
    volume6.getVolumeInfo().setPublishedDate("no-date");

    // 7th volume - No image
    String isbn7 = "9781111111117";
    String title7 = "Sample Title 7";
    GoogleVolumeDto volume7 = createGoogleVolumeSample(isbn7, title7);
    ImageLinks imageLinks = new ImageLinks();
    imageLinks.setThumbnail(null);
    volume7.getVolumeInfo().setImageLinks(imageLinks);

    GoogleBooksSearchParams params = GoogleBooksSearchParams.builder()
        .title("Sample title")
        .author("Mock Author")
        .isbn("9781111111111")
        .subjects(List.of(Genre.FICTION))
        .language(Locale.ENGLISH)
        .build();

    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class)))
        .thenReturn(List.of(volume1, volume2, volume3, volume4, volume5, volume6, volume7));

    List<BookDraft> result = plugin.findBooks(params, 3);

    // Validate query search sent to Google Books API
    ArgumentCaptor<GoogleBookSearch> captor = ArgumentCaptor.forClass(GoogleBookSearch.class);
    verify(googleBooksAPIClient).searchVolumes(captor.capture());
    GoogleBookSearch capturedQuery = captor.getValue();
    assertEquals("Sample title", capturedQuery.getTitle());
    assertEquals("Mock Author", capturedQuery.getAuthor());
    assertEquals("9781111111111", capturedQuery.getIsbn());
    assertEquals(List.of("FICTION"), capturedQuery.getSubjects());
    assertEquals("en", capturedQuery.getLanguage());
    assertEquals(30, capturedQuery.getStartIndex());
    assertEquals(10, capturedQuery.getMaxResults());

    assertEquals(7, result.size());

    BookDraft draft1 = result.stream().filter(b -> isbn1.equals(b.getBook().getIsbn()))
        .findFirst().get();
    assertEquals(BookSourcePlugin.GOOGLE, draft1.getSource());
    assertEquals(isbn1, draft1.getBook().getIsbn());
    assertEquals(title1, draft1.getBook().getTitle());
    // assertEquals(List.of(Genre.FICTION), draft1.getBook().getGenres());
    assertEquals(List.of("Google Author"), draft1.getBook().getAuthors());
    assertEquals(LocalDate.parse("2021-01-01"), draft1.getBook().getPublished());
    assertEquals("This is a Google Book mock description.", draft1.getBook().getSynopsis());
    assertEquals(300, draft1.getBook().getNumPages());
    assertEquals("http://image.thumbnail", draft1.getBook().getImageLink());

    BookDraft draft2 = result.stream().filter(b -> title2.equals(b.getBook().getTitle()))
        .findFirst().get();
    assertNull(draft2.getBook().getIsbn());
    assertEquals(List.of(), draft2.getBook().getAuthors());
    assertEquals(List.of(), draft2.getBook().getGenres());

    BookDraft draft3 = result.stream().filter(b -> isbn3.equals(b.getBook().getIsbn()))
        .findFirst().get();
    assertEquals("", draft3.getBook().getSynopsis());

    BookDraft draft4 = result.stream().filter(b -> isbn4.equals(b.getBook().getIsbn()))
        .findFirst().get();
    assertEquals(LocalDate.parse("2020-10-15"), draft4.getBook().getPublished());

    BookDraft draft5 = result.stream().filter(b -> isbn5.equals(b.getBook().getIsbn()))
        .findFirst().get();
    assertEquals(LocalDate.parse("2020-06-01"), draft5.getBook().getPublished());

    BookDraft draft6 = result.stream().filter(b -> isbn6.equals(b.getBook().getIsbn()))
        .findFirst().get();
    assertNull(draft6.getBook().getPublished());

    BookDraft draft7 = result.stream().filter(b -> isbn7.equals(b.getBook().getIsbn()))
        .findFirst().get();
    assertNull(draft7.getBook().getImageLink());

  }

  @Test
  void findBooks_NoResults() {

    GoogleBooksSearchParams params = GoogleBooksSearchParams.builder().build();

    // Validate when api returns empty list
    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class))).thenReturn(List.of());
    assertEquals(List.of(), plugin.findBooks(params, 0));

    // Validate when api returns null
    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class))).thenReturn(null);
    assertEquals(List.of(), plugin.findBooks(params, 0));

  }


  @Test
  void getBookByISBN_NullOrBlank() {

    assertEquals(Optional.empty(), plugin.getBookByISBN(null));
    assertEquals(Optional.empty(), plugin.getBookByISBN(""));
    assertEquals(Optional.empty(), plugin.getBookByISBN(" "));

    verify(googleBooksAPIClient, never()).searchVolumes(any());

  }

  @Test
  void getBookByISBN_EmptyResult() {

    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class))).thenReturn(List.of());

    Optional<BookDraft> result = plugin.getBookByISBN("9781111111111");

    assertFalse(result.isPresent());

  }

  @Test
  void getBookByISBN_Ok() {

    String isbn = "9781111111111";
    String title = "Sample Title 1";
    GoogleVolumeDto volume = createGoogleVolumeSample(isbn, title);

    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class)))
        .thenReturn(List.of(volume));

    Optional<BookDraft> result = plugin.getBookByISBN(isbn);

    assertTrue(result.isPresent());

    BookDraft draft = result.get();
    assertEquals(BookSourcePlugin.GOOGLE, draft.getSource());
    assertEquals(isbn, draft.getBook().getIsbn());
    assertEquals(title, draft.getBook().getTitle());

  }

  @Test
  void getBookByTitle_NullOrBlank() {

    assertEquals(Optional.empty(), plugin.getBookByTitle(null));
    assertEquals(Optional.empty(), plugin.getBookByTitle(""));
    assertEquals(Optional.empty(), plugin.getBookByTitle(" "));

    verify(googleBooksAPIClient, never()).searchVolumes(any());

  }

  @Test
  void getBookByTitle_EmptyResult() {

    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class))).thenReturn(List.of());

    Optional<BookDraft> result = plugin.getBookByTitle("Sample title");

    assertFalse(result.isPresent());

  }

  @Test
  void getBookByTitle_Ok() {

    String isbn = "9781111111111";
    String title = "Sample Title 1";
    GoogleVolumeDto volume = createGoogleVolumeSample(isbn, title);

    when(googleBooksAPIClient.searchVolumes(any(GoogleBookSearch.class)))
        .thenReturn(List.of(volume));

    Optional<BookDraft> result = plugin.getBookByTitle(title);

    assertTrue(result.isPresent());

    BookDraft draft = result.get();
    assertEquals(BookSourcePlugin.GOOGLE, draft.getSource());
    assertEquals(isbn, draft.getBook().getIsbn());
    assertEquals(title, draft.getBook().getTitle());

  }

}