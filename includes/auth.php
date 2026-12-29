<?php
declare(strict_types=1);

require_once __DIR__ . '/database.php';

if (session_status() !== PHP_SESSION_ACTIVE) {
    session_start();
}

function currentUser(): ?array
{
    if (empty($_SESSION['user_id'])) {
        return null;
    }

    $stmt = db()->prepare(
        'SELECT id, name, email, referral_code, status
         FROM users
         WHERE id = ?
         LIMIT 1'
    );

    $stmt->execute([(int) $_SESSION['user_id']]);

    $user = $stmt->fetch();

    if (!$user || $user['status'] !== 'active') {
        unset($_SESSION['user_id']);
        return null;
    }

    return $user;
}

function requireLogin(): array
{
    $user = currentUser();

    if (!$user) {
        header('Location: /auth.php');
        exit;
    }

    return $user;
}

function generateReferralCode(): string
{
    do {
        $code = 'NOVA-' . strtoupper(
            substr(bin2hex(random_bytes(5)), 0, 8)
        );

        $stmt = db()->prepare(
            'SELECT id FROM users WHERE referral_code = ? LIMIT 1'
        );

        $stmt->execute([$code]);
    } while ($stmt->fetch());

    return $code;
}

function generateOtp(): string
{
    return str_pad(
        (string) random_int(0, 999999),
        6,
        '0',
        STR_PAD_LEFT
    );
}
