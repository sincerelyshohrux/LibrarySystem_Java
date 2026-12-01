package uz.inha.library.server.handler;

import uz.inha.library.common.model.User;

/** Bitta ulangan client haqidagi ma'lumot (kim login qilgan). */
public class ClientSession {
    private final String address;
    private User user;

    public ClientSession(String address) {
        this.address = address;
    }

    public String getAddress() { return address; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public boolean isLoggedIn() { return user != null; }

    public String who() {
        return user == null ? address : user.getUsername() + "@" + address;
    }
}
