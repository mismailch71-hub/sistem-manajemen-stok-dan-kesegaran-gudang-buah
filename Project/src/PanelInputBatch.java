import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.util.List;

public class PanelInputBatch extends JPanel {

    private final List<BatchBuah> daftarBatch;
    private final Runnable saatBerubah;

    private JTextField txtIdBatch;
    private JComboBox<PilihanBuah> cmbJenis;
    private JTextField txtVariasiBaru;
    private JComboBox<String> cmbKategoriBaru;
    private JTextField txtBeratKg;
    private JTextField txtHargaKg;
    private JComboBox<Integer> cmbLevel;

    private JButton btnSimpan;
    private JButton btnEdit;
    private JButton btnTambahVariasi;


    // Menyimpan data jenis buah yang dipilih dari database
    private static class PilihanBuah {
        int idJenis;
        String namaBuah;
        String kategori;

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

    public PanelInputBatch(List<BatchBuah> daftarBatch, Runnable saatBerubah) {
        this.daftarBatch = daftarBatch;
        this.saatBerubah = saatBerubah;
        buatKomponen();
        buatTampilan();
        muatJenisBuah();
        perbaruiIdOtomatis();
    }

    // Membuat komponen input
    private void buatKomponen() {
        txtIdBatch = new JTextField(15);
        txtIdBatch.setEditable(false);
        cmbJenis = new JComboBox<>();
        txtVariasiBaru = new JTextField(15);
        cmbKategoriBaru = new JComboBox<>(new String[]{"TAHAN_LAMA", "SEDANG", "CEPAT_MATANG"});
        txtBeratKg = new JTextField(15);
        txtHargaKg = new JTextField(15);
        cmbLevel = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        btnSimpan = new JButton("Simpan Batch");
        btnEdit = new JButton("Edit Batch");
        btnTambahVariasi = new JButton("Tambah Variasi");
        btnSimpan.addActionListener(e -> simpanBatch());
        btnEdit.addActionListener(e -> editBatch());
        btnTambahVariasi.addActionListener(e -> tambahVariasi());
    }

