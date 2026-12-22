package koperasi.view;

import static koperasi.view.Ui.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import koperasi.dao.PelangganDao;
import koperasi.dao.ProdukDao;
import koperasi.model.DetailPenjualan;
import koperasi.model.Pelanggan;
import koperasi.model.Penjualan;
import koperasi.model.Petugas;
import koperasi.model.Produk;
import koperasi.service.PenjualanService;

/** Form penjualan master-detail dengan opsi bayar nanti (jatuh tempo + denda). */
public class TransaksiPanel extends JPanel {

    private final Petugas petugas;
    private final Runnable setelahSimpan;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Produk", "Jumlah", "Harga", "Subtotal", ""}, 0) {
        @Override public boolean isCellEditable(int r, int k) { return false; }
    };
    private final List<DetailPenjualan> items = new ArrayList<>();
    private final JTextField cari = isian("Kode atau nama produk");
    private final JTextField jumlah = isian("Jumlah");
    private final JTextField jatuhTempo = isian("yyyy-MM-dd");
    private final JComboBox<Pelanggan> pelanggan = new JComboBox<>();
    private final JComboBox<String> caraBayar = new JComboBox<>(new String[]{"Lunas", "Bayar nanti"});
    private final JLabel lSubtotal = label("Rp 0", Font.BOLD, 17, TEKS);
    private final JLabel lDiskon = label("Rp 0", Font.PLAIN, 15, HIJAU);
    private final JLabel lTotal = label("Rp 0", Font.BOLD, 28, TEKS);
    private final JLabel pesan = label(" ", Font.PLAIN, 13, MERAH);
    private final JButton simpan = tombol("Simpan penjualan", HIJAU, Color.WHITE);
    private List<Produk> hasilCari = new ArrayList<>();

    public TransaksiPanel(Petugas petugas, Runnable setelahSimpan) {
        this.petugas = petugas;
        this.setelahSimpan = setelahSimpan;
        super.setLayout(new BorderLayout(0, 0));
        super.setBackground(LATAR);

        jumlah.setPreferredSize(new Dimension(92, jumlah.getPreferredSize().height));
        jatuhTempo.setText(LocalDate.now().plusDays(7).toString());
        jatuhTempo.setEnabled(false);

        JTable tabel = new JTable(model);
        JScrollPane scroll = tabel(tabel);
        tabel.setDefaultRenderer(Object.class, new AksiRenderer());
        tabel.getColumnModel().getColumn(4).setPreferredWidth(140);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(260);

        JButton tambah = tombol("Tambah", HIJAU, Color.WHITE);
        tambah.addActionListener(e -> tambahItem());
        cari.addActionListener(e -> cariProduk());
        jumlah.addActionListener(e -> tambahItem());

        JPanel atas = new JPanel(new BorderLayout(12, 0));
        atas.setBackground(Color.WHITE);
        atas.setBorder(jarak(20, 22, 20, 22));
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setBackground(Color.WHITE);
        kiri.add(cari);
        kiri.add(label("Jumlah", Font.PLAIN, 13, ABU));
        kiri.add(jumlah);
        kiri.add(tambah);
        atas.add(kiri, BorderLayout.CENTER);
        atas.add(pesan, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.setBackground(LATAR);
        tengah.setBorder(jarak(18, 22, 6, 22));
        tengah.add(atas, BorderLayout.NORTH);
        tengah.add(scroll, BorderLayout.CENTER);
        tengah.add(label("3 item. Ketik kode atau nama produk di kolom cari, lalu tekan Enter untuk menambah.",
                Font.PLAIN, 13, ABU), BorderLayout.SOUTH);

        JPanel kanan = new JPanel(new BorderLayout(0, 0));
        kanan.setBackground(Color.WHITE);
        kanan.setBorder(kotak(GARIS, 1, 20, 20));
        JPanel isiKanan = tumpuk(Color.WHITE,
                label("Pelanggan", Font.BOLD, 17, TEKS),
                Box.createVerticalStrut(14),
                pelanggan,
                Box.createVerticalStrut(8),
                label("Cara bayar", Font.PLAIN, 13, ABU),
                caraBayar,
                Box.createVerticalStrut(6),
                label("Jatuh tempo", Font.PLAIN, 13, ABU),
                jatuhTempo,
                Box.createVerticalStrut(20),
                baris(Color.WHITE, label("Subtotal", Font.PLAIN, 14, ABU), lSubtotal),
                baris(Color.WHITE, label("Diskon / denda", Font.PLAIN, 14, ABU), lDiskon),
                Box.createVerticalStrut(10),
                label("Total bayar", Font.PLAIN, 14, ABU),
                lTotal);
        kanan.add(isiKanan, BorderLayout.CENTER);
        JButton kosongkan = tombol("Kosongkan", Color.WHITE, TEKS);
        JPanel tombolBawah = tumpuk(Color.WHITE, simpan, Box.createVerticalStrut(8), kosongkan);
        kanan.add(tombolBawah, BorderLayout.SOUTH);

        JPanel konten = new JPanel(new GridBagLayout());
        konten.setBackground(LATAR);
        konten.setBorder(jarak(20, 22, 20, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1;
        g.gridy = 0; g.gridx = 0; g.weightx = 0.68;
        konten.add(tengah, g);
        g.gridx = 1; g.weightx = 0.32; g.insets = new Insets(0, 16, 0, 0);
        konten.add(kanan, g);

        JPanel halaman = new JPanel(new BorderLayout());
        halaman.setBackground(LATAR);
        halaman.add(label("Penjualan baru", Font.BOLD, 28, TEKS), BorderLayout.NORTH);
        halaman.add(konten, BorderLayout.CENTER);
        halaman.setBorder(jarak(24, 28, 24, 28));
        add(halaman, BorderLayout.CENTER);

        caraBayar.addActionListener(e -> {
            boolean nanti = "Bayar nanti".equals(caraBayar.getSelectedItem());
            jatuhTempo.setEnabled(nanti);
            if (nanti && jatuhTempo.getText().isBlank()) {
                jatuhTempo.setText(LocalDate.now().plusDays(7).toString());
            }
        });
        simpan.addActionListener(e -> simpanTransaksi());
        kosongkan.addActionListener(e -> bersihkan());

        muatPelanggan();
        ringkas();
    }

    private void muatPelanggan() {
        new SwingWorker<List<Pelanggan>, Void>() {
            @Override protected List<Pelanggan> doInBackground() throws Exception {
                return new PelangganDao().findAll();
            }
            @Override protected void done() {
                try {
                    for (Pelanggan p : get()) pelanggan.addItem(p);
                    if (pelanggan.getItemCount() > 0) pelanggan.setSelectedIndex(0);
                } catch (Exception e) {
                    pesan.setText("Gagal memuat pelanggan: " + e.getMessage());
                }
            }
        }.execute();
    }

    private void cariProduk() {
        String kata = cari.getText().trim();
        if (kata.isEmpty()) {
            pesan.setText("Masukkan kode atau nama produk terlebih dahulu.");
            return;
        }
        new SwingWorker<List<Produk>, Void>() {
            @Override protected List<Produk> doInBackground() throws Exception {
                return new ProdukDao().cari(kata);
            }
            @Override protected void done() {
                try {
                    hasilCari = get();
                    if (hasilCari.isEmpty()) {
                        pesan.setText("Produk tidak ditemukan.");
                    } else if (hasilCari.size() == 1) {
                        tambahDari(hasilCari.get(0));
                    } else {
                        String[] pilihan = hasilCari.stream().map(Produk::toString).toArray(String[]::new);
                        int p = JOptionPane.showOptionDialog(TransaksiPanel.this,
                                "Beberapa produk cocok. Pilih satu:", "Pilih produk",
                                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, pilihan, pilihan[0]);
                        if (p >= 0) tambahDari(hasilCari.get(p));
                    }
                } catch (Exception e) {
                    pesan.setText("Gagal mencari produk: " + e.getMessage());
                }
            }
        }.execute();
    }

    private void tambahItem() {
        if (hasilCari.size() == 1) {
            tambahDari(hasilCari.get(0));
        } else {
            cariProduk();
        }
    }

    private void tambahDari(Produk p) {
        try {
            double n = Double.parseDouble(jumlah.getText().trim().replace(",", "."));
            DetailPenjualan d = new DetailPenjualan(p, n);
            double sudah = items.stream().filter(x -> x.getProduk().getKode().equals(p.getKode()))
                    .mapToDouble(DetailPenjualan::getJumlah).sum();
            if (sudah + n > p.getStok()) {
                throw new IllegalArgumentException("Stok " + p.getNama() + " hanya tersisa " + p.getStok() + ".");
            }
            items.add(d);
            model.addRow(barisDetail(d));
            pesan.setText(" ");
            cari.setText("");
            jumlah.setText("");
            ringkas();
        } catch (NumberFormatException e) {
            pesan.setText("Jumlah harus berupa angka.");
        } catch (IllegalArgumentException e) {
            pesan.setText(e.getMessage());
        }
    }

    private Object[] barisDetail(DetailPenjualan d) {
        Produk p = d.getProduk();
        return new Object[]{p.getNama() + "\n" + p.getKode() + ", " + jenis(p),
                String.format("%.2f", d.getJumlah()), rupiah(p.getHarga()), rupiah(d.getSubtotal()), d};
    }

    private void ubahJumlah(int baris, double selisih) {
        if (baris < 0 || baris >= items.size()) return;
        DetailPenjualan d = items.get(baris);
        try {
            d.setJumlah(d.getJumlah() + selisih);
            model.setValueAt(String.format("%.2f", d.getJumlah()), baris, 1);
            model.setValueAt(rupiah(d.getSubtotal()), baris, 3);
            ringkas();
        } catch (IllegalArgumentException e) {
            pesan.setText(e.getMessage());
        }
    }

    private void hapusItem(int baris) {
        if (baris < 0 || baris >= items.size()) return;
        items.remove(baris);
        model.removeRow(baris);
        ringkas();
    }

    private void ringkas() {
        Penjualan sementara = new Penjualan();
        for (DetailPenjualan d : items) sementara.tambahDetail(d);
        Pelanggan p = (Pelanggan) pelanggan.getSelectedItem();
        double subtotal = sementara.getSubtotal();
        double diskon = p == null ? 0 : Math.round(subtotal * p.getPersenDiskon() / 100);
        lSubtotal.setText(rupiah(subtotal));
        lDiskon.setText(p instanceof koperasi.model.AnggotaKoperasi
                ? "- " + rupiah(diskon) + " (diskon anggota 10%)" : rupiah(0));
        lTotal.setText(rupiah(subtotal - diskon));
    }

    private void simpanTransaksi() {
        Pelanggan p = (Pelanggan) pelanggan.getSelectedItem();
        if (p == null) {
            pesan.setText("Pilih pelanggan terlebih dahulu.");
            return;
        }
        if (items.isEmpty()) {
            pesan.setText("Keranjang masih kosong.");
            return;
        }
        try {
            boolean nanti = "Bayar nanti".equals(caraBayar.getSelectedItem());
            Penjualan j = new Penjualan();
            j.setTanggal(java.time.LocalDateTime.now());
            j.setPelanggan(p);
            j.setPetugas(petugas);
            j.setStatus(nanti ? "BELUM_BAYAR" : "LUNAS");
            if (nanti) {
                j.setJatuhTempo(LocalDate.parse(jatuhTempo.getText().trim()));
            } else {
                j.setTanggalBayar(LocalDate.now());
            }
            for (DetailPenjualan d : items) {
                j.tambahDetail(new DetailPenjualan(d.getProduk(), d.getJumlah()));
            }

            String no = new PenjualanService().simpan(j);
            JOptionPane.showMessageDialog(this,
                    "Penjualan " + no + " tersimpan.\nTotal: " + rupiah(j.getTotalBayar())
                            + (nanti ? "\nJatuh tempo: " + j.getJatuhTempo() : ""),
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            bersihkan();
            if (setelahSimpan != null) setelahSimpan.run();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Transaksi gagal: " + e.getMessage()
                    + "\nPerubahan dibatalkan (rollback).", "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bersihkan() {
        items.clear();
        model.setRowCount(0);
        cari.setText("");
        jumlah.setText("");
        hasilCari = new ArrayList<>();
        pesan.setText(" ");
        ringkas();
    }

    private static String rupiah(double n) {
        return String.format("Rp %,.0f", n).replace(',', '.');
    }

    private static String jenis(Produk p) {
        return p instanceof koperasi.model.Timbang ? "per kg" : "per pcs";
    }

    /** Tombol kecil per baris: kurangi, tambah, hapus. */
    private class AksiRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable tabel, Object nilai,
                boolean pilih, boolean fokus, int baris, int kolom) {
            if (kolom == 4 && nilai instanceof DetailPenjualan) {
                JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 6));
                p.setBackground(pilih ? MUDA : Color.WHITE);
                p.add(tombolKecil("−", e -> ubahJumlah(tabel.convertRowIndexToModel(baris), -1)));
                p.add(tombolKecil("+", e -> ubahJumlah(tabel.convertRowIndexToModel(baris), 1)));
                p.add(tombolKecil("✕", e -> hapusItem(tabel.convertRowIndexToModel(baris))));
                return p;
            }
            Component c = super.getTableCellRendererComponent(tabel, nilai, pilih, fokus, baris, kolom);
            c.setBackground(pilih ? MUDA : Color.WHITE);
            return c;
        }
    }

    private static JButton tombolKecil(String teks, java.awt.event.ActionListener aksi) {
        JButton b = new JButton(teks);
        b.setFont(font(Font.BOLD, 14));
        b.setBackground(Color.WHITE);
        b.setForeground(TEKS);
        b.setBorder(jarak(2, 8, 2, 8));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(aksi);
        return b;
    }
}
