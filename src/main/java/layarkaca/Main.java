/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca;

import layarkaca.Controller.AppController;
import layarkaca.Model.PenyimpananData;
import layarkaca.View.ConsoleView;

public class Main {
    public static void main(String[] args) {
        new AppController(new ConsoleView(), PenyimpananData.dataAwal()).jalankan();
    }
}
