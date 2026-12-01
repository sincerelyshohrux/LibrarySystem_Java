package uz.inha.library.common.exception;

/** Login yoki parol noto'g'ri. */
public class AuthenticationException extends LibraryException {
    public AuthenticationException() {
        super("Login yoki parol noto'g'ri");
    }
}
