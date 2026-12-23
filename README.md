# Tugas Minggu 15: UAS Praktik PBO

Repositori ini berisi proyek **SI-Koperasi** dan berkas pendukung tugas.
Penamaan file dan folder memakai `snake_case`.

## Struktur

```text
Tugas-Minggu-15/
├── README.md                                  # ringkasan ini
├── dokumentasi/
│   ├── praktek_pbo_uas_ganjil_2026_2027.pdf   # spesifikasi tugas
│   ├── template_pengerjaan_uas_pbo.docx       # template laporan
│   ├── si_koperasi_class_diagram_erd.drawio   # class diagram + ERD
│   └── sketsa_antarmuka/                      # sketsa UI (01-05)
└── si-koperasi/                               # proyek Maven Java 17
    ├── pom.xml
    ├── sql/schema.sql
    └── src/main/
        ├── java/koperasi/                     # model, dao, service, util, view
        └── resources/db.properties
```

## Prasyarat

- JDK 17 atau lebih baru
- Maven 3.8 atau lebih baru
- MySQL 8

Cek versi yang terpasang:

```bash
java -version
mvn -v
mysql --version
```

## Menyiapkan database

1. Jalankan skrip schema dari folder `si-koperasi`:

   ```bash
   cd si-koperasi
   mysql -u root -p < sql/schema.sql
   ```

   Jika password root kosong, cukup tekan Enter saat diminta.
   Di Windows PowerShell gunakan:

   ```powershell
   Get-Content sql/schema.sql | mysql -u root -p
   ```

2. Pastikan isi `src/main/resources/db.properties` sesuai dengan server MySQL Anda:

   ```properties
   db.url=jdbc:mysql://localhost:3306/si_koperasi
   db.user=root
   db.password=
   ```

## Menjalankan proyek

Dari folder `si-koperasi`, jalankan:

```bash
mvn -q compile exec:java -Dexec.mainClass=koperasi.Main
```

Flag `-Dexec.mainClass=koperasi.Main` diperlukan jika `pom.xml` belum memuat konfigurasi `mainClass` untuk plugin `exec`.
Tanpa flag ini, Maven berhenti dengan pesan bahwa main class belum ditentukan.

## Catatan

- Folder `target/` dihasilkan oleh Maven. Folder ini tidak perlu disertakan saat membuat ZIP pengumpulan.
- Jika muncul pesan "Database gagal diakses", periksa apakah MySQL sudah berjalan dan nilai di `db.properties` sudah benar.