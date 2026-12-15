<?php
// GET ?complaint_id=1 -> riwayat perubahan status
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/StatusHistory.php';

require_method('GET');
$user = require_login();
validate_or_fail($_GET, ['complaint_id' => 'required|int']);

$complaint = load_complaint_or_fail((int)$_GET['complaint_id'], $user);

success((new StatusHistory(db()))->byComplaint((int)$complaint['id']));
