/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.View;

import java.util.List;
import layarkaca.Model.Film;
import layarkaca.Model.Tiket;

public interface LayarView {
    void tampilkanMenu(String judul, String[] pilihan);
    String tanya(String label);
    void info(String pesan);
    void error(String pesan);
    void tampilkanFilm(List<Film> daftar);
    void tampilkanTiket(List<Tiket> daftar);
}
