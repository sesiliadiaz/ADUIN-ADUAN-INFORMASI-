<?php
// Petugas mengubah status ke SEDANG_DIPROSES atau MENUNGGU_KONFIRMASI (pengajuan penyelesaian).
// POST multipart: complaint_id, new_status, note (wajib untuk MENUNGGU_KONFIRMASI), evidence[] (opsional)
// Status lain punya endpoint sendiri: verify.php, assign.php, confirm.php
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/Complaint.php';
require_once __DIR__ . '/../../models/FollowUp.php';
require_once __DIR__ . '/../../models/Response.php';

require_method('POST');
$user = require_role('Officer');
$data = input();

validate_or_fail($data, ['complaint_id' => 'required|int', 'new_status' => 'required']);

$new = $data['new_status'];
if (!in_array($new, ['SEDANG_DIPROSES', 'MENUNGGU_KONFIRMASI'], true)) {
    fail('new_status hanya boleh SEDANG_DIPROSES atau MENUNGGU_KONFIRMASI', 422);
}
if ($new === 'MENUNGGU_KONFIRMASI') {
    validate_or_fail($data, ['note' => 'required|min:5|max:2000']);
}

$complaint = load_complaint_or_fail((int)$data['complaint_id'], $user);
$id        = (int)$complaint['id'];
$pdo       = db();
$files     = collect_files('evidence');

run_transaction(function () use ($pdo, $id, $new, $user, $data, $files) {
    (new Complaint($pdo))->changeStatus($id, $new, $user['id']);

    if ($new === 'MENUNGGU_KONFIRMASI') {
        (new FollowUp($pdo))->closeAll($id);
        (new Response($pdo))->add($id, $user['id'], 'Penanganan selesai: ' . trim($data['note']));
    }
    if ($files) {
        attach_evidence($id, $files);
    }
});

success(['id' => $id, 'status' => $new], 'Status diperbarui');
