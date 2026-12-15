<?php
// POST: complaint_id, action (approve|reject), note (wajib jika reject)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/Complaint.php';
require_once __DIR__ . '/../../models/Response.php';

require_method('POST');
$user = require_role('Officer');
$data = input();

validate_or_fail($data, ['complaint_id' => 'required|int', 'action' => 'required']);
if (!in_array($data['action'], ['approve', 'reject'], true)) {
    fail('action harus approve atau reject', 422);
}
if ($data['action'] === 'reject') {
    validate_or_fail($data, ['note' => 'required|min:5|max:1000']);
}

$complaint = load_complaint_or_fail((int)$data['complaint_id'], $user);
$id        = (int)$complaint['id'];
$newStatus = $data['action'] === 'approve' ? 'DIVERIFIKASI' : 'DITOLAK';
$pdo       = db();

run_transaction(function () use ($pdo, $id, $newStatus, $user, $data) {
    (new Complaint($pdo))->changeStatus($id, $newStatus, $user['id']);

    $note = trim($data['note'] ?? '');
    if ($note !== '') {
        $prefix = $newStatus === 'DITOLAK' ? 'Alasan penolakan: ' : 'Catatan verifikasi: ';
        (new Response($pdo))->add($id, $user['id'], $prefix . $note);
    }
});

success(['id' => $id, 'status' => $newStatus], $newStatus === 'DIVERIFIKASI' ? 'Pengaduan diverifikasi' : 'Pengaduan ditolak');
