package com.kyra.catalogsrv.core.application.services.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.kyra.catalogsrv.configuration.repositories.ElasticSearchConfiguration;
import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookHit;
import com.kyra.catalogsrv.core.domain.catalog.BookSort;
import com.kyra.catalogsrv.core.domain.catalog.CatalogSearchFilter;
import com.kyra.catalogsrv.core.domain.catalog.Genre;
import com.kyra.catalogsrv.core.domain.catalog.Trope;
import com.kyra.catalogsrv.core.domain.common.PageOptions;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.BatchLimitExceededException;
import com.kyra.catalogsrv.core.domain.exceptions.DuplicatedInstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyNotFoundException;
import com.kyra.catalogsrv.infrastructure.repositories.elasticsearch.constants.BookProps;
import com.kyra.catalogsrv.testutils.shared.AuditHandlerConfiguration;
import com.kyra.catalogsrv.testutils.testcontainers.ElasticsearchMixin;
import jakarta.annotation.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.elasticsearch.DataElasticsearchTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.document.Document;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@DataElasticsearchTest
@Import({CatalogServiceImpl.class, CatalogConfigProperties.class,
    AuditHandlerConfiguration.class, ElasticSearchConfiguration.class})
@TestPropertySource(properties = {
    "kyra.config.catalog.max-add-books-batch-size=5"
})
@ActiveProfiles("test")
class CatalogServiceTest implements ElasticsearchMixin {

  @Autowired
  private CatalogService catalogService;

  @Autowired
  private ElasticsearchOperations elasticsearchOperations;

  @Resource
  private ResourceLoader resourceLoader;

  @BeforeEach
  void setUp() throws IOException {
    IndexOperations indexOps = elasticsearchOperations.indexOps(Book.class);

    String mapping = resourceLoader
        .getResource("classpath:elasticsearch/catalog-index.json")
        .getContentAsString(StandardCharsets.UTF_8);

    // Reset index for each test
    indexOps.delete();
    indexOps.create();
    indexOps.putMapping(Document.parse(mapping));
  }

  @Test
  void getAllGenres() {

    List<String> genres = catalogService.getAllGenres();

    assertIterableEquals(
        List.of("ADVENTURE", "CHILDREN", "CONTEMPORARY", "CRIME", "CYBERPUNK", "DETECTIVE", "DRAMA",
            "DYSTOPIAN", "EROTIC", "ESOTERIC", "FAIRY_TALE", "FANTASY", "FICTION", "GOTHIC",
            "HISTORICAL", "HORROR", "HUMOROUS", "MYSTERY", "MYTHOLOGICAL", "NARRATIVE_POETRY",
            "NOIR", "PARODY", "PHILOSOPHICAL", "PRE_DYSTOPIAN", "ROMANCE", "SATIRE", "SCI_FI",
            "SEA_ADVENTURE", "SOCIAL", "SPACE", "SPACE_TRAVEL", "SPY", "STEAMPUNK", "SUSPENSE",
            "THRILLER", "TIME_TRAVEL", "URBAN_FANTASY", "UTOPIAN", "WAR", "WESTERN", "YOUNG"),
        genres);

  }

  @Test
  void getAllTropes() {

    List<String> tropes = catalogService.getAllTropes();

    assertIterableEquals(
        List.of("AMNESIA", "ANTI_HERO", "BETRAYAL", "CLUELESS_HERO", "ENEMIES_TO_LOVERS",
            "EPIC_BATTLE", "EVIL_TWIN", "FAIRYTALE_ENDING", "FAKE_RELATIONSHIP",
            "FATE_VS_FREE_WILL", "FEMME_FATALE", "FINAL_COUNTDOWN", "FISH_OUT_OF_WATER",
            "FORBIDDEN_LOVE", "FOUND_FAMILY", "FRIENDS_TO_LOVERS", "FRIEND_ZONE", "HAPPY_ENDING",
            "HAUNTED_HOUSE", "HEROES_JOURNEY", "HEROIC_SACRIFICE", "HIDDEN_DEPTHS",
            "IDENTITY_REVEAL", "LAST_MINUTE_RESCUE", "LAST_STAND", "LONELY_HERO",
            "LONG_LOST_RELATIVE", "LOVEABLE_ROGUE", "LOVE_INTEREST", "LOVE_TRIANGLE",
            "MAD_SCIENTIST", "MAGICAL_ARTIFACT", "MENTORS_DEATH", "PLOT_TWIST", "PROPHETIC_DREAM",
            "REDEMPTION_ARC", "REDEMPTION_OF_THE_VILLAIN", "RELUCTANT_HERO", "RELUCTANT_VILLAIN",
            "REVENGE", "SECRET_HEIR", "SECRET_IDENTITY", "SIDEKICK", "SUPERNATURAL_POWERS",
            "TALKING_ANIMAL", "THE_CHOSEN_ONE", "THE_CHOSEN_ONES_SACRIFICE", "THE_MENTOR",
            "THE_PROPHECY", "THE_QUEST", "TICKING_CLOCK", "TIME_TRAVEL", "TRAGIC_BACKSTORY",
            "TRAGIC_HERO", "TRAGIC_VILLAIN", "UNDERCOVER_AGENT", "UNDERDOG", "UNEXPECTED_ALLY",
            "UNLIKELY_HERO", "UNREQUITED_LOVE", "WAR_HERO"), tropes);

  }

