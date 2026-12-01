package uz.inha.library.common.exception;

/** So'ralgan kitob / a'zo / yozuv topilmadi. */
public class NotFoundException extends LibraryException {
    public NotFoundException(String what, int id) {
        super(what + " topilmadi (id=" + id + ")");
    }
}
