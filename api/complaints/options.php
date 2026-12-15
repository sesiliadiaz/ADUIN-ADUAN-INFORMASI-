<?php
// Data untuk dropdown form pengaduan
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/Complaint.php';

require_method('GET');
require_login();

success([
    'categories'   => db()->query('SELECT id, category_name, description FROM categories ORDER BY category_name')->fetchAll(),
    'institutions' => db()->query('SELECT id, institution_name, government_level FROM institutions ORDER BY institution_name')->fetchAll(),
    'statuses'     => Complaint::ALL_STATUSES,
]);
