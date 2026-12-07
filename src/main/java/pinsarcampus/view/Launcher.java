/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pinsarcampus.view;

/**
 *
 * @author admin
 */
public class Launcher {
 
    public static void main(String[] args) {
        pinsarcampus.model.DatabaseManager.cekDanBuatDatabase();
        
        MainApp.main(args);
    }
}

