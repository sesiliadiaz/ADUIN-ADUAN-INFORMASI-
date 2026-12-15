<?php
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/User.php';

require_method('POST');
$data = input();

validate_or_fail($data, [
    'email'    => 'required|email',
    'password' => 'required',
]);

$user = (new User(db()))->findByEmail(strtolower(trim($data['email'])));

// Pesan sengaja disamakan agar tidak membocorkan email mana yang terdaftar
if (!$user || !password_verify($data['password'], $user['password'])) {
    fail('Email atau password salah', 401);
}

session_regenerate_id(true); // cegah session fixation

$_SESSION['user'] = [
    'id'             => (int)$user['id'],
    'name'           => $user['name'],
    'email'          => $user['email'],
    'role'           => $user['role'],
    'institution_id' => $user['institution_id'] !== null ? (int)$user['institution_id'] : null,
];

$redirect = ['Citizen' => 'masyarakat/', 'Officer' => 'petugas/', 'Admin' => 'admin/'];

success([
    'user'     => $_SESSION['user'],
    'redirect' => $redirect[$user['role']] ?? '',
], 'Login berhasil');
