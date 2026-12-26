/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO.jdbc;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import layarkaca.DAO.DataAksesException;

/**
 *
 * @author ASUS
 */
public final class Koneksi {

    private static final String HOST = "localhost";
    private static final String PORT = "5432";         
    private static final String DATABASE = "LayarKaca";
    private static final String USER = "postgres";   
    private static final String PASSWORD = "";        

    private static final String URL = ambil("LAYARKACA_DB_URL",
            "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DATABASE);

    private Koneksi() { }

    private static String ambil(String nama, String bawaan) {
        String nilai = System.getenv(nama);
        return (nilai == null || nilai.isBlank()) ? bawaan : nilai;
    }
    
    public static Connection buka() {
        String password = ambil("LAYARKACA_DB_PASSWORD", PASSWORD);
        try {
            return DriverManager.getConnection(URL, ambil("LAYARKACA_DB_USER", USER), password);
        } catch (SQLException e) {
            String petunjuk = password.isEmpty()
                    ? " (password kosong: isi environment variable LAYARKACA_DB_PASSWORD)" : "";
            throw new DataAksesException("Gagal terhubung ke database (" + URL + "): "
                    + e.getMessage() + petunjuk, e);
        }
    }
}