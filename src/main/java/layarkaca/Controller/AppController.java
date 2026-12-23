/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package layarkaca.Controller;

import layarkaca.DAO.DataAksesException;
import layarkaca.Model.Pemesan;
import layarkaca.Model.PenyimpananData;
import layarkaca.Model.Tiket;
import layarkaca.View.LayarView;

// Alur aplikasi: login, lalu menu berulang sampai logout.
// Memakai View lewat interface LayarView, jadi bisa diuji dengan View palsu.
public class AppController {

    private static final String[] MENU = {
        "1. Lihat film tayang", "2. Cari film", "3. Pesan tiket", "4. Lihat tiket saya",
        "5. Cari tiket", "6. Bayar tiket", "7. Batalkan tiket", "0. Logout"
    };

    private final LayarView view;
    private final AuthController auth;
    private final TiketController tiketCtl;

    // Dipakai Main: controller sudah dibuat dengan DAO (database)
    public AppController(LayarView view, AuthController auth, TiketController tiketCtl) {
        this.view = view;
        this.auth = auth;
        this.tiketCtl = tiketCtl;
    }

    // Untuk unit test: data di memori
    public AppController(LayarView view, PenyimpananData data) {
        this(view, new AuthController(data), new TiketController(data));
    }

    public void jalankan() {
        Pemesan user = login();
        if (user == null) {
            return;
        }
        int pilih = -1;
        while (pilih != 0) {
            view.tampilkanMenu("MENU LAYARKACA", MENU);
            try {
                pilih = Integer.parseInt(view.tanya("Pilih").trim());
                prosesMenu(pilih, user);
            } catch (NumberFormatException e) {
                view.error("Input angka tidak valid");
            } catch (IllegalArgumentException e) {
                view.error("Gagal: " + e.getMessage()); // aturan bisnis atau validasi Model
            } catch (DataAksesException e) {
                view.error("Kesalahan database: " + e.getMessage());
            }
        }
    }

    // Mengulang login sampai berhasil, atau null jika salah 3 kali
    private Pemesan login() {
        while (!auth.sesiBerakhir()) {
            String email = view.tanya("Email");
            String password = view.tanya("Password");
            try {
                Pemesan p = auth.login(email, password);
                view.info("Selamat datang, " + p.getNamaPemesan());
                return p;
            } catch (AturanBisnisException e) {
                view.error(e.getMessage());
            } catch (DataAksesException e) {
                view.error("Kesalahan database: " + e.getMessage());
                return null;
            }
        }
        view.error("Salah " + AuthController.BATAS_SALAH + " kali. Sesi login diakhiri.");
        return null;
    }

    private void prosesMenu(int pilih, Pemesan user) {
        switch (pilih) {
            case 1:
                view.tampilkanFilm(tiketCtl.filmTersedia());
                break;
            case 2:
                view.tampilkanFilm(tiketCtl.cariFilm(view.tanya("Kata kunci (nama/kategori)")));
                break;
            case 3:
                int idFilm = Integer.parseInt(view.tanya("Id film").trim());
                int jumlah = Integer.parseInt(view.tanya("Jumlah tiket").trim());
                String metode = view.tanya("Metode bayar (Transfer/E-Wallet/Kartu)").trim();
                Tiket t = tiketCtl.pesan(user, idFilm, jumlah, metode);
                view.info("Tiket " + t.getIdTiket() + " berhasil dipesan. Total: " + t.getHarga()
                        + " (pembayaran: BELUM)");
                break;
            case 4:
                view.tampilkanTiket(tiketCtl.tiketSaya(user));
                break;
            case 5:
                view.tampilkanTiket(tiketCtl.cariTiket(user, view.tanya("Kata kunci (kode/nama film)")));
                break;
            case 6:
                view.info("Pembayaran " + tiketCtl.bayar(user, view.tanya("Kode tiket")).getIdPembayaran()
                        + " lunas");
                break;
            case 7:
                view.info("Tiket " + tiketCtl.batalkan(user, view.tanya("Kode tiket")).getIdTiket()
                        + " dibatalkan");
                break;
            case 0:
                view.info("Logout.");
                break;
            default:
                view.error("Menu tidak dikenal");
        }
    }
}