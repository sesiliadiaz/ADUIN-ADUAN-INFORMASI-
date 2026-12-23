/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.aduin.model;

/**
 *
 * @author zerli
 */
public class Officer extends User {

    public Officer(int id, String name, String email, String password) {
        super(id, name, email, password);
    }

    @Override
    public void showMenu() {
        System.out.println("=== MENU PETUGAS ===");
        System.out.println("1. Daftar Pengaduan");
        System.out.println("2. Verifikasi Pengaduan");
        System.out.println("3. Penugasan Laporan");
        System.out.println("4. Tindak Lanjut Pengaduan");
        System.out.println("5. Berikan Tanggapan");
        System.out.println("6. Logout");
    }
}