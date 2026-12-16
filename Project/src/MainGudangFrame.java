import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MainGudangFrame extends JFrame {

    private final StafGudang stafAktif;
    private final List<BatchBuah> daftarBatch;

    private PanelInputBatch panelInputBatch;
    private PanelMonitoringStok panelMonitoringStok;
    private PanelTransaksiStok panelTransaksiStok;
    private PanelRiwayatTransaksi panelRiwayatTransaksi;

    public MainGudangFrame(StafGudang stafAktif, List<BatchBuah> daftarBatch) {
        this.stafAktif = stafAktif;
        this.daftarBatch = daftarBatch;

        setTitle("Aplikasi Gudang Buah - Dashboard Utama");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        inisialisasiKomponen();
    }

    private void inisialisasiKomponen() {
        setLayout(new BorderLayout());

        // Header info staf login & tombol logout
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(10, 16, 10, 16));

        String infoStaf = (stafAktif != null)
                ? "Petugas: " + stafAktif.namaLengkap + " (" + stafAktif.username + ")"
                : "Petugas Gudang";
        JLabel lblStaf = new JLabel(infoStaf);
        lblStaf.setFont(new Font("Arial", Font.BOLD, 14));

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            LoginFrame loginFrame = new LoginFrame(stafBaru -> {
                if (stafBaru != null) {
                    new MainGudangFrame(stafBaru, daftarBatch).setVisible(true);
                }
            });
            loginFrame.setVisible(true);
        });

        headerPanel.add(lblStaf, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);

        // Callback sinkronisasi saat ada perubahan batch atau transaksi
        Runnable refreshSemuaPanel = this::sinkronkanData;

        // Inisialisasi panel sesuai konstruktor masing-masing kelas
        panelInputBatch = new PanelInputBatch(daftarBatch, refreshSemuaPanel);
        panelMonitoringStok = new PanelMonitoringStok(daftarBatch);
        panelTransaksiStok = new PanelTransaksiStok(daftarBatch, stafAktif, refreshSemuaPanel);
        panelRiwayatTransaksi = new PanelRiwayatTransaksi(stafAktif);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Input Batch", panelInputBatch);
        tabbedPane.addTab("Monitoring Stok", panelMonitoringStok);
        tabbedPane.addTab("Transaksi Stok", panelTransaksiStok);
        tabbedPane.addTab("Riwayat Transaksi", panelRiwayatTransaksi);

        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        // Muat data awal saat frame dibuka
        sinkronkanData();
    }

    private void sinkronkanData() {
        if (panelMonitoringStok != null) {
            panelMonitoringStok.refreshTabel();
        }
        if (panelTransaksiStok != null) {
            panelTransaksiStok.muatUlangBatch();
        }
        if (panelRiwayatTransaksi != null) {
            panelRiwayatTransaksi.muatRiwayat();
        }
    }
}
