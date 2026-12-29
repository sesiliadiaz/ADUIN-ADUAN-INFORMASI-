<?php
// POST JSON: id, entity dan field entitas (khusus Admin)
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
validate_or_fail($data, MasterData::validationRules($entity));

$master = new MasterData(db());
$id = (int)$data['id'];
if (!$master->find($entity, $id)) {
    fail('Data master tidak ditemukan', 404);
}
if ($entity === 'institution' && trim((string)($data['region_id'] ?? '')) !== '') {
    $regionId = (int)$data['region_id'];
    $region = $regionId > 0 ? $master->find('region', $regionId) : null;
    if (!$region) {
        fail('Wilayah tidak ditemukan', 422, ['region_id' => 'Wilayah tidak valid']);
    }
}
$master->update($entity, $id, $data);
success(['id' => $id], 'Data master berhasil diperbarui');
