package com.kyra.catalogsrv.core.application.services.retrieval;

import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.catalog.Genre;
import com.kyra.catalogsrv.core.domain.catalog.Trope;
import com.kyra.catalogsrv.core.domain.common.IdGeneratorUtils;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.core.domain.retrieval.PluginSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.RetrievalTask;
import com.kyra.catalogsrv.core.domain.retrieval.TaskStatus;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

public class BookRetrievalTaskMixin {


  public static RetrievalTask createRetrievalTaskSample(PluginSearchParams searchParams) {

    RetrievalTask task = RetrievalTask.builder()
        .id(IdGeneratorUtils.randomUUIDString())
        .status(TaskStatus.REGISTERED)
        .params(searchParams)
        .totalNewBooks(0)
        .totalRetrievedBooks(0)
        .createdAt(OffsetDateTime.now(ZoneOffset.UTC))
        .build();

    return task;

  }

  public static BookDraft createBookDraftSample(int number) {
    BookDraft draft = new BookDraft();
    Book book = Book.builder()
        .isbn(String.valueOf(9781000000000L + number))
        .title("Book title")
        .authors(List.of("Sample Author"))
        .published(LocalDate.parse("2023-01-01").plusDays(number))
        .genres(List.of(Genre.FANTASY, Genre.ADVENTURE))
        .tropes(List.of(Trope.REVENGE))
        .numPages(100 + number)
        .imageLink("https://mock.image.com/cover.jpg")
        .synopsis("This is a sample synopsis.")
        .build();
    draft.setSource(BookSourcePlugin.GOOGLE);
    draft.setBook(book);
    return draft;
  }

}
