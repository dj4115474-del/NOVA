<?php

require_once __DIR__ . '/../includes/database.php';

try {
    $pdo = db();

    $result = $pdo->query("SELECT DATABASE() AS db")->fetch();

    echo "NOVA database connected successfully.\n";
    echo "Database: " . $result['db'] . "\n";
} catch (Throwable $e) {
    http_response_code(500);
    echo "Database connection failed.\n";
    echo $e->getMessage() . "\n";
}
