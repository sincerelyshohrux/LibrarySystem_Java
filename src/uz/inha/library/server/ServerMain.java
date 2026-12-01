package uz.inha.library.server;

import uz.inha.library.common.net.Protocol;
import uz.inha.library.server.db.Database;
import uz.inha.library.server.db.SchemaInitializer;
import uz.inha.library.server.handler.RequestHandlerFactory;
import uz.inha.library.server.service.LibraryService;

/** Serverni ishga tushirish: java ... ServerMain [port] */
public class ServerMain {

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : Protocol.DEFAULT_PORT;
        try {
            Database db = Database.getInstance();
            SchemaInitializer.init(db.getConnection());
            LibraryServer.log("Baza tayyor");

            LibraryService service = new LibraryService(db.getConnection());
            RequestHandlerFactory factory = new RequestHandlerFactory(service);

            Runtime.getRuntime().addShutdownHook(new Thread(db::close));
            new LibraryServer(port, factory).start();
        } catch (Exception e) {
            System.err.println("Serverni ishga tushirib bo'lmadi: " + e.getMessage());
            System.exit(1);
        }
    }
}
