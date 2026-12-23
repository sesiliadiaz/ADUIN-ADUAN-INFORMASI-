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

public class FollowUp {

    private int id;
    private String description;
    private LocalDateTime followUpDate;
    private LocalDateTime deadline;

    // Relasi dengan Officer
    private Officer officer;

    // Constructor
    public FollowUp(int id, String description,
                    LocalDateTime followUpDate,
                    LocalDateTime deadline,
                    Officer officer) {

        this.id = id;
        this.description = description;
        this.followUpDate = followUpDate;
        this.deadline = deadline;
        this.officer = officer;
    }

    // Getter
    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getFollowUpDate() {
        return followUpDate;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public Officer getOfficer() {
        return officer;
    }

    // Setter
    public void setDescription(String description) {
        this.description = description;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public void setOfficer(Officer officer) {
        this.officer = officer;
    }

    // Memeriksa keterlambatan tindak lanjut
    public boolean isOverdue() {
        return LocalDateTime.now().isAfter(deadline);
    }
}
