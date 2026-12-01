package uz.inha.library.server;

import uz.inha.library.common.net.ServerEvent;
import uz.inha.library.server.handler.RequestHandlerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** TCP server: client'larni qabul qiladi, har biriga alohida thread beradi. */
public class LibraryServer {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final int port;
    private final RequestHandlerFactory factory;
    private final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private final ExecutorService pool = Executors.newCachedThreadPool();

    public LibraryServer(int port, RequestHandlerFactory factory) {
        this.port = port;
        this.factory = factory;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            log("Server " + port + "-portda ishga tushdi. Client'lar kutilmoqda...");
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket, this, factory);
                clients.add(handler);
                log("Yangi client ulandi: " + socket.getInetAddress().getHostAddress()
                        + "  (jami: " + clients.size() + ")");
                pool.execute(handler);
            }
        }
    }

    /** O'zgarish haqida barcha ulangan client'larga xabar beradi (Observer). */
    public void broadcast(ServerEvent event) {
        for (ClientHandler c : clients) {
            c.send(event);
        }
    }

    public void remove(ClientHandler handler) {
        clients.remove(handler);
    }

    public static void log(String message) {
        System.out.println("[" + LocalTime.now().format(TIME) + "] " + message);
    }
}
