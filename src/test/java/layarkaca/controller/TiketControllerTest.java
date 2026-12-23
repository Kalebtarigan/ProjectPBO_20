/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package layarkaca.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import layarkaca.Model.Film;
import layarkaca.Model.Pembayaran;
import layarkaca.Model.Pemesan;
import layarkaca.Model.PenyimpananData;
import layarkaca.Model.Tiket;
import layarkaca.Controller.AturanBisnisException;
import layarkaca.Controller.TiketController;

// Menguji aturan bisnis TiketController (tanpa View).
public class TiketControllerTest {

    private PenyimpananData data;
    private TiketController tiketCtl;
    private Pemesan kaleb;    // dari data awal
    private Pemesan donivan;  // pemesan kedua
    private final LocalDate hariIni = LocalDate.now();

    @BeforeEach
    void siapkan() {
        data = PenyimpananData.dataAwal();
        tiketCtl = new TiketController(data);
        kaleb = data.getDaftarPemesan().get(0);
        donivan = new Pemesan(2, "Donivan", "081211112222", "donivan@del.ac.id", "abcde");
        data.getDaftarPemesan().add(donivan);
        // film tambahan untuk skenario khusus
        data.getDaftarFilm().add(new Film(4, "Film Mini", 30000, "Drama", 2, hariIni.plusDays(5)));
        data.getDaftarFilm().add(new Film(5, "Film Besok", 30000, "Drama", 10, hariIni.plusDays(1)));
        data.getDaftarFilm().add(new Film(6, "Film Lusa", 30000, "Drama", 10, hariIni.plusDays(2)));
        data.getDaftarFilm().add(new Film(7, "Film Kemarin", 30000, "Drama", 10, hariIni.minusDays(1)));
    }

    private int kuota(int idFilm) {
        for (Film f : data.getDaftarFilm()) {
            if (f.getIdFilm() == idFilm) return f.getKuota();
        }
        return -1;
    }

    @Test
    void pesanBerhasilMengurangiKuotaDanMembuatPembayaranBelum() {
        Tiket t = tiketCtl.pesan(kaleb, 1, 2, "Transfer");
        assertEquals("PM001", t.getIdTiket());
        assertEquals(100000.0, t.getHarga());          // 2 x 50000
        assertEquals(98, kuota(1));                    // 100 - 2
        assertEquals(1, data.getDaftarPembayaran().size());
        assertEquals(Pembayaran.Status.BELUM, data.getDaftarPembayaran().get(0).getStatusPembayaran());
    }

    @Test
    void kodeTiketSelaluUnik() {
        Tiket a = tiketCtl.pesan(kaleb, 1, 1, "Kartu");
        Tiket b = tiketCtl.pesan(donivan, 1, 1, "Kartu");
        assertFalse(a.getIdTiket().equals(b.getIdTiket()));
    }

    @Test
    void batasLimaTiketAktifDihitungAkumulatif() {
        tiketCtl.pesan(kaleb, 1, 2, "Transfer");
        tiketCtl.pesan(kaleb, 1, 3, "Transfer");               // total 5 -> boleh
        assertThrows(AturanBisnisException.class, () -> tiketCtl.pesan(kaleb, 1, 1, "Transfer"));
        assertEquals(95, kuota(1));                            // percobaan ke-3 tidak mengurangi kuota
    }

    @Test
    void batasLimaBerlakuPerFilm() {
        tiketCtl.pesan(kaleb, 1, 5, "Transfer");
        tiketCtl.pesan(kaleb, 2, 5, "Transfer");               // film lain -> boleh
        assertEquals(75, kuota(2));
    }

    @Test
    void kuotaTidakCukupDitolak() {
        assertThrows(AturanBisnisException.class, () -> tiketCtl.pesan(kaleb, 4, 3, "Transfer"));
        assertEquals(2, kuota(4));
        assertEquals(0, data.getDaftarTiket().size());
    }

    @Test
    void jumlahNolDitolak() {
        assertThrows(AturanBisnisException.class, () -> tiketCtl.pesan(kaleb, 1, 0, "Transfer"));
    }

    @Test
    void filmTidakAdaDitolak() {
        assertThrows(AturanBisnisException.class, () -> tiketCtl.pesan(kaleb, 99, 1, "Transfer"));
    }

