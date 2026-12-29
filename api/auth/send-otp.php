<?php
declare(strict_types=1);

header('Content-Type: application/json; charset=utf-8');

require_once __DIR__ . '/../../includes/auth.php';
require_once __DIR__ . '/../../includes/mailer.php';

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

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    respond([
        'success' => false,
        'message' => 'Enter a valid email address.'
    ], 422);
}

if (strlen($email) > 190) {
    respond([
        'success' => false,
        'message' => 'Email address is too long.'
    ], 422);
}

try {
    $pdo = db();

    $stmt = $pdo->prepare(
        'SELECT id, name, status
         FROM users
         WHERE email = ?
         LIMIT 1'
    );

    $stmt->execute([$email]);
    $user = $stmt->fetch();

    if ($user && $user['status'] === 'suspended') {
        respond([
            'success' => false,
            'message' => 'This account is currently suspended.'
        ], 403);
    }

    $otp = generateOtp();

    $expiresAt = new DateTimeImmutable(
        '+10 minutes',
        new DateTimeZone('Africa/Lagos')
    );

    if (!$user) {
        $name = 'NOVA Member';
        $referralCode = generateReferralCode();

        $stmt = $pdo->prepare(
            'INSERT INTO users
                (name, email, otp_code, otp_expires_at, referral_code)
             VALUES
                (?, ?, ?, ?, ?)'
        );

        $stmt->execute([
            $name,
            $email,
            $otp,
            $expiresAt->format('Y-m-d H:i:s'),
            $referralCode
        ]);

        $userId = (int) $pdo->lastInsertId();

        $wallet = $pdo->prepare(
            'INSERT INTO wallets (user_id)
             VALUES (?)'
        );

        $wallet->execute([$userId]);
    } else {
        $userId = (int) $user['id'];

        $stmt = $pdo->prepare(
            'UPDATE users
             SET otp_code = ?, otp_expires_at = ?
             WHERE id = ?'
        );

        $stmt->execute([
            $otp,
            $expiresAt->format('Y-m-d H:i:s'),
            $userId
        ]);
    }

    $html = '
    <div style="
        background:#070807;
        padding:40px 20px;
        font-family:Arial,sans-serif;
        color:#f4f6f1;
    ">
        <div style="
            max-width:480px;
            margin:auto;
            background:#111411;
            border:1px solid #252925;
            border-radius:20px;
            padding:32px;
        ">
            <div style="
                font-size:26px;
                font-weight:800;
                letter-spacing:4px;
                margin-bottom:25px;
            ">
                NOVA
            </div>

            <h2 style="margin:0 0 12px;">
                Your verification code
            </h2>

            <p style="color:#969c93;line-height:1.6;">
                Use the code below to continue signing in to
                NOVA Network.
            </p>

            <div style="
                margin:28px 0;
                padding:20px;
                text-align:center;
                background:#0a0c0a;
                border:1px solid #c8ff3d;
                border-radius:14px;
                font-size:36px;
                font-weight:800;
                letter-spacing:10px;
                color:#c8ff3d;
            ">
                ' . htmlspecialchars($otp, ENT_QUOTES, 'UTF-8') . '
            </div>

            <p style="color:#969c93;font-size:14px;">
                This code expires in 10 minutes.
            </p>

            <p style="
                margin-top:30px;
                color:#687064;
                font-size:12px;
            ">
                If you did not request this code, you can safely
                ignore this email.
            </p>
        </div>
    </div>';

    $sent = sendNovaEmail(
        $email,
        'Your NOVA verification code',
        $html,
        "Your NOVA verification code is: {$otp}\n\nThis code expires in 10 minutes."
    );

    if (!$sent) {
        respond([
            'success' => false,
            'message' => 'We could not send the verification email.'
        ], 500);
    }

    respond([
        'success' => true,
        'message' => 'Verification code sent.',
        'expires_in' => 600
    ]);

} catch (Throwable $e) {
    error_log(
        'NOVA send OTP error: ' . $e->getMessage()
    );

    respond([
        'success' => false,
        'message' => 'Something went wrong. Please try again.'
    ], 500);
}
