package uz.inha.library.server.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * DAO (Data Access Object) pattern.
 * Bazaga oid barcha SQL shu qatlamda; qolgan kod SQL'ni bilmaydi.
 */
public interface Dao<T> {
    List<T> findAll() throws SQLException;

    Optional<T> findById(int id) throws SQLException;

    int insert(T item) throws SQLException;   // yangi id qaytaradi

    void update(T item) throws SQLException;

    void delete(int id) throws SQLException;
}