    @Test
    void filmYangSudahLewatDitolak() {
        assertThrows(AturanBisnisException.class, () -> tiketCtl.pesan(kaleb, 7, 1, "Transfer"));
    }

    @Test
    void metodeBayarSalahTidakMengubahData() {
        assertThrows(IllegalArgumentException.class, () -> tiketCtl.pesan(kaleb, 1, 2, "Cash"));
        assertEquals(100, kuota(1));
        assertEquals(0, data.getDaftarTiket().size());
        assertEquals(0, data.getDaftarPembayaran().size());
    }

    @Test
    void batalkanMengembalikanKuotaDanTiketTidakDihapus() {
        tiketCtl.pesan(kaleb, 1, 3, "Transfer");
        Tiket t = tiketCtl.batalkan(kaleb, "PM001");
        assertEquals(Tiket.Status.DIBATALKAN, t.getStatus());
        assertEquals(100, kuota(1));
        assertEquals(1, data.getDaftarTiket().size());         // tetap ada
    }

    @Test
    void batalkanDuaKaliDitolak() {
        tiketCtl.pesan(kaleb, 1, 1, "Transfer");
        tiketCtl.batalkan(kaleb, "PM001");
        assertThrows(AturanBisnisException.class, () -> tiketCtl.batalkan(kaleb, "PM001"));
        assertEquals(100, kuota(1));                           // kuota tidak bertambah dua kali
    }

    @Test
    void tiketBatalTidakDihitungDiBatasLima() {
        tiketCtl.pesan(kaleb, 1, 5, "Transfer");
        tiketCtl.batalkan(kaleb, "PM001");
        tiketCtl.pesan(kaleb, 1, 5, "Transfer");               // boleh lagi
        assertEquals(95, kuota(1));
    }

    @Test
    void batalkanTerlambatDitolak() {
        tiketCtl.pesan(kaleb, 5, 1, "Transfer");               // tayang besok -> lewat batas H-2
        assertThrows(AturanBisnisException.class, () -> tiketCtl.batalkan(kaleb, "PM001"));
        assertEquals(9, kuota(5));
    }

    @Test
    void batalkanTepatHariH2MasihDiperbolehkan() {
        tiketCtl.pesan(kaleb, 6, 1, "Transfer");               // tayang lusa -> hari ini = H-2
        tiketCtl.batalkan(kaleb, "PM001");
        assertEquals(10, kuota(6));
    }

    @Test
    void tiketOrangLainTidakBisaDibatalkan() {
        tiketCtl.pesan(kaleb, 1, 1, "Transfer");
        assertThrows(AturanBisnisException.class, () -> tiketCtl.batalkan(donivan, "PM001"));
    }

    @Test
    void cariTiketBerdasarkanNamaFilmDanKode() {
        tiketCtl.pesan(kaleb, 1, 1, "Transfer");   // Laskar Pelangi 2
        tiketCtl.pesan(kaleb, 2, 1, "Transfer");   // Petualangan Del
        assertEquals(1, tiketCtl.cariTiket(kaleb, "laskar").size());
        assertEquals(1, tiketCtl.cariTiket(kaleb, "PM002").size());
        assertEquals(0, tiketCtl.cariTiket(donivan, "laskar").size());
    }

    @Test
    void bayarTiketMengubahStatusMenjadiTelahDibayar() {
        tiketCtl.pesan(kaleb, 1, 1, "Transfer");
        Pembayaran p = tiketCtl.bayar(kaleb, "PM001");
        assertEquals(Pembayaran.Status.TELAH_DIBAYAR, p.getStatusPembayaran());
    }

    @Test
    void bayarDuaKaliDitolak() {
        tiketCtl.pesan(kaleb, 1, 1, "Transfer");
        tiketCtl.bayar(kaleb, "PM001");
        assertThrows(AturanBisnisException.class, () -> tiketCtl.bayar(kaleb, "PM001"));
    }

    @Test
    void bayarTiketYangDibatalkanDitolak() {
        tiketCtl.pesan(kaleb, 1, 1, "Transfer");
        tiketCtl.batalkan(kaleb, "PM001");
        assertThrows(AturanBisnisException.class, () -> tiketCtl.bayar(kaleb, "PM001"));
    }
}