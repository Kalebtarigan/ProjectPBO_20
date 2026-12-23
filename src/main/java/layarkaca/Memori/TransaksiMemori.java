/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.Memori;
import java.util.function.Supplier;
import layarkaca.DAO.Transaksi;

/**
 *
 * @author ASUS
 */
public class TransaksiMemori implements Transaksi {

    @Override
    public <T> T jalankan(Supplier<T> kerja) {
        return kerja.get();
    }
}