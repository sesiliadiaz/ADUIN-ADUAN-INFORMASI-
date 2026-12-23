/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.aduin.model;

/**
 *
 * @author zerli
 */
public class Citizen extends User {

    public Citizen(int id, String name, String email, String password) {
        super(id, name, email, password);
    }

    @Override
    public void showMenu() {
        System.out.println("=== MENU MASYARAKAT ===");
        System.out.println("1. Ajukan Pengaduan");
        System.out.println("2. Daftar Pengaduan Saya");
        System.out.println("3. Tracking Status");
        System.out.println("4. Konfirmasi Penyelesaian");
        System.out.println("5. Logout");
    }
}
