/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.Memori;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import layarkaca.DAO.TiketDao;
import layarkaca.Model.Film;
import layarkaca.Model.PenyimpananData;
import layarkaca.Model.Tiket;
/**
 *
 * @author ASUS
 */

public class TiketDaoMemori implements TiketDao {

    private final PenyimpananData data;

    public TiketDaoMemori(PenyimpananData data) {
        this.data = data;
    }

    @Override
    public void simpan(Tiket tiket) {
        data.getDaftarTiket().add(tiket);
    }

    @Override
    public void ubahStatus(Tiket tiket) {
        // Objek Tiket yang sama sudah ada di daftar, jadi perubahan statusnya langsung tersimpan.
        if (cariById(tiket.getIdTiket()).isEmpty()) {
            throw new IllegalArgumentException("Tiket " + tiket.getIdTiket() + " tidak ditemukan");
        }
    }

    @Override
    public Optional<Tiket> cariById(String idTiket) {
        for (Tiket t : data.getDaftarTiket()) {
            if (t.getIdTiket().equalsIgnoreCase(idTiket)) {
                return Optional.of(t);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Tiket> semuaMilik(int idPemesan) {
        List<Tiket> hasil = new ArrayList<>();
        for (Tiket t : data.getDaftarTiket()) {
            if (t.getIdPemesan() == idPemesan) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    @Override
    public List<Tiket> cariMilik(int idPemesan, String kataKunci) {
        String k = kataKunci.toLowerCase();
        List<Tiket> hasil = new ArrayList<>();
        for (Tiket t : semuaMilik(idPemesan)) {
            String namaFilm = "";
            for (Film f : data.getDaftarFilm()) {
                if (f.getIdFilm() == t.getIdFilm()) {
                    namaFilm = f.getNamaFilm().toLowerCase();
                }
            }
            if (t.getIdTiket().toLowerCase().contains(k) || namaFilm.contains(k)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    @Override
    public int jumlahAktif(int idPemesan, int idFilm) {
        int total = 0;
        for (Tiket t : data.getDaftarTiket()) {
            if (t.getIdPemesan() == idPemesan && t.getIdFilm() == idFilm && t.isAktif()) {
                total += t.getJumlahTiket();
            }
        }
        return total;
    }

    @Override
    public String kodeBerikutnya() {
        return "PM" + String.format("%03d", data.getDaftarTiket().size() + 1);
    }
}