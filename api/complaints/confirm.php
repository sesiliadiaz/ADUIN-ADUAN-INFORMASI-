<?php
// Pelapor mengonfirmasi hasil. POST: complaint_id, decision (accept|reject), note (wajib jika reject)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/Complaint.php';
require_once __DIR__ . '/../../models/Response.php';

require_method('POST');
$user = require_role('Citizen');
$data = input();

validate_or_fail($data, ['complaint_id' => 'required|int', 'decision' => 'required']);
if (!in_array($data['decision'], ['accept', 'reject'], true)) {
    fail('decision harus accept atau reject', 422);
}
if ($data['decision'] === 'reject') {
    validate_or_fail($data, ['note' => 'required|min:5|max:1000']);
}

$complaint = load_complaint_or_fail((int)$data['complaint_id'], $user);
$id        = (int)$complaint['id'];

if ($complaint['status'] !== 'MENUNGGU_KONFIRMASI') {
    fail('Pengaduan belum menunggu konfirmasi pelapor', 422);
}

$new = $data['decision'] === 'accept' ? 'SELESAI' : 'SEDANG_DIPROSES'; // ditolak -> dikerjakan ulang
$pdo = db();

run_transaction(function () use ($pdo, $id, $new, $user, $data) {
    (new Complaint($pdo))->changeStatus($id, $new, $user['id']);

    if ($new === 'SEDANG_DIPROSES') {
        (new Response($pdo))->add($id, $user['id'], 'Pelapor belum puas dengan penyelesaian: ' . trim($data['note']));
    }
});

success(['id' => $id, 'status' => $new], $new === 'SELESAI' ? 'Terima kasih, pengaduan selesai' : 'Pengaduan dikembalikan ke petugas');
