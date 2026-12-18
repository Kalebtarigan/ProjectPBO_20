/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.Controller;

// Dilempar Controller kalau sebuah perintah melanggar aturan bisnis.
// Turunan IllegalArgumentException, jadi View cukup menangkap satu jenis exception
// (error validasi dari Model juga IllegalArgumentException).
public class AturanBisnisException extends IllegalArgumentException {
    public AturanBisnisException(String pesan) {
        super(pesan);
    }
}
