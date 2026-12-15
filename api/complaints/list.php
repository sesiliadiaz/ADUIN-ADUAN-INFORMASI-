<?php
// GET ?page=1&per_page=10&status=&category_id=&q=&institution_id= (institution_id hanya untuk Admin)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/Complaint.php';

require_method('GET');
$user = require_login();

$page    = max(1, (int)($_GET['page'] ?? 1));
$perPage = min(50, max(1, (int)($_GET['per_page'] ?? 10)));

$result = (new Complaint(db()))->list($user, $_GET, $page, $perPage);

success($result);
