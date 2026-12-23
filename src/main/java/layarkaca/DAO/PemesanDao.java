/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO;
import java.util.List;
import java.util.Optional;
import layarkaca.Model.Pemesan;

/**
 *
 * @author ASUS
 */

public interface PemesanDao {
    void simpan(Pemesan pemesan);
    Optional<Pemesan> cariById(int idPemesan);
    Optional<Pemesan> cariByEmail(String email);
    List<Pemesan> semua();
    int idBerikutnya();
}