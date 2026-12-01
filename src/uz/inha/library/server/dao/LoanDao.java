package uz.inha.library.server.dao;

import uz.inha.library.common.model.Loan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** loans jadvali bilan ishlaydi (JOIN orqali kitob nomi va a'zo ismi ham olinadi). */
public class LoanDao {

    private static final String SELECT = """
            SELECT l.*, b.title AS book_title, m.full_name AS member_name
            FROM loans l
            JOIN books b   ON b.id = l.book_id
            JOIN members m ON m.id = l.member_id
            """;

    private final Connection c;

    public LoanDao(Connection c) {
        this.c = c;
    }

    public List<Loan> findAll() throws SQLException {
        List<Loan> list = new ArrayList<>();
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SELECT + " ORDER BY l.return_date IS NOT NULL, l.due_date")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Optional<Loan> findById(int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + " WHERE l.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public int insert(int bookId, int memberId, LocalDate loanDate, LocalDate dueDate) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO loans(book_id, member_id, loan_date, due_date) VALUES (?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bookId);
            ps.setInt(2, memberId);
            ps.setString(3, loanDate.toString());
            ps.setString(4, dueDate.toString());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void markReturned(int loanId, LocalDate date) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE loans SET return_date = ? WHERE id = ?")) {
            ps.setString(1, date.toString());
            ps.setInt(2, loanId);
            ps.executeUpdate();
        }
    }

    /** Kitob yoki a'zoning hali qaytarilmagan yozuvlari soni. */
    public int countActive(String column, int id) throws SQLException {
        checkColumn(column);
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM loans WHERE return_date IS NULL AND " + column + " = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Shu a'zoda shu kitob hali qaytarilmaganmi? */
    public boolean hasActive(int bookId, int memberId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM loans WHERE return_date IS NULL AND book_id = ? AND member_id = ?")) {
            ps.setInt(1, bookId);
            ps.setInt(2, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Kitob yoki a'zoga oid barcha (qaytarilgan) tarix yozuvlarini o'chirish. */
    public void deleteBy(String column, int id) throws SQLException {
        checkColumn(column);
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM loans WHERE " + column + " = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void checkColumn(String column) {
        if (!column.equals("book_id") && !column.equals("member_id")) {
            throw new IllegalArgumentException("Noto'g'ri ustun: " + column);
        }
    }

    private Loan map(ResultSet rs) throws SQLException {
        String ret = rs.getString("return_date");
        return new Loan(
                rs.getInt("id"),
                rs.getInt("book_id"),
                rs.getInt("member_id"),
                rs.getString("book_title"),
                rs.getString("member_name"),
                LocalDate.parse(rs.getString("loan_date")),
                LocalDate.parse(rs.getString("due_date")),
                ret == null ? null : LocalDate.parse(ret));
    }
}
