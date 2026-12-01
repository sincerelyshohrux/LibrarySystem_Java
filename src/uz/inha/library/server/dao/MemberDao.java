package uz.inha.library.server.dao;

import uz.inha.library.common.model.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** members jadvali bilan ishlaydi. */
public class MemberDao implements Dao<Member> {

    private final Connection c;

    public MemberDao(Connection c) {
        this.c = c;
    }

    @Override
    public List<Member> findAll() throws SQLException {
        List<Member> list = new ArrayList<>();
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM members ORDER BY full_name")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public Optional<Member> findById(int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM members WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public int insert(Member m) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO members(full_name, email, phone) VALUES (?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getFullName());
            ps.setString(2, m.getEmail());
            ps.setString(3, m.getPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    @Override
    public void update(Member m) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE members SET full_name=?, email=?, phone=? WHERE id=?")) {
            ps.setString(1, m.getFullName());
            ps.setString(2, m.getEmail());
            ps.setString(3, m.getPhone());
            ps.setInt(4, m.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM members WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Member map(ResultSet rs) throws SQLException {
        return new Member(rs.getInt("id"), rs.getString("full_name"),
                rs.getString("email"), rs.getString("phone"));
    }
}
