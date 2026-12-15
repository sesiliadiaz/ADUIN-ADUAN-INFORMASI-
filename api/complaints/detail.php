<?php
// GET ?id=1  -> data pengaduan + bukti + tanggapan + tindak lanjut + riwayat
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/Evidence.php';
require_once __DIR__ . '/../../models/Response.php';
require_once __DIR__ . '/../../models/FollowUp.php';
require_once __DIR__ . '/../../models/StatusHistory.php';

require_method('GET');
$user = require_login();
validate_or_fail($_GET, ['id' => 'required|int']);

$complaint = load_complaint_or_fail((int)$_GET['id'], $user);
$id        = (int)$complaint['id'];
$pdo       = db();

success([
    'complaint'  => $complaint,
    'evidences'  => (new Evidence($pdo))->byComplaint($id),
    'responses'  => (new Response($pdo))->byComplaint($id),
    'follow_ups' => (new FollowUp($pdo))->byComplaint($id),
    'history'    => (new StatusHistory($pdo))->byComplaint($id),
]);
