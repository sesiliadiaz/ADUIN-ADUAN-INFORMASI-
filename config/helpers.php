<?php
require_once __DIR__ . '/database.php';

if (session_status() === PHP_SESSION_NONE) {
    session_set_cookie_params([
        'lifetime' => 0,
        'path'     => '/',
        'httponly' => true,
        'samesite' => 'Lax',
    ]);
    session_start();
}

/* ---------- Response JSON ---------- */

function json_response(array $payload, int $code = 200): never
{
    http_response_code($code);
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode($payload, JSON_UNESCAPED_UNICODE);
    exit;
}

function success(mixed $data = [], string $message = 'OK', int $code = 200): never
{
    json_response(['success' => true, 'message' => $message, 'data' => $data], $code);
}

function fail(string $message, int $code = 400, array $errors = []): never
{
    json_response(['success' => false, 'message' => $message, 'errors' => $errors], $code);
}

function require_method(string $method): void
{
    if ($_SERVER['REQUEST_METHOD'] !== $method) {
        fail('Method tidak diizinkan, gunakan ' . $method, 405);
    }
}

/* ---------- Input & validasi ---------- */

// Gabungan $_POST dan body JSON
function input(): array
{
    static $data = null;
    if ($data === null) {
        $data = $_POST;
        $raw  = file_get_contents('php://input');
        if ($raw !== '' && str_contains($_SERVER['CONTENT_TYPE'] ?? '', 'application/json')) {
            $json = json_decode($raw, true);
            if (is_array($json)) {
                $data = array_merge($data, $json);
            }
        }
    }
    return $data;
}

/**
 * Aturan: required, email, int, date, min:n, max:n  (pisahkan dengan |)
 * Contoh: validate($data, ['email' => 'required|email|max:100'])
 * Return: array error per field (kosong = valid)
 */
function validate(array $data, array $rules): array
{
    $errors = [];
    foreach ($rules as $field => $ruleString) {
        $value = $data[$field] ?? '';
        $value = is_string($value) ? trim($value) : (is_scalar($value) ? (string)$value : '');

        foreach (explode('|', $ruleString) as $rule) {
            [$name, $param] = array_pad(explode(':', $rule, 2), 2, null);

            if ($name === 'required' && $value === '') {
                $errors[$field] = "$field wajib diisi";
            } elseif ($value !== '') {
                if ($name === 'email' && !filter_var($value, FILTER_VALIDATE_EMAIL)) {
                    $errors[$field] = "$field tidak valid";
                } elseif ($name === 'int' && filter_var($value, FILTER_VALIDATE_INT) === false) {
                    $errors[$field] = "$field harus berupa angka";
                } elseif ($name === 'date' && strtotime($value) === false) {
                    $errors[$field] = "$field bukan tanggal yang valid";
                } elseif ($name === 'min' && mb_strlen($value) < (int)$param) {
                    $errors[$field] = "$field minimal $param karakter";
                } elseif ($name === 'max' && mb_strlen($value) > (int)$param) {
                    $errors[$field] = "$field maksimal $param karakter";
                }
            }
            if (isset($errors[$field])) {
                break;
            }
        }
    }
    return $errors;
}

function validate_or_fail(array $data, array $rules): void
{
    $errors = validate($data, $rules);
    if ($errors) {
        fail('Validasi gagal', 422, $errors);
    }
}

/* ---------- Autentikasi & role ---------- */

function current_user(): ?array
{
    return $_SESSION['user'] ?? null;
}

function require_login(): array
{
    $user = current_user();
    if (!$user) {
        fail('Anda belum login', 401);
    }
    return $user;
}

function require_role(string ...$roles): array
{
    $user = require_login();
    if (!in_array($user['role'], $roles, true)) {
        fail('Anda tidak memiliki akses ke fitur ini', 403);
    }
    return $user;
}

/* ---------- Pengaduan: ambil + cek akses ---------- */

function load_complaint_or_fail(int $id, array $user): array
{
    require_once __DIR__ . '/../models/Complaint.php';
    $model     = new Complaint(db());
    $complaint = $model->find($id);

    if (!$complaint) {
        fail('Pengaduan tidak ditemukan', 404);
    }
    if (!$model->canAccess($user, $complaint)) {
        fail('Anda tidak berhak mengakses pengaduan ini', 403);
    }
    return $complaint;
}

