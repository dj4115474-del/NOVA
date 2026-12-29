<?php
declare(strict_types=1);

header('Content-Type: application/json; charset=utf-8');

require_once __DIR__ . '/../../includes/auth.php';

function respond(array $data, int $status = 200): never
{
    http_response_code($status);

    echo json_encode(
        $data,
        JSON_UNESCAPED_SLASHES
    );

    exit;
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    respond([
        'success' => false,
        'message' => 'POST request required.'
    ], 405);
}

$email = strtolower(
    trim((string) ($_POST['email'] ?? ''))
);

$otp = trim(
    (string) ($_POST['otp'] ?? '')
);

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    respond([
        'success' => false,
        'message' => 'Invalid email address.'
    ], 422);
}

if (!preg_match('/^\d{6}$/', $otp)) {
    respond([
        'success' => false,
        'message' => 'Enter the 6-digit verification code.'
    ], 422);
}

try {
    $pdo = db();

    $stmt = $pdo->prepare(
        'SELECT id, name, email, otp_code, otp_expires_at, status
         FROM users
         WHERE email = ?
         LIMIT 1'
    );

    $stmt->execute([$email]);

    $user = $stmt->fetch();

    if (!$user) {
        respond([
            'success' => false,
            'message' => 'Account not found.'
        ], 404);
    }

    if ($user['status'] !== 'active') {
        respond([
            'success' => false,
            'message' => 'This account is not active.'
        ], 403);
    }

    if (
        empty($user['otp_code']) ||
        empty($user['otp_expires_at'])
    ) {
        respond([
            'success' => false,
            'message' => 'No active verification code. Request a new one.'
        ], 400);
    }

    $now = new DateTimeImmutable(
        'now',
        new DateTimeZone('Africa/Lagos')
    );

    $expiresAt = new DateTimeImmutable(
        $user['otp_expires_at'],
        new DateTimeZone('Africa/Lagos')
    );

    if ($now > $expiresAt) {
        respond([
            'success' => false,
            'message' => 'That code has expired. Request a new one.'
        ], 400);
    }

    if (!hash_equals(
        (string) $user['otp_code'],
        $otp
    )) {
        respond([
            'success' => false,
            'message' => 'Incorrect verification code.'
        ], 401);
    }

    $pdo->beginTransaction();

    $stmt = $pdo->prepare(
        'UPDATE users
         SET
            email_verified_at = NOW(),
            otp_code = NULL,
            otp_expires_at = NULL
         WHERE id = ?'
    );

    $stmt->execute([
        (int) $user['id']
    ]);

    $pdo->commit();

    session_regenerate_id(true);

    $_SESSION['user_id'] = (int) $user['id'];
    $_SESSION['authenticated_at'] = time();

    respond([
        'success' => true,
        'message' => 'Authentication successful.',
        'redirect' => '/dashboard.php'
    ]);

} catch (Throwable $e) {

    if (
        isset($pdo) &&
        $pdo instanceof PDO &&
        $pdo->inTransaction()
    ) {
        $pdo->rollBack();
    }

    error_log(
        'NOVA verify OTP error: ' . $e->getMessage()
    );

    respond([
        'success' => false,
        'message' => 'Something went wrong. Please try again.'
    ], 500);
}
