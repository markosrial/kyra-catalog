package com.kyra.catalogsrv.core.application.services.retrieval.plugins.hardcover;

import static com.kyra.catalogsrv.core.application.services.retrieval.BookRetrievalMixin.createHardcoverBookSample;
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
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.core.domain.retrieval.GoogleBooksSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.HardcoverBookQueryType;
import com.kyra.catalogsrv.core.domain.retrieval.HardcoverSearchParams;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.HardcoverAPIClient;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.HardcoverAPIConstants;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.HardcoverBookSearch;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos.HardcoverBookDto;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos.HardcoverImage;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = {
    HardcoverRetrievalPlugin.class,
    BookDraftMapperImpl.class
},
    properties = "kyra.config.book-retrieval.hardcover-page-size=10")
@EnableConfigurationProperties(BookRetrievalConfigProperties.class)
class HardcoverRetrievalPluginTest {

  @MockitoBean
  private HardcoverAPIClient hardcoverAPIClient;

  @Autowired
  private HardcoverRetrievalPlugin plugin;

  @Test
  void testPluginLoads() {
    assertNotNull(plugin);
  }

  @Test
  void getSource() {
    assertEquals(BookSourcePlugin.HARDCOVER, plugin.getSource());
  }

  @Test
  void maxPageSize() {
    assertEquals(10, plugin.maxPageSize());
  }

  @Test
  void supportsSearchParams_Ok() {
    assertTrue(plugin.supportsSearchParams(new HardcoverSearchParams()));
  }

  @Test
  void supportsSearchParams_Ko() {
    assertFalse(plugin.supportsSearchParams(new GoogleBooksSearchParams()));
  }

  @Test
  void findBooks_Ok() {

    // 1st book - Simple
    String isbn1 = "9781111111111";
    String title1 = "Sample Title 1";
    HardcoverBookDto book1 = createHardcoverBookSample(isbn1, title1);

    // 2nd book - No valid ISBNs
    String title2 = "Sample Title 2";
    HardcoverBookDto book2 = createHardcoverBookSample("invalid-isbn", title2);
    book2.setAuthorNames(null);
    book2.setGenres(null);

    // 3rd book - No description
    String isbn3 = "9781111111113";
    String title3 = "Sample Title 3";
    HardcoverBookDto book3 = createHardcoverBookSample(isbn3, title3);
    book3.setDescription(null);

    // 4th book - Null date
    String isbn4 = "9781111111114";
    String title4 = "Sample Title 4";
    HardcoverBookDto book4 = createHardcoverBookSample(isbn4, title4);
    book4.setReleaseDate(null);

    // 5th book - No pages
    String isbn5 = "9781111111115";
    String title5 = "Sample Title 5";
    HardcoverBookDto book5 = createHardcoverBookSample(isbn5, title5);
    book5.setPages(null);

    // 6th book - No image
    String isbn6 = "9781111111116";
    String title6 = "Sample Title 6";
    HardcoverBookDto book6 = createHardcoverBookSample(isbn6, title6);
    HardcoverImage image = new HardcoverImage();
    image.setUrl(null);
    book6.setImage(image);

    HardcoverSearchParams params = HardcoverSearchParams.builder()
        .query("Sample query")
        .queryType(List.of(HardcoverBookQueryType.AUTHOR, HardcoverBookQueryType.GENRES))
        .build();

    when(hardcoverAPIClient.searchBooks(any(HardcoverBookSearch.class)))
        .thenReturn(List.of(book1, book2, book3, book4, book5, book6));

    List<BookDraft> result = plugin.findBooks(params, 3);

    // Validate query search sent to Google Books API
    ArgumentCaptor<HardcoverBookSearch> captor = ArgumentCaptor.forClass(HardcoverBookSearch.class);
    verify(hardcoverAPIClient).searchBooks(captor.capture());
    HardcoverBookSearch capturedQuery = captor.getValue();
    assertEquals("Sample query", capturedQuery.getQuery());
    assertEquals(List.of(HardcoverAPIConstants.BOOK_AUTHOR_NAMES, HardcoverAPIConstants.BOOK_GENRES), capturedQuery.getFields().stream().sorted().toList());
    assertEquals(3, capturedQuery.getPage());
    assertEquals(10, capturedQuery.getPerPage());


    assertEquals(6, result.size());

    BookDraft draft1 = result.stream().filter(b -> isbn1.equals(b.getBook().getIsbn()))
        .findFirst().get();
    assertEquals(BookSourcePlugin.HARDCOVER, draft1.getSource());
    assertEquals(isbn1, draft1.getBook().getIsbn());
    assertEquals(title1, draft1.getBook().getTitle());
    // assertEquals(List.of(Genre.FICTION), draft1.getBook().getGenres());
    assertEquals(List.of("Hardcover Author"), draft1.getBook().getAuthors());
    assertEquals(LocalDate.parse("2021-02-02"), draft1.getBook().getPublished());
    assertEquals("This is a Hardcover mock description.", draft1.getBook().getSynopsis());
    assertEquals(400, draft1.getBook().getNumPages());
    assertEquals("http://hardcover.image", draft1.getBook().getImageLink());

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
    assertNull(draft4.getBook().getPublished());

    BookDraft draft5 = result.stream().filter(b -> isbn5.equals(b.getBook().getIsbn()))
        .findFirst().get();
    assertEquals(0, draft5.getBook().getNumPages());

    BookDraft draft6 = result.stream().filter(b -> isbn6.equals(b.getBook().getIsbn()))
        .findFirst().get();
    assertNull(draft6.getBook().getImageLink());

  }

