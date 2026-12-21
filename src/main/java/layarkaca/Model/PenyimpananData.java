/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.Model;
import java.time.LocalDate;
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
    private final List<Pembayaran> daftarPembayaran = new ArrayList<>();

    public List<Pemesan> getDaftarPemesan() {
        return daftarPemesan; }
    public List<Film> getDaftarFilm() {
        return daftarFilm; }
    public List<Tiket> getDaftarTiket() {
        return daftarTiket; }
    public List<Pembayaran> getDaftarPembayaran() {
        return daftarPembayaran; }

    public static PenyimpananData dataAwal() {
        PenyimpananData pd = new PenyimpananData();
        LocalDate hariIni = LocalDate.now();
        pd.daftarPemesan.add(new Pemesan(1, "Kaleb", "081234567890", "kaleb@del.ac.id", "12345"));
        pd.daftarFilm.add(new Film(1, "Laskar Pelangi 2", 50000, "Drama", 100, hariIni.plusDays(7)));
        pd.daftarFilm.add(new Film(2, "Petualangan Del", 45000, "Petualangan", 80, hariIni.plusDays(10)));
        pd.daftarFilm.add(new Film(3, "Malam Jumat", 40000, "Horor", 60, hariIni.plusDays(14)));
        return pd;
    }
}