package koperasi.view;

import static koperasi.view.Ui.*;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import koperasi.dao.PetugasDao;
import koperasi.model.Petugas;

public class LoginForm extends JFrame {

    private final JTextField txtUser = isian("Username");
    private final JPasswordField txtPass = new JPasswordField();
    private final JPanel kotakPass = new JPanel(new BorderLayout());
    private final JLabel salah = label(" ", Font.PLAIN, 13, MERAH);
    private final JButton masuk = tombol("Masuk", HIJAU, Color.WHITE);

    public LoginForm() {
        super("SI-Koperasi");

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBackground(HIJAU);
        kiri.setBorder(jarak(72, 48, 48, 48));
        kiri.add(tumpuk(HIJAU,
                label("SI-Koperasi", Font.BOLD, 40, Color.WHITE),
                Box.createVerticalStrut(10),
                label("<html><div style='width:260px; line-height:1.5;'>Catat penjualan, kelola stok, dan cetak struk "
                        + "koperasi mahasiswa dari satu aplikasi.</div></html>", Font.PLAIN, 17, new Color(0xE6F2EF))),
                BorderLayout.NORTH);
        kiri.add(statusDb(new Color(0xD8ECE7)), BorderLayout.SOUTH);
        kiri.setMinimumSize(new Dimension(300, 0));

        // password field styling
        txtPass.setFont(font(Font.PLAIN, 14));
        txtPass.setOpaque(false);
        txtPass.setBorder(jarak(10, 12, 10, 12));
        JToggleButton lihat = new JToggleButton("Lihat");
        lihat.setFont(font(Font.BOLD, 12));
        lihat.setForeground(ABU);
        lihat.setContentAreaFilled(false);
        lihat.setBorder(jarak(0, 8, 0, 12));
        lihat.setFocusPainted(false);
        lihat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        char titik = txtPass.getEchoChar();
        lihat.addActionListener(e -> {
            txtPass.setEchoChar(lihat.isSelected() ? (char) 0 : titik);
            lihat.setText(lihat.isSelected() ? "Sembunyikan" : "Lihat");
        });
        kotakPass.setOpaque(true);
        kotakPass.setBackground(Color.WHITE);
        aturBorderIsian(kotakPass);
        kotakPass.add(txtPass);
        kotakPass.add(lihat, BorderLayout.EAST);
        pasangFokusPass();

        JLabel petunjuk = label("Tekan Enter untuk masuk", Font.PLAIN, 13, ABU);
        petunjuk.setHorizontalAlignment(JLabel.CENTER);
        petunjuk.setBorder(jarak(12, 0, 0, 0));

        JLabel judul = label("Masuk", Font.BOLD, 32, TEKS);
        JLabel sub = label("<html>Gunakan akun petugas kasir.<br><br></html>", Font.PLAIN, 15, ABU);

        JPanel form = tumpuk(Color.WHITE,
                judul,
                Box.createVerticalStrut(6),
                sub,
                label("Username", Font.BOLD, 14, TEKS),
                Box.createVerticalStrut(6),
                txtUser,
                Box.createVerticalStrut(16),
                label("Password", Font.BOLD, 14, TEKS),
                Box.createVerticalStrut(6),
                kotakPass,
                Box.createVerticalStrut(8),
                salah,
                Box.createVerticalStrut(10),
                masuk,
                petunjuk);
        form.setBorder(jarak(8, 8, 8, 8));

        JPanel formWrap = new JPanel(new GridBagLayout());
        formWrap.setBackground(Color.WHITE);
        formWrap.setBorder(jarak(24, 24, 24, 24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0;
        gc.weightx = 1; gc.weighty = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.CENTER;
        gc.insets = new Insets(0, 0, 0, 0);
        form.setMaximumSize(new Dimension(420, Integer.MAX_VALUE));
        formWrap.add(form, gc);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kiri, formWrap);
        split.setDividerSize(0);
        split.setBorder(null);
        split.setResizeWeight(0.42);
        split.setContinuousLayout(true);
        add(split);

        // bersihkan error saat mengetik
        DocumentListener bersih = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { bersihkanGalat(); }
            public void removeUpdate(DocumentEvent e) { bersihkanGalat(); }
            public void changedUpdate(DocumentEvent e) { bersihkanGalat(); }
        };
        txtUser.getDocument().addDocumentListener(bersih);
        txtPass.getDocument().addDocumentListener(bersih);

        masuk.addActionListener(e -> masuk());
        getRootPane().setDefaultButton(masuk);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 520));
        Rectangle layar = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1000, layar.width), Math.min(640, layar.height));
        setLocationRelativeTo(null);

        // fokus awal
        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) { txtUser.requestFocusInWindow(); }
        });
    }

    private void aturBorderIsian(JPanel p) {
        p.setBorder(BorderFactory.createCompoundBorder(
                new RoundedLineBorder(GARIS, 1, 10),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));
        p.putClientProperty("ui.borderColor", GARIS);
    }

    private void setBorderKotakPass(Color warna, int tebal) {
        kotakPass.setBorder(BorderFactory.createCompoundBorder(
                new RoundedLineBorder(warna, tebal, 10),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));
        kotakPass.repaint();
    }

    private void pasangFokusPass() {
        FocusAdapter fa = new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (!Boolean.TRUE.equals(kotakPass.getClientProperty("ui.invalid"))) setBorderKotakPass(HIJAU, 2);
            }
            @Override public void focusLost(FocusEvent e) {
                if (!txtPass.isFocusOwner() && !Boolean.TRUE.equals(kotakPass.getClientProperty("ui.invalid"))) {
                    setBorderKotakPass(GARIS, 1);
                }
            }
        };
        txtPass.addFocusListener(fa);
    }

    // border bulat lokal untuk panel password
    private static class RoundedLineBorder implements javax.swing.border.Border {
        private final Color warna; private final int tebal; private final int arc;
        RoundedLineBorder(Color warna, int tebal, int arc) { this.warna = warna; this.tebal = tebal; this.arc = arc; }
        public Insets getBorderInsets(Component c) { return new Insets(tebal, tebal, tebal, tebal); }
        public boolean isBorderOpaque() { return false; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.setStroke(new BasicStroke(tebal));
            int off = tebal / 2;
            g2.drawRoundRect(x + off, y + off, width - tebal, height - tebal, arc, arc);
            g2.dispose();
        }
    }

    private void bersihkanGalat() {
        salah.setText(" ");
        kotakPass.putClientProperty("ui.invalid", false);
        tandaiIsian(txtUser, false);
        if (!txtPass.isFocusOwner()) setBorderKotakPass(GARIS, 1);
        else setBorderKotakPass(HIJAU, 2);
    }

    private void gagal(String teks) {
        salah.setText("<html><div style='width:320px'>&#9888; " + teks + "</div></html>");
        kotakPass.putClientProperty("ui.invalid", true);
        tandaiIsian(txtUser, true);
        setBorderKotakPass(MERAH, 2);
    }

    private void masuk() {
        bersihkanGalat();
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            gagal("Username dan password wajib diisi.");
            if (user.isEmpty()) txtUser.requestFocusInWindow(); else txtPass.requestFocusInWindow();
            return;
        }
        masuk.setEnabled(false);
        masuk.setText("Memeriksa...");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<Petugas, Void>() {
            private String err;
            @Override protected Petugas doInBackground() {
                try {
                    return new PetugasDao().login(user, pass);
                } catch (SQLException e) {
                    err = e.getMessage();
                    return null;
                }
            }
            @Override protected void done() {
                masuk.setEnabled(true);
                masuk.setText("Masuk");
                setCursor(Cursor.getDefaultCursor());
                try {
                    if (err != null) {
                        gagal("Database gagal diakses: " + err);
                        return;
                    }
                    Petugas p = get();
                    if (p == null) {
                        gagal("Username atau password salah. Periksa huruf besar dan kecil, lalu coba lagi.");
                        txtPass.requestFocusInWindow();
                        txtPass.selectAll();
                        return;
                    }
                    new MenuUtama(p).setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    gagal("Terjadi kesalahan: " + ex.getMessage());
                }
            }
        }.execute();
    }
}
