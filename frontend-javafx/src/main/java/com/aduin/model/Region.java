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

public class Region {

    private int id;
    private String village;
    private String district;
    private String city;
    private String province;

    // Relasi dengan Institution
    private List<Institution> institutions;

    // Constructor
    public Region(int id, String village, String district,
                  String city, String province) {

        this.id = id;
        this.village = village;
        this.district = district;
        this.city = city;
        this.province = province;

        this.institutions = new ArrayList<>();
    }

    // Getter
    public int getId() {
        return id;
    }

    public String getVillage() {
        return village;
    }

    public String getDistrict() {
        return district;
    }

    public String getCity() {
        return city;
    }

    public String getProvince() {
        return province;
    }

    public List<Institution> getInstitutions() {
        return institutions;
    }

    // Setter
    public void setVillage(String village) {
        this.village = village;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    // Menambahkan instansi ke wilayah
    public void addInstitution(Institution institution) {
        institutions.add(institution);
        institution.setRegion(this);
    }

    // Menghapus instansi dari wilayah
    public void removeInstitution(Institution institution) {
        institutions.remove(institution);
        institution.setRegion(null);
    }
}