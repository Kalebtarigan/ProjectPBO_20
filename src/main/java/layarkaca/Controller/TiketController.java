/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package layarkaca.Controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import layarkaca.DAO.FilmDao;
import layarkaca.DAO.PembayaranDao;
import layarkaca.DAO.TiketDao;
import layarkaca.DAO.Transaksi;
import layarkaca.Memori.FilmDaoMemori;
import layarkaca.Memori.PembayaranDaoMemori;
import layarkaca.Memori.TiketDaoMemori;
import layarkaca.Memori.TransaksiMemori;
import layarkaca.Model.Film;
import layarkaca.Model.Pembayaran;
import layarkaca.Model.Pemesan;
import layarkaca.Model.PenyimpananData;
import layarkaca.Model.Tiket;

// Semua perintah pembeli dilihat dan cari film, pesan, lihat, cari, batalkan, dan bayar tiket.
//  data baru diubah setelah semua aturan lolos.
public class TiketController {

    public static final int MAKS_TIKET_AKTIF = 5; // aturan bisnis 1
    public static final int BATAS_BATAL_HARI = 2; // aturan bisnis 3 (H-2)

    private final FilmDao filmDao;
    private final TiketDao tiketDao;
    private final PembayaranDao pembayaranDao;
    private final Transaksi transaksi;

    public TiketController(FilmDao filmDao, TiketDao tiketDao, PembayaranDao pembayaranDao,
            Transaksi transaksi) {
        this.filmDao = filmDao;
        this.tiketDao = tiketDao;
        this.pembayaranDao = pembayaranDao;
        this.transaksi = transaksi;
    }

    // Untuk unit test: data di memori
    public TiketController(PenyimpananData data) {
        this(new FilmDaoMemori(data), new TiketDaoMemori(data), new PembayaranDaoMemori(data),
                new TransaksiMemori());
    }


    // Film yang masih bisa dipesan: belum lewat tanggal tayang dan kuota masih ada
    public List<Film> filmTersedia() {
        return filmDao.tersedia(LocalDate.now());
    }

    // Mencari film berdasarkan sebagian nama atau kategori
    public List<Film> cariFilm(String kataKunci) {
        return filmDao.cari(bersihkan(kataKunci));
    }


    public Tiket pesan(Pemesan pemesan, int idFilm, int jumlah, String metodeBayar) {
        if (jumlah <= 0)
            throw new AturanBisnisException("Jumlah tiket harus lebih dari 0");

        return transaksi.jalankan(() -> {
            Film film = ambilFilm(idFilm);
            if (film.getTanggalTayang().isBefore(LocalDate.now()))
                throw new AturanBisnisException("Film ini sudah lewat masa penayangan");

            int sudahPunya = tiketDao.jumlahAktif(pemesan.getIdPemesan(), idFilm);
            if (sudahPunya + jumlah > MAKS_TIKET_AKTIF)
                throw new AturanBisnisException("Maksimal " + MAKS_TIKET_AKTIF
                        + " tiket aktif per film. Kamu sudah punya " + sudahPunya);
            if (!film.cukup(jumlah))
                throw new AturanBisnisException("Jumlah tiket tidak mencukupi. Sisa kuota: " + film.getKuota());

            double total = jumlah * film.getHargaTiket();
            String kode = tiketDao.kodeBerikutnya(); // kode unik: PM001, PM002, ...
            Tiket tiket = new Tiket(kode, pemesan.getIdPemesan(), idFilm, jumlah, LocalDate.now(), total);
            Pembayaran pembayaran = new Pembayaran(pembayaranDao.kodeBerikutnya(), kode,
                    LocalDateTime.now(), metodeBayar, total);

            // semua valid -> baru ubah data (tiga tabel sekaligus dalam satu transaksi)
            film.kurangiKuota(jumlah);
            tiketDao.simpan(tiket);
            pembayaranDao.simpan(pembayaran);
            filmDao.ubah(film);
            return tiket;
        });
    }

    // Semua tiket milik pemesan (aktif dan dibatalkan)
    public List<Tiket> tiketSaya(Pemesan pemesan) {
        return tiketDao.semuaMilik(pemesan.getIdPemesan());
    }

    // Mencari tiket milik pemesan berdasarkan kode tiket atau nama film
    public List<Tiket> cariTiket(Pemesan pemesan, String kataKunci) {
        return tiketDao.cariMilik(pemesan.getIdPemesan(), bersihkan(kataKunci));
    }

    // Tiket tidak dihapus, hanya dibatalkan, paling lambat H-2 (aturan 3)
    public Tiket batalkan(Pemesan pemesan, String idTiket) {
        return transaksi.jalankan(() -> {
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
            tiketDao.ubahStatus(tiket);
            filmDao.ubah(film);
            return tiket;
        });
    }

    // PEMBAYARAN 

    // Hanya untuk tiket aktif yang pembayarannya masih BELUM
    public Pembayaran bayar(Pemesan pemesan, String idTiket) {
        return transaksi.jalankan(() -> {
            Tiket tiket = ambilTiketMilik(pemesan, idTiket);
            if (!tiket.isAktif())
                throw new AturanBisnisException("Tiket " + tiket.getIdTiket() + " sudah dibatalkan");

            Pembayaran p = pembayaranDao.cariByIdTiket(tiket.getIdTiket()).orElseThrow(
                    () -> new AturanBisnisException("Data pembayaran tiket " + tiket.getIdTiket()
                            + " tidak ditemukan"));
            if (p.getStatusPembayaran() == Pembayaran.Status.TELAH_DIBAYAR)
                throw new AturanBisnisException("Tiket " + tiket.getIdTiket() + " sudah dibayar");

            p.tandaiTelahDibayar();
            pembayaranDao.ubahStatus(p);
            return p;
        });
    }


    private Film ambilFilm(int idFilm) {
        return filmDao.cariById(idFilm).orElseThrow(
                () -> new AturanBisnisException("Film dengan id " + idFilm + " tidak ditemukan"));
    }

    private Tiket ambilTiketMilik(Pemesan pemesan, String idTiket) {
        String id = (idTiket == null) ? "" : idTiket.trim();
        return tiketDao.cariById(id)
                .filter(t -> t.getIdPemesan() == pemesan.getIdPemesan())
                .orElseThrow(() -> new AturanBisnisException("Tiket \"" + id + "\" tidak ditemukan"));
    }

    private static String bersihkan(String kataKunci) {
        if (kataKunci == null || kataKunci.isBlank())
            throw new AturanBisnisException("Kata kunci tidak boleh kosong");
        return kataKunci.trim().toLowerCase();
    }
}