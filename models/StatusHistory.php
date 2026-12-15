<?php
class StatusHistory
{
    public function __construct(private PDO $db) {}

    public function record(int $complaintId, string $previous, string $new, int $changedBy): void
    {
        $st = $this->db->prepare(
            'INSERT INTO status_histories (complaint_id, previous_status, new_status, changed_by, changed_at)
             VALUES (?, ?, ?, ?, NOW())'
        );
        $st->execute([$complaintId, $previous, $new, $changedBy]);
    }

    public function byComplaint(int $complaintId): array
    {
        $st = $this->db->prepare(
            'SELECT h.id, h.previous_status, h.new_status, h.changed_at, u.name AS changed_by_name, u.role AS changed_by_role
             FROM status_histories h
             JOIN users u ON u.id = h.changed_by
             WHERE h.complaint_id = ?
             ORDER BY h.changed_at ASC, h.id ASC'
        );
        $st->execute([$complaintId]);
        return $st->fetchAll();
    }
}
