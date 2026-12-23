/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.aduin.model;

/**
 *
 * @author zerli
 */
import java.util.ArrayList;
import java.util.List;

public class Institution {

    private int id;
    private String name;
    private String address;
    private String contact;

    // Relasi dengan Region
    private Region region;

    // Relasi dengan User
    private List<User> users;

    // Constructor
    public Institution(int id, String name,
                       String address, String contact) {

        this.id = id;
        this.name = name;
        this.address = address;
        this.contact = contact;
        this.users = new ArrayList<>();
    }

    // Getter
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getContact() {
        return contact;
    }

    public Region getRegion() {
        return region;
    }

    public List<User> getUsers() {
        return users;
    }

    // Setter
    public void setName(String name) {
        this.name = name;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public void setRegion(Region region) {
        this.region = region;
    }

    // Menambahkan pengguna ke instansi
    public void addUser(User user) {
        users.add(user);
    }

    // Menghapus pengguna dari instansi
    public void removeUser(User user) {
        users.remove(user);
    }
}
