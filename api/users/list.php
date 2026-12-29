<?php
// GET ?q=&role=&page=1&per_page=50 -> daftar semua akun (Admin)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/User.php';

require_method('GET');
require_role('Admin');

$search = trim((string)($_GET['q'] ?? ''));
$role = trim((string)($_GET['role'] ?? ''));
$roles = ['Citizen', 'Officer', 'Admin'];
if ($role !== '' && !in_array($role, $roles, true)) {
    fail('Filter role tidak valid', 422, ['role' => 'Role tidak dikenal']);
}
if (mb_strlen($search) > 100) {
    fail('Pencarian maksimal 100 karakter', 422, ['q' => 'Pencarian terlalu panjang']);
}

$page = filter_var($_GET['page'] ?? 1, FILTER_VALIDATE_INT);
$perPage = filter_var($_GET['per_page'] ?? 50, FILTER_VALIDATE_INT);
if ($page === false || $page < 1 || $perPage === false || $perPage < 1 || $perPage > 100) {
    fail('Parameter pagination tidak valid', 422);
}

success((new User(db()))->listAll($search, $role, $page, $perPage));
