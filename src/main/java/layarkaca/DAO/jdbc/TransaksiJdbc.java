/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO.jdbc;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;
import layarkaca.DAO.DataAksesException;
import layarkaca.DAO.Transaksi;

/**
 *
 * @author ASUS
 */
public class TransaksiJdbc implements Transaksi {

    private final Connection conn;

    public TransaksiJdbc(Connection conn) {
        this.conn = conn;
    }

    @Override
    public <T> T jalankan(Supplier<T> kerja) {
        try {
            conn.setAutoCommit(false);
            try {
                T hasil = kerja.get();
                conn.commit();
                return hasil;
            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menjalankan transaksi: " + e.getMessage(), e);
        }
    }
}