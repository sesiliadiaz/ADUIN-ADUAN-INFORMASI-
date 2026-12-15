<?php
require_once __DIR__ . '/Complaint.php';

class DashboardService
{
    public function __construct(private PDO $db) {}

    public function total(): int
    {
        return (int)$this->db->query('SELECT COUNT(*) FROM complaints')->fetchColumn();
    }

    public function countByStatus(): array
    {
        $result = array_fill_keys(Complaint::ALL_STATUSES, 0);
        foreach ($this->db->query('SELECT status, COUNT(*) AS total FROM complaints GROUP BY status') as $row) {
            $result[$row['status']] = (int)$row['total'];
        }
        return $result;
    }

    public function countByCategory(): array
    {
        return $this->db->query(
            'SELECT cat.id, cat.category_name, COUNT(c.id) AS total
             FROM categories cat LEFT JOIN complaints c ON c.category_id = cat.id
             GROUP BY cat.id, cat.category_name ORDER BY total DESC'
        )->fetchAll();
    }

    public function countByInstitution(): array
    {
        return $this->db->query(
            'SELECT i.id, i.institution_name, COUNT(c.id) AS total
             FROM institutions i LEFT JOIN complaints c ON c.institution_id = i.id
             GROUP BY i.id, i.institution_name ORDER BY total DESC'
        )->fetchAll();
    }

    // Tindak lanjut melewati deadline pada pengaduan yang belum selesai/ditolak
    public function getOverdueComplaints(): array
    {
        return $this->db->query(
            "SELECT c.id AS complaint_id, c.title, c.status, i.institution_name,
                    f.deadline, u.name AS officer_name,
                    TIMESTAMPDIFF(DAY, f.deadline, NOW()) AS days_overdue
             FROM follow_ups f
             JOIN complaints c   ON c.id = f.complaint_id
             JOIN institutions i ON i.id = c.institution_id
             JOIN users u        ON u.id = f.officer_id
             WHERE f.deadline < NOW() AND f.status <> 'SELESAI'
               AND c.status NOT IN ('SELESAI', 'DITOLAK')
             ORDER BY f.deadline ASC"
        )->fetchAll();
    }

    // Rata-rata waktu penyelesaian (jam) dari dibuat sampai SELESAI
    public function avgResolutionHours(): ?float
    {
        $v = $this->db->query(
            "SELECT AVG(TIMESTAMPDIFF(HOUR, c.created_at, h.changed_at))
             FROM complaints c
             JOIN status_histories h ON h.complaint_id = c.id AND h.new_status = 'SELESAI'"
        )->fetchColumn();
        return $v === null ? null : round((float)$v, 1);
    }

    // Riwayat aktivitas terbaru (semua pengaduan)
    public function recentActivity(int $limit = 20): array
    {
        $st = $this->db->prepare(
            'SELECT h.complaint_id, c.title, h.previous_status, h.new_status, h.changed_at,
                    u.name AS changed_by_name, u.role AS changed_by_role
             FROM status_histories h
             JOIN complaints c ON c.id = h.complaint_id
             JOIN users u      ON u.id = h.changed_by
             ORDER BY h.changed_at DESC, h.id DESC LIMIT ?'
        );
        $st->bindValue(1, $limit, PDO::PARAM_INT);
        $st->execute();
        return $st->fetchAll();
    }
}
