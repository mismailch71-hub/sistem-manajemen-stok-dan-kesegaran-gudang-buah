import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

class StafDAO {
    String pesanError;

    private String hashPassword(String password) {
        if (password == null) {
            return "";
        }
        // Hindari double-hash jika password sudah berupa SHA-256 hex 64 karakter
        if (password.matches("^[0-9a-fA-F]{64}$")) {
            return password.toLowerCase();
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    StafGudang login(String username, String password) {
        pesanError = null;
        String sql = "SELECT id_staf, username, password, nama_lengkap " +
                     "FROM staf_gudang WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, hashPassword(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new StafGudang(
                            rs.getInt("id_staf"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("nama_lengkap")
                    );
                }
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
        }
        return null;
    }

    List<StafGudang> semuaStaf() {
        pesanError = null;
        List<StafGudang> hasil = new ArrayList<>();
        String sql = "SELECT id_staf, username, password, nama_lengkap FROM staf_gudang ORDER BY id_staf";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new StafGudang(
                        rs.getInt("id_staf"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("nama_lengkap")
                ));
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
        }
        return hasil;
    }

    boolean tambahStaf(StafGudang staf) {
        pesanError = null;
        String sql = "INSERT INTO staf_gudang (username, password, nama_lengkap) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staf.username.trim());
            ps.setString(2, hashPassword(staf.password));
            ps.setString(3, staf.namaLengkap.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    boolean ubahStaf(StafGudang staf) {
        pesanError = null;
        String sql = "UPDATE staf_gudang SET username = ?, password = ?, nama_lengkap = ? WHERE id_staf = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staf.username.trim());
            ps.setString(2, hashPassword(staf.password));
            ps.setString(3, staf.namaLengkap.trim());
            ps.setInt(4, staf.idStaf);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    boolean hapusStaf(int idStaf) {
        pesanError = null;
        String sql = "DELETE FROM staf_gudang WHERE id_staf = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idStaf);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }
}
