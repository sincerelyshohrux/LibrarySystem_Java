package uz.inha.library.server;

import uz.inha.library.common.exception.LibraryException;
import uz.inha.library.common.net.Request;
import uz.inha.library.common.net.Response;
import uz.inha.library.common.net.ServerEvent;
import uz.inha.library.server.handler.ClientSession;
import uz.inha.library.server.handler.RequestHandler;
import uz.inha.library.server.handler.RequestHandlerFactory;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;
import java.net.SocketException;
import java.sql.SQLException;
import java.util.Set;

/** Bitta client bilan ishlaydigan thread: so'rov o'qiydi, javob yuboradi. */
public class ClientHandler implements Runnable {

    /** Tarmoqdan faqat shu klasslarni qabul qilamiz, boshqa obyektlar rad etiladi. */
    private static final ObjectInputFilter FILTER = ObjectInputFilter.Config.createFilter(
            "uz.inha.library.common.**;java.lang.*;java.util.*;java.time.*;!*");

    private final Socket socket;
    private final LibraryServer server;
    private final RequestHandlerFactory factory;
    private final ClientSession session;
    private ObjectOutputStream out;

    public ClientHandler(Socket socket, LibraryServer server, RequestHandlerFactory factory) {
        this.socket = socket;
        this.server = server;
        this.factory = factory;
        this.session = new ClientSession(socket.getInetAddress().getHostAddress() + ":" + socket.getPort());
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            in.setObjectInputFilter(FILTER);

            while (true) {
                Object obj = in.readObject();
                if (obj instanceof Request request) {
                    handle(request);
                }
            }
        } catch (EOFException | SocketException e) {
            // client oynani yopdi — normal holat
        } catch (IOException | ClassNotFoundException e) {
            LibraryServer.log("Xato (" + session.who() + "): " + e.getMessage());
        } finally {
            server.remove(this);
            try {
                socket.close();
            } catch (IOException ignored) {
            }
            LibraryServer.log("Client uzildi: " + session.who());
        }
    }

    private void handle(Request request) {
        LibraryServer.log(session.who() + " -> " + request.getType());
        Response response;
        boolean ok = false;
        try {
            RequestHandler handler = factory.create(request.getType(), session);
            Serializable data = handler.handle(request, session);
            response = Response.ok(request.getId(), data);
            ok = true;
        } catch (LibraryException e) {
            response = Response.error(request.getId(), e.getMessage());
        } catch (SQLException e) {
            LibraryServer.log("SQL xato: " + e.getMessage());
            response = Response.error(request.getId(), "Bazada xatolik: " + e.getMessage());
        } catch (RuntimeException e) {
            LibraryServer.log("Kutilmagan xato: " + e);
            response = Response.error(request.getId(), "Serverda xatolik: " + e.getMessage());
        }
        send(response);

        Set<ServerEvent.Type> changed = RequestHandlerFactory.eventsFor(request.getType());
        if (ok && !changed.isEmpty()) {
            String who = session.getUser().getUsername();
            server.broadcast(new ServerEvent(changed, who + " " + RequestHandlerFactory.describe(request.getType())));
        }
    }

    /** Bir nechta thread bir vaqtda yozmasligi uchun synchronized. */
    public synchronized void send(Serializable message) {
        if (out == null) {
            return;
        }
        try {
            out.writeObject(message);
            out.reset(); // eski obyektlarni keshlamaslik uchun
            out.flush();
        } catch (IOException e) {
            LibraryServer.log("Yuborib bo'lmadi (" + session.who() + "): " + e.getMessage());
        }
    }
}