  @Test
  void findBooks_NoResults() {

    HardcoverSearchParams params = HardcoverSearchParams.builder().build();

    // Validate when api returns empty list
    when(hardcoverAPIClient.searchBooks(any(HardcoverBookSearch.class))).thenReturn(List.of());
    assertEquals(List.of(), plugin.findBooks(params, 0));

  }


  @Test
  void getBookByISBN_NullOrBlank() {

    assertEquals(Optional.empty(), plugin.getBookByISBN(null));
    assertEquals(Optional.empty(), plugin.getBookByISBN(""));
    assertEquals(Optional.empty(), plugin.getBookByISBN(" "));

    verify(hardcoverAPIClient, never()).searchBooks(any());

  }

  @Test
  void getBookByISBN_EmptyResult() {

    when(hardcoverAPIClient.searchBooks(any(HardcoverBookSearch.class))).thenReturn(List.of());

    Optional<BookDraft> result = plugin.getBookByISBN("9781111111111");

    assertFalse(result.isPresent());

  }

  @Test
  void getBookByISBN_Ok() {

    String isbn = "9781111111111";
    String title = "Sample Title 1";
    HardcoverBookDto book = createHardcoverBookSample(isbn, title);

    when(hardcoverAPIClient.searchBooks(any(HardcoverBookSearch.class)))
        .thenReturn(List.of(book));

    Optional<BookDraft> result = plugin.getBookByISBN(isbn);

    assertTrue(result.isPresent());

    BookDraft draft = result.get();
    assertEquals(BookSourcePlugin.HARDCOVER, draft.getSource());
    assertEquals(isbn, draft.getBook().getIsbn());
    assertEquals(title, draft.getBook().getTitle());

  }

  @Test
  void getBookByTitle_NullOrBlank() {

    assertEquals(Optional.empty(), plugin.getBookByTitle(null));
    assertEquals(Optional.empty(), plugin.getBookByTitle(""));
    assertEquals(Optional.empty(), plugin.getBookByTitle(" "));

    verify(hardcoverAPIClient, never()).searchBooks(any());

  }

  @Test
  void getBookByTitle_EmptyResult() {

    when(hardcoverAPIClient.searchBooks(any(HardcoverBookSearch.class))).thenReturn(List.of());

    Optional<BookDraft> result = plugin.getBookByTitle("Sample title");

    assertFalse(result.isPresent());

  }

  @Test
  void getBookByTitle_Ok() {

    String isbn = "9781111111111";
    String title = "Sample Title 1";
    HardcoverBookDto book = createHardcoverBookSample(isbn, title);

    when(hardcoverAPIClient.searchBooks(any(HardcoverBookSearch.class)))
        .thenReturn(List.of(book));

    Optional<BookDraft> result = plugin.getBookByTitle(title);

    assertTrue(result.isPresent());

    BookDraft draft = result.get();
    assertEquals(BookSourcePlugin.HARDCOVER, draft.getSource());
    assertEquals(isbn, draft.getBook().getIsbn());
    assertEquals(title, draft.getBook().getTitle());

  }

}