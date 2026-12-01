package uz.inha.library.server.handler;

import uz.inha.library.common.exception.LibraryException;
import uz.inha.library.common.net.Request;

import java.io.Serializable;
import java.sql.SQLException;

/** Bitta turdagi so'rovni bajaradigan obyekt (Command pattern g'oyasi). */
@FunctionalInterface
public interface RequestHandler {
    Serializable handle(Request request, ClientSession session) throws LibraryException, SQLException;
}
