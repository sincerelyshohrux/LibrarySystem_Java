package uz.inha.library.client.net;

import uz.inha.library.common.exception.LibraryException;
import uz.inha.library.common.net.Request;
import uz.inha.library.common.net.RequestType;
import uz.inha.library.common.net.Response;
import uz.inha.library.common.net.ServerEvent;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Serverga bitta TCP ulanish.
 * - call(...) so'rov yuboradi va javobni kutadi;
 * - alohida "reader" thread serverdan kelgan hamma narsani o'qiydi:
 *   Response -> kutayotgan so'rovga, ServerEvent -> listener'larga.
 */
public class ServerConnection {

    private static final int TIMEOUT_SECONDS = 10;

    private final String host;
    private final int port;
    private final Socket socket = new Socket();
    private ObjectOutputStream out;
    private ObjectInputStream in;

    private final Map<Long, CompletableFuture<Response>> pending = new ConcurrentHashMap<>();
    private final List<DataChangeListener> listeners = new CopyOnWriteArrayList<>();
    private volatile boolean closing;
    private volatile boolean connected;

    public ServerConnection(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws IOException {
        socket.connect(new InetSocketAddress(host, port), 3000);
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());

        connected = true;
        Thread reader = new Thread(this::readLoop, "server-reader");
        reader.setDaemon(true);
        reader.start();
    }

    private void readLoop() {
        try {
            while (true) {
                Object obj = in.readObject();
                if (obj instanceof Response r) {
                    CompletableFuture<Response> f = pending.remove(r.getRequestId());
                    if (f != null) {
                        f.complete(r);
                    }
                } else if (obj instanceof ServerEvent e) {
                    // Swing komponentlari faqat EDT'da o'zgartiriladi
                    SwingUtilities.invokeLater(() -> listeners.forEach(l -> l.onDataChanged(e)));
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            connected = false;
            pending.values().forEach(f -> f.completeExceptionally(e));
            pending.clear();
            if (!closing) {
                SwingUtilities.invokeLater(() -> listeners.forEach(DataChangeListener::onDisconnected));
            }
        }
    }

    /** So'rov yuboradi va natijani qaytaradi. Xato bo'lsa LibraryException. */
    @SuppressWarnings("unchecked")
    public <T> T call(RequestType type, Serializable payload) throws LibraryException {
        if (!connected) {
            throw new LibraryException("Server bilan aloqa yo'q");
        }
        Request request = new Request(type, payload);
        CompletableFuture<Response> future = new CompletableFuture<>();
        pending.put(request.getId(), future);
        try {
            synchronized (this) {
                out.writeObject(request);
                out.reset();
                out.flush();
            }
            Response response = future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!response.isSuccess()) {
                throw new LibraryException(response.getMessage());
            }
            return (T) response.getData();
        } catch (IOException | ExecutionException e) {
            throw new LibraryException("Server bilan aloqa uzildi", e);
        } catch (TimeoutException e) {
            throw new LibraryException("Server javob bermadi", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LibraryException("So'rov to'xtatildi", e);
        } finally {
            pending.remove(request.getId());
        }
    }

    public <T> T call(RequestType type) throws LibraryException {
        return call(type, null);
    }

    public void addListener(DataChangeListener l) { listeners.add(l); }
    public void removeListener(DataChangeListener l) { listeners.remove(l); }

    public String getAddress() { return host + ":" + port; }

    public void close() {
        closing = true;
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}
