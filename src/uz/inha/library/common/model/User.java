package uz.inha.library.common.model;

import java.io.Serializable;

/** Tizimga kiradigan foydalanuvchi (parol client'ga yuborilmaydi). */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String username;
    private final Role role;

    public User(int id, String username, Role role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public Role getRole() { return role; }
    public boolean isAdmin() { return role == Role.ADMIN; }

    @Override
    public String toString() { return username + " (" + role + ")"; }
}
