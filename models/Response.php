<?php
class Response
{
    public function __construct(private PDO $db) {}

    public function add(int $complaintId, int $userId, string $message): int
    {
        $st = $this->db->prepare('INSERT INTO responses (complaint_id, user_id, message, created_at) VALUES (?, ?, ?, NOW())');
        $st->execute([$complaintId, $userId, trim($message)]);
        return (int)$this->db->lastInsertId();
    }

    public function byComplaint(int $complaintId): array
    {
        $st = $this->db->prepare(
            'SELECT r.id, r.message, r.created_at, u.name AS user_name, u.role AS user_role
             FROM responses r JOIN users u ON u.id = r.user_id
             WHERE r.complaint_id = ? ORDER BY r.created_at ASC, r.id ASC'
        );
        $st->execute([$complaintId]);
        return $st->fetchAll();
    }
}
