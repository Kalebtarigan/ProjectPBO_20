/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.Memori;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import layarkaca.DAO.FilmDao;
import layarkaca.Model.Film;
import layarkaca.Model.PenyimpananData;

/**
 *
 * @author ASUS
 */
public class FilmDaoMemori implements FilmDao {

    private final PenyimpananData data;

    public FilmDaoMemori(PenyimpananData data) {
        this.data = data;
    }

    @Override
    public void simpan(Film film) {
        data.getDaftarFilm().add(film);
    }

    @Override
    public void ubah(Film film) {
        List<Film> daftar = data.getDaftarFilm();
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).getIdFilm() == film.getIdFilm()) {
                daftar.set(i, film);
                return;
            }
        }
        throw new IllegalArgumentException("Film dengan id " + film.getIdFilm() + " tidak ditemukan");
    }

    @Override
    public Optional<Film> cariById(int idFilm) {
        for (Film f : data.getDaftarFilm()) {
            if (f.getIdFilm() == idFilm) {
                return Optional.of(f);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Film> semua() {
        return new ArrayList<>(data.getDaftarFilm());
    }

    @Override
    public List<Film> tersedia(LocalDate hariIni) {
        List<Film> hasil = new ArrayList<>();
        for (Film f : data.getDaftarFilm()) {
            if (!f.getTanggalTayang().isBefore(hariIni) && f.getKuota() > 0) {
                hasil.add(f);
            }
        }
        return hasil;
    }

    @Override
    public List<Film> cari(String kataKunci) {
        String k = kataKunci.toLowerCase();
        List<Film> hasil = new ArrayList<>();
        for (Film f : data.getDaftarFilm()) {
            if (f.getNamaFilm().toLowerCase().contains(k) || f.getKategori().toLowerCase().contains(k)) {
                hasil.add(f);
            }
        }
        return hasil;
    }

    @Override
    public int idBerikutnya() {
        int maks = 0;
        for (Film f : data.getDaftarFilm()) {
            maks = Math.max(maks, f.getIdFilm());
        }
        return maks + 1;
    }
}