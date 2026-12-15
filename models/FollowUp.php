<?php
class FollowUp
{
    public function __construct(private PDO $db) {}

    public function create(int $complaintId, int $officerId, string $description, string $deadline, string $status): int
    {
        $st = $this->db->prepare(
            'INSERT INTO follow_ups (complaint_id, officer_id, description, deadline, status) VALUES (?, ?, ?, ?, ?)'
        );
        $st->execute([$complaintId, $officerId, trim($description), $deadline, $status]);
        return (int)$this->db->lastInsertId();
    }

    public function byComplaint(int $complaintId): array
    {
        $st = $this->db->prepare(
            'SELECT f.id, f.description, f.deadline, f.status, f.officer_id, u.name AS officer_name,
                    (f.deadline < NOW() AND f.status <> \'SELESAI\') AS is_overdue
             FROM follow_ups f JOIN users u ON u.id = f.officer_id
             WHERE f.complaint_id = ? ORDER BY f.id ASC'
        );
        $st->execute([$complaintId]);
        return $st->fetchAll();
    }

    public function latestDeadline(int $complaintId): ?string
    {
        $st = $this->db->prepare('SELECT deadline FROM follow_ups WHERE complaint_id = ? ORDER BY id DESC LIMIT 1');
        $st->execute([$complaintId]);
        $v = $st->fetchColumn();
        return $v === false ? null : $v;
    }

    // Tutup semua tindak lanjut yang masih berjalan
    public function closeAll(int $complaintId): void
    {
        $this->db->prepare("UPDATE follow_ups SET status = 'SELESAI' WHERE complaint_id = ? AND status <> 'SELESAI'")
                 ->execute([$complaintId]);
    }
}
