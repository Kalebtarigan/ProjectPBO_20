/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO.jdbc;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import layarkaca.DAO.DataAksesException;
import layarkaca.DAO.TiketDao;
import layarkaca.Model.Tiket;

/**
 *
 * @author ASUS
 */
public class TiketDaoJdbc implements TiketDao {

    private static final String KOLOM = "t.id_tiket, t.id_pemesan, t.id_film, t.jumlah_tiket, "
            + "t.tanggal_pemesanan, t.harga, t.status";

    private final Connection conn;

    public TiketDaoJdbc(Connection conn) {
        this.conn = conn;
    }

    @Override
    public void simpan(Tiket t) {
        String sql = "INSERT INTO tiket (id_tiket, id_pemesan, id_film, jumlah_tiket, tanggal_pemesanan, "
                + "harga, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getIdTiket());
            ps.setInt(2, t.getIdPemesan());
            ps.setInt(3, t.getIdFilm());
            ps.setInt(4, t.getJumlahTiket());
            ps.setDate(5, Date.valueOf(t.getTanggalPemesanan()));
            ps.setBigDecimal(6, BigDecimal.valueOf(t.getHarga()));
            ps.setString(7, t.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan tiket: " + e.getMessage(), e);
        }
    }

    @Override
    public void ubahStatus(Tiket t) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE tiket SET status = ? WHERE id_tiket = ?")) {
            ps.setString(1, t.getStatus().name());
            ps.setString(2, t.getIdTiket());
            if (ps.executeUpdate() == 0)
                throw new DataAksesException("Tiket " + t.getIdTiket() + " tidak ditemukan", null);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah status tiket: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Tiket> cariById(String idTiket) {
        List<Tiket> hasil = query("SELECT " + KOLOM + " FROM tiket t WHERE LOWER(t.id_tiket) = LOWER(?)",
                ps -> ps.setString(1, idTiket));
        return hasil.isEmpty() ? Optional.empty() : Optional.of(hasil.get(0));
    }

    @Override
    public List<Tiket> semuaMilik(int idPemesan) {
        return query("SELECT " + KOLOM + " FROM tiket t WHERE t.id_pemesan = ? ORDER BY t.id_tiket",
                ps -> ps.setInt(1, idPemesan));
    }

    @Override
    public List<Tiket> cariMilik(int idPemesan, String kataKunci) {
        String pola = "%" + kataKunci.toLowerCase() + "%";
        return query("SELECT " + KOLOM + " FROM tiket t JOIN film f ON f.id_film = t.id_film "
                + "WHERE t.id_pemesan = ? AND (LOWER(t.id_tiket) LIKE ? OR LOWER(f.nama_film) LIKE ?) "
                + "ORDER BY t.id_tiket", ps -> {
                    ps.setInt(1, idPemesan);
                    ps.setString(2, pola);
                    ps.setString(3, pola);
                });
    }

    @Override
    public int jumlahAktif(int idPemesan, int idFilm) {
        String sql = "SELECT COALESCE(SUM(jumlah_tiket), 0) FROM tiket "
                + "WHERE id_pemesan = ? AND id_film = ? AND status = 'AKTIF'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPemesan);
            ps.setInt(2, idFilm);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghitung tiket aktif: " + e.getMessage(), e);
        }
    }

    @Override
    public String kodeBerikutnya() {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM tiket");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return String.format("PM%03d", rs.getInt(1) + 1);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membuat kode tiket: " + e.getMessage(), e);
        }
    }

    // ===== bantuan =====

    private interface Pengisi {
        void isi(PreparedStatement ps) throws SQLException;
    }

    private List<Tiket> query(String sql, Pengisi pengisi) {
        List<Tiket> hasil = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            pengisi.isi(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca data tiket: " + e.getMessage(), e);
        }
    }

    private Tiket petakan(ResultSet rs) throws SQLException {
        Tiket t = new Tiket(rs.getString("id_tiket"), rs.getInt("id_pemesan"), rs.getInt("id_film"),
                rs.getInt("jumlah_tiket"), rs.getDate("tanggal_pemesanan").toLocalDate(),
                rs.getBigDecimal("harga").doubleValue());
        if (Tiket.Status.DIBATALKAN.name().equals(rs.getString("status"))) {
            t.batalkan();
        }
        return t;
    }
}
