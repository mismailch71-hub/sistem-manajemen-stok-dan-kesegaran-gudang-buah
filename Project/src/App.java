import javax.swing.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            // Koleksi bersama (thread-safe) untuk batch buah yang dimonitor/diperbarui
            List<BatchBuah> daftarBatch = Collections.synchronizedList(new ArrayList<>());

            // Tampilkan form login terlebih dahulu (Paket A)
            LoginFrame loginFrame = new LoginFrame(stafLogin -> {
                if (stafLogin != null) {
                    MainGudangFrame mainFrame = new MainGudangFrame(stafLogin, daftarBatch);
                    mainFrame.setVisible(true);
                }
            });
            loginFrame.setVisible(true);
        });
    }
}
