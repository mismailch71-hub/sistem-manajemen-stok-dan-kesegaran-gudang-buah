import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

class PanelMonitoringStok extends JPanel {
    private final List<BatchBuah> daftarBatch;
    private final BatchBuahDAO batchBuahDAO;
    private SimulasiKesegaranThread threadSimulasi;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID Batch", "Nama Buah", "Kategori", "Stok (kg)", "Harga Awal", "Harga Aktif/kg", "Usia (Hari)", "Kesegaran & Kegunaan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);
    private final JLabel lblStatus = new JLabel("Hari: 0 | 3 detik = 1 hari | Berjalan");
    private final JButton btnToggle = Theme.buatTombolUtama("Pause Thread");

    PanelMonitoringStok(List<BatchBuah> daftarBatch, BatchBuahDAO batchBuahDAO) {
        this.daftarBatch = daftarBatch;
        this.batchBuahDAO = batchBuahDAO;

        setLayout(new BorderLayout(10, 12));
        setBackground(Theme.BG_UTAMA);
        setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER_HALUS, 1),
                new EmptyBorder(20, 25, 20, 25)
        ));

        JLabel judul = new JLabel("MONITORING STOK & KESEGARAN");
        judul.setFont(new Font("Arial", Font.BOLD, 20));
        judul.setForeground(Theme.HEADER_GELAP);
        JPanel panelJudul = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelJudul.setOpaque(false);
        panelJudul.add(judul);
        add(panelJudul, BorderLayout.NORTH);

        Theme.gayakanTabel(tabel);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(new LineBorder(Theme.BORDER_HALUS, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(Color.WHITE);
        bawah.setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER_HALUS, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));

        lblStatus.setFont(Theme.FONT_LABEL);
        lblStatus.setForeground(Theme.AKSEN_UTAMA);

        bawah.add(lblStatus, BorderLayout.WEST);
        bawah.add(btnToggle, BorderLayout.EAST);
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
        String idTerpilih = getSelectedIdBatch();

        model.setRowCount(0);
        int indexDipilih = -1;
        int rowIndex = 0;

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

                    if (idTerpilih != null && b.idBatch.equals(idTerpilih)) {
                        indexDipilih = rowIndex;
                    }
                    rowIndex++;
                }
            }
        }

        if (indexDipilih >= 0) {
            tabel.setRowSelectionInterval(indexDipilih, indexDipilih);
        }

        if (threadSimulasi != null) {
            String status = threadSimulasi.isDijeda() ? "Dijeda" : "Berjalan";
            lblStatus.setText("Hari: " + threadSimulasi.getHariSimulasi() + " | 3 detik = 1 hari | " + status);
        }
    }
}