# SI-Koperasi

Sistem informasi kasir koperasi mahasiswa (UAS Praktek PBO, SOB213). Java 17, MySQL 8, JDBC, GUI Swing.

## Prasyarat
- JDK 17 atau lebih baru
- Visual Studio Code + Extension Pack for Java
- Maven 3.8+ (atau extension "Maven for Java" di VS Code)
- MySQL 8 (mulai dipakai di Hari 2)

## Cara menjalankan
1. Buka folder proyek ini di VS Code (File, Open Folder).
2. Buka `src/main/java/koperasi/Main.java`, klik **Run** di atas method `main`.
3. Atau lewat terminal di folder proyek:
   ```
   mvn -q compile exec:java
   ```
4. Membuat paket: `mvn package` (hasil di folder `target/`).

Pada Hari 1, `Main` menampilkan demo polymorphism dan validasi di konsol.

## Konfigurasi MySQL (dipakai mulai Hari 2)
1. Buat database: `CREATE DATABASE si_koperasi;`
2. Jalankan script `sql/schema.sql` (DDL 5 tabel dan data contoh).
3. Isi `src/main/resources/db.properties`:
   ```
   db.url=jdbc:mysql://localhost:3306/si_koperasi
   db.user=root
   db.password=isi_password_anda
   ```

## Struktur paket
| Paket | Isi |
|---|---|
| `koperasi.model` | Pelanggan, Umum, AnggotaKoperasi, Produk, Satuan, Timbang, Petugas, Penjualan, DetailPenjualan |
| `koperasi.dao` | akses MySQL (Hari 2 dan seterusnya) |
| `koperasi.service` | aturan bisnis transaksi (Hari 4) |
| `koperasi.view` | form GUI (Hari 2 dan seterusnya) |
| `koperasi.util` | Validasi, Koneksi |

Diagram ada di folder `docs/`.
