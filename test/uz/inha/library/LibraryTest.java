package uz.inha.library;

import uz.inha.library.client.net.ServerConnection;
import uz.inha.library.common.model.Book;
import uz.inha.library.common.model.Loan;
import uz.inha.library.common.model.Member;
import uz.inha.library.common.model.Stats;
import uz.inha.library.common.model.User;
import uz.inha.library.common.net.IssueData;
import uz.inha.library.common.net.LoginData;
import uz.inha.library.common.net.RequestType;
import uz.inha.library.common.net.ServerEvent;
import uz.inha.library.server.LibraryServer;
import uz.inha.library.server.db.Database;
import uz.inha.library.server.db.SchemaInitializer;
import uz.inha.library.server.handler.RequestHandlerFactory;
import uz.inha.library.server.service.LibraryService;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Butun tizimni tekshiradi: server shu yerda ishga tushadi,
 * ikkita client unga tarmoq orqali ulanib, barcha amallarni bajarib ko'radi.
 * Ishga tushirish: ./test.sh
 */
public class LibraryTest {

    private static final int PORT = 5099;
    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        startServer();

        ServerConnection admin = connect();
        ServerConnection librarian = connect();

        // --- login ---
        expectError(() -> librarian.call(RequestType.GET_BOOKS), "login qilmasdan so'rov yuborib bo'lmaydi");
        expectError(() -> librarian.call(RequestType.LOGIN, new LoginData("librarian", "xato")), "noto'g'ri parol");
        User a = admin.call(RequestType.LOGIN, new LoginData("admin", "admin123"));
        User l = librarian.call(RequestType.LOGIN, new LoginData("librarian", "lib123"));
        check(a.isAdmin() && !l.isAdmin(), "rollar to'g'ri");

        BlockingQueue<ServerEvent> events = new LinkedBlockingQueue<>();
        librarian.addListener(events::add);

        // --- statistika (COUNT / SUM / GROUP BY) ---
        Stats st = admin.call(RequestType.GET_STATS);
        check(st.getTitles() == 8 && st.getMembers() == 4, "statistika: 8 kitob, 4 a'zo");
        check(st.getActiveLoans() == 3 && st.getOverdueLoans() == 1, "statistika: 3 ta berilgan, 1 tasi kechikkan");
        check(st.getTopBooks().keySet().iterator().next().equals("Java How to Program"), "eng ko'p o'qilgan kitob topildi");
        check(st.getGenres().get("Dasturlash") == 4 && st.getLastWeek().size() == 7, "janrlar va 7 kunlik statistika");

        // --- kitoblar ---
        List<Book> books = admin.call(RequestType.GET_BOOKS);
        check(books.size() == 8, "bazada 8 ta namunaviy kitob bor");
        List<Book> found = librarian.call(RequestType.SEARCH_BOOKS, "qodiriy");
        check(found.size() == 1, "qidiruv ishlaydi");

        Book book = admin.call(RequestType.ADD_BOOK,
                new Book.Builder().title("Test kitob").author("Muallif").year(2020).copies(1).build());
        check(book.getId() > 0 && book.getAvailableCopies() == 1, "kitob qo'shildi");
        check(waitFor(events, ServerEvent.Type.BOOKS_CHANGED), "ikkinchi client o'zgarish haqida xabar oldi");
        expectError(() -> admin.call(RequestType.ADD_BOOK,
                new Book.Builder().title("X").author(" ").build()), "muallifsiz kitob qo'shilmaydi");
        expectError(() -> new Book.Builder().title(" ").build(), "Builder bo'sh nomni qabul qilmaydi");

        // --- berish / qaytarish ---
        List<Member> members = librarian.call(RequestType.GET_MEMBERS);
        check(members.size() == 4, "bazada 4 ta namunaviy a'zo bor");
        Member m = members.get(0);
        Loan loan = librarian.call(RequestType.ISSUE_BOOK, new IssueData(book.getId(), m.getId(), 7));
        check(!loan.isReturned() && loan.getBookTitle().equals("Test kitob"), "kitob berildi");
        expectError(() -> librarian.call(RequestType.ISSUE_BOOK,
                new IssueData(book.getId(), members.get(1).getId(), 7)), "bo'sh nusxa qolmagan");
        expectError(() -> librarian.call(RequestType.ISSUE_BOOK,
                new IssueData(1, m.getId(), 500)), "muddat 90 kundan oshmaydi");
        expectError(() -> librarian.call(RequestType.DELETE_BOOK, book.getId()), "librarian o'chira olmaydi");
        expectError(() -> admin.call(RequestType.DELETE_BOOK, book.getId()), "berilgan kitobni o'chirib bo'lmaydi");
        expectError(() -> admin.call(RequestType.UPDATE_BOOK, new Book.Builder().id(book.getId())
                .title("Test kitob").author("Muallif").copies(0).build()), "nusxa soni 0 bo'lmaydi");

