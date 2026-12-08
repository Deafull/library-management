/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.library.management2;

/**
 *
 * @author danie
 */
public class LibraryManagement2 {

    public static void main(String[] args) {
    try {
        Database.init();
        System.out.println("Base de datos lista");
    } catch (Exception e) {
        e.printStackTrace();
    }
}
}
