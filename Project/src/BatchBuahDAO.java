import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BatchBuahDAO {
    public String pesanError;

    // DTO untuk pilihan dropdown Jenis Buah
    public static class JenisBuahItem {
        public int idJenis;
        public String namaBuah;
        public String kategori;

        public JenisBuahItem(int idJenis, String namaBuah, String kategori) {
            this.idJenis = idJenis;
            this.namaBuah = namaBuah;
            this.kategori = kategori;
        }

        @Override
        public String toString() {
            if (idJenis <= 0) {
                return namaBuah;
            }
            return namaBuah + " (" + kategori + ")";
        }
    }

    // Mengambil semua jenis buah untuk dropdown PanelInputBatch
    public List<JenisBuahItem> ambilSemuaJenisBuah() {
        pesanError = null;
        List<JenisBuahItem> daftar = new ArrayList<>();
        String sql = "SELECT id_jenis, nama_buah, kategori_daya_tahan " +
                     "FROM jenis_buah ORDER BY nama_buah ASC";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new JenisBuahItem(
                        rs.getInt("id_jenis"),
                        rs.getString("nama_buah"),
                        rs.getString("kategori_daya_tahan")
                ));
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
        }
        return daftar;
    }

    // Merapikan format nama buah: "anggur merah" / "ANGGUR MERAH" -> "Anggur Merah"
    private String rapikanNamaBuah(String input) {
        String[] kata = input.trim().toLowerCase().split("\\s+");
        StringBuilder hasil = new StringBuilder();
        for (int i = 0; i < kata.length; i++) {
            if (!kata[i].isEmpty()) {
                hasil.append(Character.toUpperCase(kata[i].charAt(0)))
                    .append(kata[i].substring(1));
                if (i < kata.length - 1) {
                    hasil.append(" ");
                }
            }
        }
        return hasil.toString();
    }

    // Menyimpan jenis buah baru jika belum ada, atau mengambil id_jenis yang sudah terdaftar
    public int tambahAtauAmbilIdJenis(String namaBuah, String kategori) {
        pesanError = null;
        String namaBersih = rapikanNamaBuah(namaBuah);

        String cekSql = "SELECT id_jenis FROM jenis_buah WHERE LOWER(nama_buah) = LOWER(?) LIMIT 1";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement cek = conn.prepareStatement(cekSql)) {
            cek.setString(1, namaBersih);
            try (ResultSet rs = cek.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_jenis");
                }
            }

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
                    pesanError = "Kategori buah tidak valid.";
                    return -1;
            }

            String insertSql = "INSERT INTO jenis_buah " +
                    "(nama_buah, kategori_daya_tahan, susut_harga_per_hari, umur_simpan_maks_hari) " +
                    "VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, namaBersih);
                ps.setString(2, kategori);
                ps.setDouble(3, susutHarga);
                ps.setInt(4, umurSimpan);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
            pesanError = "Gagal mendapatkan ID jenis buah baru.";
            return -1;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return -1;
        }
    }

    // Membuat ID batch otomatis (BTH-0001, BTH-0002, dst.)
    public String buatIdBatchOtomatis() {
        pesanError = null;
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(id_batch, 5) AS UNSIGNED)), 0) + 1 AS nomor " +
                     "FROM batch_buah WHERE id_batch REGEXP '^BTH-[0-9]+$'";

        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return String.format("BTH-%04d", rs.getInt("nomor"));
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
        }
        return "";
    }

    // Mengambil semua batch buah dari database beserta nama dan kategorinya
    public List<BatchBuah> ambilSemuaBatch() {
        pesanError = null;
        List<BatchBuah> daftar = new ArrayList<>();
        String sql = "SELECT b.id_batch, b.id_jenis, j.nama_buah, j.kategori_daya_tahan, " +
                     "b.stok_kg, b.harga_awal_per_kg, b.usia_hari, b.level_kesegaran " +
                     "FROM batch_buah b " +
                     "JOIN jenis_buah j ON b.id_jenis = j.id_jenis " +
                     "ORDER BY b.id_batch ASC";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BatchBuah batch = BatchBuah.buatBatch(
                        rs.getString("kategori_daya_tahan"),
                        rs.getString("id_batch"),
                        rs.getInt("id_jenis"),
                        rs.getString("nama_buah"),
                        rs.getDouble("stok_kg"),
                        rs.getDouble("harga_awal_per_kg"),
                        rs.getInt("usia_hari"),
                        rs.getInt("level_kesegaran")
                );
                daftar.add(batch);
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
        }
        return daftar;
    }

    // Menyimpan batch baru ke tabel batch_buah
    public boolean simpanBatch(BatchBuah batch) {
        pesanError = null;
        String sql = "INSERT INTO batch_buah " +
                     "(id_batch, id_jenis, stok_kg, harga_awal_per_kg, " +
                     "harga_aktif_per_kg, usia_hari, level_kesegaran, kesegaran_dan_kegunaan) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, batch.idBatch);
            ps.setInt(2, batch.idJenis);
            ps.setDouble(3, batch.stokKg);
            ps.setDouble(4, batch.hargaAwalPerKg);
            ps.setDouble(5, batch.hargaAktifPerKg);
            ps.setInt(6, batch.usiaHari);
            ps.setInt(7, batch.levelKesegaran);
            ps.setString(8, batch.kesegaranDanKegunaan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    // Mengubah jenis, stok, harga, dan level kesegaran batch
    public boolean editBatch(BatchBuah batch) {
        pesanError = null;
        String sql = "UPDATE batch_buah SET id_jenis = ?, stok_kg = ?, harga_awal_per_kg = ?, " +
                     "harga_aktif_per_kg = ?, usia_hari = ?, level_kesegaran = ?, " +
                     "kesegaran_dan_kegunaan = ? WHERE id_batch = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, batch.idJenis);
            ps.setDouble(2, batch.stokKg);
            ps.setDouble(3, batch.hargaAwalPerKg);
            ps.setDouble(4, batch.hargaAktifPerKg);
            ps.setInt(5, batch.usiaHari);
            ps.setInt(6, batch.levelKesegaran);
            ps.setString(7, batch.kesegaranDanKegunaan);
            ps.setString(8, batch.idBatch);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    // Memperbarui stok_kg saja
    public boolean updateStok(String idBatch, double stokBaru) {
        pesanError = null;
        String sql = "UPDATE batch_buah SET stok_kg = ? WHERE id_batch = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, stokBaru);
            ps.setString(2, idBatch.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    // Dipanggil oleh SimulasiKesegaranThread saat hari simulasi bertambah
    public boolean updateHasilThread(BatchBuah batch) {
        pesanError = null;
        String sql = "UPDATE batch_buah SET harga_aktif_per_kg = ?, usia_hari = ?, " +
                     "level_kesegaran = ?, kesegaran_dan_kegunaan = ? WHERE id_batch = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, batch.hargaAktifPerKg);
            ps.setInt(2, batch.usiaHari);
            ps.setInt(3, batch.levelKesegaran);
            ps.setString(4, batch.kesegaranDanKegunaan);
            ps.setString(5, batch.idBatch);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    // Menghapus batch buah berdasarkan ID
    public boolean hapusBatch(String idBatch) {
        pesanError = null;
        String sql = "DELETE FROM batch_buah WHERE id_batch = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idBatch.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }
}