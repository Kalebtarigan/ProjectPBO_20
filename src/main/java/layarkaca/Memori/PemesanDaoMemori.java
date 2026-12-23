/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.Memori;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import layarkaca.DAO.PemesanDao;
import layarkaca.Model.Pemesan;
import layarkaca.Model.PenyimpananData;


/**
 *
 * @author ASUS
 */
public class PemesanDaoMemori implements PemesanDao {

    private final PenyimpananData data;

    public PemesanDaoMemori(PenyimpananData data) {
        this.data = data;
    }

    @Override
    public void simpan(Pemesan pemesan) {
        data.getDaftarPemesan().add(pemesan);
    }

    @Override
    public Optional<Pemesan> cariById(int idPemesan) {
        for (Pemesan p : data.getDaftarPemesan()) {
            if (p.getIdPemesan() == idPemesan) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Pemesan> cariByEmail(String email) {
        for (Pemesan p : data.getDaftarPemesan()) {
            if (p.getEmail().equalsIgnoreCase(email)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Pemesan> semua() {
        return new ArrayList<>(data.getDaftarPemesan());
    }

    @Override
    public int idBerikutnya() {
        int maks = 0;
        for (Pemesan p : data.getDaftarPemesan()) {
            maks = Math.max(maks, p.getIdPemesan());
        }
        return maks + 1;
    }
}