package com.kyra.catalogsrv.configuration.security;

public class UserPermissions {

  public static final String READ_CATALOG = "read_catalog";

  public static final String MANAGE_CATALOG = "manage_catalog";

  public static final String READ_RETRIEVAL_TASKS = "read_retrieval_tasks";

  public static final String MANAGE_RETRIEVAL_TASKS = "manage_retrieval_tasks";

  public static final String EXECUTE_RETRIEVAL_TASKS = "execute_retrieval_tasks";

  public static final String QUERY_EXTERNAL_SOURCE_BOOKS = "query_external_source_books";

  public static final String READ_BOOK_DRAFTS = "read_book_drafts";

  public static final String MANAGE_BOOK_DRAFTS = "manage_book_drafts";

  public static final String MANAGE_MY_TRACKERS = "manage_my_trackers";

  private UserPermissions() {
  }

}
