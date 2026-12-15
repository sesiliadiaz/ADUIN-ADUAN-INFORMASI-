<?php
// Admin membuat akun Officer/Admin. POST: name, email, password, role, institution_id (wajib untuk Officer)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/User.php';

require_method('POST');
require_role('Admin');
$data = input();

$errors = validate($data, [
    'name'     => 'required|min:3|max:100',
    'email'    => 'required|email|max:100',
    'password' => 'required|min:8|max:72',
    'role'     => 'required',
]);
if (!isset($errors['role']) && !in_array($data['role'], ['Officer', 'Admin'], true)) {
    $errors['role'] = 'role harus Officer atau Admin';
}
if (($data['role'] ?? '') === 'Officer') {
    $errors += validate($data, ['institution_id' => 'required|int']);
}
if ($errors) {
    fail('Validasi gagal', 422, $errors);
}

$institutionId = !empty($data['institution_id']) ? (int)$data['institution_id'] : null;
if ($institutionId !== null) {
    $st = db()->prepare('SELECT 1 FROM institutions WHERE id = ?');
    $st->execute([$institutionId]);
    if (!$st->fetchColumn()) {
        fail('Instansi tidak ditemukan', 422, ['institution_id' => 'Instansi tidak valid']);
    }
}

$users = new User(db());
$email = strtolower(trim($data['email']));
if ($users->findByEmail($email)) {
    fail('Email sudah terdaftar', 409);
}

$id = $users->create(trim($data['name']), $email, $data['password'], $data['role'], $institutionId);

success(['id' => $id], 'Akun berhasil dibuat', 201);
