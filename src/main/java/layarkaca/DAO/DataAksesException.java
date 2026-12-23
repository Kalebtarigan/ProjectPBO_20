/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO;

/**
 *
 * @author ASUS
 */

public class DataAksesException extends RuntimeException {
    public DataAksesException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}