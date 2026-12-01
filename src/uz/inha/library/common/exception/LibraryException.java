package uz.inha.library.common.exception;

/** Loyihadagi barcha o'zimizning xatolar uchun asosiy klass (checked). */
public class LibraryException extends Exception {
    public LibraryException(String message) {
        super(message);
    }

    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}
