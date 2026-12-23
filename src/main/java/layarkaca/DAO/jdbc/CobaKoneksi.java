/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO.jdbc;
import java.sql.Connection;


/**
 *
 * @author ASUS
 */
public class CobaKoneksi {
    public static void main(String[] args) throws Exception {
        try (Connection conn = Koneksi.buka()) {
            System.out.println("Tersambung? " + conn.isValid(2));
            System.out.println("Database   : " + conn.getCatalog());
            System.out.println("URL        : " + conn.getMetaData().getURL());
        }
    }
}