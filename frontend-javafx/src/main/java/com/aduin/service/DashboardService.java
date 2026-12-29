/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.aduin.service;

/**
 *
 * @author zerli
 */
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.aduin.model.Complaint;
import com.aduin.model.ComplaintStatus;
import com.aduin.model.FollowUp;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Provides in-memory complaint summaries and fetches the Admin dashboard
 * payload, including recent activity, from the PHP dashboard endpoint.
 */
public class DashboardService {

    private List<Complaint> complaints;

    // Constructor
    public DashboardService(List<Complaint> complaints) {
        this.complaints = complaints;
    }

    public static JsonObject fetchAdminDashboardData()
            throws IOException, InterruptedException {
        HttpResponse<String> response =
                ApiClient.get("dashboard/stats.php");
        JsonObject result = JsonParser.parseString(
                response.body()
        ).getAsJsonObject();
        if (response.statusCode() < 200
                || response.statusCode() >= 300
                || !result.has("success")
                || !result.get("success").getAsBoolean()) {
            throw new IOException(result.has("message")
                    ? result.get("message").getAsString()
                    : "Gagal memuat statistik dan aktivitas Admin.");
        }
        return result.getAsJsonObject("data");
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
