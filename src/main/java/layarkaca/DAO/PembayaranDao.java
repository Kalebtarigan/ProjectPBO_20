/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO;
import java.util.Optional;
import layarkaca.Model.Pembayaran;
/**
 *
 * @author ASUS
 */

public interface PembayaranDao {
    void simpan(Pembayaran pembayaran);
    void ubahStatus(Pembayaran pembayaran);
    Optional<Pembayaran> cariById(String idPembayaran);
    Optional<Pembayaran> cariByIdTiket(String idTiket);
    String kodeBerikutnya();
}