/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.Model;

import java.time.LocalDate;

/**
 *
 * @author ASUS
 */

public class Film {
    private final int idFilm;
    private final String namaFilm;
    private final double hargaTiket;
    private final String kategori;
    private int kuota;
    private final LocalDate tanggalTayang;

    public Film(int idFilm, String namaFilm, double hargaTiket, String kategori, int kuota,
                LocalDate tanggalTayang) {
        if (namaFilm == null || namaFilm.isBlank())
            throw new IllegalArgumentException("Nama film tidak boleh kosong");
        // Aturan bisnis 4: harga tidak boleh nol atau di bawah nol
        if (hargaTiket <= 0)
            throw new IllegalArgumentException("Harga tiket harus lebih dari 0");
        if (kategori == null || kategori.isBlank())
            throw new IllegalArgumentException("Kategori tidak boleh kosong");
        if (kuota <= 0)
            throw new IllegalArgumentException("Kuota harus lebih dari 0");
        if (tanggalTayang == null)
            throw new IllegalArgumentException("Tanggal tayang tidak boleh kosong");

        this.idFilm = idFilm;
        this.namaFilm = namaFilm;
        this.hargaTiket = hargaTiket;
        this.kategori = kategori;
        this.kuota = kuota;
        this.tanggalTayang = tanggalTayang;
    }

    public int getIdFilm() {
        return idFilm; }
    public String getNamaFilm() {
        return namaFilm; }
    public double getHargaTiket() {
        return hargaTiket; }
    public String getKategori() {
        return kategori; }
    public int getKuota() {
        return kuota; }
    public LocalDate getTanggalTayang() {
        return tanggalTayang; }

    public boolean cukup(int jumlah) {
        return kuota >= jumlah;
    }

    public void kurangiKuota(int jumlah) {
        if (!cukup(jumlah))
            throw new IllegalArgumentException("Jumlah tiket tidak mencukupi");
        kuota -= jumlah;
    }

    public void tambahKuota(int jumlah) {
        kuota += jumlah;
    }
}