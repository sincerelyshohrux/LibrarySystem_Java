package uz.inha.library.server.dao;

import uz.inha.library.common.model.Role;
import uz.inha.library.common.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** users jadvali bilan ishlaydi. */
public class UserDao {

    private final Connection c;

    public UserDao(Connection c) {
        this.c = c;
    }

    /** Login va parol hash'i mos kelsa, foydalanuvchini qaytaradi. */
    public Optional<User> findByCredentials(String username, String passwordHash) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, username, role FROM users WHERE username = ? AND password_hash = ?")) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new User(rs.getInt("id"), rs.getString("username"),
                        Role.valueOf(rs.getString("role"))));
            }
        }
    }
}
