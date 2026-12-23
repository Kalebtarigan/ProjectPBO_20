/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO.jdbc;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import layarkaca.DAO.DataAksesException;
import layarkaca.DAO.PemesanDao;
import layarkaca.Model.Pemesan;

/**
 *
 * @author ASUS
 */
public class PemesanDaoJdbc implements PemesanDao {

    private static final String KOLOM = "id_pemesan, nama_pemesan, no_telp, email, password";

    private final Connection conn;

    public PemesanDaoJdbc(Connection conn) {
        this.conn = conn;
    }

    @Override
    public void simpan(Pemesan p) {
        String sql = "INSERT INTO pemesan (" + KOLOM + ") VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdPemesan());
            ps.setString(2, p.getNamaPemesan());
            ps.setString(3, p.getNoTelp());
            ps.setString(4, p.getEmail());
            ps.setString(5, p.getPassword());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan pemesan: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Pemesan> cariById(int idPemesan) {
        String sql = "SELECT " + KOLOM + " FROM pemesan WHERE id_pemesan = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPemesan);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(petakan(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari pemesan: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Pemesan> cariByEmail(String email) {
        String sql = "SELECT " + KOLOM + " FROM pemesan WHERE LOWER(email) = LOWER(?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(petakan(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari pemesan: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pemesan> semua() {
        String sql = "SELECT " + KOLOM + " FROM pemesan ORDER BY id_pemesan";
        List<Pemesan> hasil = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca daftar pemesan: " + e.getMessage(), e);
        }
    }

    @Override
    public int idBerikutnya() {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(MAX(id_pemesan), 0) + 1 FROM pemesan");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membuat id pemesan: " + e.getMessage(), e);
        }
    }

    private Pemesan petakan(ResultSet rs) throws SQLException {
        return new Pemesan(rs.getInt("id_pemesan"), rs.getString("nama_pemesan"),
                rs.getString("no_telp"), rs.getString("email"), rs.getString("password"));
    }
}