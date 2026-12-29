<?php
declare(strict_types=1);

use PHPMailer\PHPMailer\Exception;
use PHPMailer\PHPMailer\PHPMailer;

require_once __DIR__ . '/../vendor/autoload.php';

function novaEnv(string $key, string $default = ''): string
{
    static $env = null;

    if ($env === null) {
        $env = [];

        $file = dirname(__DIR__) . '/.env';

        if (is_file($file)) {
            $lines = file($file, FILE_IGNORE_NEW_LINES | FILE_SKIP_EMPTY_LINES);

            foreach ($lines as $line) {
                $line = trim($line);

                if ($line === '' || str_starts_with($line, '#')) {
                    continue;
                }

                $parts = explode('=', $line, 2);

                if (count($parts) === 2) {
                    $name = trim($parts[0]);
                    $value = trim($parts[1]);

                    if (
                        strlen($value) >= 2 &&
                        (
                            ($value[0] === '"' && substr($value, -1) === '"') ||
                            ($value[0] === "'" && substr($value, -1) === "'")
                        )
                    ) {
                        $value = substr($value, 1, -1);
                    }

                    $env[$name] = $value;
                }
            }
        }
    }

    return $env[$key] ?? $default;
}

function novaMailer(): PHPMailer
{
    $mail = new PHPMailer(true);

    $mail->isSMTP();
    $mail->Host = novaEnv('MAIL_HOST', 'smtp.gmail.com');
    $mail->SMTPAuth = true;
    $mail->Username = novaEnv('MAIL_USERNAME');
    $mail->Password = novaEnv('MAIL_PASSWORD');
    $mail->SMTPSecure = PHPMailer::ENCRYPTION_STARTTLS;
    $mail->Port = (int) novaEnv('MAIL_PORT', '587');

    $mail->CharSet = 'UTF-8';

    $fromAddress = novaEnv(
        'MAIL_FROM_ADDRESS',
        novaEnv('MAIL_USERNAME')
    );

    $fromName = novaEnv(
        'MAIL_FROM_NAME',
        'NOVA Network'
    );

    $mail->setFrom($fromAddress, $fromName);

    return $mail;
}

function sendNovaEmail(
    string $to,
    string $subject,
    string $html,
    string $plainText = ''
): bool {
    try {
        $mail = novaMailer();

        $mail->addAddress($to);
        $mail->Subject = $subject;

        $mail->isHTML(true);
        $mail->Body = $html;
        $mail->AltBody = $plainText !== ''
            ? $plainText
            : strip_tags($html);

        return $mail->send();
    } catch (Exception $e) {
        error_log(
            'NOVA mail error: ' . $e->getMessage()
        );

        return false;
    }
}
