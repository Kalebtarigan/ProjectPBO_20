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
public class Tiket {
    public enum Status { AKTIF, DIBATALKAN }

    private final String idTiket;
    private final int idPemesan;
    private final int idFilm;
    private final int jumlahTiket;
    private final LocalDate tanggalPemesanan;
    private final double harga;
    private Status status = Status.AKTIF;

    public Tiket(String idTiket, int idPemesan, int idFilm, int jumlahTiket,
                 LocalDate tanggalPemesanan, double harga) {
        if (idTiket == null || idTiket.isBlank())
            throw new IllegalArgumentException("Id tiket tidak boleh kosong");
        if (tanggalPemesanan == null)
            throw new IllegalArgumentException("Tanggal pemesanan tidak boleh kosong");
        if (harga <= 0)
            throw new IllegalArgumentException("Harga harus lebih dari 0");

        this.idTiket = idTiket;
        this.idPemesan = idPemesan;
        this.idFilm = idFilm;
        this.jumlahTiket = jumlahTiket;
        this.tanggalPemesanan = tanggalPemesanan;
        this.harga = harga;
    }

    public String getIdTiket() {
        return idTiket; }
    public int getIdPemesan() { 
        return idPemesan; }
    public int getIdFilm() {
        return idFilm; }
    public int getJumlahTiket() { 
        return jumlahTiket; }
    public LocalDate getTanggalPemesanan() {
        return tanggalPemesanan; }
    public double getHarga() {
        return harga; }
    public Status getStatus() {
        return status; }
    public boolean isAktif() {
        return status == Status.AKTIF; }

    public void batalkan() {
        status = Status.DIBATALKAN;
    }
}
