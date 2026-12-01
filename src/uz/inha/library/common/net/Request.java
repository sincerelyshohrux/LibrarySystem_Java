package uz.inha.library.common.net;

import java.io.Serializable;
import java.util.concurrent.atomic.AtomicLong;

/** Client -> Server xabari. */
public class Request implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final AtomicLong COUNTER = new AtomicLong(1);

    private final long id;
    private final RequestType type;
    private final Serializable payload; // so'rov ma'lumoti (Book, Integer, String ...)

    public Request(RequestType type, Serializable payload) {
        this.id = COUNTER.getAndIncrement();
        this.type = type;
        this.payload = payload;
    }

    public Request(RequestType type) {
        this(type, null);
    }

    public long getId() { return id; }
    public RequestType getType() { return type; }
    public Serializable getPayload() { return payload; }

    @Override
    public String toString() { return "Request#" + id + " " + type; }
}
