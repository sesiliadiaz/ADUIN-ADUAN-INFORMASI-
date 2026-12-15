<?php
// POST: complaint_id, message
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/Response.php';

require_method('POST');
$user = require_role('Officer');
$data = input();

validate_or_fail($data, [
    'complaint_id' => 'required|int',
    'message'      => 'required|min:5|max:2000',
]);

$complaint = load_complaint_or_fail((int)$data['complaint_id'], $user);

$responseId = (new Response(db()))->add((int)$complaint['id'], $user['id'], $data['message']);

success(['response_id' => $responseId], 'Tanggapan terkirim', 201);
