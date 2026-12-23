/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO;
import java.util.List;
import java.util.Optional;
import layarkaca.Model.Tiket;

/**
 *
 * @author ASUS
 */

public interface TiketDao {
    void simpan(Tiket tiket);
    void ubahStatus(Tiket tiket);
    Optional<Tiket> cariById(String idTiket);
    List<Tiket> semuaMilik(int idPemesan);
    List<Tiket> cariMilik(int idPemesan, String kataKunci);
    int jumlahAktif(int idPemesan, int idFilm);
    String kodeBerikutnya();
}