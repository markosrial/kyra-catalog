package com.kyra.catalogsrv.presentation.rest;

import static com.kyra.catalogsrv.presentation.rest.AuthorizationMixin.ADMIN;
import static com.kyra.catalogsrv.presentation.rest.AuthorizationMixin.USER;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.kyra.catalogsrv.configuration.MessageConfiguration;
import com.kyra.catalogsrv.configuration.security.NoOpSecurityConfig;
import com.kyra.catalogsrv.core.application.services.catalog.CatalogService;
import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookHighlights;
import com.kyra.catalogsrv.core.domain.catalog.BookHit;
import com.kyra.catalogsrv.core.domain.catalog.CatalogSearchFilter;
import com.kyra.catalogsrv.core.domain.catalog.Genre;
import com.kyra.catalogsrv.core.domain.catalog.Trope;
import com.kyra.catalogsrv.core.domain.common.PageOptions;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.BatchLimitExceededException;
import com.kyra.catalogsrv.core.domain.exceptions.DuplicatedInstancePropertyException;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.exceptions.InstancePropertyNotFoundException;
import com.kyra.catalogsrv.i18n.I18NEntityConstants;
import com.kyra.catalogsrv.i18n.I18NPropertyConstants;
import com.kyra.catalogsrv.presentation.rest.dtos.catalog.CatalogMapperImpl;
import com.kyra.catalogsrv.presentation.rest.dtos.common.CommonMapperImpl;
import com.kyra.catalogsrv.presentation.rest.dtos.common.ErrorMapper;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


@WebMvcTest(CatalogController.class)
@Import({CatalogMapperImpl.class, CommonMapperImpl.class, ErrorMapper.class,
    NoOpSecurityConfig.class, MessageConfiguration.class})
