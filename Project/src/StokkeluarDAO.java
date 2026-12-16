import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class StokkeluarDAO {
    public String pesanError;

    public static class RowStokKeluar {
        public int idKeluar;
        public String idTransaksi;
        public String idBatch;
        public int idStaf;
        public String namaStaf;
        public double jumlahKeluarKg;
        public double hargaPerKg;
        public double totalKeluar;
        public String keterangan;
        public Timestamp tanggalKeluar;

        public RowStokKeluar(int idKeluar, String idTransaksi, String idBatch, int idStaf,
                             String namaStaf, double jumlahKeluarKg, double hargaPerKg,
                             double totalKeluar, String keterangan, Timestamp tanggalKeluar) {
            this.idKeluar = idKeluar;
            this.idTransaksi = idTransaksi;
            this.idBatch = idBatch;
            this.idStaf = idStaf;
            this.namaStaf = namaStaf;
            this.jumlahKeluarKg = jumlahKeluarKg;
            this.hargaPerKg = hargaPerKg;
            this.totalKeluar = totalKeluar;
            this.keterangan = keterangan;
            this.tanggalKeluar = tanggalKeluar;
        }
    }

    public boolean simpanStokKeluar(String idTransaksi, String idBatch, int idStaf,
                                    double jumlahKeluarKg, double hargaPerKg, String keterangan) {
        pesanError = null;
        double totalKeluar = jumlahKeluarKg * hargaPerKg;
        String sql = "INSERT INTO stok_keluar " +
                     "(id_transaksi, id_batch, id_staf, jumlah_keluar_kg, harga_per_kg, total_keluar, keterangan) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTransaksi.trim());
            ps.setString(2, idBatch.trim());
            ps.setInt(3, idStaf);
            ps.setDouble(4, jumlahKeluarKg);
            ps.setDouble(5, hargaPerKg);
            ps.setDouble(6, totalKeluar);
            ps.setString(7, (keterangan == null || keterangan.isBlank()) ? "Penjualan Reguler" : keterangan.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    public List<RowStokKeluar> ambilSemuaStokKeluar() {
        pesanError = null;
        List<RowStokKeluar> daftar = new ArrayList<>();
        String sql = "SELECT sk.id_keluar, sk.id_transaksi, sk.id_batch, sk.id_staf, " +
                     "s.nama_lengkap, sk.jumlah_keluar_kg, sk.harga_per_kg, sk.total_keluar, " +
                     "sk.keterangan, sk.tanggal_keluar " +
                     "FROM stok_keluar sk " +
                     "LEFT JOIN staf_gudang s ON sk.id_staf = s.id_staf " +
                     "ORDER BY sk.tanggal_keluar DESC, sk.id_keluar DESC";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new RowStokKeluar(
                        rs.getInt("id_keluar"),
                        rs.getString("id_transaksi"),
                        rs.getString("id_batch"),
                        rs.getInt("id_staf"),
                        rs.getString("nama_lengkap"),
                        rs.getDouble("jumlah_keluar_kg"),
                        rs.getDouble("harga_per_kg"),
                        rs.getDouble("total_keluar"),
                        rs.getString("keterangan"),
                        rs.getTimestamp("tanggal_keluar")
                ));
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
        }
        return daftar;
    }

    public boolean ubahStokKeluar(int idKeluar, double jumlahKeluarKg, double hargaPerKg, String keterangan) {
        pesanError = null;
        double totalKeluar = jumlahKeluarKg * hargaPerKg;
        String sql = "UPDATE stok_keluar SET jumlah_keluar_kg = ?, harga_per_kg = ?, " +
                     "total_keluar = ?, keterangan = ? WHERE id_keluar = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, jumlahKeluarKg);
            ps.setDouble(2, hargaPerKg);
            ps.setDouble(3, totalKeluar);
            ps.setString(4, (keterangan == null || keterangan.isBlank()) ? "Penjualan Reguler" : keterangan.trim());
            ps.setInt(5, idKeluar);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    public boolean hapusStokKeluar(int idKeluar) {
        pesanError = null;
        String sql = "DELETE FROM stok_keluar WHERE id_keluar = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKeluar);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }
}