    // Membuat tampilan panel
    private void buatTampilan() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel judul = new JLabel("INPUT DATA BATCH BUAH");
        judul.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel panelJudul = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelJudul.add(judul);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(new EmptyBorder(15, 10, 15, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int baris = 0;

        tambahBaris(panelForm, gbc, baris++, "ID Batch", txtIdBatch);
        tambahBaris(panelForm, gbc, baris++, "Jenis Buah", cmbJenis);
        tambahBaris(panelForm, gbc, baris++, "Nama Variasi Baru", txtVariasiBaru);
        tambahBaris(panelForm, gbc, baris++, "Kategori Variasi", cmbKategoriBaru);
        tambahBaris(panelForm, gbc, baris++, "Berat Stok (Kg)", txtBeratKg);
        tambahBaris(panelForm, gbc, baris++, "Harga Awal per Kg (Rp)", txtHargaKg);
        tambahBaris(panelForm, gbc, baris++, "Level Kesegaran", cmbLevel);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelTombol.add(btnSimpan);
        panelTombol.add(btnEdit);

        add(panelJudul, BorderLayout.NORTH);
        add(panelForm, BorderLayout.CENTER);
        add(panelTombol, BorderLayout.SOUTH);
    }

    // Membantu menambahkan label dan input ke form
    private void tambahBaris(JPanel panel, GridBagConstraints gbc, int baris, String teks, JComponent komponen) {
        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.weightx = 0;
        panel.add(new JLabel(teks), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(komponen, gbc);
    }

    // Mengambil daftar jenis buah dari database
    private void muatJenisBuah() {
        cmbJenis.removeAllItems();
        String sql = "SELECT id_jenis, nama_buah, kategori_daya_tahan " + "FROM jenis_buah ORDER BY nama_buah ASC";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PilihanBuah pilihan = new PilihanBuah(rs.getInt("id_jenis"), rs.getString("nama_buah"), rs.getString("kategori_daya_tahan"));
                cmbJenis.addItem(pilihan);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat jenis buah:\n" + e.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Membuat ID batch secara berurutan berdasarkan data database
    private void perbaruiIdOtomatis() {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(id_batch, 5) "
                   + "AS UNSIGNED)), 0) + 1 AS nomor "
                   + "FROM batch_buah "
                   + "WHERE id_batch REGEXP '^BTH-[0-9]+$'";

        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                int nomor = rs.getInt("nomor");
                String idBaru = String.format("BTH-%04d", nomor);
                txtIdBatch.setText(idBaru);
                btnSimpan.setEnabled(true);
            }

        } catch (SQLException e) {
            txtIdBatch.setText("");
            btnSimpan.setEnabled(false);

            JOptionPane.showMessageDialog(this, "Gagal membuat ID Batch:\n" + e.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Menambahkan variasi jenis buah baru ke database
    private void tambahVariasi() {
        String namaBuah = txtVariasiBaru.getText().trim();
        String kategori = (String) cmbKategoriBaru.getSelectedItem();

        if (namaBuah.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama variasi buah belum diisi.");
            txtVariasiBaru.requestFocus();
            return;
        }

        if (!namaBuah.matches("[\\p{L} ]+")) {
            JOptionPane.showMessageDialog(this, "Nama buah hanya boleh berisi huruf dan spasi.");
            txtVariasiBaru.requestFocus();
            return;
        }

        // Memeriksa apakah nama buah sudah ada
        String cekSql = "SELECT id_jenis FROM jenis_buah " + "WHERE LOWER(nama_buah) = LOWER(?)";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement cek = conn.prepareStatement(cekSql)) {
            cek.setString(1, namaBuah);
            try (ResultSet rs = cek.executeQuery()) {
                if (rs.next()) {
                    muatJenisBuah();

                    for (int i = 0; i < cmbJenis.getItemCount(); i++) {
                        PilihanBuah pilihan = cmbJenis.getItemAt(i);

                        if (pilihan.idJenis == rs.getInt("id_jenis")) {
                            cmbJenis.setSelectedIndex(i);
                            break;
                        }
                    }
                    JOptionPane.showMessageDialog(this,"Jenis buah sudah terdaftar. Jenis tersebut dipilih.");
                    txtVariasiBaru.setText("");
                    return;
                }
            }

            // Nilai pendukung berdasarkan kategori
            double susutHarga;
            int umurSimpan;

            switch (kategori) {
                case "CEPAT_MATANG":
                    susutHarga = 0.12;
                    umurSimpan = 5;
                    break;

                case "SEDANG":
                    susutHarga = 0.05;
                    umurSimpan = 14;
                    break;

                case "TAHAN_LAMA":
                    susutHarga = 0.02;
                    umurSimpan = 30;
                    break;

                default:
                    throw new IllegalArgumentException("Kategori buah tidak valid.");
            }

            String insertSql = "INSERT INTO jenis_buah "
                             + "(nama_buah, kategori_daya_tahan, "
                             + "susut_harga_per_hari, umur_simpan_maks_hari) "
                             + "VALUES (?, ?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, namaBuah);
                ps.setString(2, kategori);
                ps.setDouble(3, susutHarga);
                ps.setInt(4, umurSimpan);

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int idJenisBaru = keys.getInt(1);

                        muatJenisBuah();

                        for (int i = 0; i < cmbJenis.getItemCount(); i++) {
                            PilihanBuah pilihan = cmbJenis.getItemAt(i);

                            if (pilihan.idJenis == idJenisBaru) {
                                cmbJenis.setSelectedIndex(i);
                                break;
                            }
                        }
                    }
                }
            }

            txtVariasiBaru.setText("");

            JOptionPane.showMessageDialog(this,"Variasi buah berhasil ditambahkan.");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,"Gagal menambahkan variasi buah:\n" + e.getMessage(),"Kesalahan Database", JOptionPane.ERROR_MESSAGE);

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,e.getMessage(),"Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Mengambil nilai input angka dengan validasi
    private double ambilAngka(JTextField field, String namaInput) {
        try {
            double nilai = Double.parseDouble(field.getText().trim());

            if (Double.isNaN(nilai) || Double.isInfinite(nilai) || nilai <= 0) {
                throw new NumberFormatException();
            }

            return nilai;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaInput + " harus berupa angka lebih dari 0.");
        }
    }

