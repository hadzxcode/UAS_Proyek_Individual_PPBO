package koperasi.dao;

import java.sql.*;
import koperasi.model.Petugas;
import koperasi.util.Koneksi;

public class PetugasDao {

    /** Mengembalikan null bila username atau password salah. */
    public Petugas login(String username, String password) throws SQLException {
        // shortcut: password disimpan polos, pakai hash bila aplikasi dipakai sungguhan
        String sql = "SELECT * FROM petugas WHERE username = ? AND BINARY password = ?";
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) {
                    return null;
                }
                return new Petugas(r.getInt("id_petugas"), r.getString("username"),
                        r.getString("password"), r.getString("nama"));
            }
        }
    }
}