@ActiveProfiles("test")
class CatalogControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private CatalogService catalogService;

  @Test
  void getOptions_Ok() throws Exception {

    when(catalogService.getAllGenres())
        .thenReturn(List.of("FANTASY", "WAR"));
    when(catalogService.getAllTropes())
        .thenReturn(List.of("HEROES_JOURNEY", "REDEMPTION_ARC"));

    mockMvc.perform(get("/api/v1/catalog/options")
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
              "genres": [
                "FANTASY",
                "WAR"
              ],
              "tropes": [
                "HEROES_JOURNEY",
                "REDEMPTION_ARC"
              ]
            }
            """));

    mockMvc.perform(get("/api/v1/catalog/options")
            .with(USER))
        .andExpect(status().isOk());

  }

  @Test
  void getOptions_Unauthorized() throws Exception {

    mockMvc.perform(get("/api/v1/catalog/options")
            .with(httpBasic("userx", "no-existent")))
        .andExpect(status().isUnauthorized());

  }

  @Test
  void addNewBook_Ok() throws Exception {

    Book addedBook = Book.builder()
        .bookId("book-id-1")
        .isbn("9780765326355")
        .title("Elantris")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("A city of gods falls into darkness.")
        .imageLink("https://mock.image.com/elantris.jpg")
        .numPages(638)
        .build();

    when(catalogService.addBook(any(Book.class)))
        .thenReturn(addedBook);

    mockMvc.perform(post("/api/v1/catalog/books")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "isbn": "9780765326355",
                  "title": "Elantris",
                  "genres": [
                    "FANTASY"
                  ],
                  "tropes": [
                    "HEROES_JOURNEY"
                  ],
                  "authors": [
                    "Brandon Sanderson"
                  ],
                  "published": "2005-08-31",
                  "synopsis": "A city of gods falls into darkness.",
                  "imageLink": "https://mock.image.com/elantris.jpg",
                  "numPages": 638
                }
                """)
            .with(ADMIN))
        .andExpect(status().isCreated())
        .andExpect(content().json("""
            {
              "id": "book-id-1",
              "isbn": "9780765326355",
              "title": "Elantris",
              "genres": [
                "FANTASY"
              ],
              "tropes": [
                "HEROES_JOURNEY"
              ],
              "authors": [
                "Brandon Sanderson"
              ],
              "published": "2005-08-31",
              "synopsis": "A city of gods falls into darkness.",
              "imageLink": "https://mock.image.com/elantris.jpg",
              "numPages": 638
            }
            """));

  }

  @Test
  void addNewBook_Forbidden() throws Exception {

    mockMvc.perform(post("/api/v1/catalog/books")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "isbn": "9780765326355",
                  "title": "Elantris",
                  "genres": [
                    "FANTASY"
                  ],
                  "tropes": [
                    "HEROES_JOURNEY"
                  ],
                  "authors": [
                    "Brandon Sanderson"
                  ],
                  "published": "2005-08-31",
                  "synopsis": "A city of gods falls into darkness.",
                  "imageLink": "https://mock.image.com/elantris.jpg",
                  "numPages": 638
                }
                """)
            .with(USER))
        .andExpect(status().isForbidden());

  }

  @Test
  void addNewBook_BadRequest() throws Exception {

    mockMvc.perform(post("/api/v1/catalog/books")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}")
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "fieldErrors":[
                   {
                      "field":"title",
                      "message":"must not be blank"
                   },
                   {
                      "field":"genres",
                      "message":"must not be null"
                   },
                   {
                      "field":"tropes",
                      "message":"must not be null"
                   },
                   {
                      "field":"authors",
                      "message":"must not be null"
                   },
                   {
                      "field":"published",
                      "message":"must not be null"
                   },
                   {
                      "field":"synopsis",
                      "message":"must not be null"
                   },
                   {
                      "field":"isbn",
                      "message":"must not be blank"
                   }
                ]
             }
            """));

    mockMvc.perform(post("/api/v1/catalog/books")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                
                {
                  "isbn": "",
                  "title": "",
                  "genres": [],
                  "tropes": [],
                  "authors": [],
                  "published": null,
                  "synopsis": "",
                  "numPages": -100
                }
                """)
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"numPages",
                     "message":"must be greater than or equal to 0"
                  },
                  {
                     "field":"published",
                     "message":"must not be null"
                  },
                  {
                     "field":"genres",
                     "message":"size must be between 1 and 20"
                  },
                  {
                     "field":"authors",
                     "message":"size must be between 1 and 10"
                  },
                  {
                     "field":"isbn",
                     "message":"must not be blank"
                  },
                  {
                     "field":"title",
                     "message":"must not be blank"
                  }
               ]
            }
            """));

  }

  @Test
  void addNewBook_BadRequest_Annotations() throws Exception {

    mockMvc.perform(post("/api/v1/catalog/books")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "isbn": "INVALID_ISBN",
                  "title": "Elantris",
                  "genres": [
                    "INVALID_GENRE"
                  ],
                  "tropes": [
                    "INVALID_TROPE"
                  ],
                  "authors": [
                    "Brandon Sanderson"
                  ],
                  "published": "2005-08-31",
                  "synopsis": "A city of gods falls into darkness.",
                  "imageLink": "https://mock.image.com/elantris.jpg",
                  "numPages": 638
                }
                """)
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "fieldErrors":[
                   {
                      "field":"isbn",
                      "message":"Invalid ISBN-13 format."
                   },
                   {
                      "field":"tropes[]",
                      "message":"Invalid enum value."
                   },
                   {
                      "field":"genres[]",
                      "message":"Invalid enum value."
                   }
                ]
             }
            """));

  }

  @Test
  void addNewBook_Conflict() throws Exception {

    when(catalogService.addBook(any(Book.class)))
        .thenThrow(new DuplicatedInstancePropertyException(I18NEntityConstants.BOOK,
            I18NPropertyConstants.ISBN, "9780765326355"));

    mockMvc.perform(post("/api/v1/catalog/books")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "isbn":"9780765326355",
                   "title":"Elantris",
                   "genres":[
                      "FANTASY"
                   ],
                   "tropes":[
                      "HEROES_JOURNEY"
                   ],
                   "authors":[
                      "Brandon Sanderson"
                   ],
                   "published":"2005-08-31",
                   "synopsis":"A city of gods falls into darkness.",
                   "imageLink":"https://mock.image.com/elantris.jpg",
                   "numPages":638
                }
                """)
            .with(ADMIN))
        .andExpect(status().isConflict())
        .andExpect(content().json("""
            {
              "error":"Book with ISBN '9780765326355' already exists"
            }
            """));

  }

  @Test
  void addBooks_Ok() throws Exception {

    List<Book> addedBooks = List.of(
        Book.builder()
            .bookId("book-id-1")
            .isbn("9780765326355")
            .title("Elantris")
            .authors(List.of("Brandon Sanderson"))
            .published(LocalDate.parse("2005-08-31"))
            .genres(List.of(Genre.FANTASY))
            .tropes(List.of(Trope.HEROES_JOURNEY))
            .synopsis("A city of gods falls into darkness.")
            .imageLink("https://mock.image.com/elantris.jpg")
            .numPages(638)
            .build()
    );

    when(catalogService.addBooks(any()))
        .thenReturn(addedBooks);

    mockMvc.perform(post("/api/v1/catalog/books/batch")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                [
                   {
                      "isbn":"9780765326355",
                      "title":"Elantris",
                      "genres":[
                         "FANTASY"
                      ],
                      "tropes":[
                         "HEROES_JOURNEY"
                      ],
                      "authors":[
                         "Brandon Sanderson"
                      ],
                      "published":"2005-08-31",
                      "synopsis":"A city of gods falls into darkness.",
                      "imageLink":"https://mock.image.com/elantris.jpg",
                      "numPages":638
                   }
                ]
                """)
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
             [
                {
                   "id":"book-id-1",
                   "isbn":"9780765326355",
                   "title":"Elantris",
                   "genres":[
                      "FANTASY"
                   ],
                   "tropes":[
                      "HEROES_JOURNEY"
                   ],
                   "authors":[
                      "Brandon Sanderson"
                   ],
                   "published":"2005-08-31",
                   "synopsis":"A city of gods falls into darkness.",
                   "imageLink":"https://mock.image.com/elantris.jpg",
                   "numPages":638
                }
             ]
            """));

  }

  @Test
  void addBooks_BatchLimitExceeded() throws Exception {

    when(catalogService.addBooks(anyList()))
        .thenThrow(new BatchLimitExceededException(100));

    mockMvc.perform(post("/api/v1/catalog/books/batch")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                [
                   {
                      "isbn":"9780765326355",
                      "title":"Elantris",
                      "genres":[
                         "FANTASY"
                      ],
                      "tropes":[
                         "HEROES_JOURNEY"
                      ],
                      "authors":[
                         "Brandon Sanderson"
                      ],
                      "published":"2005-08-31",
                      "synopsis":"A city of gods falls into darkness.",
                      "imageLink":"https://mock.image.com/elantris.jpg",
                      "numPages":638
                   }
                ]
                """)
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {"error": "Limit of elements to process exceeded (100)"}
            """
        ));

  }

  @Test
  void addBooks_BadRequest() throws Exception {

    mockMvc.perform(post("/api/v1/catalog/books/batch")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                [
                   {
                      "isbn": "",
                      "title": "",
                      "genres": [],
                      "tropes": [],
                      "authors": [],
                      "published": null,
                      "synopsis": "",
                      "numPages": -100
                   }
                ]
                """)
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"addBooks.bookDtos[0].isbn",
                     "message":"must not be blank"
                  },
                  {
                     "field":"addBooks.bookDtos[0].published",
                     "message":"must not be null"
                  },
                  {
                     "field":"addBooks.bookDtos[0].title",
                     "message":"must not be blank"
                  },
                  {
                     "field":"addBooks.bookDtos[0].authors",
                     "message":"size must be between 1 and 10"
                  },
                  {
                     "field":"addBooks.bookDtos[0].numPages",
                     "message":"must be greater than or equal to 0"
                  },
                  {
                     "field":"addBooks.bookDtos[0].genres",
                     "message":"size must be between 1 and 20"
                  }
               ]
            }
            """
        ));

  }

  @Test
  void updateBook_Ok() throws Exception {

    Book updatedBook = Book.builder()
        .bookId("book-id-1")
        .isbn("9780765326355")
        .title("Elantris V2")
        .authors(List.of("Brandon Sanderson", "First Translator"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY, Genre.WAR))
        .tropes(List.of(Trope.HEROES_JOURNEY, Trope.THE_CHOSEN_ONE))
        .synopsis("A city of gods falls into darkness.")
        .imageLink("https://mock.image.com/elantris.jpg")
        .numPages(638)
        .build();

    when(catalogService.updateBook(any(Book.class)))
        .thenReturn(updatedBook);

    mockMvc.perform(put("/api/v1/catalog/books/book-id-1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "isbn":"9780765326355",
                   "title":"Elantris V2",
                   "genres":[
                      "FANTASY",
                      "WAR"
                   ],
                   "tropes":[
                      "HEROES_JOURNEY",
                      "THE_CHOSEN_ONE"
                   ],
                   "authors":[
                      "Brandon Sanderson",
                      "First Translator"
                   ],
                   "published":"2005-08-31",
                   "synopsis":"A city of gods falls into darkness.",
                   "imageLink":"https://mock.image.com/elantris.jpg",
                   "numPages":638
                }
                """)
            .with(ADMIN))
        .andExpect(status().isOk())
        .andExpect(content().json("""
              {
                  "id":"book-id-1",
                  "isbn":"9780765326355",
                  "title":"Elantris V2",
                  "genres":[
                     "FANTASY",
                     "WAR"
                  ],
                  "tropes":[
                     "HEROES_JOURNEY",
                      "THE_CHOSEN_ONE"
                  ],
                  "authors":[
                     "Brandon Sanderson",
                     "First Translator"
                  ],
                  "published":"2005-08-31",
                  "synopsis":"A city of gods falls into darkness.",
                  "imageLink":"https://mock.image.com/elantris.jpg",
                  "numPages":638
              }
            """));

  }

  @Test
  void updateBook_BadRequest() throws Exception {

    mockMvc.perform(put("/api/v1/catalog/books/book-id-1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                   "isbn":"invalid-isbn",
                   "title":"",
                   "genres":[],
                   "tropes":[],
                   "authors":[],
                   "published":null,
                   "synopsis":"",
                   "numPages":-1
                }
                """)
            .with(ADMIN))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
              {
                  "fieldErrors":[
                     {
                        "field":"published",
                        "message":"must not be null"
                     },
                     {
                        "field":"genres",
                        "message":"size must be between 1 and 20"
                     },
                     {
                        "field":"isbn",
                        "message":"Invalid ISBN-13 format."
                     },
                     {
                        "field":"numPages",
                        "message":"must be greater than or equal to 0"
                     },
                     {
                        "field":"title",
                        "message":"must not be blank"
                     },
                     {
                        "field":"authors",
                        "message":"size must be between 1 and 10"
                     }
                  ]
               }
            """));

  }

  @Test
  void updateBook_Conflict() throws Exception {

    when(catalogService.updateBook(any(Book.class)))
        .thenThrow(new DuplicatedInstancePropertyException(I18NEntityConstants.BOOK,
            I18NPropertyConstants.ISBN, "9780765326355"));

    mockMvc.perform(put("/api/v1/catalog/books/book-id-1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                  {
                     "id":"book-id-1",
                     "isbn":"9780765326355",
                     "title":"Elantris",
                     "genres":[
                        "FANTASY"
                     ],
                     "tropes":[
                        "HEROES_JOURNEY"
                     ],
                     "authors":[
                        "Brandon Sanderson"
                     ],
                     "published":"2005-08-31",
                     "synopsis":"A city of gods falls into darkness.",
                     "imageLink":"https://mock.image.com/elantris.jpg",
                     "numPages":638
                  }
                """)
            .with(ADMIN))
        .andExpect(status().isConflict())
        .andExpect(content().json("""
            {
              "error":"Book with ISBN '9780765326355' already exists"
            }
            """));

  }

  @Test
  void updateBook_NotFound() throws Exception {

    when(catalogService.updateBook(any(Book.class)))
        .thenThrow(new InstanceNotFoundException(I18NEntityConstants.BOOK, "book-id-1"));

    mockMvc.perform(put("/api/v1/catalog/books/book-id-1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                  {
                     "id":"book-id-1",
                     "isbn":"9780765326355",
                     "title":"Elantris",
                     "genres":[
                        "FANTASY"
                     ],
                     "tropes":[
                        "HEROES_JOURNEY"
                     ],
                     "authors":[
                        "Brandon Sanderson"
                     ],
                     "published":"2005-08-31",
                     "synopsis":"A city of gods falls into darkness.",
                     "imageLink":"https://mock.image.com/elantris.jpg",
                     "numPages":638
                  }
                """)
            .with(ADMIN))
        .andExpect(status().isNotFound())
        .andExpect(content().json("""
            {
              "error": "No Book found with key 'book-id-1'"
            }
            """));

  }


  @Test
  void getBookDetails_Ok() throws Exception {

    Book book = Book.builder()
        .bookId("book-id-1")
        .isbn("9780765326355")
        .title("Elantris")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("A city of gods falls into darkness.")
        .imageLink("https://mock.image.com/elantris.jpg")
        .numPages(638)
        .build();

    when(catalogService.getBook("book-id-1"))
        .thenReturn(book);

    mockMvc.perform(get("/api/v1/catalog/books/book-id-1")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
                    {
                      "id":"book-id-1",
                      "isbn":"9780765326355",
                      "title":"Elantris",
                      "genres":[
                         "FANTASY"
                      ],
                      "tropes":[
                         "HEROES_JOURNEY"
                      ],
                      "authors":[
                         "Brandon Sanderson"
                      ],
                      "published":"2005-08-31",
                      "synopsis":"A city of gods falls into darkness.",
                      "imageLink":"https://mock.image.com/elantris.jpg",
                      "numPages":638
                   }
            """));

  }

  @Test
  void getBookDetails_NotFound() throws Exception {

    when(catalogService.getBook("book-id-1"))
        .thenThrow(new InstanceNotFoundException(I18NEntityConstants.BOOK, "book-id-1"));

    mockMvc.perform(get("/api/v1/catalog/books/book-id-1")
            .with(USER))
        .andExpect(status().isNotFound());

  }

  @Test
  void getBookByISBN_Ok() throws Exception {

    Book book = Book.builder()
        .bookId("book-id-1")
        .isbn("9780765326355")
        .title("Elantris")
        .authors(List.of("Brandon Sanderson"))
        .published(LocalDate.parse("2005-08-31"))
        .genres(List.of(Genre.FANTASY))
        .tropes(List.of(Trope.HEROES_JOURNEY))
        .synopsis("A city of gods falls into darkness.")
        .imageLink("https://mock.image.com/elantris.jpg")
        .numPages(638)
        .build();

    when(catalogService.getBookByISBN("9780765326355"))
        .thenReturn(book);

    mockMvc.perform(get("/api/v1/catalog/books/isbn/9780765326355")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
                    {
                      "id":"book-id-1",
                      "isbn":"9780765326355",
                      "title":"Elantris",
                      "genres":[
                         "FANTASY"
                      ],
                      "tropes":[
                         "HEROES_JOURNEY"
                      ],
                      "authors":[
                         "Brandon Sanderson"
                      ],
                      "published":"2005-08-31",
                      "synopsis":"A city of gods falls into darkness.",
                      "imageLink":"https://mock.image.com/elantris.jpg",
                      "numPages":638
                   }
            """));

  }

  @Test
  void getBookByISBN_NotFound() throws Exception {

    when(catalogService.getBookByISBN("no-existent-isbn"))
        .thenThrow(new InstancePropertyNotFoundException(I18NEntityConstants.BOOK,
            I18NPropertyConstants.ISBN, "no-existent-isbn"));

    mockMvc.perform(get("/api/v1/catalog/books/isbn/no-existent-isbn")
            .with(USER))
        .andExpect(status().isNotFound())
        .andExpect(content().json("""
            {
               "error":"No Book with ISBN 'no-existent-isbn'"
            }
            """));

  }

  @Test
  void lastPublishedBooks_Ok() throws Exception {

    PageResult<Book> lastBooks = PageResult.<Book>builder()
        .items(List.of(
            Book.builder()
                .bookId("book-id-1").isbn("9780765326355").title("Elantris")
                .authors(List.of("Brandon Sanderson")).published(LocalDate.parse("2005-08-31"))
                .genres(List.of(Genre.FANTASY)).tropes(List.of(Trope.HEROES_JOURNEY))
                .synopsis("A city of gods falls into darkness.")
                .imageLink("https://mock.image.com/elantris.jpg")
                .numPages(638).build()))
        .pageNumber(0).pageSize(20).totalElements(1).totalPages(1).build();

    when(catalogService.getLastPublishedBooks(any(PageRequest.class)))
        .thenReturn(lastBooks);

    mockMvc.perform(get("/api/v1/catalog/books/last-published")
            .param("page", "0")
            .param("size", "20")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "items":[
                  {
                     "id":"book-id-1",
                     "isbn":"9780765326355",
                     "title":"Elantris",
                     "genres":[
                        "FANTASY"
                     ],
                     "tropes":[
                        "HEROES_JOURNEY"
                     ],
                     "authors":[
                        "Brandon Sanderson"
                     ],
                     "published":"2005-08-31",
                     "synopsis":"A city of gods falls into darkness.",
                     "imageLink":"https://mock.image.com/elantris.jpg",
                     "numPages":638
                  }
               ],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":1,
               "totalPages":1
            }
            """));

    // Empty result
    when(catalogService.getLastPublishedBooks(any(PageRequest.class)))
        .thenReturn(
            PageResult.<Book>builder().items(List.of()).pageNumber(0).pageSize(20).totalElements(0)
                .totalPages(0).build());

    mockMvc.perform(get("/api/v1/catalog/books/last-published")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
                {
                   "items":[],
                   "pageNumber":0,
                   "pageSize":20,
                   "totalElements":0,
                   "totalPages":0
                }
            """));

  }

  @Test
  void lastPublishedBooks_BadRequest() throws Exception {

    mockMvc.perform(get("/api/v1/catalog/books/last-published")
            .param("page", "invalid")
            .param("size", "20")
            .with(httpBasic("user", "user")))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "error":"Method parameter 'page': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
             }
            """));

    mockMvc.perform(get("/api/v1/catalog/books/last-published")
            .param("page", "1")
            .param("size", "invalid")
            .with(httpBasic("user", "user")))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
                "error":"Method parameter 'size': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
             }
            """));

    mockMvc.perform(get("/api/v1/catalog/books/last-published")
            .param("page", "-1")
            .param("size", "0")
            .with(httpBasic("user", "user")))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"lastPublishedBooks.page",
                     "message":"must be greater than or equal to 0"
                  },
                  {
                     "field":"lastPublishedBooks.size",
                     "message":"must be greater than 0"
                  }
               ]
            }
            """));

  }


  @Test
  void searchBooks_Ok() throws Exception {

    // No highlight content
    PageResult<BookHit> searchResult = PageResult.<BookHit>builder()
        .items(List.of(
            BookHit.builder()
                .book(Book.builder()
                    .bookId("book-id-1").isbn("9780765326355").title("Elantris")
                    .authors(List.of("Brandon Sanderson")).published(LocalDate.parse("2005-08-31"))
                    .genres(List.of(Genre.FANTASY)).tropes(List.of(Trope.HEROES_JOURNEY))
                    .synopsis("A city of gods falls into darkness.")
                    .imageLink("https://mock.image.com/elantris.jpg")
                    .numPages(638).build())
                .highlights(null)
                .build()
        ))
        .pageNumber(0).pageSize(20).totalElements(1).totalPages(1).build();

    when(catalogService.searchBooks(any(CatalogSearchFilter.class), any(PageRequest.class)))
        .thenReturn(searchResult);

    mockMvc.perform(post("/api/v1/catalog/books/search")
            .contentType(MediaType.APPLICATION_JSON)
            // Empty content should use default pagination
            .content("{}")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "items":[
                  {
                     "id":"book-id-1",
                     "isbn":"9780765326355",
                     "title":"Elantris",
                     "genres":[
                        "FANTASY"
                     ],
                     "tropes":[
                        "HEROES_JOURNEY"
                     ],
                     "authors":[
                        "Brandon Sanderson"
                     ],
                     "published":"2005-08-31",
                     "synopsis":"A city of gods falls into darkness.",
                     "imageLink":"https://mock.image.com/elantris.jpg",
                     "numPages":638
                  }
               ],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":1,
               "totalPages":1
            }
            """));

    // Result search with highlight content
    BookHighlights highlights = new BookHighlights();
    highlights.setTitle("<em>Elantris</em>");
    highlights.setSynopsis("A city of gods <em>falls</em> into darkness.");

    searchResult = PageResult.<BookHit>builder()
        .items(List.of(
            BookHit.builder()
                .book(Book.builder()
                    .bookId("book-id-1").isbn("9780765326355").title("Elantris")
                    .authors(List.of("Brandon Sanderson")).published(LocalDate.parse("2005-08-31"))
                    .genres(List.of(Genre.FANTASY)).tropes(List.of(Trope.HEROES_JOURNEY))
                    .synopsis("A city of gods falls into darkness.")
                    .imageLink("https://mock.image.com/elantris.jpg")
                    .numPages(638).build())
                .highlights(highlights)
                .build()
        ))
        .pageNumber(1).pageSize(10).totalElements(1).totalPages(1).build();

    when(catalogService.searchBooks(any(CatalogSearchFilter.class), any(PageRequest.class)))
        .thenReturn(searchResult);

    mockMvc.perform(post("/api/v1/catalog/books/search")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "pageRequest":{
                    "page":1,
                    "size":10
                  }
                }
                """)
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
                "items":[
                   {
                      "id":"book-id-1",
                      "isbn":"9780765326355",
                      "title":"Elantris",
                      "genres":[
                         "FANTASY"
                      ],
                      "tropes":[
                         "HEROES_JOURNEY"
                      ],
                      "authors":[
                         "Brandon Sanderson"
                      ],
                      "published":"2005-08-31",
                      "synopsis":"A city of gods falls into darkness.",
                      "imageLink":"https://mock.image.com/elantris.jpg",
                      "numPages":638,
                      "highlights":{
                         "title":"<em>Elantris</em>",
                         "synopsis":"A city of gods <em>falls</em> into darkness."
                      }
                   }
                ],
                "pageNumber":1,
                "pageSize":10,
                "totalElements":1,
                "totalPages":1
             }
            """));

    // Empty results
    searchResult = PageResult.<BookHit>builder()
        .items(List.of()).pageNumber(0).pageSize(20).totalElements(0).totalPages(0).build();

    when(catalogService.searchBooks(any(CatalogSearchFilter.class), any(PageRequest.class)))
        .thenReturn(searchResult);

    mockMvc.perform(post("/api/v1/catalog/books/search")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "pageRequest":{
                    "page":0,
                    "size":20
                  }
                }
                """)
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "items":[],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":0,
               "totalPages":0
            }
            """));

  }

  @Test
  void searchBooks_BadRequest() throws Exception {

    mockMvc.perform(post("/api/v1/catalog/books/search")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "authors": [""],
                  "genres": ["INVALID_GENRE"],
                  "tropes": ["INVALID_TROPE"],
                  "pageRequest":{
                    "page": -1,
                    "size": -1
                  }
                }
                """)
            .with(httpBasic("user", "user")))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"pageRequest.page",
                     "message":"must be greater than or equal to 0"
                  },
                  {
                     "field":"pageRequest.size",
                     "message":"must be greater than 0"
                  },
                  {
                     "field":"authors[0]",
                     "message":"must not be blank"
                  },
                  {
                     "field":"genres[0]",
                     "message":"Invalid enum value."
                  },
                  {
                     "field":"tropes[0]",
                     "message":"Invalid enum value."
                  }
               ]
            }
            """));

  }

  @Test
  void getAuthorNames_Ok() throws Exception {

    when(catalogService.autocompleteAuthors("Bra", 10))
        .thenReturn(List.of("Brandon Sanderson", "Bradbury Ray"));

    mockMvc.perform(get("/api/v1/catalog/authors/autocomplete")
            .param("prefixName", "Bra")
            .param("size", "10")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            [
              "Brandon Sanderson",
              "Bradbury Ray"
            ]
            """));

    // Validate empty
    when(catalogService.autocompleteAuthors("Bra", 10))
        .thenReturn(List.of());

    mockMvc.perform(get("/api/v1/catalog/authors/autocomplete")
            .param("prefixName", "Bra")
            .param("size", "10")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            []
            """));

  }

  @Test
  void getAuthorNames_BadRequest() throws Exception {

    mockMvc.perform(get("/api/v1/catalog/authors/autocomplete")
            .param("size", "10")
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "error":"Required request parameter 'prefixName' for method parameter type String is not present"
            }
            """));

    mockMvc.perform(get("/api/v1/catalog/authors/autocomplete")
            .param("prefixName", "Bra")
            .param("size", "-1")
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"getAuthorNames.size",
                     "message":"must be greater than 0"
                  }
               ]
            }
            """));

  }

  @Test
  void getAuthorBooks_Ok() throws Exception {

    PageResult<Book> authorBooks = PageResult.<Book>builder()
        .items(List.of(
            Book.builder()
                .bookId("book-id-1").isbn("9780765326355").title("Elantris")
                .authors(List.of("Brandon Sanderson")).published(LocalDate.parse("2005-08-31"))
                .genres(List.of(Genre.FANTASY)).tropes(List.of(Trope.HEROES_JOURNEY))
                .synopsis("A city of gods falls into darkness.")
                .imageLink("https://mock.image.com/elantris.jpg")
                .numPages(638).build()))
        .pageNumber(0).pageSize(20).totalElements(1).totalPages(1).build();

    when(catalogService.getAuthorBooks(eq("Brandon Sanderson"), any(PageOptions.class)))
        .thenReturn(authorBooks);

    mockMvc.perform(get("/api/v1/catalog/books/author/Brandon Sanderson")
            .param("page", "0")
            .param("size", "20")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "items":[
                  {
                     "id":"book-id-1",
                     "isbn":"9780765326355",
                     "title":"Elantris",
                     "genres":[
                        "FANTASY"
                     ],
                     "tropes":[
                        "HEROES_JOURNEY"
                     ],
                     "authors":[
                        "Brandon Sanderson"
                     ],
                     "published":"2005-08-31",
                     "synopsis":"A city of gods falls into darkness.",
                     "imageLink":"https://mock.image.com/elantris.jpg",
                     "numPages":638
                  }
               ],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":1,
               "totalPages":1
            }
            """));

    authorBooks = PageResult.<Book>builder()
        .items(List.of())
        .pageNumber(0).pageSize(20).totalElements(0).totalPages(0).build();

    when(catalogService.getAuthorBooks(eq("Juan López"), any(PageOptions.class)))
        .thenReturn(authorBooks);

    mockMvc.perform(get("/api/v1/catalog/books/author/Juan López")
            .param("page", "0")
            .param("size", "20")
            .with(USER))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            {
               "items":[],
               "pageNumber":0,
               "pageSize":20,
               "totalElements":0,
               "totalPages":0
            }
            """));

  }

  @Test
  void getAuthorBooks_BadRequest() throws Exception {

    mockMvc.perform(get("/api/v1/catalog/books/author/Brandon Sanderson")
            .param("page", "invalid")
            .param("size", "20")
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
              "error":"Method parameter 'page': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
            }
            """));

    mockMvc.perform(get("/api/v1/catalog/books/author/Brandon Sanderson")
            .param("page", "0")
            .param("size", "invalid")
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
             {
              "error":"Method parameter 'size': Failed to convert value of type 'java.lang.String' to required type 'int'; For input string: \\"invalid\\""
            }
            """));

    mockMvc.perform(get("/api/v1/catalog/books/author/Brandon Sanderson")
            .param("page", "-1")
            .param("size", "0")
            .with(USER))
        .andExpect(status().isBadRequest())
        .andExpect(content().json("""
            {
               "fieldErrors":[
                  {
                     "field":"getAuthorBooks.page",
                     "message":"must be greater than or equal to 0"
                  },
                  {
                     "field":"getAuthorBooks.size",
                     "message":"must be greater than 0"
                  }
               ]
            }
            """));

  }

}