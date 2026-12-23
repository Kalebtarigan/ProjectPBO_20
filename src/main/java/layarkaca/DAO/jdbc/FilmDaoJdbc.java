/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO.jdbc;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import layarkaca.DAO.DataAksesException;
import layarkaca.DAO.FilmDao;
import layarkaca.Model.Film;

/**
 *
 * @author ASUS
 */
public class FilmDaoJdbc implements FilmDao {

    private static final String KOLOM = "id_film, nama_film, harga_tiket, kategori, kuota, tanggal_tayang";

    private final Connection conn;

    public FilmDaoJdbc(Connection conn) {
        this.conn = conn;
    }

    @Override
    public void simpan(Film f) {
        String sql = "INSERT INTO film (" + KOLOM + ") VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, f.getIdFilm());
            ps.setString(2, f.getNamaFilm());
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(f.getHargaTiket()));
            ps.setString(4, f.getKategori());
            ps.setInt(5, f.getKuota());
            ps.setDate(6, Date.valueOf(f.getTanggalTayang()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan film: " + e.getMessage(), e);
        }
    }

    @Override
    public void ubah(Film f) {
        String sql = "UPDATE film SET nama_film = ?, harga_tiket = ?, kategori = ?, kuota = ?, "
                + "tanggal_tayang = ? WHERE id_film = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNamaFilm());
            ps.setBigDecimal(2, java.math.BigDecimal.valueOf(f.getHargaTiket()));
            ps.setString(3, f.getKategori());
            ps.setInt(4, f.getKuota());
            ps.setDate(5, Date.valueOf(f.getTanggalTayang()));
            ps.setInt(6, f.getIdFilm());
            if (ps.executeUpdate() == 0)
                throw new DataAksesException("Film dengan id " + f.getIdFilm() + " tidak ditemukan", null);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah film: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Film> cariById(int idFilm) {
        String sql = "SELECT " + KOLOM + " FROM film WHERE id_film = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFilm);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(petakan(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari film: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Film> semua() {
        return query("SELECT " + KOLOM + " FROM film ORDER BY id_film", null);
    }

    @Override
    public List<Film> tersedia(LocalDate hariIni) {
        return query("SELECT " + KOLOM + " FROM film WHERE tanggal_tayang >= ? AND kuota > 0 ORDER BY id_film",
                ps -> ps.setDate(1, Date.valueOf(hariIni)));
    }

    @Override
    public List<Film> cari(String kataKunci) {
        String pola = "%" + kataKunci.toLowerCase() + "%";
        return query("SELECT " + KOLOM + " FROM film WHERE LOWER(nama_film) LIKE ? OR LOWER(kategori) LIKE ? "
                + "ORDER BY id_film", ps -> {
                    ps.setString(1, pola);
                    ps.setString(2, pola);
                });
    }

    @Override
    public int idBerikutnya() {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(MAX(id_film), 0) + 1 FROM film");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membuat id film: " + e.getMessage(), e);
        }
    }
    private interface Pengisi {
        void isi(PreparedStatement ps) throws SQLException;
    }

    private List<Film> query(String sql, Pengisi pengisi) {
        List<Film> hasil = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (pengisi != null) {
                pengisi.isi(ps);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca data film: " + e.getMessage(), e);
        }
    }
    private Film petakan(ResultSet rs) throws SQLException {
        int kuota = rs.getInt("kuota");
        Film film = new Film(rs.getInt("id_film"), rs.getString("nama_film"),
                rs.getBigDecimal("harga_tiket").doubleValue(), rs.getString("kategori"),
                Math.max(kuota, 1), rs.getDate("tanggal_tayang").toLocalDate());
        if (kuota == 0) {
            film.kurangiKuota(1);
        }
        return film;
    }
}