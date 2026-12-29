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

    public function listAll(string $search, string $role, int $page, int $perPage): array
    {
        $where  = [];
        $params = [];

        if ($search !== '') {
            $where[] = '(u.name LIKE ? OR u.email LIKE ?)';
            $params[] = '%' . $search . '%';
            $params[] = '%' . $search . '%';
        }
        if ($role !== '') {
            $where[] = 'u.role = ?';
            $params[] = $role;
        }

        $clause = $where ? ' WHERE ' . implode(' AND ', $where) : '';
        $count = $this->db->prepare('SELECT COUNT(*) FROM users u' . $clause);
        $count->execute($params);
        $total = (int)$count->fetchColumn();

        $offset = ($page - 1) * $perPage;
        $st = $this->db->prepare(
            'SELECT u.id, u.name, u.email, u.role, u.institution_id,
                    i.institution_name, u.created_at
             FROM users u
             LEFT JOIN institutions i ON i.id = u.institution_id'
            . $clause .
            ' ORDER BY u.name, u.id LIMIT ? OFFSET ?'
        );
        foreach ($params as $index => $value) {
            $st->bindValue($index + 1, $value, PDO::PARAM_STR);
        }
        $st->bindValue(count($params) + 1, $perPage, PDO::PARAM_INT);
        $st->bindValue(count($params) + 2, $offset, PDO::PARAM_INT);
        $st->execute();

        return [
            'items' => $st->fetchAll(),
            'pagination' => [
                'page' => $page,
                'per_page' => $perPage,
                'total' => $total,
                'total_pages' => max(1, (int)ceil($total / $perPage)),
            ],
        ];
    }

    public function update(
        int $id,
        string $name,
        string $email,
        string $role,
        ?int $institutionId
    ): void {
        $st = $this->db->prepare(
            'UPDATE users
             SET name = ?, email = ?, role = ?, institution_id = ?
             WHERE id = ?'
        );
        $st->execute([$name, $email, $role, $institutionId, $id]);
    }
}
