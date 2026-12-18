/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.Model;
import java.util.ArrayList;
import java.util.List;


/**
 *
 * @author ASUS
 */

public class PenyimpananData {
    private final List<Pemesan> daftarPemesan = new ArrayList<>();
    private final List<Film> daftarFilm = new ArrayList<>();
    private final List<Tiket> daftarTiket = new ArrayList<>();

    public List<Pemesan> getDaftarPemesan() { 
        return daftarPemesan; }
    public List<Film> getDaftarFilm() { 
        return daftarFilm; }
    public List<Tiket> getDaftarTiket() { 
        return daftarTiket; }

    public static PenyimpananData dataAwal() {
        PenyimpananData pd = new PenyimpananData();
        pd.daftarPemesan.add(new Pemesan(1, "Kaleb", "081234567890", "kaleb@del.ac.id", "12345"));
        pd.daftarFilm.add(new Film(1, "Laskar Pelangi 2", 50000, "Drama", 100));
        pd.daftarFilm.add(new Film(2, "Petualangan Del", 45000, "Petualangan", 80));
        pd.daftarFilm.add(new Film(3, "Malam Jumat", 40000, "Horor", 60));
        return pd;
    }
}
