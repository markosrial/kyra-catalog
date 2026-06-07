package com.kyra.catalogsrv.core.domain.common;

import static org.junit.jupiter.api.Assertions.*;

import com.kyra.catalogsrv.core.domain.catalog.BookSort;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;

class PageOptionsTest {

  @Test
  void pageOptions_Blank() {

    PageOptions option = PageOptions.builder().build();
    assertEquals(0, option.getPage());
    assertEquals(0, option.getSize());
    assertNull(option.getSortDirection());
    assertNull(option.getSortProperty());

  }

  @Test
  void pageOptionsToPageable_Ok() {

    PageOptions option = PageOptions.<BookSort>builder()
        .page(1)
        .size(10)
        .sortDirection(Direction.DESC)
        .sortProperty(BookSort.TITLE)
        .build();

    Pageable  pageable = option.toPageable();

    assertEquals(1, pageable.getPageNumber());
    assertEquals(10, pageable.getPageSize());
    assertFalse(pageable.getSort().isUnsorted());
    assertEquals(Sort.by(Direction.DESC, BookSort.TITLE.getPropertyName()), pageable.getSort());

    option = PageOptions.<BookSort>builder()
        .page(2)
        .size(20)
        .build();

    pageable = option.toPageable();

    assertEquals(2, pageable.getPageNumber());
    assertEquals(20, pageable.getPageSize());
    assertTrue(pageable.getSort().isUnsorted());
    assertEquals(Sort.unsorted(), pageable.getSort());

  }

}