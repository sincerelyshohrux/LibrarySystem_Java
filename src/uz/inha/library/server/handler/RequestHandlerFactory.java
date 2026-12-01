package uz.inha.library.server.handler;

import uz.inha.library.common.exception.LibraryException;
import uz.inha.library.common.model.Book;
import uz.inha.library.common.model.Member;
import uz.inha.library.common.model.User;
import uz.inha.library.common.net.IssueData;
import uz.inha.library.common.net.LoginData;
import uz.inha.library.common.net.RequestType;
import uz.inha.library.common.net.ServerEvent;
import uz.inha.library.server.service.LibraryService;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * FACTORY pattern: so'rov turiga qarab mos RequestHandler'ni qaytaradi.
 * Yangi so'rov qo'shish uchun faqat shu yerga bitta qator qo'shiladi.
 */
public class RequestHandlerFactory {

    /** Faqat ADMIN bajara oladigan so'rovlar. */
    private static final Set<RequestType> ADMIN_ONLY = EnumSet.of(
            RequestType.DELETE_BOOK, RequestType.DELETE_MEMBER);

    private final Map<RequestType, RequestHandler> handlers = new EnumMap<>(RequestType.class);

    public RequestHandlerFactory(LibraryService s) {
        handlers.put(RequestType.LOGIN, (req, session) -> {
            LoginData d = (LoginData) req.getPayload();
            User user = s.login(d.getUsername(), d.getPassword());
            session.setUser(user);
            return user;
        });

        handlers.put(RequestType.GET_STATS, (req, session) -> s.getStats());
        handlers.put(RequestType.GET_BOOKS, (req, session) -> new ArrayList<>(s.getBooks()));
        handlers.put(RequestType.SEARCH_BOOKS, (req, session) ->
                new ArrayList<>(s.searchBooks((String) req.getPayload())));
        handlers.put(RequestType.ADD_BOOK, (req, session) -> s.addBook((Book) req.getPayload()));
        handlers.put(RequestType.UPDATE_BOOK, (req, session) -> s.updateBook((Book) req.getPayload()));
        handlers.put(RequestType.DELETE_BOOK, (req, session) -> {
            s.deleteBook((Integer) req.getPayload());
            return null;
        });

        handlers.put(RequestType.GET_MEMBERS, (req, session) -> new ArrayList<>(s.getMembers()));
        handlers.put(RequestType.ADD_MEMBER, (req, session) -> s.addMember((Member) req.getPayload()));
        handlers.put(RequestType.UPDATE_MEMBER, (req, session) -> s.updateMember((Member) req.getPayload()));
        handlers.put(RequestType.DELETE_MEMBER, (req, session) -> {
            s.deleteMember((Integer) req.getPayload());
            return null;
        });

        handlers.put(RequestType.GET_LOANS, (req, session) -> new ArrayList<>(s.getLoans()));
        handlers.put(RequestType.ISSUE_BOOK, (req, session) -> {
            IssueData d = (IssueData) req.getPayload();
            return s.issueBook(d.getBookId(), d.getMemberId(), d.getDays());
        });
        handlers.put(RequestType.RETURN_BOOK, (req, session) -> s.returnBook((Integer) req.getPayload()));
    }

    /** So'rov turi uchun handler qaytaradi; ruxsatni ham tekshiradi. */
    public RequestHandler create(RequestType type, ClientSession session) throws LibraryException {
        if (type != RequestType.LOGIN && !session.isLoggedIn()) {
            throw new LibraryException("Avval tizimga kiring");
        }
        if (ADMIN_ONLY.contains(type) && !session.getUser().isAdmin()) {
            throw new LibraryException("Bu amal faqat ADMIN uchun");
        }
        RequestHandler h = handlers.get(type);
        if (h == null) {
            throw new LibraryException("Noma'lum so'rov: " + type);
        }
        return h;
    }

    /** Muvaffaqiyatli so'rovdan keyin qaysi client jadvallari yangilanishi kerak. */
    public static Set<ServerEvent.Type> eventsFor(RequestType type) {
        return switch (type) {
            case ADD_BOOK -> EnumSet.of(ServerEvent.Type.BOOKS_CHANGED);
            case UPDATE_BOOK, DELETE_BOOK ->
                    EnumSet.of(ServerEvent.Type.BOOKS_CHANGED, ServerEvent.Type.LOANS_CHANGED);
            case ADD_MEMBER -> EnumSet.of(ServerEvent.Type.MEMBERS_CHANGED);
            case UPDATE_MEMBER, DELETE_MEMBER ->
                    EnumSet.of(ServerEvent.Type.MEMBERS_CHANGED, ServerEvent.Type.LOANS_CHANGED);
            case ISSUE_BOOK, RETURN_BOOK ->
                    EnumSet.of(ServerEvent.Type.LOANS_CHANGED, ServerEvent.Type.BOOKS_CHANGED);
            default -> EnumSet.noneOf(ServerEvent.Type.class);
        };
    }

    /** Faollik lentasi uchun odam o'qiydigan matn. */
    public static String describe(RequestType type) {
        return switch (type) {
            case ADD_BOOK -> "yangi kitob qo'shdi";
            case UPDATE_BOOK -> "kitobni tahrirladi";
            case DELETE_BOOK -> "kitobni o'chirdi";
            case ADD_MEMBER -> "yangi a'zo qo'shdi";
            case UPDATE_MEMBER -> "a'zo ma'lumotini o'zgartirdi";
            case DELETE_MEMBER -> "a'zoni o'chirdi";
            case ISSUE_BOOK -> "kitob berdi";
            case RETURN_BOOK -> "kitobni qabul qildi";
            default -> type.name();
        };
    }
}
