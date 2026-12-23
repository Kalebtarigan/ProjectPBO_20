/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package layarkaca.Model;

/**
 *
 * @author ASUS
 */

public class Pemesan {
    private final int idPemesan;
    private final String namaPemesan;
    private final String noTelp;
    private final String email;
    private final String password;

    public Pemesan(int idPemesan, String namaPemesan, String noTelp, String email, String password) {
        if (namaPemesan == null || namaPemesan.isBlank())
            throw new IllegalArgumentException("Nama pemesan tidak boleh kosong");
        if (noTelp == null || !noTelp.matches("\\d{11,12}"))
            throw new IllegalArgumentException("Nomor telepon harus 11 atau 12 digit");
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email tidak boleh kosong");
        if (password == null || password.isBlank())
            throw new IllegalArgumentException("Password tidak boleh kosong");

        this.idPemesan = idPemesan;
        this.namaPemesan = namaPemesan;
        this.noTelp = noTelp;
        this.email = email;
        this.password = password;
    }

    public int getIdPemesan() { 
        return idPemesan; }
    public String getNamaPemesan() { 
        return namaPemesan; }
    public String getNoTelp() { 
        return noTelp; }
    public String getEmail() {
        return email; }
    public boolean cocokPassword(String input) { 
        return password.equals(input); }
    public String getPassword() {
        return password; }
}