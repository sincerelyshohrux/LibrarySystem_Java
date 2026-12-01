package uz.inha.library.common.exception;

/** Kitobning bo'sh nusxasi qolmagan. */
public class BookNotAvailableException extends LibraryException {
    public BookNotAvailableException(String title) {
        super("\"" + title + "\" kitobining bo'sh nusxasi qolmagan");
    }
}
