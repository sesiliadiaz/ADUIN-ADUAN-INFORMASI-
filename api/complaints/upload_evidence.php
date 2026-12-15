<?php
// POST multipart/form-data: complaint_id, evidence[] (maks 5 file, JPG/PNG/PDF, 5 MB)
require_once __DIR__ . '/../../config/helpers.php';

require_method('POST');
$user = require_role('Citizen', 'Officer');
$data = input();
validate_or_fail($data, ['complaint_id' => 'required|int']);

$complaint = load_complaint_or_fail((int)$data['complaint_id'], $user);

$allowed = $user['role'] === 'Citizen'
    ? ['MENUNGGU_VERIFIKASI', 'DIVERIFIKASI', 'MENUNGGU_TINDAK_LANJUT', 'SEDANG_DIPROSES', 'MENUNGGU_KONFIRMASI']
    : ['MENUNGGU_TINDAK_LANJUT', 'SEDANG_DIPROSES'];

if (!in_array($complaint['status'], $allowed, true)) {
    fail('Bukti tidak dapat diunggah pada status ' . $complaint['status'], 422);
}

$files = collect_files('evidence');
if (!$files) {
    fail('Tidak ada file yang diunggah', 422, ['evidence' => 'File wajib diisi']);
}

$saved = run_transaction(fn() => attach_evidence((int)$complaint['id'], $files));

success(['files' => $saved], 'Bukti berhasil diunggah', 201);
