import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class PanelMonitoringStok extends JPanel {
    private final List<BatchBuah> daftarBatch;
    private final BatchBuahDAO batchBuahDAO;
    private SimulasiKesegaranThread threadSimulasi;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID Batch", "Nama Buah", "Kategori", "Stok (kg)", "Harga Awal", "Harga Aktif/kg", "Usia (Hari)", "Kesegaran & Kegunaan"},
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);
    private final JLabel lblStatus = new JLabel("Hari: 0 | 3 detik = 1 hari | Berjalan");
    private final JButton btnToggle = new JButton("Pause Thread");

    PanelMonitoringStok(List<BatchBuah> daftarBatch, BatchBuahDAO batchBuahDAO) {
        this.daftarBatch = daftarBatch;
        this.batchBuahDAO = batchBuahDAO;

        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createTitledBorder("Monitoring Stok & Kesegaran"));

        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bawah.add(lblStatus);
        bawah.add(btnToggle);
        add(bawah, BorderLayout.SOUTH);

        btnToggle.addActionListener(e -> {
            if (threadSimulasi != null) {
                boolean pauseBaru = !threadSimulasi.isDijeda();
                threadSimulasi.setDijeda(pauseBaru);
                btnToggle.setText(pauseBaru ? "Start Thread" : "Pause Thread");
                refreshTabel();
            }
        });
    }

    void setThreadSimulasi(SimulasiKesegaranThread threadSimulasi) {
        this.threadSimulasi = threadSimulasi;
    }

    String getSelectedIdBatch() {
        int baris = tabel.getSelectedRow();
        return baris >= 0 ? model.getValueAt(baris, 0).toString() : null;
    }

    void muatUlangDariDatabase() {
        List<BatchBuah> dariDb = batchBuahDAO.ambilSemuaBatch();
        if (batchBuahDAO.pesanError == null) {
            synchronized (daftarBatch) {
                daftarBatch.clear();
                daftarBatch.addAll(dariDb);
            }
        }
        refreshTabel();
    }

    void refreshTabel() {
        model.setRowCount(0);
        synchronized (daftarBatch) {
            for (BatchBuah b : daftarBatch) {
                if (b.stokKg > 0.0001) {
                    String info = b.kesegaranDanKegunaan != null ? b.kesegaranDanKegunaan : "";
                    model.addRow(new Object[]{
                            b.idBatch,
                            b.namaBuah,
                            b.kategori,
                            String.format("%.2f", b.stokKg),
                            String.format("Rp %.0f", b.hargaAwalPerKg),
                            String.format("Rp %.0f", b.hargaAktifPerKg),
                            b.usiaHari,
                            info
                    });
                }
            }
        }
        if (threadSimulasi != null) {
            String status = threadSimulasi.isDijeda() ? "Dijeda" : "Berjalan";
            lblStatus.setText("Hari: " + threadSimulasi.getHariSimulasi() + " | 3 detik = 1 hari | " + status);
        }
    }
}