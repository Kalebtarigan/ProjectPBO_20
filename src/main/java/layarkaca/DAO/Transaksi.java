/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO;
import java.util.function.Supplier;
/**
 *
 * @author ASUS
 */

public interface Transaksi {
    <T> T jalankan(Supplier<T> kerja);
}