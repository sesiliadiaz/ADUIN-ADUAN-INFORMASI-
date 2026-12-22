/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.aduin.test;

/**
 *
 * @author zerli
 */
import com.aduin.model.*;
import com.aduin.service.DashboardService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ModelTest {

    public static void main(String[] args) {

        // 1. Membuat objek Officer
        Officer officer = new Officer(
            1, "Budi", "budi@email.com", "password"
        );

        // 2. Membuat objek Category
        Category category = new Category(
            1, "Infrastruktur", "Masalah fasilitas umum"
        );

        // 3. Membuat objek Region
        Region region = new Region(
            1, "Wonokromo", "Wonokromo",
            "Surabaya", "Jawa Timur"
        );

        // 4. Membuat objek Institution
        Institution institution = new Institution(
            1, "Dinas Pekerjaan Umum",
            "Surabaya", "031123456"
        );

        // Menghubungkan Institution dengan Region
        region.addInstitution(institution);

        // Menghubungkan Officer dengan Institution
        institution.addUser(officer);

        // 5. Membuat objek Complaint
        Complaint complaint = new Complaint(
            1,
            "Jalan Rusak",
            "Terdapat jalan berlubang",
            "Surabaya"
        );

        complaint.setCategory(category);
        complaint.setInstitution(institution);

        // 6. Menambahkan Evidence
        Evidence evidence = new Evidence(
            1, "jalan.jpg", "uploads/jalan.jpg", "image/jpeg"
        );

        complaint.addEvidence(evidence);

        // 7. Menambahkan FollowUp
        FollowUp followUp = new FollowUp(
            1,
            "Petugas melakukan pemeriksaan jalan",
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(3),
            officer
        );

        complaint.addFollowUp(followUp);

        // 8. Menambahkan Response
        Response response = new Response(
            1, "Laporan telah diterima dan diproses."
        );

        complaint.addResponse(response);

        // 9. Mengubah status pengaduan
        complaint.updateStatus(
            ComplaintStatus.DIVERIFIKASI,
            "Pengaduan telah diverifikasi petugas"
        );

        // 10. Menguji DashboardService
        List<Complaint> complaints = new ArrayList<>();
        complaints.add(complaint);

        DashboardService dashboard =
            new DashboardService(complaints);

        // Menampilkan hasil pengujian
        System.out.println("=== HASIL PENGUJIAN ADUIN ===");

        System.out.println("Judul: " + complaint.getTitle());
        System.out.println("Status: " + complaint.getStatus());
        System.out.println("Kategori: " +
            complaint.getCategory().getName());

        System.out.println("Instansi: " +
            complaint.getInstitution().getName());

        System.out.println("Wilayah: " +
            institution.getRegion().getCity());

        System.out.println("Petugas: " +
            followUp.getOfficer().getName());

        System.out.println("Jumlah bukti: " +
            complaint.getEvidences().size());

        System.out.println("Jumlah tindak lanjut: " +
            complaint.getFollowUps().size());

        System.out.println("Jumlah tanggapan: " +
            complaint.getResponses().size());

        System.out.println("Jumlah riwayat: " +
            complaint.getHistory().size());

        System.out.println("Total pengaduan: " +
            dashboard.getTotalComplaints());

        System.out.println("Pengaduan diverifikasi: " +
            dashboard.countByStatus(
                ComplaintStatus.DIVERIFIKASI
            ));

        System.out.println("Pengaduan infrastruktur: " +
            dashboard.countByCategory("Infrastruktur"));

        System.out.println("=== PENGUJIAN SELESAI ===");
    }
}
