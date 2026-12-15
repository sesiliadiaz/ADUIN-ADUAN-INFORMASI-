<?php
class User
{
    public function __construct(private PDO $db) {}

    public function findByEmail(string $email): ?array
    {
        $st = $this->db->prepare('SELECT * FROM users WHERE email = ? LIMIT 1');
        $st->execute([$email]);
        return $st->fetch() ?: null;
    }

    public function findById(int $id): ?array
    {
        $st = $this->db->prepare('SELECT id, name, email, role, institution_id, created_at FROM users WHERE id = ?');
        $st->execute([$id]);
        return $st->fetch() ?: null;
    }

    public function create(string $name, string $email, string $password, string $role = 'Citizen', ?int $institutionId = null): int
    {
        $st = $this->db->prepare(
            'INSERT INTO users (name, email, password, role, institution_id, created_at)
             VALUES (?, ?, ?, ?, ?, NOW())'
        );
        $st->execute([$name, $email, password_hash($password, PASSWORD_DEFAULT), $role, $institutionId]);
        return (int)$this->db->lastInsertId();
    }

    public function officers(?int $institutionId = null): array
    {
        $sql    = "SELECT id, name, email, institution_id FROM users WHERE role = 'Officer'";
        $params = [];
        if ($institutionId !== null) {
            $sql    .= ' AND institution_id = ?';
            $params[] = $institutionId;
        }
        $st = $this->db->prepare($sql . ' ORDER BY name');
        $st->execute($params);
        return $st->fetchAll();
    }
}
