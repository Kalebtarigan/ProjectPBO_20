/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.Memori;
import java.util.Optional;
import layarkaca.DAO.PembayaranDao;
import layarkaca.Model.Pembayaran;
import layarkaca.Model.PenyimpananData;

/**
 *
 * @author ASUS
 */

public class PembayaranDaoMemori implements PembayaranDao {

    private final PenyimpananData data;

    public PembayaranDaoMemori(PenyimpananData data) {
        this.data = data;
    }

    @Override
    public void simpan(Pembayaran pembayaran) {
        data.getDaftarPembayaran().add(pembayaran);
    }

    @Override
    public void ubahStatus(Pembayaran pembayaran) {
        // Objek Pembayaran yang sama sudah ada di daftar, jadi perubahan statusnya langsung tersimpan.
        if (cariById(pembayaran.getIdPembayaran()).isEmpty()) {
            throw new IllegalArgumentException("Pembayaran " + pembayaran.getIdPembayaran() + " tidak ditemukan");
        }
    }

    @Override
    public Optional<Pembayaran> cariById(String idPembayaran) {
        for (Pembayaran p : data.getDaftarPembayaran()) {
            if (p.getIdPembayaran().equalsIgnoreCase(idPembayaran)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Pembayaran> cariByIdTiket(String idTiket) {
        for (Pembayaran p : data.getDaftarPembayaran()) {
            if (p.getIdTiket().equalsIgnoreCase(idTiket)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    @Override
    public String kodeBerikutnya() {
        return "PB" + String.format("%03d", data.getDaftarPembayaran().size() + 1);
    }
}