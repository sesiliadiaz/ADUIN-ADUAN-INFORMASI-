<?php
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/User.php';

require_method('POST');
$data = input();

$errors = validate($data, [
    'name'                  => 'required|min:3|max:100',
    'email'                 => 'required|email|max:100',
    'password'              => 'required|min:8|max:72',
    'password_confirmation' => 'required',
]);
if (!isset($errors['password_confirmation']) && ($data['password'] ?? '') !== ($data['password_confirmation'] ?? '')) {
    $errors['password_confirmation'] = 'Konfirmasi password tidak cocok';
}
if ($errors) {
    fail('Validasi gagal', 422, $errors);
}

$users = new User(db());
$email = strtolower(trim($data['email']));

if ($users->findByEmail($email)) {
    fail('Email sudah terdaftar', 409);
}

// Registrasi publik SELALU menjadi Citizen
$id = $users->create(trim($data['name']), $email, $data['password'], 'Citizen');

success(['id' => $id], 'Registrasi berhasil, silakan login', 201);
