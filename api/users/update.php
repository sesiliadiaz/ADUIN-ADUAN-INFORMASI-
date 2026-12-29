<?php
// POST JSON: id, name, email, role, institution_id (wajib hanya untuk Officer)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/User.php';

require_method('POST');
$admin = require_role('Admin');
$data = input();

$errors = validate($data, [
    'id'    => 'required|int',
    'name'  => 'required|min:3|max:100',
    'email' => 'required|email|max:100',
    'role'  => 'required',
]);
$roles = ['Citizen', 'Officer', 'Admin'];
if (!isset($errors['role']) && !in_array($data['role'], $roles, true)) {
    $errors['role'] = 'role harus Citizen, Officer, atau Admin';
}
if (($data['role'] ?? '') === 'Officer') {
    $errors += validate($data, ['institution_id' => 'required|int']);
}
if ($errors) {
    fail('Validasi gagal', 422, $errors);
}

$id = (int)$data['id'];
$users = new User(db());
$existing = $users->findById($id);
if (!$existing) {
    fail('Pengguna tidak ditemukan', 404);
}
if ((int)$admin['id'] === $id && $data['role'] !== 'Admin') {
    fail('Anda tidak dapat mengubah role akun Admin yang sedang digunakan', 422);
}
if ($existing['role'] === 'Admin' && $data['role'] !== 'Admin') {
    $adminCount = (int)db()->query("SELECT COUNT(*) FROM users WHERE role = 'Admin'")->fetchColumn();
    if ($adminCount <= 1) {
        fail('Minimal harus ada satu akun Admin', 422);
    }
}

$email = strtolower(trim($data['email']));
$duplicate = $users->findByEmail($email);
if ($duplicate && (int)$duplicate['id'] !== $id) {
    fail('Email sudah terdaftar', 409);
}

$institutionId = null;
if ($data['role'] === 'Officer') {
    $institutionId = (int)$data['institution_id'];
    $st = db()->prepare('SELECT 1 FROM institutions WHERE id = ?');
    $st->execute([$institutionId]);
    if (!$st->fetchColumn()) {
        fail('Instansi tidak ditemukan', 422, ['institution_id' => 'Instansi tidak valid']);
    }
}

$users->update($id, trim($data['name']), $email, $data['role'], $institutionId);
success(['id' => $id], 'Pengguna berhasil diperbarui');
