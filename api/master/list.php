<?php
// GET ?entity=category|institution|region&q=&page=1&per_page=50 (Admin)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/MasterData.php';

require_method('GET');
require_role('Admin');

$entity = (string)($_GET['entity'] ?? '');
if (!MasterData::isValidEntity($entity)) {
    fail('Jenis data master tidak valid', 422, ['entity' => 'Pilih category, institution, atau region']);
}
$search = trim((string)($_GET['q'] ?? ''));
if (mb_strlen($search) > 100) {
    fail('Pencarian maksimal 100 karakter', 422, ['q' => 'Pencarian terlalu panjang']);
}
$page = filter_var($_GET['page'] ?? 1, FILTER_VALIDATE_INT);
$perPage = filter_var($_GET['per_page'] ?? 50, FILTER_VALIDATE_INT);
if ($page === false || $page < 1 || $perPage === false || $perPage < 1 || $perPage > 100) {
    fail('Parameter pagination tidak valid', 422);
}

success((new MasterData(db()))->listItems($entity, $search, $page, $perPage));