  @Test
  void addAndGetBook_Ok() throws Exception {

    String bookISBN = "9780765326355";
    Book newBook = Book.builder()
        .isbn(bookISBN)
        .title("Elantris")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY, Genre.MYTHOLOGICAL))
        .tropes(List.of(Trope.HEROES_JOURNEY, Trope.REDEMPTION_OF_THE_VILLAIN))
        .numPages(200)
        .synopsis("This is a synopsis sample.")
        .imageLink("https://mock.image.com/12345")
        .build();

    String id = catalogService.addBook(newBook).getBookId();

    // Validate the book was added to the index (get by id)
    Book book = catalogService.getBook(id);

    assertEquals("9780765326355", book.getIsbn());
    assertEquals("Elantris", book.getTitle());
    assertIterableEquals(List.of("Brandon Sanderson"), book.getAuthors());
    assertEquals(LocalDate.parse("2005-08-31"), book.getPublished());
    assertEquals(List.of(Genre.FANTASY, Genre.MYTHOLOGICAL), book.getGenres());
    assertEquals(List.of(Trope.HEROES_JOURNEY, Trope.REDEMPTION_OF_THE_VILLAIN), book.getTropes());
    assertEquals(200, book.getNumPages());
    assertEquals("This is a synopsis sample.", book.getSynopsis());
    assertEquals("https://mock.image.com/12345", book.getImageLink());

    // Validate it gets the same book when querying by ISBN
    book = catalogService.getBookByISBN(bookISBN);
    assertEquals(id, book.getBookId());

  }

  @Test
  void addBook_DuplicatedISBN() throws Exception {

    Book newBook = Book.builder()
        .isbn("9780765326355")
        .title("Elantris")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY, Genre.MYTHOLOGICAL))
        .tropes(List.of(Trope.HEROES_JOURNEY, Trope.REDEMPTION_OF_THE_VILLAIN))
        .synopsis("This is a synopsis sample.")
        .imageLink("https://mock.image.com/12345")
        .build();

    // First insert OK
    catalogService.addBook(newBook);

    assertThrows(DuplicatedInstancePropertyException.class, () -> {
      catalogService.addBook(newBook);
    });

  }

  @Test
  void getBook_NotFound() {

    assertThrows(InstanceNotFoundException.class, () -> {
      catalogService.getBook("non-existent-id");
    });

    assertThrows(InstancePropertyNotFoundException.class, () -> {
      catalogService.getBookByISBN("non-existent-isbn");
    });

  }

  @Test
  void addBooks_Ok() throws Exception {
    String firstBookISBN = "9780765326355";
    Book firstBook = Book.builder()
        .isbn(firstBookISBN)
        .title("Elantris")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("This is a synopsis sample.")
        .imageLink("https://mock.image.com/12345")
        .build();

    String secondBookISBN = "9788413146975";
    Book secondBook = Book.builder()
        .isbn(secondBookISBN)
        .title("Mistborn")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2006-07-17"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.THE_CHOSEN_ONE))
        .synopsis("This is a Mistborn synopsis.")
        .imageLink("https://mock.image.com/mistborn.jpg")
        .build();

    List<Book> addedBooks = catalogService.addBooks(List.of(firstBook, secondBook));

    assertEquals(2, addedBooks.size());

    Book elantrisBook = catalogService.getBookByISBN(firstBookISBN);
    assertEquals("Elantris", elantrisBook.getTitle());
    assertIterableEquals(List.of("Brandon Sanderson"), elantrisBook.getAuthors());
    assertEquals(LocalDate.parse("2005-08-31"), elantrisBook.getPublished());
    assertEquals(List.of(Genre.FANTASY), elantrisBook.getGenres());
    assertEquals(List.of(Trope.HEROES_JOURNEY), elantrisBook.getTropes());
    assertEquals("This is a synopsis sample.", elantrisBook.getSynopsis());
    assertEquals("https://mock.image.com/12345", elantrisBook.getImageLink());

    Book mistbornBook = catalogService.getBookByISBN(secondBookISBN);
    assertEquals("Mistborn", mistbornBook.getTitle());
    assertIterableEquals(List.of("Brandon Sanderson"), mistbornBook.getAuthors());
    assertEquals(LocalDate.parse("2006-07-17"), mistbornBook.getPublished());
    assertEquals(List.of(Genre.FANTASY), mistbornBook.getGenres());
    assertEquals(List.of(Trope.THE_CHOSEN_ONE), mistbornBook.getTropes());
    assertEquals("This is a Mistborn synopsis.", mistbornBook.getSynopsis());
    assertEquals("https://mock.image.com/mistborn.jpg", mistbornBook.getImageLink());

  }

  @Test
  void addBooks_IgnoreExistentISBNs() throws Exception {
    String existentBookISBN = "9780765326355";
    Book existentBook = Book.builder()
        .isbn(existentBookISBN)
        .title("Elantris")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("This is a synopsis sample.")
        .imageLink("https://mock.image.com/12345")
        .build();

    catalogService.addBook(existentBook);

    Book firstBook = Book.builder()
        .isbn(existentBookISBN)
        .title("Elantris")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("This is a synopsis sample.")
        .imageLink("https://mock.image.com/12345")
        .build();

    String secondBookISBN = "9788413146975";
    Book secondBook = Book.builder()
        .isbn(secondBookISBN)
        .title("Mistborn")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2006-07-17"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.THE_CHOSEN_ONE))
        .synopsis("This is a Mistborn synopsis.")
        .imageLink("https://mock.image.com/mistborn.jpg")
        .build();

    List<Book> addedBooks = catalogService.addBooks(List.of(firstBook, secondBook));

    assertEquals(1, addedBooks.size());
    assertEquals(secondBookISBN, addedBooks.getFirst().getIsbn());

  }

  @Test
  void addBooks_BatchLimitExceeded() {
    List<Book> books = IntStream.rangeClosed(1, 10)
        .mapToObj(index -> Book.builder()
            .isbn("978000000" + index)
            .title("Book " + index)
            .authors(List.of("Author " + index))
            .published(LocalDate.parse("2024-01-01"))
            .genres(List.of(Genre.FICTION))
            .tropes(List.of(Trope.THE_QUEST))
            .synopsis("Synopsis " + index)
            .imageLink("https://mock.image.com/" + index)
            .build())
        .toList();

    assertThrows(BatchLimitExceededException.class, () -> catalogService.addBooks(books));
  }

  @Test
  void updateBook_Ok() throws Exception {
    Book originalBook = Book.builder()
        .isbn("9780765326355")
        .title("Elantris")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY, Genre.MYTHOLOGICAL))
        .tropes(List.of(Trope.HEROES_JOURNEY, Trope.REDEMPTION_OF_THE_VILLAIN))
        .numPages(200)
        .synopsis("This is a synopsis sample.")
        .imageLink("https://mock.image.com/12345")
        .build();

    Book addedBook = catalogService.addBook(originalBook);

    Book updatedBook = Book.builder()
        .bookId(addedBook.getBookId())
        .isbn("9780765326362")
        .title("Elantris - 2nd version")
        .authors(List.of("Brandon Sanderson", "Manuel de los Reyes"))
        .published(LocalDate.parse("2006-01-15"))
        .genres(List.of(Genre.FANTASY, Genre.FICTION))
        .tropes(List.of(Trope.HEROES_JOURNEY, Trope.REDEMPTION_ARC))
        .numPages(210)
        .synopsis("This is an updated synopsis sample.")
        .imageLink("https://mock.image.com/99999")
        .build();

    catalogService.updateBook(updatedBook);
    Book result = catalogService.getBook(updatedBook.getBookId());

    assertEquals(updatedBook.getBookId(), result.getBookId());
    assertEquals("9780765326362", result.getIsbn());
    assertEquals("Elantris - 2nd version", result.getTitle());
    assertEquals(List.of("Brandon Sanderson", "Manuel de los Reyes"), result.getAuthors());
    assertEquals(LocalDate.parse("2006-01-15"), result.getPublished());
    assertEquals(List.of(Genre.FANTASY, Genre.FICTION), result.getGenres());
    assertEquals(List.of(Trope.HEROES_JOURNEY, Trope.REDEMPTION_ARC), result.getTropes());
    assertEquals(210, result.getNumPages());
    assertEquals("This is an updated synopsis sample.", result.getSynopsis());
    assertEquals("https://mock.image.com/99999", result.getImageLink());

  }

  @Test
  void updateBook_NoExistentBook() {
    Book updatedBook = Book.builder()
        .bookId("non-existent-book-id")
        .isbn("9780765326355")
        .title("Elantris")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("This is a synopsis sample.")
        .imageLink("https://mock.image.com/12345")
        .build();

    assertThrows(InstanceNotFoundException.class, () -> catalogService.updateBook(updatedBook));
  }

  @Test
  void updateBook_DuplicatedISBN() throws Exception {
    String firstBookISBN = "9780765326355";
    Book firstBook = Book.builder()
        .isbn(firstBookISBN)
        .title("Elantris")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("This is a synopsis sample.")
        .imageLink("https://mock.image.com/12345")
        .build();

    String secondBookISBN = "9788413146975";
    Book secondBook = Book.builder()
        .isbn(secondBookISBN)
        .title("Mistborn")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2006-07-17"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.THE_CHOSEN_ONE))
        .synopsis("This is a Mistborn synopsis.")
        .imageLink("https://mock.image.com/mistborn.jpg")
        .build();

    String firstBookId = catalogService.addBook(firstBook).getBookId();
    catalogService.addBook(secondBook);

    firstBook.setBookId(firstBookId);
    firstBook.setIsbn(secondBookISBN);
    assertThrows(DuplicatedInstancePropertyException.class,
        () -> catalogService.updateBook(firstBook));

  }

  @Test
  void getLastPublishedBooks_Ok() throws Exception {

    String oldestBookTitle = "Elantris";
    Book oldestBook = Book.builder()
        .isbn("9780765326355")
        .title(oldestBookTitle)
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("This is an Elantris synopsis.")
        .imageLink("https://mock.image.com/elantris.jpg")
        .build();

    String middleBookTitle = "Mistborn";
    Book middleBook = Book.builder()
        .isbn("9788413146975")
        .title(middleBookTitle)
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2006-07-17"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.REDEMPTION_ARC))
        .synopsis("This is a Mistborn synopsis.")
        .imageLink("https://mock.image.com/mistborn.jpg")
        .build();

    String newestBookTitle = "The Way of Kings";
    Book newestBook = Book.builder()
        .isbn("9780765326362")
        .title(newestBookTitle)
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2010-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.THE_CHOSEN_ONE))
        .synopsis("This is a The Way of Kings synopsis.")
        .imageLink("https://mock.image.com/the-way-of-kings.jpg")
        .build();

    catalogService.addBooks(List.of(oldestBook, newestBook, middleBook));

    PageResult<Book> result = catalogService.getLastPublishedBooks(PageRequest.of(0, 3));

    assertEquals(3, result.getItems().size());
    assertEquals(newestBookTitle, result.getItems().get(0).getTitle());
    assertEquals(middleBookTitle, result.getItems().get(1).getTitle());
    assertEquals(oldestBookTitle, result.getItems().get(2).getTitle());

    // Validate the pagination query - multiple pages
    result = catalogService.getLastPublishedBooks(PageRequest.of(0, 2));

    assertEquals(2, result.getItems().size());
    assertTrue(List.of(newestBookTitle, middleBookTitle)
        .containsAll(result.getItems().stream().map(Book::getTitle).toList()));

    assertEquals(3, result.getTotalElements());
    assertEquals(2, result.getTotalPages());

    // Validate the pagination query - get off limit page
    result = catalogService.getLastPublishedBooks(PageRequest.of(2, 2));
    assertEquals(0, result.getItems().size());

  }

  @Test
  void searchBooks_ByKeywords_Ok() throws Exception {

    String firstBookTitle = "Elantris";
    Book firstBook = Book.builder()
        .isbn("9780765326355")
        .title(firstBookTitle)
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("A city of gods falls into darkness.")
        .imageLink("https://mock.image.com/elantris.jpg")
        .build();

    String secondBookTitle = "Mistborn";
    Book secondBook = Book.builder()
        .isbn("9788413146975")
        .title(secondBookTitle)
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2006-07-17"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.REDEMPTION_ARC))
        .synopsis("A crew plans to overthrow an immortal emperor.")
        .imageLink("https://mock.image.com/mistborn.jpg")
        .build();

    String thirdBookTitle = "The Way of Kings";
    Book thirdBook = Book.builder()
        .isbn("9780765326362")
        .title(thirdBookTitle)
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2010-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.THE_CHOSEN_ONE))
        .synopsis("Knights, storms and ancient oaths return.")
        .imageLink("https://mock.image.com/the-way-of-kings.jpg")
        .build();

    catalogService.addBooks(List.of(firstBook, secondBook, thirdBook));

    // Validate keyword "emperor" search
    CatalogSearchFilter filters = CatalogSearchFilter.builder()
        .keywords("emperor")
        .build();

    PageResult<BookHit> result = catalogService.searchBooks(filters, PageRequest.of(0, 10));

    assertEquals(1, result.getItems().size());
    assertEquals(secondBookTitle, result.getItems().getFirst().getBook().getTitle());
    assertEquals("A crew plans to overthrow an immortal <em>emperor</em>.",
        result.getItems().getFirst().getHighlights().getSynopsis());

    String fourthBookTitle = "A Clash of Kings";
    Book fourthBook = Book.builder()
        .isbn("9780553579901")
        .title(fourthBookTitle)
        .authors(List.of("George R.R. Martin"))
        .published(LocalDate.parse("1998-11-16"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.TRAGIC_HERO))
        .synopsis("For when kings clash, the whole land trembles.")
        .imageLink("https://mock.image.com/the-way-of-kings.jpg")
        .build();

    catalogService.addBook(fourthBook);

    // Validate keyword "kings" search
    filters = CatalogSearchFilter.builder()
        .keywords("kings")
        .build();

    result = catalogService.searchBooks(filters, PageRequest.of(0, 10));

    assertEquals(2, result.getItems().size());
    assertTrue(List.of(thirdBookTitle, fourthBookTitle).containsAll(
        result.getItems().stream().map(BookHit::getBook).map(Book::getTitle).toList()));

    // Validate pagination
    result = catalogService.searchBooks(filters, PageRequest.of(1, 1));
    assertEquals(1, result.getItems().size());

    // Validate null values & sorting
    filters = CatalogSearchFilter.builder()
        .keywords(null)
        .authors(null)
        .genres(null)
        .tropes(null)
        .build();

    result = catalogService.searchBooks(filters,
        PageRequest.of(0, 4).withSort(Direction.DESC, BookProps.TITLE));
    assertEquals(4, result.getItems().size());
    assertIterableEquals(List.of(thirdBookTitle, secondBookTitle, firstBookTitle, fourthBookTitle),
        result.getItems().stream().map(BookHit::getBook).map(Book::getTitle).toList());


  }

  @Test
  void searchBooks_ByProps_Ok() throws Exception {

    String firstBookTitle = "Elantris";
    Book firstBook = Book.builder()
        .isbn("9780765326355")
        .title(firstBookTitle)
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("A city of gods falls into darkness.")
        .imageLink("https://mock.image.com/elantris.jpg")
        .build();

    String secondBookTitle = "Mistborn";
    Book secondBook = Book.builder()
        .isbn("9788413146975")
        .title(secondBookTitle)
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2006-07-17"))
        .genres(List.of(Genre.FANTASY, Genre.DYSTOPIAN))
        .tropes(List.of(Trope.REDEMPTION_ARC))
        .synopsis("A crew plans to overthrow an immortal emperor.")
        .imageLink("https://mock.image.com/mistborn.jpg")
        .build();

    String thirdBookTitle = "A Clash of Kings";
    Book thirdBook = Book.builder()
        .isbn("9780553579901")
        .title(thirdBookTitle)
        .authors(List.of("George R.R. Martin"))
        .published(LocalDate.parse("1998-11-16"))
        .genres(List.of(Genre.FANTASY, Genre.WAR))
        .tropes(List.of(Trope.TRAGIC_HERO))
        .synopsis("For when kings clash, the whole land trembles.")
        .imageLink("https://mock.image.com/the-way-of-kings.jpg")
        .build();

    catalogService.addBooks(List.of(firstBook, secondBook, thirdBook));

    // Validate all filters search
    CatalogSearchFilter filters = CatalogSearchFilter.builder()
        .authors(List.of("Brandon Sanderson"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .fromDate(LocalDate.parse("2005-01-01"))
        .toDate(LocalDate.parse("2005-12-31"))
        .build();

    PageResult<BookHit> result = catalogService.searchBooks(filters, PageRequest.of(0, 10));
    assertEquals(1, result.getItems().size());
    assertEquals(1, result.getTotalElements());
    assertEquals(firstBookTitle, result.getItems().getFirst().getBook().getTitle());

    // Validate unique filter search - authors
    filters = CatalogSearchFilter.builder()
        .authors(List.of("George R.R. Martin"))
        .build();

    result = catalogService.searchBooks(filters, PageRequest.of(0, 10));

    assertEquals(1, result.getItems().size());
    assertEquals(1, result.getTotalElements());
    assertEquals(thirdBookTitle, result.getItems().getFirst().getBook().getTitle());

    // Validate unique filter search - genres
    filters = CatalogSearchFilter.builder()
        .genres(List.of(Genre.WAR))
        .build();

    result = catalogService.searchBooks(filters, PageRequest.of(0, 10));

    assertEquals(1, result.getItems().size());
    assertEquals(1, result.getTotalElements());
    assertEquals(thirdBookTitle, result.getItems().getFirst().getBook().getTitle());

    filters = CatalogSearchFilter.builder()
        .genres(List.of(Genre.WAR, Genre.DYSTOPIAN))
        .build();

    result = catalogService.searchBooks(filters, PageRequest.of(0, 10));

    assertEquals(2, result.getItems().size());
    assertEquals(2, result.getTotalElements());
    assertTrue(List.of(secondBookTitle, thirdBookTitle).containsAll(
        result.getItems().stream().map(BookHit::getBook).map(Book::getTitle).toList()));

    // Validate unique filter search - tropes
    filters = CatalogSearchFilter.builder()
        .tropes(List.of(Trope.REDEMPTION_ARC))
        .build();

    result = catalogService.searchBooks(filters, PageRequest.of(0, 10));

    assertEquals(1, result.getItems().size());
    assertEquals(1, result.getTotalElements());
    assertEquals(secondBookTitle, result.getItems().getFirst().getBook().getTitle());

    filters = CatalogSearchFilter.builder()
        .tropes(List.of(Trope.HEROES_JOURNEY, Trope.REDEMPTION_ARC))
        .build();

    result = catalogService.searchBooks(filters, PageRequest.of(0, 10));

    assertEquals(2, result.getItems().size());
    assertEquals(2, result.getTotalElements());
    assertTrue(List.of(firstBookTitle, secondBookTitle).containsAll(
        result.getItems().stream().map(BookHit::getBook).map(Book::getTitle).toList()));

    // Validate unique filter search - from date
    filters = CatalogSearchFilter.builder()
        .fromDate(LocalDate.parse("2005-01-01"))
        .build();

    result = catalogService.searchBooks(filters, PageRequest.of(0, 10));

    assertEquals(2, result.getItems().size());
    assertEquals(2, result.getTotalElements());
    assertTrue(List.of(firstBookTitle, secondBookTitle).containsAll(
        result.getItems().stream()
            .map(BookHit::getBook)
            .map(Book::getTitle)
            .toList()));

    // Validate unique filter search - to date
    filters = CatalogSearchFilter.builder()
        .toDate(LocalDate.parse("2005-12-31"))
        .build();

    result = catalogService.searchBooks(filters, PageRequest.of(0, 10));

    assertEquals(2, result.getItems().size());
    assertEquals(2, result.getTotalElements());
    assertTrue(List.of(firstBookTitle, thirdBookTitle).containsAll(
        result.getItems().stream()
            .map(BookHit::getBook)
            .map(Book::getTitle)
            .toList()));

    // Validate filter search - range from & to date
    filters = CatalogSearchFilter.builder()
        .fromDate(LocalDate.parse("2005-01-01"))
        .toDate(LocalDate.parse("2005-12-31"))
        .build();

    result = catalogService.searchBooks(filters, PageRequest.of(0, 10));

    assertEquals(1, result.getItems().size());
    assertEquals(1, result.getTotalElements());
    assertEquals(firstBookTitle, result.getItems().getFirst().getBook().getTitle());

  }

  @Test
  void autocompleteAuthors_Ok() throws Exception {

    Book firstBook = Book.builder()
        .isbn("9780765326355")
        .title("Elantris")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("A city of gods falls into darkness.")
        .imageLink("https://mock.image.com/elantris.jpg")
        .build();

    Book secondBook = Book.builder()
        .isbn("9780553579901")
        .title("A Clash of Kings")
        .authors(List.of("George R.R. Martin"))
        .published(LocalDate.parse("1998-11-16"))
        .genres(List.of(Genre.FANTASY, Genre.WAR))
        .tropes(List.of(Trope.TRAGIC_HERO))
        .synopsis("For when kings clash, the whole land trembles.")
        .imageLink("https://mock.image.com/a-clash-of-kings.jpg")
        .build();

    catalogService.addBooks(List.of(firstBook, secondBook));

    // Validate prefix search
    List<String> authors = catalogService.autocompleteAuthors("Brandon", 10);

    assertEquals(1, authors.size());
    assertEquals("Brandon Sanderson", authors.getFirst());

    // Validate with typo error
    authors = catalogService.autocompleteAuthors("Brendon", 10);

    assertEquals(1, authors.size());
    assertEquals("Brandon Sanderson", authors.getFirst());

    // Validate prefix null
    authors = catalogService.autocompleteAuthors(null, 10);

    assertEquals(0, authors.size());
    assertTrue(authors.isEmpty());

    // Validate prefix blank
    authors = catalogService.autocompleteAuthors("", 10);

    assertEquals(0, authors.size());
    assertTrue(authors.isEmpty());

  }

  @Test
  void getAuthorBooks_Ok() throws Exception {

    String firstBookTitle = "Elantris";
    Book firstBook = Book.builder()
        .isbn("9780765326355")
        .title(firstBookTitle)
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("A city of gods falls into darkness.")
        .imageLink("https://mock.image.com/elantris.jpg")
        .build();

    String secondBookTitle = "Mistborn";
    Book secondBook = Book.builder()
        .isbn("9788413146975")
        .title(secondBookTitle)
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2006-07-17"))
        .genres(List.of(Genre.FANTASY, Genre.DYSTOPIAN))
        .tropes(List.of(Trope.REDEMPTION_ARC))
        .synopsis("A crew plans to overthrow an immortal emperor.")
        .imageLink("https://mock.image.com/mistborn.jpg")
        .build();

    Book thirdBook = Book.builder()
        .isbn("9780553579901")
        .title("A Clash of Kings")
        .authors(List.of("George R.R. Martin"))
        .published(LocalDate.parse("1998-11-16"))
        .genres(List.of(Genre.FANTASY, Genre.WAR))
        .tropes(List.of(Trope.TRAGIC_HERO))
        .synopsis("For when kings clash, the whole land trembles.")
        .imageLink("https://mock.image.com/a-clash-of-kings.jpg")
        .build();

    catalogService.addBooks(List.of(firstBook, secondBook, thirdBook));

    PageResult<Book> result = catalogService.getAuthorBooks("Brandon Sanderson",
        PageOptions.<BookSort>builder()
            .page(0)
            .size(10)
            .sortProperty(BookSort.PUBLISH_DATE)
            .sortDirection(Direction.ASC)
            .build());

    assertEquals(2, result.getItems().size());
    assertEquals(2, result.getTotalElements());
    assertEquals(1, result.getTotalPages());

    assertEquals(firstBookTitle, result.getItems().get(0).getTitle());
    assertEquals(secondBookTitle, result.getItems().get(1).getTitle());

    result = catalogService.getAuthorBooks("Brandon Sanderson",
        PageOptions.<BookSort>builder()
            .page(0)
            .size(10)
            .sortProperty(BookSort.TITLE)
            .sortDirection(Direction.DESC)
            .build());

    assertEquals(secondBookTitle, result.getItems().get(0).getTitle());
    assertEquals(firstBookTitle, result.getItems().get(1).getTitle());

  }


}

