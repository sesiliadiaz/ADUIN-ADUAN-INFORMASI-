<?php
// GET: statistik dashboard (khusus Admin)
require_once __DIR__ . '/../../config/helpers.php';
require_once __DIR__ . '/../../models/DashboardService.php';

require_method('GET');
require_role('Admin');

$dash = new DashboardService(db());
$overdue = $dash->getOverdueComplaints();

success([
    'total_complaints'     => $dash->total(),
    'by_status'            => $dash->countByStatus(),
    'by_category'          => $dash->countByCategory(),
    'by_institution'       => $dash->countByInstitution(),
    'overdue_count'        => count($overdue),
    'overdue'              => $overdue,
    'avg_resolution_hours' => $dash->avgResolutionHours(),
    'recent_activity'      => $dash->recentActivity(20),
]);
