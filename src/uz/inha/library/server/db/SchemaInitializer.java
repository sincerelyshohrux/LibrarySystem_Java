package uz.inha.library.server.db;

import uz.inha.library.server.service.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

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
        if (isEmpty(c, "members")) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO members(full_name, email, phone) VALUES (?,?,?)")) {
                addMember(ps, "Ali Valiyev", "ali@inha.uz", "+998 90 111 22 33");
                addMember(ps, "Madina Karimova", "madina@inha.uz", "+998 91 222 33 44");
                addMember(ps, "Jasur Toshmatov", "jasur@inha.uz", "+998 93 333 44 55");
                addMember(ps, "Nilufar Rahimova", "nilufar@inha.uz", "+998 94 444 55 66");
            }
        }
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
