package uz.inha.library.server.db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Bazaga ulanish — SINGLETON pattern.
 * Butun server bo'ylab faqat bitta Database obyekti (va bitta ulanish) bo'ladi.
 */
public final class Database {

    /** Baza fayli. Testlar uchun -Dlibrary.db=... bilan boshqa fayl berish mumkin. */
    private static final String DB_FILE = System.getProperty("library.db", "data/library.db");
    private static Database instance;

    private final Connection connection;

    private Database() throws SQLException {
        File parent = new File(DB_FILE).getAbsoluteFile().getParentFile();
        parent.mkdirs();
        connection = DriverManager.getConnection("jdbc:sqlite:" + DB_FILE);
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
    }

    /** Yagona obyektni qaytaradi (kerak bo'lsa yaratadi). */
    public static synchronized Database getInstance() throws SQLException {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() {
        try {
            connection.close();
        } catch (SQLException ignored) {
        }
    }
}
