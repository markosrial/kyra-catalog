package com.kyra.catalogsrv.core.application.services.retrieval;

import com.kyra.catalogsrv.core.domain.catalog.Book;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.catalog.Genre;
import com.kyra.catalogsrv.core.domain.catalog.Trope;
import com.kyra.catalogsrv.core.domain.retrieval.BookDraft;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.GoogleVolumeDto;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.ImageLinks;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.IndustryIdentifier;
import com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos.VolumeInfo;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos.HardcoverBookDto;
import com.kyra.catalogsrv.infrastructure.clients.hardcover.dtos.HardcoverImage;
import java.util.List;

public class BookRetrievalMixin {


  public static BookDraft createBookDraftSample(String isbn, String title) {

    BookDraft draft = new BookDraft();
    draft.setSource(BookSourcePlugin.GOOGLE);
    draft.setRetrievalTask("task-1");

    Book book = new Book();
    book.setIsbn(isbn);
    book.setTitle(title);
    book.setAuthors(List.of("Sample Author"));
    book.setSynopsis("This is a mock synopsis.");
    book.setNumPages(250);
    book.setGenres(List.of(Genre.FANTASY, Genre.ADVENTURE));
    book.setTropes(List.of(Trope.EPIC_BATTLE, Trope.HEROES_JOURNEY));

    draft.setBook(book);
    return draft;

  }

  public static GoogleVolumeDto createGoogleVolumeSample(String isbn, String title) {
    GoogleVolumeDto googleVolume = new GoogleVolumeDto();
    googleVolume.setSelfLink("http://self-link");
    VolumeInfo volumeInfo = new VolumeInfo();
    volumeInfo.setTitle(title);
    volumeInfo.setAuthors(List.of("Google Author"));
    volumeInfo.setPublishedDate("2021-01-01");
    volumeInfo.setDescription("This is a Google Book mock description.");
    IndustryIdentifier id1 = new IndustryIdentifier(IndustryIdentifier.ISBN_13_TYPE, isbn);
    volumeInfo.setIndustryIdentifiers(List.of(id1));
    volumeInfo.setPageCount(300);
    ImageLinks imageLinks = new ImageLinks();
    imageLinks.setThumbnail("http://image.thumbnail");
    volumeInfo.setImageLinks(imageLinks);
    googleVolume.setVolumeInfo(volumeInfo);
    return googleVolume;
  }

  public static HardcoverBookDto createHardcoverBookSample(String isbn, String title) {
    HardcoverBookDto hardcoverBook = new HardcoverBookDto();
    hardcoverBook.setTitle(title);
    hardcoverBook.setDescription("This is a Hardcover mock description.");
    hardcoverBook.setIsbns(List.of(isbn));
    hardcoverBook.setAuthorNames(List.of("Hardcover Author"));
    hardcoverBook.setReleaseDate("2021-02-02");
    hardcoverBook.setPages(400);
    HardcoverImage image = new HardcoverImage();
    image.setUrl("http://hardcover.image");
    hardcoverBook.setImage(image);
    return hardcoverBook;
  }

}