        Book updated = admin.call(RequestType.UPDATE_BOOK, new Book.Builder().id(book.getId())
                .title("Test kitob 2").author("Muallif").copies(3).build());
        check(updated.getAvailableCopies() == 2, "tahrirlashda berilgan nusxa hisobga olinadi");

        Loan returned = librarian.call(RequestType.RETURN_BOOK, loan.getId());
        check(returned.isReturned(), "kitob qaytarildi");
        expectError(() -> librarian.call(RequestType.RETURN_BOOK, loan.getId()), "ikki marta qaytarib bo'lmaydi");
        List<Book> after = admin.call(RequestType.SEARCH_BOOKS, "Test kitob 2");
        check(after.get(0).getAvailableCopies() == 3, "qaytarilgach nusxa soni tiklandi");

        events.clear();
        admin.call(RequestType.DELETE_BOOK, book.getId());
        check(waitFor(events, ServerEvent.Type.LOANS_CHANGED), "kitob o'chirilsa berish jadvali ham yangilanadi");
        List<Loan> loans = admin.call(RequestType.GET_LOANS);
        check(loans.stream().noneMatch(x -> x.getBookId() == book.getId()), "kitob tarixi bilan o'chdi");

        // --- a'zolar ---
        Member nm = admin.call(RequestType.ADD_MEMBER, new Member(0, "Sinov A'zo", "s@inha.uz", "123"));
        expectError(() -> admin.call(RequestType.ADD_MEMBER, new Member(0, "B", "email-emas", "")), "email tekshiriladi");
        admin.call(RequestType.DELETE_MEMBER, nm.getId());
        List<Member> left = admin.call(RequestType.GET_MEMBERS);
        check(left.size() == 4, "a'zo qo'shildi va o'chirildi");

        // --- xavfsizlik: begona obyekt yuborilsa server ulanishni uzadi ---
        try (Socket raw = new Socket("localhost", PORT)) {
            ObjectOutputStream out = new ObjectOutputStream(raw.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(raw.getInputStream());
            out.writeObject(new java.awt.Point(1, 2));
            out.flush();
            raw.setSoTimeout(3000);
            boolean closed;
            try {
                in.readObject();
                closed = false;
            } catch (java.io.EOFException | java.net.SocketException e) {
                closed = true;
            }
            check(closed, "server begona klassni qabul qilmaydi");
        }

        admin.close();
        librarian.close();
        System.out.println();
        System.out.println("Natija: " + passed + " ta o'tdi, " + failed + " ta xato");
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void startServer() throws Exception {
        Database db = Database.getInstance();
        SchemaInitializer.init(db.getConnection());
        LibraryServer server = new LibraryServer(PORT,
                new RequestHandlerFactory(new LibraryService(db.getConnection())));
        Thread t = new Thread(() -> {
            try {
                server.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        t.setDaemon(true);
        t.start();
        Thread.sleep(500);
    }

    private static ServerConnection connect() throws Exception {
        ServerConnection c = new ServerConnection("localhost", PORT);
        c.connect();
        return c;
    }

    private static boolean waitFor(BlockingQueue<ServerEvent> events, ServerEvent.Type type) throws InterruptedException {
        long end = System.currentTimeMillis() + 3000;
        while (System.currentTimeMillis() < end) {
            ServerEvent e = events.poll(end - System.currentTimeMillis(), TimeUnit.MILLISECONDS);
            if (e != null && e.has(type)) return true;
        }
        return false;
    }

    private static void check(boolean ok, String name) {
        System.out.println((ok ? "  OK    " : "  XATO  ") + name);
        if (ok) passed++; else failed++;
    }

    private static void expectError(Callable<?> action, String name) {
        try {
            action.call();
            check(false, name + " (xato kutilgan edi)");
        } catch (Exception e) {
            check(true, name + "  ->  " + e.getMessage());
        }
    }
}
