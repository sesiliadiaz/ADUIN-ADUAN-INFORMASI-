<?php
// POST multipart: complaint_id, description, deadline (opsional), evidence[] (opsional, bukti penanganan)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/Complaint.php';
require_once __DIR__ . '/../../models/FollowUp.php';

require_method('POST');
$user = require_role('Officer');
$data = input();

validate_or_fail($data, [
    'complaint_id' => 'required|int',
    'description'  => 'required|min:5|max:2000',
    'deadline'     => 'date',
]);

$complaint = load_complaint_or_fail((int)$data['complaint_id'], $user);
$id        = (int)$complaint['id'];

if (!in_array($complaint['status'], ['MENUNGGU_TINDAK_LANJUT', 'SEDANG_DIPROSES'], true)) {
    fail('Tindak lanjut hanya bisa dicatat saat status MENUNGGU_TINDAK_LANJUT atau SEDANG_DIPROSES', 422);
}

$pdo      = db();
$followUp = new FollowUp($pdo);

// Jika deadline tidak diisi, pakai deadline tindak lanjut sebelumnya
$deadline = !empty($data['deadline']) ? format_datetime($data['deadline']) : $followUp->latestDeadline($id);
if ($deadline === null) {
    fail('Deadline wajib diisi', 422, ['deadline' => 'Deadline wajib diisi']);
}

$files = collect_files('evidence');

$followUpId = run_transaction(function () use ($pdo, $followUp, $complaint, $id, $user, $data, $deadline, $files) {
    $fid = $followUp->create($id, $user['id'], $data['description'], $deadline, 'DIPROSES');

    if ($complaint['status'] === 'MENUNGGU_TINDAK_LANJUT') {
        (new Complaint($pdo))->changeStatus($id, 'SEDANG_DIPROSES', $user['id']);
    }
    if ($files) {
        attach_evidence($id, $files);
    }
    return $fid;
});

success(['follow_up_id' => $followUpId, 'status' => 'SEDANG_DIPROSES'], 'Tindak lanjut dicatat', 201);
