/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.Model;
import java.time.LocalDateTime;
/**
 *
 * @author ASUS
 */

public class Pembayaran {
    public enum Status { BELUM, TELAH_DIBAYAR }

    private final String idPembayaran;
    private final String idTiket;
    private final LocalDateTime tanggalBayar;
    private final String metodeBayar;
    private Status statusPembayaran = Status.BELUM;
    private final double totalPembayaran;

    public Pembayaran(String idPembayaran, String idTiket, LocalDateTime tanggalBayar,
                      String metodeBayar, double totalPembayaran) {
        if (idPembayaran == null || idPembayaran.isBlank())
            throw new IllegalArgumentException("Id pembayaran tidak boleh kosong");
        if (idTiket == null || idTiket.isBlank())
            throw new IllegalArgumentException("Id tiket tidak boleh kosong");
        if (tanggalBayar == null)
            throw new IllegalArgumentException("Tanggal bayar tidak boleh kosong");
        if (!"Transfer".equals(metodeBayar) && !"E-Wallet".equals(metodeBayar)
                && !"Kartu".equals(metodeBayar))
            throw new IllegalArgumentException("Metode bayar harus Transfer, E-Wallet, atau Kartu");
        if (totalPembayaran <= 0)
            throw new IllegalArgumentException("Total pembayaran harus lebih dari 0");

        this.idPembayaran = idPembayaran;
        this.idTiket = idTiket;
        this.tanggalBayar = tanggalBayar;
        this.metodeBayar = metodeBayar;
        this.totalPembayaran = totalPembayaran;
    }

    public String getIdPembayaran() { 
        return idPembayaran; }
    public String getIdTiket() { 
        return idTiket; }
    public LocalDateTime getTanggalBayar() { 
        return tanggalBayar; }
    public String getMetodeBayar() { 
        return metodeBayar; }
    public Status getStatusPembayaran() { 
        return statusPembayaran; }
    public double getTotalPembayaran() { 
        return totalPembayaran; }

    public void tandaiTelahDibayar() {
        statusPembayaran = Status.TELAH_DIBAYAR;
    }
}