/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.controller;


import static org.junit.jupiter.api.Assertions.*;
import layarkaca.Controller.AppController;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import layarkaca.Model.Film;
import layarkaca.Model.PenyimpananData;
import layarkaca.Model.Tiket;
import layarkaca.View.LayarView;

// Menguji alur AppController memakai VIEW PALSU: jawaban pengguna sudah disiapkan,
// semua pesan yang ditampilkan dicatat. Tidak perlu mengetik di konsol.
public class AppControllerTest {

    // View palsu: tanya() mengambil jawaban dari antrean; pesan disimpan di list
    static class ViewPalsu implements LayarView {
        private final Deque<String> jawaban = new ArrayDeque<>();
        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();
        int menuDitampilkan = 0;

        ViewPalsu(String... jawabanPengguna) {
            jawaban.addAll(Arrays.asList(jawabanPengguna));
        }

        @Override
        public String tanya(String label) {
            // antrean habis -> "0" (logout) supaya test tidak berputar selamanya
            return jawaban.isEmpty() ? "0" : jawaban.poll();
        }
        @Override public void info(String pesan) { infos.add(pesan); }
        @Override public void error(String pesan) { errors.add(pesan); }
        @Override public void tampilkanMenu(String judul, String[] item) { menuDitampilkan++; }
        @Override public void tampilkanFilm(List<Film> daftar) { }
        @Override public void tampilkanTiket(List<Tiket> daftar) { }

        boolean adaError(String potongan) {
            for (String e : errors) if (e.contains(potongan)) return true;
            return false;
        }
        boolean adaInfo(String potongan) {
            for (String i : infos) if (i.contains(potongan)) return true;
            return false;
        }
    }

    private PenyimpananData data;

    @BeforeEach
    void siapkan() {
        data = PenyimpananData.dataAwal();
    }

    private int kuotaFilm1() {
        return data.getDaftarFilm().get(0).getKuota();
    }

    @Test
    void loginSalahTigaKaliMengakhiriSesi() {
        ViewPalsu view = new ViewPalsu("kaleb@del.ac.id", "salah", "kaleb@del.ac.id", "salah",
                "kaleb@del.ac.id", "salah");
        new AppController(view, data).jalankan();
        assertTrue(view.adaError("Sesi login diakhiri"));
        assertEquals(0, view.menuDitampilkan);          // menu tidak pernah muncul
    }

    @Test
    void loginBenarSetelahSalahSekaliMasihBisaMasuk() {
        ViewPalsu view = new ViewPalsu("kaleb@del.ac.id", "salah", "kaleb@del.ac.id", "12345", "0");
        new AppController(view, data).jalankan();
        assertTrue(view.adaError("Sisa percobaan: 2"));
        assertTrue(view.adaInfo("Selamat datang, Kaleb"));
    }

    @Test
    void pesanTiketLewatMenu() {
        ViewPalsu view = new ViewPalsu("kaleb@del.ac.id", "12345",
                "3", "1", "2", "Transfer", "0");
        new AppController(view, data).jalankan();
        assertTrue(view.adaInfo("berhasil dipesan"));
        assertEquals(1, data.getDaftarTiket().size());
        assertEquals(98, kuotaFilm1());
    }

    @Test
    void pesanLebihDariLimaDitolakDanKuotaTetap() {
        ViewPalsu view = new ViewPalsu("kaleb@del.ac.id", "12345",
                "3", "1", "6", "Transfer", "0");
        new AppController(view, data).jalankan();
        assertTrue(view.adaError("Maksimal 5"));
        assertEquals(100, kuotaFilm1());
    }

    @Test
    void inputBukanAngkaTidakMenghentikanProgram() {
        ViewPalsu view = new ViewPalsu("kaleb@del.ac.id", "12345", "abc", "0");
        new AppController(view, data).jalankan();
        assertTrue(view.adaError("Input angka tidak valid"));
        assertTrue(view.adaInfo("Logout"));
    }

    @Test
    void pesanLaluBatalkanMengembalikanKuota() {
        ViewPalsu view = new ViewPalsu("kaleb@del.ac.id", "12345",
                "3", "1", "2", "Kartu",
                "7", "PM001", "0");
        new AppController(view, data).jalankan();
        assertTrue(view.adaInfo("dibatalkan"));
        assertEquals(100, kuotaFilm1());
    }

    @Test
    void pesanLaluBayar() {
        ViewPalsu view = new ViewPalsu("kaleb@del.ac.id", "12345",
                "3", "2", "1", "E-Wallet",
                "6", "PM001", "0");
        new AppController(view, data).jalankan();
        assertTrue(view.adaInfo("lunas"));
    }
}
