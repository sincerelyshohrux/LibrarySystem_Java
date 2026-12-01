package uz.inha.library.common.net;

import java.io.Serializable;
import java.util.EnumSet;
import java.util.Set;

/**
 * Server barcha client'larga yuboradigan xabar: "ma'lumot o'zgardi".
 * Client buni olib, jadvallarini yangilaydi (Observer pattern).
 */
public class ServerEvent implements Serializable {
    private static final long serialVersionUID = 2L;

    public enum Type { BOOKS_CHANGED, MEMBERS_CHANGED, LOANS_CHANGED }

    private final EnumSet<Type> types;
    private final String description; // masalan: "admin yangi kitob qo'shdi"

    public ServerEvent(Set<Type> types, String description) {
        this.types = EnumSet.copyOf(types);
        this.description = description;
    }

    public boolean has(Type type) { return types.contains(type); }
    public Set<Type> getTypes() { return types; }
    public String getDescription() { return description; }
}
