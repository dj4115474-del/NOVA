<?php
declare(strict_types=1);

require_once __DIR__ . '/../includes/mailer.php';

$to = novaEnv('MAIL_USERNAME');

if ($to === '') {
    exit("MAIL_USERNAME is missing from .env\n");
}

$sent = sendNovaEmail(
    $to,
    'NOVA Network — SMTP Test',
    '
    <div style="font-family:Arial,sans-serif;padding:24px">
        <h2>NOVA Network</h2>
        <p>SMTP is working correctly.</p>
        <p>Your NOVA email system is ready for OTP authentication.</p>
    </div>
    ',
    'NOVA Network SMTP test. Your email system is working correctly.'
);

echo $sent
    ? "NOVA email sent successfully.\n"
    : "NOVA email failed. Check the terminal output and SMTP settings.\n";
