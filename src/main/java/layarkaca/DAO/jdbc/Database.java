/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO.jdbc;
import java.sql.Connection;
import java.sql.SQLException;
import layarkaca.DAO.DataAksesException;
import layarkaca.DAO.FilmDao;
import layarkaca.DAO.PembayaranDao;
import layarkaca.DAO.PemesanDao;
import layarkaca.DAO.TiketDao;
import layarkaca.DAO.Transaksi;

/**
 *
 * @author ASUS
 */
public class Database implements AutoCloseable {

    private final Connection conn;

    public Database() {
        this.conn = Koneksi.buka();
    }

    public PemesanDao pemesanDao() {
        return new PemesanDaoJdbc(conn);
    }

    public FilmDao filmDao() {
        return new FilmDaoJdbc(conn);
    }

    public TiketDao tiketDao() {
        return new TiketDaoJdbc(conn);
    }

    public PembayaranDao pembayaranDao() {
        return new PembayaranDaoJdbc(conn);
    }

    public Transaksi transaksi() {
        return new TransaksiJdbc(conn);
    }

    @Override
    public void close() {
        try {
            conn.close();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menutup koneksi: " + e.getMessage(), e);
        }
    }
}
