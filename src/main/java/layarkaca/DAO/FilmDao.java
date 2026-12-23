/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import layarkaca.Model.Film;

/**
 *
 * @author ASUS
 */
public interface FilmDao {
    void simpan(Film film);
    void ubah(Film film);
    Optional<Film> cariById(int idFilm);
    List<Film> semua();
    List<Film> tersedia(LocalDate hariIni);
    List<Film> cari(String kataKunci);
    int idBerikutnya();
}
