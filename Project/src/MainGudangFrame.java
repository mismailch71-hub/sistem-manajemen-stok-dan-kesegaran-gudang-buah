import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

public class MainGudangFrame extends JFrame {

    private final StafGudang stafAktif;
    private final List<BatchBuah> daftarBatch;
    private final BatchBuahDAO batchBuahDAO = new BatchBuahDAO();

    private PanelInputBatch panelInputBatch;
    private PanelMonitoringStok panelMonitoringStok;
    private PanelTransaksiStok panelTransaksiStok;
    private PanelRiwayatTransaksi panelRiwayatTransaksi;

    private SimulasiKesegaranThread simulasiThread;
    private Thread threadRunner;

    private JLabel lblJumlahBatch;

    public MainGudangFrame(StafGudang stafAktif, List<BatchBuah> daftarBatch) {
        this.stafAktif = stafAktif;
        this.daftarBatch = daftarBatch;

        Theme.terapkanGlobal();

        setTitle("Gudang Buah — Dashboard Operasional");
        setSize(1160, 740);
        setMinimumSize(new Dimension(960, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        inisialisasiKomponen();
    }

    private void inisialisasiKomponen() {
        JPanel rootPanel = new JPanel(new BorderLayout(0, 12));
        rootPanel.setBackground(Theme.BG_UTAMA);
        rootPanel.setBorder(new EmptyBorder(12, 16, 16, 16));
        setContentPane(rootPanel);

        rootPanel.add(buatHeaderPanel(), BorderLayout.NORTH);
        rootPanel.add(buatKontenTab(), BorderLayout.CENTER);
        rootPanel.add(buatFooterPanel(), BorderLayout.SOUTH);

        sinkronkanData();
        mulaiThreadSimulasi();
    }

    private void mulaiThreadSimulasi() {
        simulasiThread = new SimulasiKesegaranThread(daftarBatch, () -> {
            if (panelMonitoringStok != null) {
                panelMonitoringStok.refreshTabel();
            }
            if (panelTransaksiStok != null) {
                panelTransaksiStok.muatUlangBatch();
            }
            if (lblJumlahBatch != null) {
                synchronized (daftarBatch) {
                    lblJumlahBatch.setText("Batch aktif: " + daftarBatch.size());
                }
            }
        });

        panelMonitoringStok.setThreadSimulasi(simulasiThread);

        threadRunner = new Thread(simulasiThread);
        threadRunner.setDaemon(true);
        threadRunner.start();
    }

    private JPanel buatHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout(16, 0));
        headerPanel.setBackground(Theme.HEADER_GELAP);
        headerPanel.setBorder(new CompoundBorder(
                new LineBorder(Theme.HEADER_SUB, 1, true),
                new EmptyBorder(14, 20, 14, 20)
        ));

        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setOpaque(false);

        JLabel lblJudul = new JLabel("GUDANG BUAH");
        lblJudul.setFont(Theme.FONT_JUDUL);
        lblJudul.setForeground(Theme.KARTU_PUTIH);

        JLabel lblSub = new JLabel("Manajemen Batch, Level Kesegaran & Distribusi");
        lblSub.setFont(Theme.FONT_SUBJUDUL);
        lblSub.setForeground(Theme.TEKS_SOFT_HIJAU);

        kiri.add(lblJudul);
        kiri.add(Box.createVerticalStrut(2));
        kiri.add(lblSub);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);

        String teksPetugas = (stafAktif != null)
                ? stafAktif.namaLengkap + "  •  @" + stafAktif.username
                : "Petugas Gudang";

        JLabel badgePetugas = new JLabel(teksPetugas);
        badgePetugas.setFont(Theme.FONT_LABEL);
        badgePetugas.setForeground(Theme.KARTU_PUTIH);
        badgePetugas.setOpaque(true);
        badgePetugas.setBackground(Theme.HEADER_SUB);
        badgePetugas.setBorder(new EmptyBorder(7, 12, 7, 12));

