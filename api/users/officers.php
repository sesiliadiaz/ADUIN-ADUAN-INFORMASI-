<?php
// GET ?institution_id= (Admin boleh memfilter; Officer otomatis instansinya sendiri)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/User.php';

require_method('GET');
$user = require_role('Officer', 'Admin');

$institutionId = $user['role'] === 'Officer'
    ? $user['institution_id']
    : (!empty($_GET['institution_id']) ? (int)$_GET['institution_id'] : null);

success((new User(db()))->officers($institutionId));
