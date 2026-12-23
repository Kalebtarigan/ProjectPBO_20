/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package layarkaca.Controller;

import java.util.Optional;
import layarkaca.DAO.PemesanDao;
import layarkaca.Memori.PemesanDaoMemori;
import layarkaca.Model.Pemesan;
import layarkaca.Model.PenyimpananData;

// Login pemesan dengan email dan password.
public class AuthController {

    public static final int BATAS_SALAH = 3; // aturan bisnis 7

    private final PemesanDao pemesanDao;
    private int percobaanSalah = 0;

    public AuthController(PemesanDao pemesanDao) {
        this.pemesanDao = pemesanDao;
    }

    // Untuk unit test: data di memori
    public AuthController(PenyimpananData data) {
        this(new PemesanDaoMemori(data));
    }

    // Mengembalikan pemesan jika cocok, selain itu melempar AturanBisnisException
    public Pemesan login(String email, String password) {
        String e = (email == null) ? "" : email.trim();
        Optional<Pemesan> p = pemesanDao.cariByEmail(e);
        if (p.isPresent() && p.get().cocokPassword(password)) {
            percobaanSalah = 0;
            return p.get();
        }
        percobaanSalah++;
        throw new AturanBisnisException("Email atau password salah. Sisa percobaan: "
                + Math.max(0, BATAS_SALAH - percobaanSalah));
    }

    // True jika sudah salah 3 kali: sesi login berakhir
    public boolean sesiBerakhir() {
        return percobaanSalah >= BATAS_SALAH;
    }
}