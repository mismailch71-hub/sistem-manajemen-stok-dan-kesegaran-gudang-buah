import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private JTextField inputUser = new JTextField(16);
    private JPasswordField inputPass = new JPasswordField(16);
    private JButton masuk = new JButton("Masuk");
    private JButton bersihkan = new JButton("Bersihkan");
    private StafDAO stafDAO = new StafDAO();
    private Consumer<StafGudang> saatBerhasil;

    public LoginFrame() {
        this(null);
    }

    public LoginFrame(Consumer<StafGudang> saatBerhasil) {
        super("Login Staf Gudang");
        this.saatBerhasil = saatBerhasil;

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel judul = new JLabel("Login Staf Gudang");
        judul.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        isi.add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.add(new JLabel("Username"));
        form.add(inputUser);
        form.add(new JLabel("Password"));
        form.add(inputPass);
        isi.add(form, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bersihkan.addActionListener(e -> {
            inputUser.setText("");
            inputPass.setText("");
            inputUser.requestFocus();
        });
        masuk.addActionListener(e -> prosesLogin());
        inputPass.addActionListener(e -> prosesLogin());
        bawah.add(bersihkan);
        bawah.add(masuk);
        isi.add(bawah, BorderLayout.SOUTH);

        setContentPane(isi);
        getRootPane().setDefaultButton(masuk);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void prosesLogin() {
        String user = inputUser.getText().trim();
        String pass = new String(inputPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password harus diisi.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        masuk.setEnabled(false);
        StafGudang staf = stafDAO.login(user, pass);
        masuk.setEnabled(true);

        if (stafDAO.pesanError != null) {
            JOptionPane.showMessageDialog(this, "Kesalahan database:\n" + stafDAO.pesanError,
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (staf == null) {
            JOptionPane.showMessageDialog(this, "Username atau password tidak sesuai.",
                    "Login Gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Selamat datang, " + staf.namaLengkap + ".",
                "Login Berhasil", JOptionPane.INFORMATION_MESSAGE);
        if (saatBerhasil != null) {
            saatBerhasil.accept(staf);
        }
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}