/* ---------- Upload file bukti ---------- */

const UPLOAD_MAX_SIZE = 5 * 1024 * 1024; // 5 MB
const UPLOAD_DIR      = __DIR__ . '/../uploads/evidence/';
const UPLOAD_MIMES    = [
    'image/jpeg'      => 'jpg',
    'image/png'       => 'png',
    'application/pdf' => 'pdf',
];

// Ubah struktur $_FILES[$key] (single / multiple) menjadi list file
function collect_files(string $key): array
{
    if (empty($_FILES[$key])) {
        return [];
    }
    $f = $_FILES[$key];
    if (!is_array($f['name'])) {
        return $f['error'] === UPLOAD_ERR_NO_FILE ? [] : [$f];
    }
    $files = [];
    foreach ($f['name'] as $i => $name) {
        if ($f['error'][$i] === UPLOAD_ERR_NO_FILE) {
            continue;
        }
        $files[] = [
            'name'     => $name,
            'tmp_name' => $f['tmp_name'][$i],
            'error'    => $f['error'][$i],
            'size'     => $f['size'][$i],
        ];
    }
    return $files;
}

// Validasi + simpan 1 file. Return path relatif (untuk kolom file_url)
function save_evidence_file(array $file): string
{
    if ($file['error'] !== UPLOAD_ERR_OK) {
        throw new RuntimeException('Upload gagal (kode ' . $file['error'] . ')');
    }
    if ($file['size'] > UPLOAD_MAX_SIZE) {
        throw new RuntimeException('Ukuran file maksimal 5 MB');
    }

    $finfo = new finfo(FILEINFO_MIME_TYPE);
    $mime  = $finfo->file($file['tmp_name']);
    if (!isset(UPLOAD_MIMES[$mime])) {
        throw new RuntimeException('Tipe file harus JPG, PNG, atau PDF');
    }

    if (!is_dir(UPLOAD_DIR)) {
        mkdir(UPLOAD_DIR, 0775, true);
    }

    $filename = bin2hex(random_bytes(16)) . '.' . UPLOAD_MIMES[$mime];
    if (!move_uploaded_file($file['tmp_name'], UPLOAD_DIR . $filename)) {
        throw new RuntimeException('Gagal menyimpan file');
    }
    return 'uploads/evidence/' . $filename;
}

function delete_uploaded_files(array $paths): void
{
    foreach ($paths as $p) {
        $full = __DIR__ . '/../' . $p;
        if (is_file($full)) {
            unlink($full);
        }
    }
}

// Simpan banyak file + catat ke tabel evidences. Hapus file fisik jika ada yang gagal.
function attach_evidence(int $complaintId, array $files): array
{
    require_once __DIR__ . '/../models/Evidence.php';

    if (count($files) > 5) {
        throw new RuntimeException('Maksimal 5 file per unggahan');
    }

    $evidence = new Evidence(db());
    $saved    = [];
    try {
        foreach ($files as $file) {
            $path    = save_evidence_file($file);
            $saved[] = $path;
            $evidence->add($complaintId, $path);
        }
    } catch (Throwable $e) {
        delete_uploaded_files($saved);
        throw $e;
    }
    return $saved;
}

/* ---------- Transaksi ---------- */

// Jalankan $fn dalam transaksi. Throw RuntimeException di dalam $fn untuk pesan error ke user.
function run_transaction(callable $fn): mixed
{
    $pdo = db();
    try {
        $pdo->beginTransaction();
        $result = $fn();
        $pdo->commit();
        return $result;
    } catch (PDOException $e) { // PDOException turunan RuntimeException, jadi harus ditangkap lebih dulu
        if ($pdo->inTransaction()) {
            $pdo->rollBack();
        }
        error_log($e->getMessage());
        fail('Terjadi kesalahan pada server', 500);
    } catch (RuntimeException $e) {
        if ($pdo->inTransaction()) {
            $pdo->rollBack();
        }
        fail($e->getMessage(), 422);
    } catch (Throwable $e) {
        if ($pdo->inTransaction()) {
            $pdo->rollBack();
        }
        error_log($e->getMessage());
        fail('Terjadi kesalahan pada server', 500);
    }
}

function format_datetime(string $value): string
{
    return date('Y-m-d H:i:s', strtotime($value));
}
