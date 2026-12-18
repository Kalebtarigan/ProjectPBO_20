/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package layarkaca.Controller;

import layarkaca.Model.Pemesan;
import layarkaca.Model.PenyimpananData;

// Login pemesan dengan email dan password.
public class AuthController {

    public static final int BATAS_SALAH = 3; // aturan bisnis 7

    private final PenyimpananData data;
    private int percobaanSalah = 0;

    public AuthController(PenyimpananData data) {
        this.data = data;
    }

    // Mengembalikan pemesan jika cocok, selain itu melempar AturanBisnisException
    public Pemesan login(String email, String password) {
        String e = (email == null) ? "" : email.trim();
        for (Pemesan p : data.getDaftarPemesan()) {
            if (p.getEmail().equalsIgnoreCase(e) && p.cocokPassword(password)) {
                percobaanSalah = 0;
                return p;
            }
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