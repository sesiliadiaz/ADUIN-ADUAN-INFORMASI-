<?php
// POST JSON: id
require_once __DIR__ . '/../../config/helpers.php';

require_method('POST');
$admin = require_role('Admin');
$data = input();
validate_or_fail($data, ['id' => 'required|int']);
$id = (int)$data['id'];

$result = run_transaction(function () use ($id, $admin) {
    $pdo = db();
    $st = $pdo->prepare('SELECT id, role FROM users WHERE id = ? FOR UPDATE');
    $st->execute([$id]);
    $target = $st->fetch();
    if (!$target) {
        return 'not_found';
    }
    if ((int)$admin['id'] === $id) {
        return 'self';
    }
    if ($target['role'] === 'Admin') {
        $adminCount = (int)$pdo->query("SELECT COUNT(*) FROM users WHERE role = 'Admin'")->fetchColumn();
        if ($adminCount <= 1) {
            return 'last_admin';
        }
    }

    $references = [
        ['complaints', 'user_id'],
        ['follow_ups', 'officer_id'],
        ['responses', 'user_id'],
        ['status_histories', 'changed_by'],
    ];
    foreach ($references as [$table, $column]) {
        $check = $pdo->prepare("SELECT 1 FROM $table WHERE $column = ? LIMIT 1");
        $check->execute([$id]);
        if ($check->fetchColumn()) {
            return 'referenced';
        }
    }

    $delete = $pdo->prepare('DELETE FROM users WHERE id = ?');
    $delete->execute([$id]);
    return 'deleted';
});

if ($result === 'not_found') {
    fail('Pengguna tidak ditemukan', 404);
}
if ($result === 'self') {
    fail('Anda tidak dapat menghapus akun yang sedang digunakan', 422);
}
if ($result === 'last_admin') {
    fail('Minimal harus ada satu akun Admin', 422);
}
if ($result === 'referenced') {
    fail('Pengguna memiliki riwayat terkait dan tidak dapat dihapus', 409);
}

success(['id' => $id], 'Pengguna berhasil dihapus');