        JButton btnRefresh = Theme.buatTombol("Refresh", Theme.AKSEN_HOVER, Theme.KARTU_PUTIH);
        btnRefresh.addActionListener(e -> {
            sinkronkanData();
            JOptionPane.showMessageDialog(
                    this,
                    "Data berhasil disinkronkan dari database.",
                    "Refresh Selesai",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        JButton btnLogout = Theme.buatTombolBahaya("Logout");
        btnLogout.addActionListener(e -> prosesLogout());

        kanan.add(badgePetugas);
        kanan.add(btnRefresh);
        kanan.add(btnLogout);

        headerPanel.add(kiri, BorderLayout.WEST);
        headerPanel.add(kanan, BorderLayout.EAST);

        return headerPanel;
    }

    private JTabbedPane buatKontenTab() {
        Runnable refreshSemuaPanel = this::sinkronkanData;

        panelInputBatch = new PanelInputBatch(daftarBatch, batchBuahDAO, refreshSemuaPanel);
        panelMonitoringStok = new PanelMonitoringStok(daftarBatch, batchBuahDAO);
        panelTransaksiStok = new PanelTransaksiStok(daftarBatch, stafAktif, refreshSemuaPanel);
        panelRiwayatTransaksi = new PanelRiwayatTransaksi(stafAktif);

        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(Theme.FONT_LABEL);
        tabbedPane.setBackground(Theme.BG_UTAMA);
        tabbedPane.setForeground(Theme.TEKS_UTAMA);
        tabbedPane.setBorder(new LineBorder(Theme.BORDER_HALUS, 1));

        tabbedPane.addTab("  Input Batch  ", bungkusKartuPanel(panelInputBatch));
        tabbedPane.addTab("  Monitoring Stok  ", bungkusKartuPanel(panelMonitoringStok));
        tabbedPane.addTab("  Transaksi Stok  ", bungkusKartuPanel(panelTransaksiStok));
        tabbedPane.addTab("  Riwayat Transaksi  ", bungkusKartuPanel(panelRiwayatTransaksi));

        return tabbedPane;
    }

    private JPanel bungkusKartuPanel(JComponent panel) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.KARTU_PUTIH);
        wrapper.setBorder(new EmptyBorder(8, 8, 8, 8));
        wrapper.add(panel, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buatFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.KARTU_PUTIH);
        footer.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, Theme.BORDER_HALUS),
                new EmptyBorder(6, 12, 6, 12)
        ));

        JLabel lblInfo = new JLabel("Status: Terhubung ke workspace gudang");
        lblInfo.setFont(Theme.FONT_FOOTER);
        lblInfo.setForeground(Theme.TEKS_REDUP);

        lblJumlahBatch = new JLabel("Batch aktif: 0");
        lblJumlahBatch.setFont(Theme.FONT_FOOTER.deriveFont(Font.BOLD));
        lblJumlahBatch.setForeground(Theme.AKSEN_UTAMA);

        footer.add(lblInfo, BorderLayout.WEST);
        footer.add(lblJumlahBatch, BorderLayout.EAST);
        return footer;
    }

    private void prosesLogout() {
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin keluar dari sesi petugas?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        if (simulasiThread != null) {
            simulasiThread.hentikan();
        }
        if (threadRunner != null) {
            threadRunner.interrupt();
        }

        dispose();
        LoginFrame loginFrame = new LoginFrame(stafBaru -> {
            if (stafBaru != null) {
                new MainGudangFrame(stafBaru, daftarBatch).setVisible(true);
            }
        });
        loginFrame.setVisible(true);
    }

    private void sinkronkanData() {
        if (panelInputBatch != null) {
            panelInputBatch.muatJenisBuah();
        }
        if (panelMonitoringStok != null) {
            panelMonitoringStok.muatUlangDariDatabase();
        }
        if (panelTransaksiStok != null) {
            panelTransaksiStok.muatUlangBatch();
        }
        if (panelRiwayatTransaksi != null) {
            panelRiwayatTransaksi.muatRiwayat();
        }
        if (lblJumlahBatch != null) {
            synchronized (daftarBatch) {
                lblJumlahBatch.setText("Batch aktif: " + daftarBatch.size());
            }
        }
    }
}