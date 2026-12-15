<?php
// POST multipart/form-data: title, description, category_id, institution_id, location, evidence[] (opsional)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/Complaint.php';

require_method('POST');
$user = require_role('Citizen');
$data = input();

validate_or_fail($data, [
    'title'          => 'required|min:5|max:150',
    'description'    => 'required|min:20|max:5000',
    'category_id'    => 'required|int',
    'institution_id' => 'required|int',
    'location'       => 'required|max:255',
]);

$pdo = db();
foreach ([['categories', 'category_id', 'Kategori'], ['institutions', 'institution_id', 'Instansi']] as [$table, $field, $label]) {
    $st = $pdo->prepare("SELECT 1 FROM $table WHERE id = ?");
    $st->execute([(int)$data[$field]]);
    if (!$st->fetchColumn()) {
        fail("$label tidak ditemukan", 422, [$field => "$label tidak valid"]);
    }
}

$files = collect_files('evidence');

$id = run_transaction(function () use ($pdo, $user, $data, $files) {
    $complaintId = (new Complaint($pdo))->create($user['id'], $data);
    if ($files) {
        attach_evidence($complaintId, $files);
    }
    return $complaintId;
});

success(['id' => $id, 'status' => 'MENUNGGU_VERIFIKASI'], 'Pengaduan berhasil dikirim', 201);
