import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

class PanelInputBatch extends JPanel {
    private static class PilihanBuah {
        final int idJenis;
        final String namaBuah;
        final String kategori;

        PilihanBuah(int idJenis, String namaBuah, String kategori) {
            this.idJenis = idJenis;
            this.namaBuah = namaBuah;
            this.kategori = kategori;
        }

        @Override
        public String toString() {
            return namaBuah + " (" + kategori + ")";
        }
    }

    private final List<BatchBuah> daftarBatch;
    private final Runnable saatBerubah;

    private final JTextField txtIdBatch = new JTextField(12);
    private final JComboBox<PilihanBuah> cmbJenis = new JComboBox<>();
    private final JTextField txtVariasiBaru = new JTextField(10);
    private final JComboBox<String> cmbKategoriBaru = new JComboBox<>(
            new String[]{"TAHAN_LAMA", "SEDANG", "CEPAT_MATANG"}
    );
    private final JTextField txtBeratKg = new JTextField(7);
    private final JTextField txtHargaKg = new JTextField(9);
    private final JComboBox<Integer> cmbLevel = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
    private int nomorUrutLokal = 1;

    PanelInputBatch(List<BatchBuah> daftarBatch, Runnable saatBerubah) {
        this.daftarBatch = daftarBatch;
        this.saatBerubah = saatBerubah;

        txtIdBatch.setEditable(false);
        muatJenisBuah();
        perbaruiIdOtomatis();

        setLayout(new GridLayout(2, 1, 6, 6));
        setBorder(BorderFactory.createTitledBorder("Input & Edit Batch Buah"));

        JPanel barisAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        barisAtas.add(new JLabel("ID Auto:"));
        barisAtas.add(txtIdBatch);
        barisAtas.add(new JLabel("Jenis Buah:"));
        barisAtas.add(cmbJenis);
        barisAtas.add(new JLabel("Berat (kg):"));
        barisAtas.add(txtBeratKg);
        barisAtas.add(new JLabel("Harga/kg:"));
        barisAtas.add(txtHargaKg);
        barisAtas.add(new JLabel("Level:"));
        barisAtas.add(cmbLevel);
        JButton btnSimpan = new JButton("Tambah Batch");
        barisAtas.add(btnSimpan);

        JPanel barisBawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        barisBawah.add(new JLabel("Variasi Baru:"));
        barisBawah.add(txtVariasiBaru);
        barisBawah.add(cmbKategoriBaru);
        JButton btnTambahVariasi = new JButton("+ Tambah Variasi");
        JButton btnEdit = new JButton("Edit Batch");
        barisBawah.add(btnTambahVariasi);
        barisBawah.add(btnEdit);

        add(barisAtas);
        add(barisBawah);

        btnTambahVariasi.addActionListener(e -> tambahVariasi());
        btnSimpan.addActionListener(e -> simpanBatch());
        btnEdit.addActionListener(e -> editBatch());
    }

    private void muatJenisBuah() {
        cmbJenis.removeAllItems();
        List<PilihanBuah> list = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id_jenis, nama_buah, kategori_daya_tahan FROM jenis_buah ORDER BY nama_buah")) {
            while (rs.next()) {
                list.add(new PilihanBuah(
                        rs.getInt("id_jenis"),
                        rs.getString("nama_buah"),
                        rs.getString("kategori_daya_tahan")
                ));
            }
        } catch (SQLException ignored) {
        }

        if (list.isEmpty()) {
            list.add(new PilihanBuah(1, "Apel Fuji", "TAHAN_LAMA"));
            list.add(new PilihanBuah(2, "Pir Century", "TAHAN_LAMA"));
            list.add(new PilihanBuah(3, "Mangga Harumanis", "SEDANG"));
            list.add(new PilihanBuah(4, "Jeruk Medan", "SEDANG"));
            list.add(new PilihanBuah(5, "Pisang Cavendis", "CEPAT_MATANG"));
            list.add(new PilihanBuah(6, "Stroberi Segar", "CEPAT_MATANG"));
        }

