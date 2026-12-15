<?php
class Evidence
{
    public function __construct(private PDO $db) {}

    public function add(int $complaintId, string $fileUrl): int
    {
        $st = $this->db->prepare('INSERT INTO evidences (complaint_id, file_url, uploaded_at) VALUES (?, ?, NOW())');
        $st->execute([$complaintId, $fileUrl]);
        return (int)$this->db->lastInsertId();
    }

    public function byComplaint(int $complaintId): array
    {
        $st = $this->db->prepare('SELECT id, file_url, uploaded_at FROM evidences WHERE complaint_id = ? ORDER BY uploaded_at');
        $st->execute([$complaintId]);
        return $st->fetchAll();
    }
}
