package uz.inha.library.common.exception;

/** Kiritilgan ma'lumot noto'g'ri (bo'sh maydon, noto'g'ri format ...). */
public class ValidationException extends LibraryException {
    public ValidationException(String message) {
        super(message);
    }
}
