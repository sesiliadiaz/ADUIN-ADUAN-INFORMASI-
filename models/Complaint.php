<?php
require_once __DIR__ . '/StatusHistory.php';

class Complaint
{
    // Alur status yang diizinkan (state machine)
    public const TRANSITIONS = [
        'MENUNGGU_VERIFIKASI'     => ['DIVERIFIKASI', 'DITOLAK'],
        'DIVERIFIKASI'            => ['MENUNGGU_TINDAK_LANJUT'],
        'MENUNGGU_TINDAK_LANJUT'  => ['SEDANG_DIPROSES'],
        'SEDANG_DIPROSES'         => ['MENUNGGU_KONFIRMASI'],
        'MENUNGGU_KONFIRMASI'     => ['SELESAI', 'SEDANG_DIPROSES'], // pelapor setuju / menolak
    ];

    public const ALL_STATUSES = [
        'MENUNGGU_VERIFIKASI', 'DIVERIFIKASI', 'DITOLAK', 'MENUNGGU_TINDAK_LANJUT',
        'SEDANG_DIPROSES', 'SELESAI', 'MENUNGGU_KONFIRMASI',
    ];

    public function __construct(private PDO $db) {}

    public function find(int $id): ?array
    {
        $st = $this->db->prepare(
            'SELECT c.*, cat.category_name, i.institution_name, u.name AS reporter_name
             FROM complaints c
             JOIN categories   cat ON cat.id = c.category_id
             JOIN institutions i   ON i.id   = c.institution_id
             JOIN users        u   ON u.id   = c.user_id
             WHERE c.id = ?'
        );
        $st->execute([$id]);
        return $st->fetch() ?: null;
    }

    public function create(int $userId, array $d): int
    {
        $st = $this->db->prepare(
            'INSERT INTO complaints (user_id, institution_id, category_id, title, description, location, status, created_at)
             VALUES (?, ?, ?, ?, ?, ?, ?, NOW())'
        );
        $st->execute([
            $userId, (int)$d['institution_id'], (int)$d['category_id'],
            trim($d['title']), trim($d['description']), trim($d['location']), 'MENUNGGU_VERIFIKASI',
        ]);
        $id = (int)$this->db->lastInsertId();

        // Riwayat awal
        (new StatusHistory($this->db))->record($id, '-', 'MENUNGGU_VERIFIKASI', $userId);
        return $id;
    }

    public function canAccess(array $user, array $complaint): bool
    {
        return match ($user['role']) {
            'Admin'   => true,
            'Citizen' => (int)$complaint['user_id'] === (int)$user['id'],
            'Officer' => (int)$complaint['institution_id'] === (int)$user['institution_id'],
            default   => false,
        };
    }

    public function list(array $user, array $f, int $page, int $perPage): array
    {
        $where  = [];
        $params = [];

        // Pembatasan berdasarkan role
        if ($user['role'] === 'Citizen') {
            $where[]  = 'c.user_id = ?';
            $params[] = $user['id'];
        } elseif ($user['role'] === 'Officer') {
            $where[]  = 'c.institution_id = ?';
            $params[] = $user['institution_id'];
        } elseif (!empty($f['institution_id'])) {
            $where[]  = 'c.institution_id = ?';
            $params[] = (int)$f['institution_id'];
        }

        if (!empty($f['status']) && in_array($f['status'], self::ALL_STATUSES, true)) {
            $where[]  = 'c.status = ?';
            $params[] = $f['status'];
        }
        if (!empty($f['category_id'])) {
            $where[]  = 'c.category_id = ?';
            $params[] = (int)$f['category_id'];
        }
        if (!empty($f['q'])) {
            $where[]  = '(c.title LIKE ? OR c.description LIKE ?)';
            $params[] = '%' . $f['q'] . '%';
            $params[] = '%' . $f['q'] . '%';
        }

        $whereSql = $where ? 'WHERE ' . implode(' AND ', $where) : '';

        $count = $this->db->prepare("SELECT COUNT(*) FROM complaints c $whereSql");
        $count->execute($params);
        $total = (int)$count->fetchColumn();

        $st = $this->db->prepare(
            "SELECT c.id, c.title, c.location, c.status, c.created_at,
                    cat.category_name, i.institution_name, u.name AS reporter_name
             FROM complaints c
             JOIN categories   cat ON cat.id = c.category_id
             JOIN institutions i   ON i.id   = c.institution_id
             JOIN users        u   ON u.id   = c.user_id
             $whereSql
             ORDER BY c.created_at DESC, c.id DESC
             LIMIT ? OFFSET ?"
        );
        $i = 1;
        foreach ($params as $p) {
            $st->bindValue($i++, $p);
        }
        $st->bindValue($i++, $perPage, PDO::PARAM_INT);
        $st->bindValue($i, ($page - 1) * $perPage, PDO::PARAM_INT);
        $st->execute();

        return [
            'items'      => $st->fetchAll(),
            'pagination' => [
                'page'        => $page,
                'per_page'    => $perPage,
                'total'       => $total,
                'total_pages' => (int)ceil($total / $perPage),
            ],
        ];
    }

    /**
     * Ubah status + catat riwayat dalam satu transaksi.
     * Melempar RuntimeException jika transisi tidak valid.
     */
    public function changeStatus(int $id, string $newStatus, int $userId): void
    {
        $own = !$this->db->inTransaction();
        if ($own) {
            $this->db->beginTransaction();
        }

        try {
            $st = $this->db->prepare('SELECT status FROM complaints WHERE id = ? FOR UPDATE');
            $st->execute([$id]);
            $current = $st->fetchColumn();

            if ($current === false) {
                throw new RuntimeException('Pengaduan tidak ditemukan');
            }
            if (!in_array($newStatus, self::TRANSITIONS[$current] ?? [], true)) {
                throw new RuntimeException("Status tidak bisa diubah dari $current ke $newStatus");
            }

            $this->db->prepare('UPDATE complaints SET status = ? WHERE id = ?')->execute([$newStatus, $id]);
            (new StatusHistory($this->db))->record($id, $current, $newStatus, $userId);

            if ($own) {
                $this->db->commit();
            }
        } catch (Throwable $e) {
            if ($own && $this->db->inTransaction()) {
                $this->db->rollBack();
            }
            throw $e;
        }
    }
}