    // Menyimpan batch baru
    private void simpanBatch() {
        PilihanBuah pilihan = (PilihanBuah) cmbJenis.getSelectedItem();

        if (pilihan == null) {
            JOptionPane.showMessageDialog(this,"Pilih jenis buah terlebih dahulu.");
            return;
        }

        try {
            String idBatch = txtIdBatch.getText().trim();

            if (idBatch.isEmpty()) {
                throw new IllegalArgumentException("ID Batch belum berhasil dibuat. Silakan coba lagi.");
            }

            double berat = ambilAngka(txtBeratKg, "Berat stok");
            double harga = ambilAngka(txtHargaKg, "Harga awal per Kg");
            int level = (Integer) cmbLevel.getSelectedItem();

            BatchBuah batchBaru = BatchBuah.buatBatch(
                pilihan.kategori, idBatch, pilihan.idJenis, pilihan.namaBuah, berat, harga, 0,level);

            String sql = "INSERT INTO batch_buah "
                       + "(id_batch, id_jenis, stok_kg, harga_awal_per_kg, "
                       + "harga_aktif_per_kg, usia_hari, level_kesegaran, "
                       + "kesegaran_dan_kegunaan) "
                       + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, batchBaru.idBatch);
                ps.setInt(2, batchBaru.idJenis);
                ps.setDouble(3, batchBaru.stokKg);
                ps.setDouble(4, batchBaru.hargaAwalPerKg);
                ps.setDouble(5, batchBaru.hargaAktifPerKg);
                ps.setInt(6, batchBaru.usiaHari);
                ps.setInt(7, batchBaru.levelKesegaran);
                ps.setString(8, batchBaru.kesegaranDanKegunaan);

                ps.executeUpdate();
            }

            // Objek ditambahkan setelah penyimpanan database berhasil
            synchronized (daftarBatch) {
                daftarBatch.add(batchBaru);
            }

            JOptionPane.showMessageDialog(this,"Batch berhasil disimpan dengan ID " + idBatch);
            kosongkanForm();
            perbaruiIdOtomatis();

