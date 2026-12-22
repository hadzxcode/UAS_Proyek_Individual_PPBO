package koperasi.view;

import static koperasi.view.Ui.*;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import koperasi.dao.PenjualanDao;
import koperasi.service.PenjualanService;

/** Form pelunasan tagihan: menampilkan denda keterlambatan secara polimorfis. */
public class PelunasanPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"No. penjualan", "Pelanggan", "Jenis", "Jatuh tempo", "Total", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int k) { return false; }
    };
    private final JTable tabel = new JTable(model);
    private final JTextField tanggalBayar = isian("yyyy-MM-dd");
    private final JLabel lInfo = label("Pilih tagihan di tabel.", Font.PLAIN, 13, ABU);
    private final JLabel lDenda = label("Rp 0", Font.BOLD, 17, MERAH);
    private final JLabel lTagihan = label("Rp 0", Font.BOLD, 26, TEKS);
    private final JButton bayar = tombol("Bayar sekarang", HIJAU, Color.WHITE);

    public PelunasanPanel() {
        setLayout(new BorderLayout());
        setBackground(LATAR);

        tanggalBayar.setText(LocalDate.now().toString());

        JPanel kiri = new JPanel(new BorderLayout(0, 10));
        kiri.setBackground(LATAR);
        kiri.setBorder(jarak(20, 24, 20, 24));
        kiri.add(label("Tagihan belum lunas", Font.BOLD, 24, TEKS), BorderLayout.NORTH);
        kiri.add(tabel(tabel), BorderLayout.CENTER);

        JPanel kanan = new JPanel(new BorderLayout(0, 0));
        kanan.setBackground(Color.WHITE);
        kanan.setBorder(kotak(GARIS, 1, 20, 20));
        JPanel isi = tumpuk(Color.WHITE,
                label("Pelunasan", Font.BOLD, 18, TEKS),
                Box.createVerticalStrut(14),
                lInfo,
                Box.createVerticalStrut(12),
                label("Tanggal bayar", Font.PLAIN, 13, ABU),
                tanggalBayar,
                Box.createVerticalStrut(14),
                label("Denda keterlambatan", Font.PLAIN, 13, ABU),
                lDenda,
                Box.createVerticalStrut(8),
                label("Total tagihan (total + denda)", Font.PLAIN, 13, ABU),
                lTagihan,
                Box.createVerticalStrut(18),
                bayar);
        kanan.add(isi, BorderLayout.CENTER);

        JPanel konten = new JPanel(new GridBagLayout());
        konten.setBackground(LATAR);
        konten.setBorder(jarak(18, 20, 18, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH; g.weighty = 1; g.gridy = 0;
        g.gridx = 0; g.weightx = 0.7; konten.add(kiri, g);
        g.gridx = 1; g.weightx = 0.3; g.insets = new Insets(0, 14, 0, 0);
        konten.add(kanan, g);

        JPanel halaman = new JPanel(new BorderLayout());
        halaman.setBackground(LATAR);
        halaman.add(label("Pelunasan tagihan", Font.BOLD, 28, TEKS), BorderLayout.NORTH);
        halaman.add(konten, BorderLayout.CENTER);
        halaman.setBorder(jarak(24, 28, 24, 28));
        add(halaman, BorderLayout.CENTER);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pratinjau();
        });
        tanggalBayar.addActionListener(e -> pratinjau());
        bayar.addActionListener(e -> lunasi());

        muat();
    }

    private void muat() {
        new SwingWorker<List<Object[]>, Void>() {
            private String err;
            @Override protected List<Object[]> doInBackground() {
                try { return new PenjualanDao().belumBayar(); }
                catch (SQLException e) { err = e.getMessage(); return List.of(); }
            }
            @Override protected void done() {
                try {
                    model.setRowCount(0);
                    for (Object[] baris : get()) model.addRow(baris);
                    if (err != null) lInfo.setText("Gagal memuat: " + err);
                    else if (model.getRowCount() == 0) lInfo.setText("Tidak ada tagihan belum lunas.");
                    else { tabel.setRowSelectionInterval(0, 0); pratinjau(); }
                } catch (Exception e) {
                    lInfo.setText("Gagal memuat: " + e.getMessage());
                }
            }
        }.execute();
    }

    private String noTerpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : String.valueOf(model.getValueAt(baris, 0));
    }

    private void pratinjau() {
        String no = noTerpilih();
        if (no == null) return;
        try {
            LocalDate tgl = LocalDate.parse(tanggalBayar.getText().trim());
            double denda = new PenjualanService().hitungDenda(no, tgl);
            int baris = tabel.getSelectedRow();
            double total = Double.parseDouble(String.valueOf(model.getValueAt(baris, 4))
                    .replace("Rp ", "").replace(".", ""));
            lInfo.setText(no + " — jatuh tempo " + model.getValueAt(baris, 3)
                    + " — dibayar " + tgl);
            lDenda.setText(denda > 0 ? rupiah(denda) + " (telat "
                    + java.time.temporal.ChronoUnit.DAYS.between(
                            LocalDate.parse(String.valueOf(model.getValueAt(baris, 3))), tgl) + " hari)"
                    : "Rp 0 (tepat waktu)");
            lTagihan.setText(rupiah(total + denda));
        } catch (Exception e) {
            lInfo.setText("Periksa tanggal bayar (yyyy-MM-dd): " + e.getMessage());
        }
    }

    private void lunasi() {
        String no = noTerpilih();
        if (no == null) {
            JOptionPane.showMessageDialog(this, "Pilih tagihan terlebih dahulu.", "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            LocalDate tgl = LocalDate.parse(tanggalBayar.getText().trim());
            double denda = new PenjualanService().lunasi(no, tgl);
            JOptionPane.showMessageDialog(this,
                    "Tagihan " + no + " lunas.\nDenda: " + rupiah(denda),
                    "Pembayaran berhasil", JOptionPane.INFORMATION_MESSAGE);
            muat();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Pembayaran gagal: " + e.getMessage()
                    + "\nPerubahan dibatalkan (rollback).", "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String rupiah(double n) {
        return String.format("Rp %,.0f", n).replace(',', '.');
    }
}
