<?php
// POST JSON: id, entity (khusus Admin); data yang masih direferensikan ditolak
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/MasterData.php';

require_method('POST');
require_role('Admin');
$data = input();
$entity = (string)($data['entity'] ?? '');
if (!MasterData::isValidEntity($entity)) {
    fail('Jenis data master tidak valid', 422);
}
validate_or_fail($data, ['id' => 'required|int']);

$result = (new MasterData(db()))->delete($entity, (int)$data['id']);
if ($result === 'not_found') {
    fail('Data master tidak ditemukan', 404);
}
if ($result === 'referenced') {
    fail('Data masih digunakan dan tidak dapat dihapus', 409);
}
success(['id' => (int)$data['id']], 'Data master berhasil dihapus');
