package com.kyra.catalogsrv.infrastructure.clients.googlebooks;

public class GoogleBooksAPIClientMixin {

  public static final String SAMPLE_SEARCH = """
        {
          "kind": "books#volumes",
          "totalItems": 1000000,
          "items": [
              {
                  "kind": "books#volume",
                  "id": "AAa5bbCCCDDE",
                  "etag": "0aBB15cCdD0",
                  "selfLink": "https://www.googleapis.com/books/v1/volumes/AAa5bbCCCDDE",
                  "volumeInfo": {
                      "title": "Harry Potter and the Philosopher's Stone",
                      "authors": [
                          "J.K. Rowling"
                      ],
                      "publisher": "Mockiter",
                      "publishedDate": "2023-01-10",
                      "description": "Harry Potter has never even heard of Hogwarts when the letters start dropping on the doormat at number four, Privet Drive.",
                      "industryIdentifiers": [
                          {
                              "type": "ISBN_10",
                              "identifier": "9781408855652"
                          },
                          {
                              "type": "ISBN_13",
                              "identifier": "978-1408855652"
                          }
                      ],
                      "readingModes": {
                          "text": false,
                          "image": false
                      },
                      "pageCount": 352,
                      "printType": "BOOK",
                      "categories": [
                          "Fantasy"
                      ],
                      "maturityRating": "NOT_MATURE",
                      "allowAnonLogging": false,
                      "contentVersion": "preview-1.0.0",
                      "panelizationSummary": {
                          "containsEpubBubbles": false,
                          "containsImageBubbles": false
                      },
                      "imageLinks": {
                          "smallThumbnail": "http://books.google.com/books/content?id=AAa5bbCCCDDE&printsec=frontcover&img=1&zoom=5&source=gbs_api",
                          "thumbnail": "http://books.google.com/books/content?id=AAa5bbCCCDDE&printsec=frontcover&img=1&zoom=1&source=gbs_api"
                      },
                      "language": "en",
                      "previewLink": "http://books.google.es/books?id=AAa5bbCCCDDE&hl=&as_pt=BOOKS&cd=1&source=gbs_api",
                      "infoLink": "http://books.google.es/books?id=AAa5bbCCCDDE&hl=&as_pt=BOOKS&source=gbs_api",
                      "canonicalVolumeLink": "https://books.google.com/books/about/Harry_Potter_1.html?hl=&id=AAa5bbCCCDDE"
                  },
                  "saleInfo": {
                      "country": "EN",
                      "saleability": "FOR_SALE",
                      "isEbook": false
                  },
                  "accessInfo": {
                      "country": "EN",
                      "viewability": "NO_PAGES",
                      "embeddable": false,
                      "publicDomain": false,
                      "textToSpeechPermission": "ALLOWED",
                      "epub": {
                          "isAvailable": false
                      },
                      "pdf": {
                          "isAvailable": false
                      },
                      "webReaderLink": "http://play.google.com/books/reader?id=AAa5bbCCCDDE&hl=&as_pt=BOOKS&source=gbs_api",
                      "accessViewStatus": "NONE",
                      "quoteSharingAllowed": false
                  },
                  "searchInfo": {
                      "textSnippet": "This is a mock snippet."
                  }
              }
          ]
        }
      """;

  public static final String EMPTY_SEARCH = """
        {
          "kind": "books#volumes",
          "totalItems": 0,
          "items": []
        }
      """;

  public static final String MISSING_ITEMS = """
        {
          "kind": "books#volumes",
          "totalItems": 0
        }
      """;

}
