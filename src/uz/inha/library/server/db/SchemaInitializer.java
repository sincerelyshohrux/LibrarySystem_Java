package uz.inha.library.server.db;

import uz.inha.library.server.service.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/** Jadvallarni yaratadi va baza bo'sh bo'lsa namunaviy ma'lumot qo'shadi. */
public final class SchemaInitializer {

    private SchemaInitializer() { }

    public static void init(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    username      TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    role          TEXT NOT NULL CHECK (role IN ('ADMIN','LIBRARIAN'))
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS books (
                    id               INTEGER PRIMARY KEY AUTOINCREMENT,
                    title            TEXT NOT NULL,
                    author           TEXT NOT NULL,
                    isbn             TEXT,
                    genre            TEXT,
                    year             INTEGER,
                    total_copies     INTEGER NOT NULL CHECK (total_copies >= 0),
                    available_copies INTEGER NOT NULL CHECK (available_copies >= 0)
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS members (
                    id        INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name TEXT NOT NULL,
                    email     TEXT,
                    phone     TEXT
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS loans (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    book_id     INTEGER NOT NULL REFERENCES books(id),
                    member_id   INTEGER NOT NULL REFERENCES members(id),
                    loan_date   TEXT NOT NULL,
                    due_date    TEXT NOT NULL,
                    return_date TEXT
                )""");
        }
        seedIfEmpty(c);
    }

    private static boolean isEmpty(Connection c, String table) throws SQLException {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private static void seedIfEmpty(Connection c) throws SQLException {
        if (isEmpty(c, "users")) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO users(username, password_hash, role) VALUES (?,?,?)")) {
                addUser(ps, "admin", "admin123", "ADMIN");
                addUser(ps, "librarian", "lib123", "LIBRARIAN");
            }
        }
        if (isEmpty(c, "books")) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO books(title, author, isbn, genre, year, total_copies, available_copies) "
                            + "VALUES (?,?,?,?,?,?,?)")) {
                addBook(ps, "Java How to Program", "Paul Deitel", "978-0134743356", "Dasturlash", 2017, 4);
                addBook(ps, "Core Java", "Cay S. Horstmann", "978-0135166307", "Dasturlash", 2024, 3);
                addBook(ps, "Clean Code", "Robert C. Martin", "978-0132350884", "Dasturlash", 2008, 2);
                addBook(ps, "Design Patterns", "Gang of Four", "978-0201633610", "Dasturlash", 1994, 2);
                addBook(ps, "O'tkan kunlar", "Abdulla Qodiriy", "978-9943000001", "Roman", 1926, 5);
                addBook(ps, "Shum bola", "G'afur G'ulom", "978-9943000002", "Qissa", 1936, 3);
                addBook(ps, "Alkimyogar", "Paulo Coelho", "978-0062315007", "Roman", 1988, 2);
                addBook(ps, "1984", "George Orwell", "978-0451524935", "Roman", 1949, 1);
            }
        }
        boolean freshMembers = isEmpty(c, "members");
        if (freshMembers) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO members(full_name, email, phone) VALUES (?,?,?)")) {
                addMember(ps, "Ali Valiyev", "ali@inha.uz", "+998 90 111 22 33");
                addMember(ps, "Madina Karimova", "madina@inha.uz", "+998 91 222 33 44");
                addMember(ps, "Jasur Toshmatov", "jasur@inha.uz", "+998 93 333 44 55");
                addMember(ps, "Nilufar Rahimova", "nilufar@inha.uz", "+998 94 444 55 66");
            }
        }
        if (freshMembers && isEmpty(c, "loans")) {
            seedLoans(c);
        }
    }

    /** Bosh sahifa bo'sh turmasligi uchun bir nechta namunaviy berish yozuvi. */
    private static void seedLoans(Connection c) throws SQLException {
        LocalDate t = LocalDate.now();
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO loans(book_id, member_id, loan_date, due_date, return_date) VALUES (?,?,?,?,?)")) {
            // hali qaytarilmaganlar (bittasining muddati o'tgan)
            addLoan(ps, 1, 1, t.minusDays(5), t.plusDays(9), null);
            addLoan(ps, 3, 2, t.minusDays(20), t.minusDays(6), null);
            addLoan(ps, 5, 3, t.minusDays(2), t.plusDays(12), null);
            // qaytarilganlar (tarix)
            addLoan(ps, 1, 2, t.minusDays(40), t.minusDays(26), t.minusDays(30));
            addLoan(ps, 1, 4, t.minusDays(60), t.minusDays(46), t.minusDays(50));
            addLoan(ps, 5, 1, t.minusDays(35), t.minusDays(21), t.minusDays(25));
            addLoan(ps, 2, 3, t.minusDays(28), t.minusDays(14), t.minusDays(15));
            addLoan(ps, 7, 4, t.minusDays(18), t.minusDays(4), t.minusDays(8));
            addLoan(ps, 2, 4, t.minusDays(6), t.plusDays(8), t.minusDays(3));
            addLoan(ps, 6, 3, t.minusDays(4), t.plusDays(10), t.minusDays(1));
            addLoan(ps, 8, 2, t.minusDays(4), t.plusDays(10), t.minusDays(2));
            addLoan(ps, 4, 1, t.minusDays(3), t.plusDays(11), t.minusDays(1));
            addLoan(ps, 6, 4, t.minusDays(1), t.plusDays(13), t);
        }
        try (Statement st = c.createStatement()) {
            st.executeUpdate("UPDATE books SET available_copies = available_copies - 1 WHERE id IN (1, 3, 5)");
        }
    }

    private static void addLoan(PreparedStatement ps, int book, int member, LocalDate from,
                                LocalDate due, LocalDate returned) throws SQLException {
        ps.setInt(1, book);
        ps.setInt(2, member);
        ps.setString(3, from.toString());
        ps.setString(4, due.toString());
        ps.setString(5, returned == null ? null : returned.toString());
        ps.executeUpdate();
    }

    private static void addUser(PreparedStatement ps, String u, String p, String role) throws SQLException {
        ps.setString(1, u);
        ps.setString(2, PasswordUtil.hash(p));
        ps.setString(3, role);
        ps.executeUpdate();
    }

    private static void addBook(PreparedStatement ps, String t, String a, String isbn, String g,
                                int y, int copies) throws SQLException {
        ps.setString(1, t);
        ps.setString(2, a);
        ps.setString(3, isbn);
        ps.setString(4, g);
        ps.setInt(5, y);
        ps.setInt(6, copies);
        ps.setInt(7, copies);
        ps.executeUpdate();
    }

    private static void addMember(PreparedStatement ps, String n, String e, String p) throws SQLException {
        ps.setString(1, n);
        ps.setString(2, e);
        ps.setString(3, p);
        ps.executeUpdate();
    }
}
