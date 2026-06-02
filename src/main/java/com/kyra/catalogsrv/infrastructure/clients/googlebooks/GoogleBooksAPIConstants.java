package com.kyra.catalogsrv.infrastructure.clients.googlebooks;

public class GoogleBooksAPIConstants {

  public static final String FILTER_CONCAT_DELIMITER = "+";

  public static final String API_KEY = "key";

  /* Routes */

  public static final String VOLUMES_PATH = "/volumes";


  /* Query filtering */

  public static final String QUERY_PARAM = "q";

  public static final String QUERY_TITLE_FILTER = "intitle:";

  public static final String QUERY_ISBN_FILTER = "isbn:";

  public static final String QUERY_AUTHOR_FILTER = "inauthor:";

  public static final String QUERY_SUBJECT_FILTER = "subject:";

  /* Additional search options */

  public static final String LANG_PARAM = "langRestrict";

  public static final String PRINT_TYPE_PARAM = "printType";

  public static final String PRINT_TYPE_BOOKS = "books";

  public static final String PAGINATION_START = "startIndex";

  public static final String PAGINATION_SIZE = "maxResults ";

  private GoogleBooksAPIConstants() {
  }

}
