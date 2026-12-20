package koperasi.model;

import koperasi.util.Validasi;

public class Petugas {

    private int idPetugas;
    private String username;
    private String password;
    private String nama;

    public Petugas() {
    }

    public Petugas(int idPetugas, String username, String password, String nama) {
        this.idPetugas = idPetugas;
        setUsername(username);
        setPassword(password);
        setNama(nama);
    }

    public int getIdPetugas() {
        return idPetugas;
    }

    public void setIdPetugas(int idPetugas) {
        this.idPetugas = idPetugas;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = Validasi.teks(username, "Username");
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = Validasi.teks(password, "Password");
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = Validasi.teks(nama, "Nama petugas");
    }
}
