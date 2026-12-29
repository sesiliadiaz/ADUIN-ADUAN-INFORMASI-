<?php
// POST JSON: entity dan field entitas (khusus Admin)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/MasterData.php';

require_method('POST');
require_role('Admin');
$data = input();
$entity = (string)($data['entity'] ?? '');
if (!MasterData::isValidEntity($entity)) {
    fail('Jenis data master tidak valid', 422);
}
validate_or_fail($data, MasterData::validationRules($entity));

$master = new MasterData(db());
$regionId = trim((string)($data['region_id'] ?? ''));
if ($entity === 'institution' && $regionId !== '') {
    if ((int)$regionId < 1 || !$master->find('region', (int)$regionId)) {
        fail('Wilayah tidak ditemukan', 422, ['region_id' => 'Wilayah tidak valid']);
    }
}
$id = $master->create($entity, $data);
success(['id' => $id], 'Data master berhasil ditambahkan', 201);
