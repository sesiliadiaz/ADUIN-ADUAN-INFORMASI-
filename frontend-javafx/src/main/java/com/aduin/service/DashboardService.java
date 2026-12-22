/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.aduin.service;

/**
 *
 * @author zerli
 */
import com.aduin.model.Complaint;
import com.aduin.model.ComplaintStatus;
import com.aduin.model.FollowUp;
import java.util.List;

public class DashboardService {

    private List<Complaint> complaints;

    // Constructor
    public DashboardService(List<Complaint> complaints) {
        this.complaints = complaints;
    }

    // Menghitung seluruh pengaduan
    public int getTotalComplaints() {
        return complaints.size();
    }

    // Menghitung pengaduan berdasarkan status
    public int countByStatus(ComplaintStatus status) {
        int total = 0;

        for (Complaint complaint : complaints) {
            if (complaint.getStatus() == status) {
                total++;
            }
        }

        return total;
    }

    // Menghitung pengaduan berdasarkan kategori
    public int countByCategory(String categoryName) {
        int total = 0;

        for (Complaint complaint : complaints) {
            if (complaint.getCategory() != null &&
                complaint.getCategory().getName()
                    .equalsIgnoreCase(categoryName)) {
                total++;
            }
        }

        return total;
    }

    // Menghitung pengaduan berdasarkan instansi
    public int countByInstitution(String institutionName) {
        int total = 0;

        for (Complaint complaint : complaints) {
            if (complaint.getInstitution() != null &&
                complaint.getInstitution().getName()
                    .equalsIgnoreCase(institutionName)) {
                total++;
            }
        }

        return total;
    }

    // Menghitung pengaduan yang memiliki tindak lanjut terlambat
    public int countOverdueComplaints() {
        int total = 0;

        for (Complaint complaint : complaints) {
            boolean overdue = false;

            for (FollowUp followUp : complaint.getFollowUps()) {
                if (followUp.isOverdue()) {
                    overdue = true;
                    break;
                }
            }

            if (overdue) {
                total++;
            }
        }

        return total;
    }
}
