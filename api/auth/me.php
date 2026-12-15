<?php
require_once __DIR__ . '/../../config/helpers.php';

require_method('GET');
success(require_login(), 'Sesi aktif');
