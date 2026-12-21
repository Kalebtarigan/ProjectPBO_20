/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.View;

import java.util.List;
import java.util.Scanner;
import layarkaca.Model.Film;
import layarkaca.Model.Tiket;

public class ConsoleView implements LayarView {
    private final Scanner input = new Scanner(System.in);

    @Override
    public void tampilkanMenu(String judul, String[] pilihan) {
        System.out.println("\n===== " + judul + " =====");
        for (String p : pilihan) System.out.println(p);
    }

    @Override
    public String tanya(String label) {
        System.out.print(label + ": ");
        return input.nextLine();
    }

    @Override
    public void info(String pesan) { System.out.println(pesan); }

    @Override
    public void error(String pesan) { System.out.println("[!] " + pesan); }

    @Override
    public void tampilkanFilm(List<Film> daftar) {
        if (daftar.isEmpty()) { info("Tidak ada film."); return; }
        System.out.printf("%-4s %-20s %-13s %10s %6s %s%n",
                "Id", "Judul", "Kategori", "Harga", "Kuota", "Tayang");
        for (Film f : daftar) {
            System.out.printf("%-4d %-20s %-13s %10.0f %6d %s%n",
                    f.getIdFilm(), f.getNamaFilm(), f.getKategori(),
                    f.getHargaTiket(), f.getKuota(), f.getTanggalTayang());
        }
    }

    @Override
    public void tampilkanTiket(List<Tiket> daftar) {
        if (daftar.isEmpty()) { info("Tidak ada tiket."); return; }
        System.out.printf("%-7s %-8s %6s %10s %-11s %s%n",
                "Kode", "Id Film", "Jumlah", "Total", "Dipesan", "Status");
        for (Tiket t : daftar) {
            System.out.printf("%-7s %-8d %6d %10.0f %-11s %s%n",
                    t.getIdTiket(), t.getIdFilm(), t.getJumlahTiket(),
                    t.getHarga(), t.getTanggalPemesanan(), t.getStatus());
        }
    }
}
