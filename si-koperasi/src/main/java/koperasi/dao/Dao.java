package koperasi.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak CRUD umum. T diganti class model, misalnya Pelanggan. */
public interface Dao<T> {

    void insert(T data) throws SQLException;

    void update(T data) throws SQLException;

    void delete(T data) throws SQLException;

    List<T> findAll() throws SQLException;
}
