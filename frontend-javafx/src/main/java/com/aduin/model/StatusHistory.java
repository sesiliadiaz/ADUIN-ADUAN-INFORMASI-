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

public class StatusHistory {

    private int id;
    private ComplaintStatus status;
    private String description;
    private LocalDateTime changedAt;

    public StatusHistory(int id, ComplaintStatus status, String description) {
        this.id = id;
        this.status = status;
        this.description = description;
        this.changedAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}