            if (saatBerubah != null) {
                saatBerubah.run();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,"Gagal menyimpan batch:\n" + e.getMessage(),"Kesalahan Database",JOptionPane.ERROR_MESSAGE);

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                this,e.getMessage(),"Input Tidak Valid",JOptionPane.WARNING_MESSAGE);
        }
    }

    // Mengedit data batch yang sudah ada
    private void editBatch() {
        String idBatch = JOptionPane.showInputDialog(
            this,"Masukkan ID Batch yang ingin diedit:", "Edit Batch",JOptionPane.QUESTION_MESSAGE);

        if (idBatch == null || idBatch.trim().isEmpty()) {
            return;
        }

        idBatch = idBatch.trim();
        BatchBuah batchLama = null;

        synchronized (daftarBatch) {
            for (BatchBuah batch : daftarBatch) {
                if (batch.idBatch.equalsIgnoreCase(idBatch)) {
                    batchLama = batch;
                    break;
                }
            }
        }

        if (batchLama == null) {
            JOptionPane.showMessageDialog(this,"Batch dengan ID tersebut tidak ditemukan.");
            return;
        }

        PilihanBuah jenisLama = new PilihanBuah(batchLama.idJenis, batchLama.namaBuah, batchLama.kategori);

        PilihanBuah jenisBaru = (PilihanBuah) JOptionPane.showInputDialog(
            this,"Pilih jenis buah:", "Edit Jenis Buah", JOptionPane.QUESTION_MESSAGE, null, getPilihanJenis(), jenisLama);

        if (jenisBaru == null) {
            return;
        }

        JTextField fieldBerat = new JTextField(
            String.valueOf(batchLama.stokKg)
        );

        JTextField fieldHarga = new JTextField(
            String.valueOf(batchLama.hargaAwalPerKg)
        );

        JComboBox<Integer> fieldLevel = new JComboBox<>(
            new Integer[]{1, 2, 3, 4, 5}
        );

        fieldLevel.setSelectedItem(batchLama.levelKesegaran);

        JPanel panelEdit = new JPanel(new GridLayout(0, 2, 8, 8));
        panelEdit.add(new JLabel("Berat Stok (Kg):"));
        panelEdit.add(fieldBerat);

        panelEdit.add(new JLabel("Harga Awal per Kg (Rp):"));
        panelEdit.add(fieldHarga);

        panelEdit.add(new JLabel("Level Kesegaran:"));
        panelEdit.add(fieldLevel);

        int hasilDialog = JOptionPane.showConfirmDialog(
            this,panelEdit, "Edit Data Batch " + idBatch, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (hasilDialog != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double berat = ambilAngka(fieldBerat, "Berat stok");
            double harga = ambilAngka(fieldHarga, "Harga awal per Kg");
            int level = (Integer) fieldLevel.getSelectedItem();

            BatchBuah batchBaru = BatchBuah.buatBatch(
                jenisBaru.kategori, batchLama.idBatch, jenisBaru.idJenis,
                jenisBaru.namaBuah, berat, harga, batchLama.usiaHari, level);

            String sql = "UPDATE batch_buah SET "
                       + "id_jenis = ?, "
                       + "stok_kg = ?, "
                       + "harga_awal_per_kg = ?, "
                       + "harga_aktif_per_kg = ?, "
                       + "usia_hari = ?, "
                       + "level_kesegaran = ?, "
                       + "kesegaran_dan_kegunaan = ? "
                       + "WHERE id_batch = ?";

            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, batchBaru.idJenis);
                ps.setDouble(2, batchBaru.stokKg);
                ps.setDouble(3, batchBaru.hargaAwalPerKg);
                ps.setDouble(4, batchBaru.hargaAktifPerKg);
                ps.setInt(5, batchBaru.usiaHari);
                ps.setInt(6, batchBaru.levelKesegaran);
                ps.setString(7, batchBaru.kesegaranDanKegunaan);
                ps.setString(8, batchBaru.idBatch);

                int jumlahBaris = ps.executeUpdate();
                if (jumlahBaris == 0) {
                    throw new SQLException(
                        "Data batch tidak ditemukan di database."
                    );
                }
            }

            // Mengganti objek lama setelah database berhasil diperbarui
            synchronized (daftarBatch) {
                for (int i = 0; i < daftarBatch.size(); i++) {
                    if (daftarBatch.get(i).idBatch.equalsIgnoreCase(idBatch)) {
                        daftarBatch.set(i, batchBaru);
                        break;
                    }
                }
            }

            JOptionPane.showMessageDialog(
                this,"Data batch berhasil diperbarui.");

            if (saatBerubah != null) {
                saatBerubah.run();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this, "Gagal mengedit batch:\n" + e.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                this, e.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Mengambil semua pilihan jenis buah untuk dialog edit
    private PilihanBuah[] getPilihanJenis() {
        PilihanBuah[] pilihan = new PilihanBuah[cmbJenis.getItemCount()];

        for (int i = 0; i < cmbJenis.getItemCount(); i++) {
            pilihan[i] = cmbJenis.getItemAt(i);
        }
        return pilihan;
    }

    // Mengosongkan input setelah batch berhasil disimpan
    private void kosongkanForm() {
        txtVariasiBaru.setText("");
        txtBeratKg.setText("");
        txtHargaKg.setText("");
        cmbLevel.setSelectedItem(1);

        if (cmbJenis.getItemCount() > 0) {
            cmbJenis.setSelectedIndex(0);
        }
    }
}
