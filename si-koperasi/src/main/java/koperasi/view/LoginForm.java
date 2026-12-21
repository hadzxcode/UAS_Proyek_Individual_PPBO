package koperasi.view;

import static koperasi.view.Ui.*;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import koperasi.dao.PetugasDao;
import koperasi.model.Petugas;

public class LoginForm extends JFrame {

    private final JTextField txtUser = isian("Username");
    private final JPasswordField txtPass = new JPasswordField(18);
    private final JPanel kotakPass = new JPanel(new BorderLayout());
    private final JLabel salah = label(" ", Font.PLAIN, 13, MERAH);

    public LoginForm() {
        super("SI-Koperasi");

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBackground(HIJAU);
        kiri.setBorder(jarak(90, 56, 70, 40));
        kiri.add(tumpuk(HIJAU,
                label("SI-Koperasi", Font.BOLD, 40, Color.WHITE),
                label("<html><div style='width:250px'><br>Catat penjualan, kelola stok, dan cetak struk "
                        + "koperasi mahasiswa dari satu aplikasi.</div></html>", Font.PLAIN, 18, Color.WHITE)),
                BorderLayout.NORTH);
        kiri.add(statusDb(Color.WHITE), BorderLayout.SOUTH);
        kiri.setPreferredSize(new Dimension(400, 600));

        txtPass.setBorder(jarak(9, 12, 9, 12));
        JToggleButton lihat = new JToggleButton("Lihat");
        lihat.setContentAreaFilled(false);
        lihat.setBorder(jarak(0, 8, 0, 12));
        char titik = txtPass.getEchoChar();
        lihat.addActionListener(e -> txtPass.setEchoChar(lihat.isSelected() ? (char) 0 : titik));
        kotakPass.setBackground(Color.WHITE);
        kotakPass.setBorder(kotak(GARIS, 1, 0, 0));
        kotakPass.add(txtPass);
        kotakPass.add(lihat, BorderLayout.EAST);

        JButton masuk = tombol("Masuk", HIJAU, Color.WHITE);
        JLabel petunjuk = label("Tekan Enter untuk masuk", Font.PLAIN, 13, ABU);
        petunjuk.setHorizontalAlignment(JLabel.CENTER);
        petunjuk.setBorder(jarak(12, 0, 0, 0));

        JPanel form = tumpuk(Color.WHITE,
                label("Masuk", Font.BOLD, 32, TEKS),
                label("<html>Gunakan akun petugas kasir.<br><br></html>", Font.PLAIN, 15, ABU),
                label("Username", Font.BOLD, 14, TEKS), txtUser,
                label("<html><br>Password</html>", Font.BOLD, 14, TEKS), kotakPass,
                salah, masuk, petunjuk);
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setBackground(Color.WHITE);
        kanan.add(form);

        add(kiri, BorderLayout.WEST);
        add(kanan);
        masuk.addActionListener(e -> masuk());
        getRootPane().setDefaultButton(masuk);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Rectangle layar = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1000, layar.width), Math.min(640, layar.height));
        setLocationRelativeTo(null);
    }

    private void gagal(String teks) {
        salah.setText("<html><div style='width:280px'>⚠ " + teks + "</div></html>");
        kotakPass.setBorder(kotak(MERAH, 2, 0, 0));
    }

    private void masuk() {
        try {
            Petugas p = new PetugasDao().login(txtUser.getText().trim(), new String(txtPass.getPassword()));
            if (p == null) {
                gagal("Username atau password salah. Periksa huruf besar dan kecil, lalu coba lagi.");
                return;
            }
            new MenuUtama(p).setVisible(true);
            dispose();
        } catch (SQLException e) {
            gagal("Database gagal diakses: " + e.getMessage());
        }
    }
}
