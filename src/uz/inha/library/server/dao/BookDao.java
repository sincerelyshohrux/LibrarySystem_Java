package uz.inha.library.server.dao;

import uz.inha.library.common.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** books jadvali bilan ishlaydi. */
public class BookDao implements Dao<Book> {

    private final Connection c;

    public BookDao(Connection c) {
        this.c = c;
    }

    @Override
    public List<Book> findAll() throws SQLException {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM books ORDER BY title")) {
            return mapAll(rs);
        }
    }

    /** Nomi, muallifi, janri yoki ISBN bo'yicha qidirish. */
    public List<Book> search(String text) throws SQLException {
        String like = "%" + text.toLowerCase() + "%";
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT * FROM books WHERE lower(title) LIKE ? OR lower(author) LIKE ? "
                        + "OR lower(genre) LIKE ? OR isbn LIKE ? ORDER BY title")) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return mapAll(rs);
            }
        }
    }

    @Override
    public Optional<Book> findById(int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM books WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public int insert(Book b) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO books(title, author, isbn, genre, year, total_copies, available_copies) "
                        + "VALUES (?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, b);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    @Override
    public void update(Book b) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE books SET title=?, author=?, isbn=?, genre=?, year=?, total_copies=?, "
                        + "available_copies=? WHERE id=?")) {
            fill(ps, b);
            ps.setInt(8, b.getId());
            ps.executeUpdate();
        }
    }

    /** Bo'sh nusxalar sonini +1 / -1 qilish (kitob berilganda/qaytarilganda). */
    public void changeAvailable(int bookId, int delta) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE books SET available_copies = available_copies + ? WHERE id = ?")) {
            ps.setInt(1, delta);
            ps.setInt(2, bookId);
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM books WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void fill(PreparedStatement ps, Book b) throws SQLException {
        ps.setString(1, b.getTitle());
        ps.setString(2, b.getAuthor());
        ps.setString(3, b.getIsbn());
        ps.setString(4, b.getGenre());
        ps.setInt(5, b.getYear());
        ps.setInt(6, b.getTotalCopies());
        ps.setInt(7, b.getAvailableCopies());
    }

    private List<Book> mapAll(ResultSet rs) throws SQLException {
        List<Book> list = new ArrayList<>();
        while (rs.next()) {
            list.add(map(rs));
        }
        return list;
    }

    private Book map(ResultSet rs) throws SQLException {
        return new Book.Builder()
                .id(rs.getInt("id"))
                .title(rs.getString("title"))
                .author(rs.getString("author"))
                .isbn(rs.getString("isbn"))
                .genre(rs.getString("genre"))
                .year(rs.getInt("year"))
                .copies(rs.getInt("total_copies"))
                .available(rs.getInt("available_copies"))
                .build();
    }
}
