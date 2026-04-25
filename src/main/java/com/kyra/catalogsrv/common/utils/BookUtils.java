package com.kyra.catalogsrv.common.utils;

import java.util.regex.Pattern;

public class BookUtils {

  public static final Pattern ISBN13_PATTERN = Pattern.compile(
      "^(?=[0-9]{13}$|(?=(?:[0-9]+[- ]){4})[- 0-9]{17}$)" +
          "97[89][- ]?[0-9]{1,5}[- ]?[0-9]+[- ]?[0-9]+[- ]?[0-9]$"
  );

  private BookUtils() {
  }

  public static String normalizeISBN(final String rawISBN) {

    if (rawISBN == null || rawISBN.isBlank()) {
      return null;
    }
    // Remove every character that is not a digit or the letter 'X'
    return rawISBN.replaceAll("[^0-9X]", "");
  }

}
