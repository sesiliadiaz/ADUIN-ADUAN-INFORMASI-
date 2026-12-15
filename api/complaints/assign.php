<?php
// POST: complaint_id, officer_id, deadline (YYYY-MM-DD HH:MM), description (opsional)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/Complaint.php';
require_once __DIR__ . '/../../models/FollowUp.php';
require_once __DIR__ . '/../../models/User.php';

require_method('POST');
$user = require_role('Officer', 'Admin');
$data = input();

validate_or_fail($data, [
    'complaint_id' => 'required|int',
    'officer_id'   => 'required|int',
    'deadline'     => 'required|date',
    'description'  => 'max:1000',
]);
if (strtotime($data['deadline']) <= time()) {
    fail('Deadline harus di masa depan', 422, ['deadline' => 'Deadline harus di masa depan']);
}

$complaint = load_complaint_or_fail((int)$data['complaint_id'], $user);
$officer   = (new User(db()))->findById((int)$data['officer_id']);

if (!$officer || $officer['role'] !== 'Officer' || (int)$officer['institution_id'] !== (int)$complaint['institution_id']) {
    fail('Petugas tidak valid atau bukan dari instansi tujuan pengaduan', 422, ['officer_id' => 'Petugas tidak valid']);
}

$id  = (int)$complaint['id'];
$pdo = db();

run_transaction(function () use ($pdo, $id, $officer, $user, $data) {
    $desc = trim($data['description'] ?? '') ?: 'Pengaduan ditugaskan kepada petugas';
    (new FollowUp($pdo))->create($id, (int)$officer['id'], $desc, format_datetime($data['deadline']), 'DITUGASKAN');
    (new Complaint($pdo))->changeStatus($id, 'MENUNGGU_TINDAK_LANJUT', $user['id']);
});

success(['id' => $id, 'status' => 'MENUNGGU_TINDAK_LANJUT', 'officer' => $officer['name']], 'Pengaduan berhasil ditugaskan');
