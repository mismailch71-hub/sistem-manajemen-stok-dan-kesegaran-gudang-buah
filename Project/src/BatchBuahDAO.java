import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BatchBuahDAO {
    public String pesanError;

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

    // Dipanggil oleh SimulasiKesegaranThread (Paket B) saat hari simulasi bertambah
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
