package uz.inha.library.common.net;

import java.io.Serializable;

/**
 * Server barcha client'larga yuboradigan xabar: "ma'lumot o'zgardi".
 * Client buni olib, jadvalini yangilaydi (Observer pattern).
 */
public class ServerEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type { BOOKS_CHANGED, MEMBERS_CHANGED, LOANS_CHANGED }

    private final Type type;
    private final String description; // masalan: "admin yangi kitob qo'shdi"

    public ServerEvent(Type type, String description) {
        this.type = type;
        this.description = description;
    }

    public Type getType() { return type; }
    public String getDescription() { return description; }
}