        for (PilihanBuah p : list) {
            cmbJenis.addItem(p);
        }
    }

    void perbaruiIdOtomatis() {
        String id = String.format("BTH-%04d-%02d", nomorUrutLokal, System.currentTimeMillis() % 100);
        txtIdBatch.setText(id.length() > 20 ? id.substring(0, 20) : id);
    }

    private void tambahVariasi() {
        String nama = txtVariasiBaru.getText().trim();
        if (!nama.matches("[a-zA-Z\\s]+")) {
            JOptionPane.showMessageDialog(this, "Nama buah hanya boleh berisi huruf dan spasi.");
            return;
        }
        String kategori = (String) cmbKategoriBaru.getSelectedItem();
        int idJenisBaru = (int) (System.currentTimeMillis() % 100000);

        try (Connection conn = DatabaseHelper.getConnection()) {
            String cekSql = "SELECT id_jenis FROM jenis_buah WHERE nama_buah = ?";
            try (PreparedStatement cek = conn.prepareStatement(cekSql)) {
                cek.setString(1, nama);
                try (ResultSet rs = cek.executeQuery()) {
                    if (rs.next()) {
                        idJenisBaru = rs.getInt("id_jenis");
                    } else {
                        String insSql = "INSERT INTO jenis_buah (nama_buah, kategori_daya_tahan, susut_harga_per_hari, umur_simpan_maks_hari) VALUES (?, ?, ?, ?)";
                        try (PreparedStatement ps = conn.prepareStatement(insSql, Statement.RETURN_GENERATED_KEYS)) {
                            ps.setString(1, nama);
                            ps.setString(2, kategori);
                            ps.setDouble(3, "CEPAT_MATANG".equals(kategori) ? 0.12 : ("SEDANG".equals(kategori) ? 0.05 : 0.02));
                            ps.setInt(4, "CEPAT_MATANG".equals(kategori) ? 5 : ("SEDANG".equals(kategori) ? 10 : 20));
                            ps.executeUpdate();
                            try (ResultSet keys = ps.getGeneratedKeys()) {
                                if (keys.next()) idJenisBaru = keys.getInt(1);
                            }
                        }
                    }
                }
            }
        } catch (SQLException ignored) {
        }

        PilihanBuah item = new PilihanBuah(idJenisBaru, nama, kategori);
        cmbJenis.addItem(item);
        cmbJenis.setSelectedItem(item);
        txtVariasiBaru.setText("");
    }

    private void simpanBatch() {
        PilihanBuah pb = (PilihanBuah) cmbJenis.getSelectedItem();
        if (pb == null) {
            JOptionPane.showMessageDialog(this, "Pilih jenis buah terlebih dahulu.");
            return;
        }
        try {
            double kg = Double.parseDouble(txtBeratKg.getText().trim().replace(',', '.'));
            double harga = Double.parseDouble(txtHargaKg.getText().trim().replace(',', '.'));
            int level = (Integer) cmbLevel.getSelectedItem();

            if (kg <= 0 || harga <= 0) {
                JOptionPane.showMessageDialog(this, "Berat (kg) dan harga/kg harus lebih dari 0.");
                return;
            }

            String id = txtIdBatch.getText().trim();
            BatchBuah batch = BatchBuah.buatBatch(pb.kategori, id, pb.idJenis, pb.namaBuah, kg, harga, 0, level);

            synchronized (daftarBatch) {
                daftarBatch.add(batch);
            }

            String infoDb = batch.kesegaranDanKegunaan;
            if (infoDb != null && infoDb.length() > 120) {
                infoDb = infoDb.substring(0, 120);
            }

            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO batch_buah (id_batch, id_jenis, stok_kg, harga_awal_per_kg, harga_aktif_per_kg, usia_hari, level_kesegaran, kesegaran_dan_kegunaan) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                ps.setString(1, batch.idBatch);
                ps.setInt(2, batch.idJenis);
                ps.setDouble(3, batch.stokKg);
                ps.setDouble(4, batch.hargaAwalPerKg);
                ps.setDouble(5, batch.hargaAktifPerKg);
                ps.setInt(6, batch.usiaHari);
                ps.setInt(7, batch.levelKesegaran);
                ps.setString(8, infoDb);
                ps.executeUpdate();
            } catch (SQLException ignored) {
            }

            nomorUrutLokal++;
            txtBeratKg.setText("");
            txtHargaKg.setText("");
            perbaruiIdOtomatis();
            if (saatBerubah != null) saatBerubah.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Input tidak valid: " + ex.getMessage());
        }
    }

    private void editBatch() {
        String id = JOptionPane.showInputDialog(this, "Masukkan ID Batch yang ingin diedit:");
        if (id == null || id.trim().isEmpty()) return;

        synchronized (daftarBatch) {
            for (BatchBuah b : daftarBatch) {
                if (b.idBatch.equalsIgnoreCase(id.trim())) {
                    String stokStr = JOptionPane.showInputDialog(this, "Stok (kg) baru (>= 0):", b.stokKg);
                    if (stokStr == null) return;
                    String hargaStr = JOptionPane.showInputDialog(this, "Harga awal/kg baru (> 0):", b.hargaAwalPerKg);
                    if (hargaStr == null) return;
                    String levelStr = JOptionPane.showInputDialog(this, "Level kesegaran (1-5):", b.levelKesegaran);
                    if (levelStr == null) return;

                    try {
                        double stokBaru = Double.parseDouble(stokStr.trim().replace(',', '.'));
                        double hargaBaru = Double.parseDouble(hargaStr.trim().replace(',', '.'));
                        int levelBaru = Integer.parseInt(levelStr.trim());

                        if (stokBaru < 0 || hargaBaru <= 0 || levelBaru < 1 || levelBaru > 5) {
                            JOptionPane.showMessageDialog(this, "Stok >= 0, harga > 0, dan level harus 1 sampai 5.");
                            return;
                        }

                        // Kategori tidak diubah agar tetap sesuai subclass aslinya
                        b.editData(b.namaBuah, b.kategori, stokBaru, hargaBaru, levelBaru);

                        String infoDb = b.kesegaranDanKegunaan;
                        if (infoDb != null && infoDb.length() > 120) {
                            infoDb = infoDb.substring(0, 120);
                        }

                        try (Connection conn = DatabaseHelper.getConnection();
                             PreparedStatement ps = conn.prepareStatement(
                                     "UPDATE batch_buah SET stok_kg = ?, harga_awal_per_kg = ?, harga_aktif_per_kg = ?, " +
                                     "level_kesegaran = ?, kesegaran_dan_kegunaan = ? WHERE id_batch = ?")) {
                            ps.setDouble(1, b.stokKg);
                            ps.setDouble(2, b.hargaAwalPerKg);
                            ps.setDouble(3, b.hargaAktifPerKg);
                            ps.setInt(4, b.levelKesegaran);
                            ps.setString(5, infoDb);
                            ps.setString(6, b.idBatch);
                            ps.executeUpdate();
                        } catch (SQLException ignored) {
                        }
                        if (saatBerubah != null) saatBerubah.run();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Gagal edit: " + ex.getMessage());
                    }
                    return;
                }
            }
        }
        JOptionPane.showMessageDialog(this, "Batch tidak ditemukan.");
    }
}