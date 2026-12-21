package koperasi.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Membuka koneksi MySQL memakai isi db.properties. */
public final class Koneksi {

    private Koneksi() {
    }

    public static Connection buka() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new SQLException("File db.properties tidak ditemukan.");
            }
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("db.properties gagal dibaca.", e);
        }
        return DriverManager.getConnection(
                p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password"));
    }
}
