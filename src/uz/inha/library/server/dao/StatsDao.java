package uz.inha.library.server.dao;

import uz.inha.library.common.model.Stats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.LinkedHashMap;

/** Statistika uchun agregat SQL so'rovlar (COUNT, SUM, GROUP BY). */
public class StatsDao {

    private final Connection c;

    public StatsDao(Connection c) {
        this.c = c;
    }

    public Stats load() throws SQLException {
        String sql = """
                SELECT (SELECT COUNT(*) FROM books),
                       (SELECT COALESCE(SUM(total_copies), 0) FROM books),
                       (SELECT COALESCE(SUM(available_copies), 0) FROM books),
                       (SELECT COUNT(*) FROM loans WHERE return_date IS NULL),
                       (SELECT COUNT(*) FROM loans WHERE return_date IS NULL AND due_date < ?),
                       (SELECT COUNT(*) FROM members)
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, LocalDate.now().toString());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new Stats(rs.getInt(1), rs.getInt(2), rs.getInt(3),
                        rs.getInt(4), rs.getInt(5), rs.getInt(6), topBooks(), genres(), lastWeek());
            }
        }
    }

    /** Eng ko'p olingan 5 ta kitob. */
    private LinkedHashMap<String, Integer> topBooks() throws SQLException {
        LinkedHashMap<String, Integer> top = new LinkedHashMap<>();
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("""
                     SELECT b.title, COUNT(*) AS times
                     FROM loans l JOIN books b ON b.id = l.book_id
                     GROUP BY b.id
                     ORDER BY times DESC, b.title
                     LIMIT 5""")) {
            while (rs.next()) {
                top.put(rs.getString("title"), rs.getInt("times"));
            }
        }
        return top;
    }

    /** Janr bo'yicha kitoblar soni. */
    private LinkedHashMap<String, Integer> genres() throws SQLException {
        LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("""
                     SELECT COALESCE(NULLIF(TRIM(genre), ''), 'Boshqa') AS g, COUNT(*) AS n
                     FROM books GROUP BY g ORDER BY n DESC, g""")) {
            while (rs.next()) {
                map.put(rs.getString("g"), rs.getInt("n"));
            }
        }
        return map;
    }

    /** Oxirgi 7 kunda har kuni nechta kitob berilgani (bo'sh kunlar 0). */
    private LinkedHashMap<LocalDate, Integer> lastWeek() throws SQLException {
        LocalDate today = LocalDate.now();
        LinkedHashMap<LocalDate, Integer> map = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) map.put(today.minusDays(i), 0);
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT loan_date, COUNT(*) FROM loans WHERE loan_date >= ? GROUP BY loan_date")) {
            ps.setString(1, today.minusDays(6).toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate day = LocalDate.parse(rs.getString(1));
                    if (map.containsKey(day)) map.put(day, rs.getInt(2));
                }
            }
        }
        return map;
    }
}
