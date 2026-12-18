/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package layarkaca.Controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import layarkaca.Model.Film;
import layarkaca.Model.Pembayaran;
import layarkaca.Model.Pemesan;
import layarkaca.Model.PenyimpananData;
import layarkaca.Model.Tiket;

// Semua perintah pembeli: lihat dan cari film, pesan, lihat, cari, batalkan, dan bayar tiket.
// Aturan bisnis diperiksa di sini; data baru diubah setelah semua aturan lolos.
public class TiketController {

    public static final int MAKS_TIKET_AKTIF = 5; // aturan bisnis 1
    public static final int BATAS_BATAL_HARI = 2; // aturan bisnis 3 (H-2)

    private final PenyimpananData data;

    public TiketController(PenyimpananData data) {
        this.data = data;
    }

    // ===== FILM =====

    // Film yang masih bisa dipesan: belum lewat tanggal tayang dan kuota masih ada
    public List<Film> filmTersedia() {
        List<Film> hasil = new ArrayList<>();
        for (Film f : data.getDaftarFilm()) {
            if (!f.getTanggalTayang().isBefore(LocalDate.now()) && f.getKuota() > 0) {
                hasil.add(f);
            }
        }
        return hasil;
    }

    // Mencari film berdasarkan sebagian nama atau kategori
    public List<Film> cariFilm(String kataKunci) {
        String k = bersihkan(kataKunci);
        List<Film> hasil = new ArrayList<>();
        for (Film f : data.getDaftarFilm()) {
            if (f.getNamaFilm().toLowerCase().contains(k) || f.getKategori().toLowerCase().contains(k)) {
                hasil.add(f);
            }
        }
        return hasil;
    }

    // TIKET

    public Tiket pesan(Pemesan pemesan, int idFilm, int jumlah, String metodeBayar) {
        if (jumlah <= 0)
            throw new AturanBisnisException("Jumlah tiket harus lebih dari 0");
        Film film = ambilFilm(idFilm);
        if (film.getTanggalTayang().isBefore(LocalDate.now()))
            throw new AturanBisnisException("Film ini sudah lewat masa penayangan");

        int sudahPunya = jumlahTiketAktif(pemesan.getIdPemesan(), idFilm);
        if (sudahPunya + jumlah > MAKS_TIKET_AKTIF)
            throw new AturanBisnisException("Maksimal " + MAKS_TIKET_AKTIF
                    + " tiket aktif per film. Kamu sudah punya " + sudahPunya);
        if (!film.cukup(jumlah))
            throw new AturanBisnisException("Jumlah tiket tidak mencukupi. Sisa kuota: " + film.getKuota());

        double total = jumlah * film.getHargaTiket();
        String nomor = String.format("%03d", data.getDaftarTiket().size() + 1); // kode unik: PM001, PM002, ...
        Tiket tiket = new Tiket("PM" + nomor, pemesan.getIdPemesan(), idFilm, jumlah, LocalDate.now(), total);
        Pembayaran pembayaran = new Pembayaran("PB" + nomor, tiket.getIdTiket(),
                LocalDateTime.now(), metodeBayar, total);

        // semua valid -> baru ubah data
        film.kurangiKuota(jumlah);
        data.getDaftarTiket().add(tiket);
        data.getDaftarPembayaran().add(pembayaran);
        return tiket;
    }

    // Semua tiket milik pemesan (aktif dan dibatalkan)
    public List<Tiket> tiketSaya(Pemesan pemesan) {
        List<Tiket> hasil = new ArrayList<>();
        for (Tiket t : data.getDaftarTiket()) {
            if (t.getIdPemesan() == pemesan.getIdPemesan()) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    // Mencari tiket milik pemesan berdasarkan kode tiket atau nama film
    public List<Tiket> cariTiket(Pemesan pemesan, String kataKunci) {
        String k = bersihkan(kataKunci);
        List<Tiket> hasil = new ArrayList<>();
        for (Tiket t : tiketSaya(pemesan)) {
            String namaFilm = ambilFilm(t.getIdFilm()).getNamaFilm().toLowerCase();
            if (t.getIdTiket().toLowerCase().contains(k) || namaFilm.contains(k)) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    // Tiket tidak dihapus (aturan 6), hanya dibatalkan, paling lambat H-2 (aturan 3)
    public Tiket batalkan(Pemesan pemesan, String idTiket) {
        Tiket tiket = ambilTiketMilik(pemesan, idTiket);
        if (!tiket.isAktif())
            throw new AturanBisnisException("Tiket " + tiket.getIdTiket() + " sudah dibatalkan");

        Film film = ambilFilm(tiket.getIdFilm());
        LocalDate batas = film.getTanggalTayang().minusDays(BATAS_BATAL_HARI);
        if (LocalDate.now().isAfter(batas))
            throw new AturanBisnisException("Pembatalan paling lambat H-" + BATAS_BATAL_HARI
                    + " penayangan (batas: " + batas + ")");

        tiket.batalkan();
        film.tambahKuota(tiket.getJumlahTiket());
        return tiket;
    }

    // PEMBAYARAN 

    // Hanya untuk tiket aktif yang pembayarannya masih BELUM
    public Pembayaran bayar(Pemesan pemesan, String idTiket) {
        Tiket tiket = ambilTiketMilik(pemesan, idTiket);
        if (!tiket.isAktif())
            throw new AturanBisnisException("Tiket " + tiket.getIdTiket() + " sudah dibatalkan");

        for (Pembayaran p : data.getDaftarPembayaran()) {
            if (p.getIdTiket().equals(tiket.getIdTiket())) {
                if (p.getStatusPembayaran() == Pembayaran.Status.TELAH_DIBAYAR)
                    throw new AturanBisnisException("Tiket " + tiket.getIdTiket() + " sudah dibayar");
                p.tandaiTelahDibayar();
                return p;
            }
        }
        throw new AturanBisnisException("Data pembayaran tiket " + tiket.getIdTiket() + " tidak ditemukan");
    }

    // ===== BANTUAN =====

    private Film ambilFilm(int idFilm) {
        for (Film f : data.getDaftarFilm()) {
            if (f.getIdFilm() == idFilm) {
                return f;
            }
        }
        throw new AturanBisnisException("Film dengan id " + idFilm + " tidak ditemukan");
    }

    private Tiket ambilTiketMilik(Pemesan pemesan, String idTiket) {
        String id = (idTiket == null) ? "" : idTiket.trim();
        for (Tiket t : data.getDaftarTiket()) {
            if (t.getIdTiket().equalsIgnoreCase(id) && t.getIdPemesan() == pemesan.getIdPemesan()) {
                return t;
            }
        }
        throw new AturanBisnisException("Tiket \"" + id + "\" tidak ditemukan");
    }

    private int jumlahTiketAktif(int idPemesan, int idFilm) {
        int total = 0;
        for (Tiket t : data.getDaftarTiket()) {
            if (t.getIdPemesan() == idPemesan && t.getIdFilm() == idFilm && t.isAktif()) {
                total += t.getJumlahTiket();
            }
        }
        return total;
    }

    private static String bersihkan(String kataKunci) {
        if (kataKunci == null || kataKunci.isBlank())
            throw new AturanBisnisException("Kata kunci tidak boleh kosong");
        return kataKunci.trim().toLowerCase();
    }
}