/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.aduin.model;

/**
 *
 * @author zerli
 */
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Complaint implements Trackable {

    private int id;
    private String title;
    private String description;
    private String location;
    private ComplaintStatus status;
    private LocalDateTime createdAt;

    // Relasi dengan Category dan Institution
    private Category category;
    private Institution institution;

    // Relasi komposisi
    private List<Evidence> evidences;
    private List<FollowUp> followUps;
    private List<Response> responses;
    private List<StatusHistory> history;

    // Constructor
    public Complaint(int id, String title,
                     String description, String location) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.location = location;
        this.status = ComplaintStatus.MENUNGGU_VERIFIKASI;
        this.createdAt = LocalDateTime.now();

        this.evidences = new ArrayList<>();
        this.followUps = new ArrayList<>();
        this.responses = new ArrayList<>();
        this.history = new ArrayList<>();

        // Mencatat status awal
        history.add(new StatusHistory(
            1,
            this.status,
            "Pengaduan berhasil dibuat"
        ));
    }

    // Getter atribut utama
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Getter dan setter Category
    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    // Getter dan setter Institution
    public Institution getInstitution() {
        return institution;
    }

    public void setInstitution(Institution institution) {
        this.institution = institution;
    }

    // Getter data pendukung
    public List<Evidence> getEvidences() {
        return evidences;
    }

    public List<FollowUp> getFollowUps() {
        return followUps;
    }

    public List<Response> getResponses() {
        return responses;
    }

    // Implementasi interface Trackable
    @Override
    public List<StatusHistory> getHistory() {
        return history;
    }

    // Menambahkan Evidence
    public void addEvidence(Evidence evidence) {
        evidences.add(evidence);
    }

    // Menambahkan FollowUp
    public void addFollowUp(FollowUp followUp) {
        followUps.add(followUp);
    }

    // Menambahkan Response
    public void addResponse(Response response) {
        responses.add(response);
    }

    // Mengubah status pengaduan
    public void updateStatus(ComplaintStatus newStatus,
                             String description) {

        this.status = newStatus;

        history.add(new StatusHistory(
            history.size() + 1,
            newStatus,
            description
        ));
    }
}