/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.aduin.model;

/**
 *
 * @author zerli
 */
public class Admin extends User {

    public Admin(int id, String name, String email, String password) {
        super(id, name, email, password);
    }

    @Override
    public void showMenu() {
        System.out.println("=== MENU ADMIN ===");
        System.out.println("1. Dashboard Pengawasan");
        System.out.println("2. Manajemen Pengguna");
        System.out.println("3. Manajemen Kategori");
        System.out.println("4. Manajemen Instansi");
        System.out.println("5. Manajemen Wilayah");
        System.out.println("6. Riwayat Aktivitas");
        System.out.println("7. Logout");
    }
}
