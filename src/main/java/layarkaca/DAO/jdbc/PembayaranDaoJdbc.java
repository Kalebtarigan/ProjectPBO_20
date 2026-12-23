/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO.jdbc;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import layarkaca.DAO.DataAksesException;
import layarkaca.DAO.PembayaranDao;
import layarkaca.Model.Pembayaran;

/**
 *
 * @author ASUS
 */
public class PembayaranDaoJdbc implements PembayaranDao {

    private static final String KOLOM = "id_pembayaran, id_tiket, tanggal_bayar, metode_bayar, "
            + "status_pembayaran, total_pembayaran";

    private final Connection conn;

    public PembayaranDaoJdbc(Connection conn) {
        this.conn = conn;
    }

    @Override
    public void simpan(Pembayaran p) {
        String sql = "INSERT INTO pembayaran (" + KOLOM + ") VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getIdPembayaran());
            ps.setString(2, p.getIdTiket());
            ps.setTimestamp(3, Timestamp.valueOf(p.getTanggalBayar()));
            ps.setString(4, p.getMetodeBayar());
            ps.setString(5, p.getStatusPembayaran().name());
            ps.setBigDecimal(6, BigDecimal.valueOf(p.getTotalPembayaran()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan pembayaran: " + e.getMessage(), e);
        }
    }

    @Override
    public void ubahStatus(Pembayaran p) {
        String sql = "UPDATE pembayaran SET status_pembayaran = ? WHERE id_pembayaran = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getStatusPembayaran().name());
            ps.setString(2, p.getIdPembayaran());
            if (ps.executeUpdate() == 0)
                throw new DataAksesException("Pembayaran " + p.getIdPembayaran() + " tidak ditemukan", null);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah status pembayaran: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Pembayaran> cariById(String idPembayaran) {
        return cari("id_pembayaran", idPembayaran);
    }

    @Override
    public Optional<Pembayaran> cariByIdTiket(String idTiket) {
        return cari("id_tiket", idTiket);
    }

    @Override
    public String kodeBerikutnya() {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM pembayaran");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("PB%03d", rs.getInt(1) + 1);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membuat kode pembayaran: " + e.getMessage(), e);
        }
    }

    private Optional<Pembayaran> cari(String kolom, String nilai) {
        String sql = "SELECT " + KOLOM + " FROM pembayaran WHERE LOWER(" + kolom + ") = LOWER(?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nilai);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(petakan(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari pembayaran: " + e.getMessage(), e);
        }
    }

    private Pembayaran petakan(ResultSet rs) throws SQLException {
        Pembayaran p = new Pembayaran(rs.getString("id_pembayaran"), rs.getString("id_tiket"),
                rs.getTimestamp("tanggal_bayar").toLocalDateTime(), rs.getString("metode_bayar"),
                rs.getBigDecimal("total_pembayaran").doubleValue());
        if (Pembayaran.Status.TELAH_DIBAYAR.name().equals(rs.getString("status_pembayaran"))) {
            p.tandaiTelahDibayar();
        }
        return p;
    }
}