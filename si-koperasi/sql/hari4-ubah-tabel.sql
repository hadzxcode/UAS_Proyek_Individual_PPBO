-- Jalankan SEKALI bila database si_koperasi sudah dibuat dari schema.sql lama.
USE si_koperasi;
ALTER TABLE penjualan
    MODIFY status VARCHAR(15) DEFAULT 'LUNAS',
    ADD COLUMN jatuh_tempo DATE NULL,
    ADD COLUMN tgl_bayar DATE NULL,
    ADD COLUMN denda DECIMAL(12,2) DEFAULT 0;
