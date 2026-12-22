# Tugas Minggu 15 — UAS Praktik PBO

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
│   └── sketsa_antarmuka/                      # sketsa UI (01–05)
└── si-koperasi/                               # proyek Maven Java 17
    ├── pom.xml
    ├── sql/schema.sql
    └── src/main/
        ├── java/koperasi/                     # model, dao, service, util, view
        └── resources/db.properties
```

## Menjalankan proyek

Lihat petunjuk lengkap di [`si-koperasi/README.md`](si-koperasi/README.md).

Singkatnya:

```bash
cd si-koperasi
mvn -q compile exec:java
```
